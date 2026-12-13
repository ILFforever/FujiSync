package com.ilfforever.fujisync.data.usb

import com.ilfforever.fujisync.data.ptp.PtpConstants
import com.ilfforever.fujisync.data.ptp.hexDump
import java.nio.ByteBuffer
import java.nio.ByteOrder

// Read-only probe for whether this camera exposes stored images over the standard PTP object
// family (GetStorageIDs -> GetObjectHandles -> GetObjectInfo -> GetThumb) while sitting in the
// same USB RAW CONV./BACKUP RESTORE session this app already uses for recipes — or whether image
// access needs a different USB mode. FUJIFILM X RAW STUDIO's own transport (FTLPTP.dll) builds
// requests for all of these opcodes, confirmed by decompiling the binary; see
// https://github.com/ILFforever/fujifilm-ptp-recipes/blob/main/docs/reverse-engineering/xraw-studio-call-chain.md#supported-opcodes
// Nobody has traced X RAW STUDIO actually calling them on the wire, though, so this bench is the
// first live check.
//
// Deliberately stops at GetThumb, not full-size GetObject. UsbPtpConnection.receiveContainer caps
// a single PTP container at PtpConstants.MAX_SMALL_CONTAINER_BYTES (4 MiB) as a sanity check
// against a corrupt length header; a full JPEG or RAW file routinely exceeds that and would need
// a streaming rewrite of the container reader to pull safely. A thumbnail is a few hundred KB at
// most, so it exercises the same GetObject wire mechanism without hitting that limit.

data class ImageObjectSummary(
    val handle: Int,
    val storageId: Int,
    val objectFormat: Int,
    val formatName: String,
    val compressedSizeBytes: Long,
    val thumbCompressedSizeBytes: Long,
    val filename: String,
    val captureDate: String,
)

data class ThumbSampleResult(
    val handle: Int,
    val ok: Boolean,
    val sizeBytes: Int,
    val responseCode: Int,
    val looksLikeJpeg: Boolean,
    val headerHex: String,
)

data class ImageTransferProbeResult(
    val cameraModel: String?,
    val deviceInfoAdvertisesImageOps: Boolean,
    val missingOperations: List<String>,
    val storageIds: List<Int>,
    val objectCount: Int,
    val objects: List<ImageObjectSummary>,
    val thumbSample: ThumbSampleResult?,
    val log: List<String>,
    val durationMs: Long,
)

private const val MAX_OBJECTS_TO_DETAIL = 8
private const val OBJECT_INFO_MIN_BYTES = 52

private val IMAGE_OPS = listOf(
    "GetStorageIDs" to PtpConstants.GET_STORAGE_IDS,
    "GetObjectHandles" to PtpConstants.GET_OBJECT_HANDLES,
    "GetObjectInfo" to PtpConstants.GET_OBJECT_INFO,
    "GetThumb" to PtpConstants.GET_THUMB,
)

private fun responseHex(code: Int?): String = code?.let { "0x%04X".format(it) } ?: "<exception>"

/** Reads the first uint32 parameter carried in a PTP response container (e.g. GetNumObjects' count). */
private fun firstResponseParam(payload: ByteArray): Long? {
    if (payload.size < 4) return null
    return ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN).int.toLong() and 0xFFFFFFFFL
}

/** PTP array format: uint32 count, then that many uint32 elements. Used by GetStorageIDs and GetObjectHandles. */
private fun readUInt32Array(payload: ByteArray): List<Long> {
    if (payload.size < 4) return emptyList()
    val buffer = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN)
    val count = buffer.int
    if (count <= 0 || count.toLong() * 4 > buffer.remaining()) return emptyList()
    return (0 until count).map { buffer.int.toLong() and 0xFFFFFFFFL }
}

private fun formatNameFor(code: Int): String = when (code) {
    0x3801 -> "JPEG (EXIF)"
    0x3000 -> "Undefined/Association"
    0x3006 -> "TIFF"
    else -> "0x%04X (unmapped — likely Fuji RAF vendor code)".format(code)
}

/** Standard PTP ObjectInfo dataset (ISO 15740). Every field before the trailing strings is fixed-width. */
private fun parseObjectInfo(handle: Int, payload: ByteArray): ImageObjectSummary? {
    if (payload.size < OBJECT_INFO_MIN_BYTES) return null
    return runCatching {
        val buffer = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN)
        val storageId = buffer.int.toLong() and 0xFFFFFFFFL
        val objectFormat = buffer.short.toInt() and 0xFFFF
        buffer.short // protection status
        val compressedSize = buffer.int.toLong() and 0xFFFFFFFFL
        buffer.short // thumb format
        val thumbCompressedSize = buffer.int.toLong() and 0xFFFFFFFFL
        repeat(4) { buffer.int } // thumb w/h, image w/h
        buffer.int // image bit depth
        buffer.int // parent object
        buffer.short // association type
        buffer.int // association desc
        buffer.int // sequence number
        val filename = readPtpStringInline(buffer)
        val captureDate = readPtpStringInline(buffer)
        ImageObjectSummary(
            handle = handle,
            storageId = storageId.toInt(),
            objectFormat = objectFormat,
            formatName = formatNameFor(objectFormat),
            compressedSizeBytes = compressedSize,
            thumbCompressedSizeBytes = thumbCompressedSize,
            filename = filename,
            captureDate = captureDate,
        )
    }.getOrNull()
}

