# Fujifilm X-H2 (Firmware 5.33) USB Tether Live View Research

Research for FujiSync's Monitor page (`PR #4`, branch `claude/project-thread-1db44k`), based on static analysis of the decompiled Fujifilm X-H2 firmware 5.33 binary (`FWUP0028.DAT`) and cross-referenced against FujiSync's current `data/tether/` implementation (`TetherProtocol.kt`, `FujiLiveView.kt`, `TetherMonitorSession.kt`, `TetherReadouts.kt`, `ReadoutFormat.kt`).

> **Verification status:** All findings below are **from static analysis only** (decompiled X-H2 5.33 firmware). No real X-H2 camera was connected or written to during this research. Every section marks its status explicitly.

---

## Executive Summary: Gaps in PR #4 (`claude/project-thread-1db44k`)

| Area | PR #4 assumption (from libgphoto2) | X-H2 5.33 firmware reality (static analysis) |
| --- | --- | --- |
| Live view loop | `0x101C` → poll `0x1008` → `0x1009(0x80000001)` → `0x100B(0x80000001)` → `0x1018` | **Matches firmware.** Object is `Z:\LIVE0001.JPG` on handle `0x80000001`, bare JPEG with no custom header. |
| Control handoff (`0xD207`) | Fallback to `0xD207 = 2` if `0x101C` fails, restore `1` on stop | `0x101C` does **not** check `0xD207` in firmware gates. `0xD207` is **still-mode only** (`0x80000080` in movie mode). |
| Battery readout | `0x5001` (`BATTERY_LEVEL`, UINT8) | **`0x5001` is not in the X-H2 5.33 PTP property table.** Use **`0xD36B`** (PTP String `"<body%>,<grip1%>,<grip2%>"`) and `0xD36A` (UINT32 status). |
| Movie-mode readouts | Uses `0x5007`, `0x500D`, `0x500F` unconditionally | `0x5007`, `0x500D`, `0x500F`, `0x5005`, `0xD001` are **still-only** (`0x80000080` in movie mode). Movie mode uses `0xD240` (F-number), **`0xD241` (shutter speed as PTP String `"1,<int>.<tenths>"`)**, `0xD242` (ISO), `0xD26C`/`0xD26F` (WB), `0xD270` (Film Simulation). |
| Tap to focus | Not yet implemented | Still: `0xD347` (plus orientation variants `0xD372`/`0xD374`/`0xD395`) as PTP String `"X,Y,Size"`. Movie: `0xD22A` (X, INT16) & `0xD22B` (Y, INT16). Trigger AF via `0xD208` or `0xD039` + `0x100E`. |
| Video recording | Not yet implemented | Start/stop via `0xD039` (`0x00040000` / `0x00000004`) or `0xD208` (`0x0804` / `0x0080`) + `0x100E`. Elapsed timer: `0xD284` (`"HH:MM:SS"`). Remaining record time: `0xD285` (`"HH:MM:SS"`). |

---

## Architecture Overview (X-H2 5.33)

USB PTP operations enter the dispatcher at `0x02cc6a90`, which indexes three operation tables by high byte:

| Range | Table | Supported USB PTP opcodes (handlers) |
| --- | --- | --- |
| `0x10xx` | `0x03850980` | Standard PTP `0x1001`–`0x101C`, including `0x100E` `InitiateCapture` (`0x02cc7cd0`), `0x1014` `GetDevicePropDesc`, `0x1015` `GetDevicePropValue`, `0x1016` `SetDevicePropValue` (`0x02cc891c`), `0x1018` `TerminateOpenCapture` (`0x02cc73a8`), `0x101C` `InitiateOpenCapture` (`0x02cc705c`). |
| `0x90xx` | `0x03850830` | Only `0x9008` (`0x02ccee0c`), `0x900C` (`0x02ccf644`), `0x900D` (`0x02cc8ff0`), `0x9018` (`0x02ccecbc`), `0x901B` (`0x02cceaa4`), `0x901D` (`0x02cc8c98`). (Wi-Fi/legacy Fuji ops `0x9022`–`0x902E` are **not** on USB.) |
| `0x98xx` | `0x03850920` | `0x9801` (`0x02ccb328`), `0x9802` (`0x02ccf460`), `0x9803` (`0x02ccc32c`), `0x9805` (`0x02ccd484`). |

