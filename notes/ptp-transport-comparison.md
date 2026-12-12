# PTP Transport Comparison — Fuji X Weekly vs FujiSync

A read of another Android app that speaks the same protocol to the same cameras, compared
against ours. The point is not to copy it; it is to find the places where our transport is
thinner than it needs to be, especially on older bodies.

**Source.** Decompiled `FujiXWeekly.apk` (jadx, ~31k Java files at `C:\fujire\xweekly_src\`).
Everything attributed to them below was read out of that output. Their PTP code lives in the
flat package `com.fujixweekly.FujiXWeekly`, originally four Kotlin files:

| Original file | Key classes |
|---|---|
| `FujiCameraUsbTransport.kt` | `FujiUsbPtpSession`, `FujiUsbPtpInterface`, `findFujiPtpInterface` |
| `FujiCameraPTP.kt` | `FujiPtpContainer`, `FujiPtpReader`, `FujiPtpDeviceInfo`, packet builders |
| `FujiCameraConnectionManager.kt` | connection state machine, discovery, write path, `FujiCameraProfile` |
| `FujiCameraCompatibilityDecision.kt` | `evaluate()` → `FujiCameraRecipeWriteStrategy` |

**Status of the claims here.** Everything stated about their code is read from the decompiled
source and is fact. Everything stated about *our* behaviour is read from our source. The one
piece of speculation is flagged inline as a hypothesis — it has not been measured on hardware.

---

## TLDR

Their transport is more robust than ours in four places, and all four bite hardest on older
bodies:

1. They buffer the USB byte stream; we assume packet boundaries. Our second-and-later bulk
   reads can fail outright on some devices.
2. They keep one long-lived session and can recover it; we open and close the USB device for
   every operation — including a full 7-slot read every 3 seconds.
3. They poll for readiness on connect (up to ~2 s) and retry `GetDeviceInfo` five times; we
   try once.
4. They probe properties and let a *working* property override `DeviceInfo`; we treat
   `DeviceInfo` as final. That is the difference between an old body connecting read-only and
   being rejected outright.

The `DeviceInfo` **field order is identical** between the two apps, so payload layout is not
the problem.

---

## 1. Transport

Theirs is `FujiUsbPtpSession`; ours is `UsbPtpConnection` /
`OpenPtpConnection` in `app/src/main/java/com/ilfforever/fujisync/data/usb/UsbPtpConnection.kt`.

### Stream buffering

They hold a persistent `pendingInput` byte array on the session. Every read requests a fixed
16384 bytes, appends the result to the buffer, then slices out whole containers by the length
header, looping until a complete container exists:

```
receiveContainer(timeout):
  loop:
    if pendingInput >= 12 bytes:
      len = readUInt32Le(pendingInput, 0)
      if pendingInput.size >= len:
        take len bytes, keep the remainder, parse and return
    read 16384 bytes from bulkIn, append to pendingInput
```

Split containers, coalesced containers and short reads all just work, and any leftover bytes
survive to the next call.

Ours reads once at 16384 and then requests **exactly the remaining bytes**:

```kotlin
val chunkSize = minOf(PtpConstants.BULK_CHUNK_SIZE, expectedLength - offset)
val read = connection.bulkTransfer(bulkIn, full, offset, chunkSize, timeoutMs)
```

Two problems follow:

- **Hypothesis (unmeasured).** If the device sends a full max-size packet (512 or 1024 bytes)
  while we asked for fewer — say 300 — Android reports an overflow and returns −1, and we throw
  *"USB bulk IN ended before full PTP container arrived."* `DeviceInfo` is the longest payload
  we read and therefore the most likely to span reads, which fits the X-T30 II symptom. This
  needs a logcat capture with the camera attached before it can be called a diagnosis.
- **Confirmed by inspection.** If one read ever returns more than one container, we discard the
  tail at `first.copyOf(expectedLength)` and the next call desyncs.

### Transaction IDs

They compare every received container's transaction ID against the one they sent and throw
`ProtocolDesync` on mismatch. We never check, so a stale container is silently accepted as the
answer to the current command.

### Response loop

They loop until they see a type-3 response container, tolerating an unexpected data container
on the way. We take the first container, and if it is data we read exactly one more.

### Interface selection

They require both a bulk-IN and a bulk-OUT endpoint on a candidate interface, prefer interface
class 6 (Still Image), and otherwise accept a candidate **only if there is exactly one**. Ours
falls back to `getInterface(0)` unconditionally. In practice `CameraViewModel` filters to
`CameraUsbMode.Ptp` before connecting, so this is latent rather than live — but the fallback is
wrong and should go.

### Alternate settings

They call `setInterface()` when the chosen interface's `alternateSetting != 0`, and fail the
connection cleanly if that call fails. We never call it.

### PTP string decoding

Their reader appends code units up to the first NUL. Ours drops the final code unit
unconditionally (`if (index < count - 1 && codeUnit != 0)`), so a camera that returns an
unterminated string loses its last character. Affects model names and preset names.

---

## 2. Session lifecycle

Theirs has a `Mutex` per session and a three-state machine:

```
Usable → Poisoned    (any FujiPtpTransportException)
Usable → Closed      (explicit close)
```

Once poisoned, every later command fails fast with the original cause attached, instead of
talking into a desynced pipe. `close()` sends `CloseSession` (0x1003, 1000 ms timeout) only if a
session is actually open, then releases the interface and closes the handle.

Recovery is real. `tryStillImageClassReset()` issues a USB control transfer — request type
`0x21`, request `0x66`, the Still Image class Device Reset — on the interface, guarded to
interface class 6 only. `resetAndDiscardSession` then throws the session away and reconnects
after `POST_RESET_DELAY_MS` (500 ms).

We have no poisoning, no reset and no recovery. `CameraSessionManager` opens the device, opens
a session, runs the block and closes — per operation. `CameraHeartbeat.readAllSlots` does that
whole cycle **plus seven slot reads** every 3 seconds. Their manager holds one `activeSession`
for the life of the connection.

### OpenSession

They return a tri-state:

| Response | Their meaning |
|---|---|
| `0x2001 OK` | `Opened` |
| `0x201E SessionAlreadyOpen` | `AlreadyOpen(sessionId)` — the camera holds a stale session |
| anything else | `Rejected(code)` |

`AlreadyOpen` triggers `closeStaleSessionAndDiscard` → reset → reconnect, and surfaces
*"The camera still reports an already-open PTP session (session N)."*

We treat `0x201E` as success and carry on against a session we do not own.

---

## 3. Connect and discovery sequence

Their constants, verbatim from `FujiCameraConnectionManager`:

| Constant | Value |
|---|---|
| `INITIAL_SETTLE_DELAY_MS` | 250 |
| `DELAYED_SETTLE_DELAY_MS` | 100 |
| `OPEN_SESSION_READINESS_ATTEMPTS` | 10 |
| `OPEN_SESSION_READINESS_POLL_MS` | 200 |
| `DEVICE_INFO_ATTEMPTS` | 5 |
| `DEVICE_INFO_RETRY_BASE_DELAY_MS` | 200 |
| `CLEAN_RECONNECT_DELAY_MS` | 250 |
| `STALE_SESSION_CLOSE_TIMEOUT_MS` | 1000 |
| `POST_RESET_DELAY_MS` | 500 |
| `SLOT_SWITCH_SETTLE_DELAY_MS` | 100 |
| `SLOT_READ_BACK_POLL_MS` | 25 |
| `SLOT_READ_BACK_TIMEOUT_MS` | 500 |
| `MAX_FALLBACK_PRESET_SLOT` | 16 |
| `MAXIMUM_PTP_RECIPE_NAME_LENGTH` | 25 |

So the flow is: settle 250 ms → poll `OpenSession` for up to 2 s → retry `GetDeviceInfo` up to
five times with backoff → run discovery with `recoverAfterCommandFailure` around each command.
We do none of that: one `OpenSession`, one `GetDeviceInfo`, no recovery.

Two smaller behaviours worth taking:

- **Slot read-back instead of a fixed sleep.** They write the slot selector, then re-read it
  every 25 ms until it matches, capped at 500 ms. We sleep a flat 25 ms
  (`FujiRecipeCamera.SLOT_SWITCH_DELAY_MS`) and hope.
- **They probe slots up to 16**, not 7.

---

## 4. Capability decision

This is the real philosophical split.

### What they probe

`FujiCameraProfile.deepDiscoveryPropertyIds` builds the probe list from:

- every advertised property in `0xD000..0xDFFF`, plus
- the preset bank: `0xD18C` (slot), `0xD18D` (name), `0xD18E..0xD1A5` (settings), plus
- the RAW profile block: `0xD183`, `0xD184`, `0xD185`, plus
- a legacy "current settings" set: `0xD001`, `0xD017`, `0xD023`, `0xD029`, `0xD02E`, `0xD320`,
  `0xD321`, `0xD34C`

and reads both a `GetDevicePropDesc` and a `GetDevicePropValue` for each, recovering from
failures mid-scan.

### How they decide

`FujiCameraCompatibilityDecision.evaluate()` picks one of four strategies:

| Strategy | Writable |
|---|---|
| `PresetBankD18C` | yes |
| `RawProfileD185Diagnostic` | no |
| `LegacyCurrentSettingsDiagnostic` | no |
| `UnsupportedFuji` | no |

`PresetBankD18C` requires `GetDevicePropValue` **and** `SetDevicePropValue` in the operations
list, **and** any one of:

- `0xD18C` advertised in `DeviceInfo`, **or**
- its descriptor reports writable, **or**
- it is *not* advertised but a probe read returns a uint16 in `1..16` **and** either the name
  reads as a valid PTP string or any of `0xD18E..0xD1A5` reads successfully

…and it is not `DevicePropNotSupported` (0x200A), and the descriptor is not explicitly
read-only.

**That third clause is the point: an unadvertised property that demonstrably works still
counts.** Their positive evidence comes from the wire, not from the advertisement.

If the write path does not qualify, they fall back to a read-only diagnostic strategy so the
camera still connects and shows something. Only `UnsupportedFuji` rejects.

### How we decide

`CapabilityResolver.resolve` does the opposite. If `DeviceInfo` lists *any* recipe code, the
list is believed absolutely in both directions, and a successful probe cannot rescue a code the
camera did not list. Worse, `parseDeviceInfo` throws outright on an empty property list:

```kotlin
throw PtpProtocolException("DeviceInfo declared no supported properties — payload may be malformed.")
```

which kills the connection. Their parser would hand back an empty set and let probing decide.

This does **not** contradict `CAPABILITY_GATING.md`'s rule that only the camera's own word
blocks a write. It sharpens it: a failed probe is also the camera's word, and it is better
evidence than an absent line in a list.

### Where they gate harder than us

Writes are checked per property against the descriptor's `isWritable()` and
`allowsValue(bytes)`, with human-readable skip reasons ("Skipped: X is read-only on this
camera", "…is outside the camera's supported range, enum, or data type"). And **every write is
read back and compared**, surfacing *"PTP OK, but read-back differed. Sent …"*. We retry twice
and trust `tx.isOk`.

---

## What we do that they do not

- **Identity probe.** Our `0xD186` / `0xD187` tether-code read in `CapabilityProbe.kt` has no
  counterpart in their code — they use `model` and `deviceVersion` from `DeviceInfo` only.
- **Generation-aware value tables.** Our XRFC table models per-generation value limits;
  their four-strategy enum does not.
- **Finer value modelling.** Our `ValueSet.Range` / `ValueSet.Enumerated` per property is more
  granular than their single `allowsValue` check.
- **Localised copy.** Their user-facing strings are hardcoded English.

---

## Work items, in order

1. ~~**Rewrite `receiveContainer` as a persistent buffer with fixed 16384-byte reads, and
   validate transaction IDs.**~~ Done — `PtpContainerReader` does the framing, `OpenPtpConnection`
   always requests a full buffer and checks the transaction ID on every container.
2. ~~**Add readiness polling on `OpenSession` and retries on `GetDeviceInfo`**, and treat `0x201E`
   as a stale session rather than success.~~ Done — `PtpSessionStartup.kt`.
3. ~~**Hold one session for the life of the connection** instead of reopening per operation, and
   stop the heartbeat re-reading all seven slots every 3 s.~~ Done — `CameraSessionManager` now
   owns the mutex and holds the connection; the heartbeat pings on every pulse and re-reads the
   board every tenth. Two things fell out of it that were latent before: `probeDevice` was opening
   a handle with no mutex at all, and the dev benches open their own — both now go through
   `withExclusiveUsb`, which drops the held connection first, because a second
   `claimInterface(force = true)` moves the claim silently rather than failing.
4. ~~**Add the Still Image class reset (`0x21` / `0x66`) and session poisoning** as the recovery
   path.~~ Done — `OpenPtpConnection.resetDevice()` plus the `Usable/Poisoned/Closed` states.
5. **Let a successful probe override a missing `DeviceInfo` entry**, and stop throwing on an
   empty property list. Still open — this one changes what `CapabilityResolver` believes, not
   how the wire behaves, so it belongs with the capability layer rather than here.

Item 1 still needs validating against a logcat capture from the X-T30 II. The overflow in §1
remains a hypothesis: the new framer removes the failure mode either way, but that is not the
same as having watched it be the cause.

Smaller follow-ups: ~~drop the `getInterface(0)` fallback~~, ~~call `setInterface()` for non-zero
alternate settings~~, ~~fix the PTP string terminator handling~~ (all done), replace the flat
25 ms slot-switch sleep with a read-back poll, and move the dev-bench screens off the plain
`openSession()` onto `openSessionWhenReady()`.