/** Same layout as [com.ilfforever.fujisync.data.ptp.decodePtpString] but reads from a shared cursor mid-buffer. */
private fun readPtpStringInline(buffer: ByteBuffer): String {
    if (!buffer.hasRemaining()) return ""
    val count = buffer.get().toInt() and 0xFF
    if (count == 0) return ""
    val chars = CharArray(count - 1)
    repeat(count - 1) { i -> chars[i] = buffer.short.toInt().toChar() }
    if (count > 0) buffer.short // trailing null terminator
    return String(chars)
}

suspend fun runImageTransferProbe(
    connection: OpenPtpConnection,
    cameraModel: String?,
    deviceOperations: List<Int>,
): ImageTransferProbeResult {
    val started = System.currentTimeMillis()
    val log = mutableListOf<String>()

    val missingOps = IMAGE_OPS.filter { (_, code) -> code !in deviceOperations }.map { it.first }
    log += if (missingOps.isEmpty()) {
        "DeviceInfo advertises all four image operations."
    } else {
        "DeviceInfo does NOT advertise: ${missingOps.joinToString()} — trying anyway, some cameras under-report OperationsSupported."
    }

    // Undocumented vendor property. Ghidra tracing of X RAW STUDIO's XGFXAPI.dll (FUN_18001cd80)
    // shows it reads this before ever calling GetObjectHandles, and only proceeds to enumerate if
    // a specific code (0xD20E) shows up in the list this returns. Unknown whether that's purely a
    // client-side "anything new?" optimization, or whether the camera itself gates object
    // enumeration on something this property reflects. Read-only — logged for evidence, not acted
    // on, since the exact (int16 code, int32 value) list framing wasn't recovered from the trace.
    val gateTx = runCatching {
        connection.executeCommand(PtpConstants.GET_DEVICE_PROP_VALUE, params = listOf(0xD212))
    }
    val gatePayload = gateTx.getOrNull()?.data?.payload ?: ByteArray(0)
    log += "GetDevicePropValue(0xD212, transfer-gate property): response=%s, raw=%s".format(
        responseHex(gateTx.getOrNull()?.response?.code),
        hexDump(gatePayload, maxBytes = 48),
    )

    val storageTx = runCatching { connection.executeCommand(PtpConstants.GET_STORAGE_IDS) }
    val storageIdsPayload = storageTx.getOrNull()?.takeIf { it.isOk }?.data?.payload ?: ByteArray(0)
    val storageIds = readUInt32Array(storageIdsPayload).map { it.toInt() }
    log += if (storageIds.isEmpty()) {
        "GetStorageIDs: no storage IDs (response=${responseHex(storageTx.getOrNull()?.response?.code)}, raw=${hexDump(storageIdsPayload, maxBytes = 32)})"
    } else {
        "GetStorageIDs: ${storageIds.joinToString { "0x%08X".format(it) }} (raw=${hexDump(storageIdsPayload, maxBytes = 32)})"
    }

    // A previous run got a clean "0x2001 OK, 0 objects" for every real storage ID with
    // format=0/assoc=0. Ghidra tracing of X RAW STUDIO's own transport (CMTPOpGetObjectHandles in
    // FTLPTP.dll) settled the call shape it actually uses: the combo marked CONFIRMED below is
    // read directly from that decompiled request builder, not guessed from the PTP spec.
    // AssociationOH=0 there is hardcoded in Fuji's own code, never a real parameter — so if that
    // exact combo is also empty on this camera, the parameters are not the problem. The remaining
    // combos are kept as a fallback sweep in case this body's firmware behaves differently.
    val wildcardStorage = 0xFFFFFFFF.toInt()
    val wildcardAssoc = 0xFFFFFFFF.toInt()
    val realStorage = storageIds.firstOrNull() ?: wildcardStorage
    val combos = buildList {
        add(Triple("storage=ALL(0xFFFFFFFF) format=ALL assoc=0 — CONFIRMED X RAW STUDIO call shape (traced from FTLPTP.dll)", wildcardStorage, 0 to 0))
        storageIds.forEach { id ->
            add(Triple("storage=0x%08X format=ALL assoc=0 (spec default)".format(id), id, 0 to 0))
            add(Triple("storage=0x%08X format=ALL assoc=0xFFFFFFFF (inverted association?)".format(id), id, 0 to wildcardAssoc))
        }
        add(Triple("storage=ALL(0xFFFFFFFF) format=ALL assoc=0xFFFFFFFF", wildcardStorage, 0 to wildcardAssoc))
        add(Triple("storage=ALL(0xFFFFFFFF) format=JPEG(0x3801) assoc=0", wildcardStorage, 0x3801 to 0))
        add(Triple("storage=0x%08X format=JPEG(0x3801) assoc=0".format(realStorage), realStorage, 0x3801 to 0))
    }

    val handles = mutableListOf<Int>()
    var firstNonEmptyCombo: String? = null
    for ((label, storageId, formatAssoc) in combos) {
        val (formatCode, assocHandle) = formatAssoc
        val handlesTx = runCatching {
            connection.executeCommand(
                code = PtpConstants.GET_OBJECT_HANDLES,
                params = listOf(storageId, formatCode, assocHandle),
                timeoutMs = PtpConstants.STANDARD_TIMEOUT_MS * 2,
            )
        }
        val handlesPayload = handlesTx.getOrNull()?.takeIf { it.isOk }?.data?.payload ?: ByteArray(0)
        val storeHandles = readUInt32Array(handlesPayload).map { it.toInt() }
        log += "GetObjectHandles(%s): %d object(s) (response=%s, raw=%s)".format(
            label,
            storeHandles.size,
            responseHex(handlesTx.getOrNull()?.response?.code),
            hexDump(handlesPayload, maxBytes = 32),
        )
        if (storeHandles.isNotEmpty() && firstNonEmptyCombo == null) {
            firstNonEmptyCombo = label
            handles += storeHandles
        }
    }
    log += if (firstNonEmptyCombo != null) {
        "First combo that returned objects: $firstNonEmptyCombo"
    } else {
        "Every combo returned 0 objects — GetNumObjects cross-check follows."
    }

    // Cross-check with GetNumObjects — a separate opcode returning a plain count as a response
    // parameter rather than a handle array. If this also reads 0 across the same parameter
    // sweep, the store genuinely reports no objects in this USB mode; it isn't a GetObjectHandles
    // parsing issue on either end.
    if (firstNonEmptyCombo == null) {
        val numObjectsTx = runCatching {
            connection.executeCommand(PtpConstants.GET_NUM_OBJECTS, params = listOf(realStorage, 0, 0))
        }
        val numObjects = numObjectsTx.getOrNull()?.takeIf { it.isOk }
            ?.response?.payload?.let(::firstResponseParam)
        log += "GetNumObjects(storage=0x%08X, format=ALL, assoc=0): %s (response=%s)".format(
            realStorage,
            numObjects?.toString() ?: "<unavailable>",
            responseHex(numObjectsTx.getOrNull()?.response?.code),
        )
    }

    val objects = mutableListOf<ImageObjectSummary>()
    handles.take(MAX_OBJECTS_TO_DETAIL).forEach { handle ->
        val infoTx = runCatching {
            connection.executeCommand(PtpConstants.GET_OBJECT_INFO, params = listOf(handle))
        }
        val payload = infoTx.getOrNull()?.takeIf { it.isOk }?.data?.payload
        val summary = payload?.let { parseObjectInfo(handle, it) }
        if (summary != null) {
            objects += summary
        } else {
            log += "GetObjectInfo(handle=0x%08X): failed (response=%s)".format(
                handle,
                responseHex(infoTx.getOrNull()?.response?.code),
            )
        }
    }

    val thumbSample = handles.firstOrNull()?.let { handle ->
        val tx = runCatching {
            connection.executeCommand(
                code = PtpConstants.GET_THUMB,
                params = listOf(handle),
                timeoutMs = PtpConstants.STANDARD_TIMEOUT_MS * 2,
            )
        }
        val payload = tx.getOrNull()?.data?.payload ?: ByteArray(0)
        val ok = tx.getOrNull()?.isOk == true && payload.isNotEmpty()
        val looksLikeJpeg = payload.size >= 2 &&
            (payload[0].toInt() and 0xFF) == 0xFF && (payload[1].toInt() and 0xFF) == 0xD8
        ThumbSampleResult(
            handle = handle,
            ok = ok,
            sizeBytes = payload.size,
            responseCode = tx.getOrNull()?.response?.code ?: -1,
            looksLikeJpeg = looksLikeJpeg,
            headerHex = hexDump(payload, maxBytes = 16),
        ).also {
            log += "GetThumb(handle=0x%08X): %s, %d bytes, JPEG SOI marker=%s".format(
                it.handle,
                if (it.ok) "OK" else responseHex(it.responseCode),
                it.sizeBytes,
                it.looksLikeJpeg,
            )
        }
    }

    return ImageTransferProbeResult(
        cameraModel = cameraModel,
        deviceInfoAdvertisesImageOps = missingOps.isEmpty(),
        missingOperations = missingOps,
        storageIds = storageIds,
        objectCount = handles.size,
        objects = objects,
        thumbSample = thumbSample,
        log = log,
        durationMs = System.currentTimeMillis() - started,
    )
}