In USB Tether mode (`0x02cd54e4` registering callback table `0x033acec0` and core table `0x03411930`), PTP operations are marshaled to task `0x2e` (`usbcont`, `0x02e8eeec`) as internal UI events:

- `0x100E` (`InitiateCapture`) → message `0x1317` → UI event `0x80aa`
- `0x101C` (`InitiateOpenCapture`) → message `0x1319` → UI event `0x80ab`
- `0x1018` (`TerminateOpenCapture`) → message `0x131b` → UI event `0x80ac`
- `0x1014` (`GetDevicePropDesc`) → message `0x131d` → UI event `0x80ad`
- `0x1015` (`GetDevicePropValue`) → message `0x131f` → UI event `0x80ae`
- `0x1016` (`SetDevicePropValue`) → message `0x1321` → UI event `0x80af`
- `0x1017` (`ResetDevicePropValue`) → message `0x1323` → UI event `0x80b0`

All 278 supported PTP device properties are listed in the master table at `0x032b2a98` (stride `0x4c`, terminated by `0xFFFF`). Each record stores:
- `+0x00` (`uint16`): PTP property code
- `+0x08` (`uint32`): access (`0` = RO, `1` = RW, `2` = WO)
- `+0x10` (`uint32`): mode availability (`0` = still only, `1` = movie only, `9` = both still and movie)

The gate function `0x02bef1fc` enforces `+0x10` against the active shooting mode (`_DAT_0267c2d0 == 0x2d` is movie mode). Accessing a still-only property in movie mode (or vice versa) returns internal error `0x80000080` (mapped to PTP `AccessDenied` / `InvalidDevicePropValue`).

Master property dispatchers:
- **Getter (`GetDevicePropValue`):** `0x02c0cc78`
- **Setter (`SetDevicePropValue`):** `0x02c0fe4c` (switch at `0x02c0ff34`, jump table `0x0339ecac`)
- **PTP code → internal setting ID lookup:** `0x02beddf8`, scanning `uint16[0xd69]` table at `0x01749c68` (`setting_id = index + 1`).

---

## 1. Control Handoff

**Status: Static analysis only.**

- **Property:** `0xD207` (`UI_SETP_PC_PRIORITY`, internal setting ID `0x98c`, RW, **STILL mode only**).
- **Operation:** `0x1016` (`SetDevicePropValue`) / `0x1015` (`GetDevicePropValue`), data type `UINT16` (little-endian).
- **Values:**
  - `0x0001` (`1`): **Camera priority** (`MODE_PC_CONTROL_CAMERA`, internal `ePcControlMode = 0`). Physical body buttons and dials remain active.
  - `0x0002` (`2`): **USB/PC priority** (`MODE_PC_CONTROL_PC`, internal `ePcControlMode = 1`). Physical body key handlers explicitly bail out when `ui_input_mode_pc_rec (0x0267ca00) == 1 && ui_input_pc_control_mode (0x0267c48c) == 1` (e.g., key handler `0x02bd9fe4`, magnify/AF enqueues `0x02bc4788` and `0x02bbc358`).
- **Firmware path:**
  - **Write:** `0x02c0fe4c` (`case 0xd207`) → `0x02beddf8` (`0x98c`) → `fuji_setting_command_simple(0x98c, val, 0xf001)` → rec-condition mapper `0x01327e30` updates `ePcControlMode` (`0x0267c48c`) via `0x012ed8c4`.
  - **Read:** getter `0x02bf61bc` returns `2` if `_DAT_0267c48c == 1`, else `1`.
- **Movie mode note:** `0xD207` has mode flag `0` (still-only) in `0x032b2a98`, so `0x02bef1fc` rejects reads/writes to `0xD207` with `0x80000080` when `_DAT_0267c2d0 == 0x2d` (movie mode).
- **Note on `0xD38C`:** libgphoto2 writes `0xD38C = 1` alongside `0xD207 = 2`. On X-H2 5.33, `0xD38C` (`0x02c06758` / `0x02bf9e30`) selects an index (`_DAT_026bce04`) used by `0x02bf3c9c` (`0x02d34ba0`). It is **not** a control-handoff switch and is not required for live view.
- **Disconnect without handing back:**
  - **Physical USB disconnect** triggers `0x02a459c0` → `0x02be9470` (else branch), which calls `0x012ed8c4(0)` and clears `_DAT_026bcdd4 = 0`, automatically restoring camera priority (`MODE_PC_CONTROL_CAMERA`). Boot initialization (`0x013155f4`) also zeroes `_DAT_026bcdd4`.
  - **`CloseSession` (`0x1003`) or app crash while USB stays physically plugged in** does **not** trigger `0x02be9470`. If the host set `0xD207 = 2` and did not write `0xD207 = 1` before closing/crashing, the camera's physical buttons remain locked out until the host writes `0xD207 = 1`, the USB cable is unplugged, or the camera is power-cycled.

---

## 2. Live View

**Status: Static analysis only.**

- **Start / Stop operations:**
  - **Start:** `0x101C` (`InitiateOpenCapture`, params `[0, 0]`) → USB handler `0x02cc705c` → callback `0x02cd5e0c` → event `0x80ab` → state handler `0x02b6445c` → `0x02bc4324` (sets `boPcshIsInPcLvImg` at `0x026ba008 = 1` via `0x01303bb0`). Completion returns via `0x02bc3b30(0x86, status)`.
  - **Stop:** `0x1018` (`TerminateOpenCapture`, param `[openCaptureTransactionId]`) → USB handler `0x02cc73a8` → callback `0x02cd5e2c` → event `0x80ac` → `0x02b64758` / `0x02b64b00` → `0x02bc3b30(0x87, status)` (unregisters `Z:\LIVE0001.JPG` via `0x02d390a8` and clears `boPcshIsInPcLvImg` via `0x0132c35c`).
- **Frame delivery loop:**
  - Each ready frame is registered in the tether object table (`0x038f1258`, storage 2) as virtual file **`Z:\LIVE0001.JPG`** (`0x03232178`) under fixed object handle **`0x80000001`** (`0x02bc3b30(0xaf)` → `0x02d39054`).
  - Host polls `0x1008` (`GetObjectInfo(0x80000001)`) until `0x2001` (`OK`), fetches the frame with `0x1009` (`GetObject(0x80000001)` → event `0x80b2` → `0x02ac791c` → `0x02bc42bc` → `0x02bc3b30(0x4d)`), and **must** call `0x100B` (`DeleteObject(0x80000001, 0)` → event `0x80b3` → `0x02ac798c` → `0x02bc4294` → `0x02bc3b30(0x7d)`) to release the buffer and trigger the next frame (`0x02bc4214` → task 3 message `0x21f` / `0xaf`).
- **Format, header, size, and rate:**
  - **Format:** Bare **JPEG** (`FF D8 ... FF D9`). `0x02bc3b30(0xaf)` sums the scatter-gather JPEG chunk lengths at `0x026ba068` (`_DAT_026ba018` chunks) and `0x02bc3b30(0x4d)` hands those pointers directly to USB bulk transfer with **no custom header** in front of the JPEG data.
  - **Size & Quality properties** (both `RW`, `BOTH` still and movie, `UINT16`):
    - `0xD174` (`UI_SETP_PC_LIVEVIEW_IMAGE_SIZE`, setting `0x99b`, getter `0x02bf8360`, default `2`): `1` = S (`UI_PCSH_LIVEVIEW_IMAGE_SIZE_S`), `2` = M (`_M`), `3` = L (`_L`). Exact pixel dimensions for S/M/L on X-H2 5.33 are not hardcoded in the PTP layer and should be confirmed from decoded JPEG dimensions on hardware (Fuji's standard tether presets are typically 320 / 640 / 1024–1280 px wide).
    - `0xD173` (`UI_SETP_PC_LIVEVIEW_IMAGE_QUALITY`, setting `0x99a`, getter `0x02bf82f4`, default `1`): `1` = Fine, `2` = Normal, `3` = Basic.
    - `0xD1BC` (`UI_SETP_PCSH_LIVEVIEW_TYPE`, setting `0xa21`, `BOTH`): `NORMAL` vs `FF`.
    - `0xD23C` (`UI_SETP_PCSH_LIVEVIEW_DRAWBLACK`, setting `0xa22`, `BOTH`): `OFF` vs `ON`.
  - **Rate:** Pull-driven (handshake-paced by the host's `GetObjectInfo` → `GetObject` → `DeleteObject` loop); there is no unsolicited push stream. Effective FPS is bounded by USB round-trip latency and the camera's live-view JPEG encode cadence (needs real-camera measurement).
- **Does it need control (`0xD207 = 2`) taken first?**
  - **No.** In `0x02c0af18` (lines handling `0x80ab`/`0x80ac`), the gate chain is `0x02beef1c(0x032a5ea0)` → `0x02c0aae0(0x032a5ea0)` → `0x02bef59c()`, and the start handler is `0x02b6445c`. None of these inspect `ePcControlMode` (`0x0267c48c`). PR #4's strategy of trying `0x101C` first without touching `0xD207` is right.
- **Does it work in movie mode on the X-H2?**
  - **Yes in movie standby; blocked during certain busy/recording transitions.** Neither `0x02c0af18` (for `0x80ab`), `0x02beef1c`, `0x02c0aae0`, nor `0x02bef59c` rejects `_DAT_0267c2d0 == 0x2d` (movie mode). However, `0x02bef59c` gates `0x80ab`/`0x80ac` on `FUN_01316e48(0x62) == 0 && _DAT_02297014 == 0` (and `0x02c0af18` rejects when `_DAT_026b4860 == 10`), so starting/stopping open capture while the camera is busy or mid-transition returns `0x2019` (`DeviceBusy`) or `0x200F` (`AccessDenied`). Whether frames continue smoothly across movie record start/stop should be verified on hardware.

---

## 3. Tap to Focus

**Status: Static analysis only.**

Setting a focus point and triggering autofocus are **two separate steps** (and the focus-point property differs between still and movie modes).

### A. Setting the Focus Point

1. **Still Mode — `0xD347` (plus orientation variants `0xD372`, `0xD374`, `0xD395`)**
   - **Access/Mode:** `RW`, `STILL` only. Setter: `0x02c046ac`.
   - **Orientation selection (`0x02bf0da0`):** `0xD347` = landscape (`0`), `0xD372` = portrait 1 (`1`), `0xD374` = portrait 2 (`2`), `0xD395` = current active orientation (`fuji_get_property(0x705, 0)`). Using **`0xD395`** targets whichever orientation the body is currently in.
   - **Wire format:** **PTP String** `"X,Y,Size"` (ASCII comma-separated signed integers, parsed by `0x02beda08` into 3 signed `int8`s).
   - **Coordinate system & range:**
     - **Origin `(0, 0)` is the center of the frame**, signed integer grid coordinates (pre-checked to `[-63, +63]`, then bounds-checked against the active AF grid by `0x02bed410` and written to `bAfAreaX` via `0x012ed5f4` and `bAfAreaY` via `0x012ed678`).
     - In 117-point mode (`0xD025` `UI_SETP_FOCUSPOINT`), the grid is 13×9 (`X ∈ [-6, +6]`, `Y ∈ [-4, +4]`; firmware shifts `<< 1` to internal 425-point coordinates). In 425-point mode, the grid is 25×17 (`X ∈ [-12, +12]`, `Y ∈ [-8, +8]`).
     - `Size`: single-point box size or zone size enum valid for the current AF area mode (`0x501C` / `UI_SETP_FOCUS`).
   - *(Note: Legacy `"X,Y"` property `0xD17C` has a setter at `0x02c03cf4` but is **not** in the X-H2 5.33 property table `0x032b2a98`.)*

2. **Movie Mode — `0xD22A` (X) and `0xD22B` (Y)**
   - **Access/Mode:** `RW`, `MOVIE` only. Setters: `0x02c07f08` (`0xD22A`), `0x02c08004` (`0xD22B`). Getters: `0x02bfcb88`, `0x02bfccec`. (Box size is `0xD22C`, AF area mode is `0xD229`.)
   - **Wire format:** **`INT16`** (signed 16-bit little-endian).
   - **Coordinate system & range:** Center origin `(0, 0)`, validated against `[-maxX, +maxX]` and `[-maxY, +maxY]` returned by `0x02bed4c0`. Querying `0x1014` (`GetDevicePropDesc`) on `0xD22A` and `0xD22B` returns the exact current `RangeForm` bounds.

### B. Triggering Autofocus

Autofocus is triggered by setting a release-mode property (`0xD208` or `0xD039`) and then calling **`0x100E` (`InitiateCapture`, params `[0, 0]`)**. The core executor `0x02c2ee54` synthesizes physical button press/release events via `0x02c0bf2c(key, 0x1c0, flags)` (`flags = 0` press, `0x800` release):

| Action | Via `0xD208` (`UINT16`, `BOTH`, setter `0x02c02248`) | Via `0xD039` (`UINT32`, `BOTH`, setter `0x02c02358`) | Synthesized key (`0x02c2ee54`) |
| --- | --- | --- | --- |
| **Half-press shutter (S1 ON — trigger AF)** | `0x0200` | `0x00010000` | Key `0x0007` press (`0`) |
| **Release half-press (S1 OFF)** | `0x0004` | `0x00000001` | Key `0x0007` release (`0x800`) |
| **AF-ON press** | `0x9100` | `0x04000000` | Key `0x2011` press (`0`) |
| **AF-ON release** | `0x0001` | `0x00000400` | Key `0x2011` release (`0x800`) |
| **Full shutter release (S1+S2)** | `0x0304` | `0x00020003` | Key `0x0008` press+release, Key `0x0007` release |

- **Always pair Press with Release:** After sending S1 ON (`0x0200`) or AF-ON press (`0x9100`) and waiting for focus, send the matching S1 OFF (`0x0004`) or AF-ON release (`0x0001`) via `0x100E`.
- `0x100E` (`0x80aa` in `0x02c0af18`) does **not** check `0xD207` (`ePcControlMode`).

---

## 4. Readouts

**Status: Static analysis only.**

Because `0x02bef1fc` enforces still-only vs movie-only properties, FujiSync must check which properties are active (or handle `AccessDenied`) when switching between still and movie modes.

| Readout | Still Mode Code | Movie Mode Code | PTP Type | Firmware Getter | Encoding |
| --- | --- | --- | --- | --- | --- |
| **Battery level** | **`0xD36B`** (`BOTH`, RO) | **`0xD36B`** (`BOTH`, RO) | **PTP String** | `0x02bf384c` | `"<body%>,<grip1%>,<grip2%>"` (e.g. `"85,0,0"`). Loops 3 slots at `0x02440ef8` (stride `0x24`); absent slot (`status == 8`) emits `"0"`, else decimal integer `*(uint32*)(slot + 0x1c4)`. **`0x5001` is NOT supported.** Companion `0xD36A` (`0x02bff838`, `UINT32`) packs 4 status bytes (`body \| grip1<<8 \| grip2<<16 \| ext<<24`). |
| **Aperture (F-number)** | `0x5007` (`STILL`, RW) | `0xD240` (`MOVIE`, RW) | `UINT16` | `0x02bf4e20` (shared) | `F * 100` (e.g. `280` = `f/2.8`). `0` = no lens / manual lens without electronic contacts; `200` fallback if invalid. Matches PR #4 `ReadoutFormat.aperture()`. |
| **Shutter speed (Still)** | `0x500D` (`STILL`, RW) | — | `UINT32` | `0x02bfe988` | Microseconds (`0x02bec9f8(_DAT_02296e2c, 1)`), `0xFFFFFFFF` = Bulb, `0x0000FFFF` on error (`_DAT_02296e66 & 1`). Matches PR #4 `ReadoutFormat.shutter()`. |
| **Shutter speed (Movie)** | — | **`0xD241`** (`MOVIE`, RW) | **PTP String** | `0x02bf4628` → `0x02bf182c` | **`"1,<int>.<tenths>"`** (e.g. `"1,50.0"`, `"1,48.0"`, `"1,125.0"`, `"1,24.8"` for synchro-scan), built from `_DAT_02296e2c` (denominator × 100). Emits `"0"` if zero, or `"65535,1"` on error. **Not UINT32 microseconds.** |
| **ISO** | `0x500F` (`STILL`, RW) | `0xD242` (`MOVIE`, RW) | `UINT32` | `0x02bfef20` (shared) | `UINT32` resolved from setting `0x753` (low 24 bits hold ISO value; high bits carry Auto-ISO / extended-ISO flags). `200` fallback if unresolved. Matches PR #4 `ReadoutFormat.iso()`. |
| **White balance** | `0x5005` (`STILL`, RW) + `0xD017` (Kelvin) | `0xD26C` (`MOVIE`, RW) + `0xD26F` (Kelvin) | `UINT16` | `0x02bf4db4` (`0x5005`), `0x02bf677c` (`0xD017`), `0x02c0093c` (`0xD26F`) | `0x5005` / `0xD26C`: `UINT16` WB mode enum (`UI_SETP_WB` `0x5f5` / `UI_SETP_WB_MOVIE` `0x5f6`, default `2` = Auto). `0xD017` / `0xD26F`: `UINT16` color temperature in Kelvin (`UI_SETP_WB_KELVIN` `0x5f7` / `0x5f8`). |
| **Film simulation** | `0xD001` (`STILL`, RW) | `0xD270` (`MOVIE`, RW) | `UINT16` | `0x02bf6cb4` (`0xD001`) | `UINT16` enum (`UI_SETP_FILM_SIM` `0x68e` / `UI_SETP_FILM_SIM_MOVIE` `0x691`), same Fuji film simulation codes already mapped in FujiSync's `FujiValueMapper.kt`. |
| **Remaining still shots** | **`0xD20D`** (`STILL`, RO) | — | **PTP String** | `0x02bf354c` | Comma-separated 8-field ASCII string covering both card slots (Slot 1 CFexpress, Slot 2 SD): `"<shots1>,<f1b>,<f1c>,<f1d>,<shots2>,<f2b>,<f2c>,<f2d>"`, where `<shots1>` / `<shots2>` come from `0x011d9f30` for slot `0` and slot `1`. |
| **Remaining record time** | — | **`0xD285`** (`MOVIE`, RO) | **PTP String** | `0x02c00bf4` → `0x02c00a48` | **`"HH:MM:SS"`** (zero-padded, clamped to `"99:59:59"`), computed from `0x029faca4(&DAT_025d0000, is_recording)`. Empty string `""` if card/mode guard `0x02c00b10()` fails (e.g. no writable media). |

---

## 5. Recording

**Status: Static analysis only.**

### Starting and Stopping Video Recording

Video recording is started and stopped via `SetDevicePropValue` (`0x1016`) on **`0xD039`** (preferred, extended `UINT32`) or **`0xD208`** (legacy `UINT16`), followed by **`0x100E` (`InitiateCapture`, params `[0, 0]`)**. Both check active recording state via `FUN_012e9160(0x2080000)` before acting:

| Action | Via `0xD039` (`UINT32`, `BOTH`) | Via `0xD208` (`UINT16`, `BOTH`) | Firmware behavior (`0x02c2ee54`) |
| --- | --- | --- | --- |
| **Start recording** | `0x00040000` | `0x0804` | If already recording (`0x012e9160(0x2080000) != 0`), aborts with status `3` (`0x02c0145c(3)`). Otherwise synthesizes press+release of **Movie Rec button (`key 0x2e`)** for `0xD039`, or **Shutter button (`key 0x08`)** for `0xD208`. |
| **Stop recording** | `0x00000004` | `0x0080` | If not recording (`0x012e9160(0x2080000) == 0`), aborts with status `3`. Otherwise synthesizes press+release of `key 0x2e` (`0xD039`) or `key 0x08` (`0xD208`). |

*Recommendation:* Prefer **`0xD039` (`0x00040000` / `0x00000004`)** because it synthesizes the dedicated Movie Rec button (`0x2e`) rather than the shutter button (`0x08`), which depends on still/movie dial state.

### Reading the Recording Timer and Timecode

- **Elapsed recording time:** **`0xD284`** (`MOVIE`, RO, getter `0x02c00ba8` → `0x02c00a48`).
  - **Encoding:** PTP String **`"HH:MM:SS"`** formatted from `_DAT_022954a4` (elapsed seconds, clamped at `"99:59:59"`), or `""` when `0x02c00b10() == 0`.
- **Remaining record time:** **`0xD285`** (`MOVIE`, RO, getter `0x02c00bf4` → `0x02c00a48`).
  - **Encoding:** PTP String **`"HH:MM:SS"`**.
- **Timecode:** **`0xD292`** (`MOVIE`, RO, getter `0x02bf49d4`).
  - **Encoding:** PTP String **`"HH:MM:SS:FF"`** (or `"--:--:--.--"` when timecode is unavailable/unsynced).

---

## 6. Risks

**Status: Static analysis only.**

### A. Which Writes Reach Stored Camera Settings (NVRAM) vs RAM-Only

| Operation / Property | Persistence | Details |
| --- | --- | --- |
| `0x101C` / `0x1018` (Live view open/close), `0x100B(0x80000001)` | **RAM only** | Controls `boPcshIsInPcLvImg` (`0x026ba008`) and virtual `Z:\LIVE0001.JPG` slot. Zero NVRAM writes. |
| `0xD208` / `0xD039` + `0x100E` (AF trigger, shutter, movie rec) | **RAM only** | Writes `_DAT_026bcdee` / `_DAT_026bcdf0` / `_DAT_026bce88` and injects transient key events via `0x02c0bf2c`. Zero NVRAM writes. |
| `0xD207` (`UI_SETP_PC_PRIORITY`, `0x98c`) | **RAM-reset on disconnect/boot** | Calls `fuji_setting_command_simple(0x98c, val, 0xf001)` to update `ePcControlMode` (`0x0267c48c`) and `_DAT_026bcdd4`, but `0x02be9470` (USB disconnect) and `0x013155f4` (boot) unconditionally reset both back to `0` (Camera priority). |
| `0xD173` (`0x99a` LV quality), `0xD174` (`0x99b` LV size), `0xD1BC`, `0xD23C` | **Stored camera settings** | Routed through `fuji_setting_command_simple(..., 0xf001)` and backed up in the camera's settings block (`$BACKUP[...]bPcshLiveviewImageSize`). Safe, but persists across sessions unless restored. |
| `0xD347` / `0xD372` / `0xD374` / `0xD395` (Still AF point) & `0xD22A` / `0xD22B` (Movie AF point) | **Stored camera settings** | Calls `fuji_native_property_write` on AF box size and orientation-linked AF coordinates (`0x8c3`/`0x8c4`), persisting the moved focus point just like using the physical focus lever. |
| `0x5005`, `0x5007`, `0x500D`, `0x500F`, `0xD001`, `0xD240`–`0xD243`, `0xD26C`, `0xD270` | **Stored camera settings** | Only read these on the Monitor page unless the user explicitly changes an exposure/WB/sim control. |

### B. Conditions That Can Leave the Camera Stuck or Needing a Restart

1. **Unreleased S1 / S2 / AF-ON key press (`0xD208` / `0xD039` + `0x100E`):**
   - Sending S1 ON (`0x0200` / `0x00010000`), S2 ON (`0x0500` / `0x00020000`), or AF-ON press (`0x9100` / `0x04000000`) injects a held hardware key press (`flags = 0`). If the app crashes, times out, or closes without sending the matching release (`0x0004` / `0x000C` / `0x0001`), the camera behaves as if the shutter or AF-ON button is physically held down (locking out menus and other controls) until a release is sent or the camera is power-cycled.
2. **Leaving `0xD207 = 2` (USB priority) while USB remains plugged in:**
   - Locks out physical camera buttons/dials until `0xD207 = 1` is written, the USB cable is physically unplugged (`0x02be9470` restores camera priority), or the camera is power-cycled. Avoid writing `0xD207 = 2` altogether unless `0x101C` actually refuses without it, and never write `0xD207` in movie mode.
3. **Leaving `Z:\LIVE0001.JPG` (`0x80000001`) undeleted or `0x101C` unclosed:**
   - Not deleting `0x80000001` stalls the next live-view frame because the camera waits for `0x02bc3b30(0x7d)` before encoding the next frame. Leaving open capture active across a `CloseSession` without `0x1018` can cause a subsequent `0x101C` to return `DeviceBusy` (`0x2019`) until `0x1018` is sent or USB is replugged.
4. **Power control property `0xD17B` (`UI_SETP_PC_POWER_CONTROL`):**
   - Never write `0xD17B` from Monitor code; it can power off or restart the camera body.
5. **Mode-transition / recording-active races:**
   - Issuing `0x101C`, `0x1018`, or `0x100E` while the camera is busy (`FUN_01316e48` non-zero) or in playback/menu states returns `0x2019` (`DeviceBusy`) or `0x200F` (`AccessDenied`). Treat these as transient retryable errors rather than escalating to `0xD207 = 2`.
