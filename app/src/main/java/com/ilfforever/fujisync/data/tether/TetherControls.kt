package com.ilfforever.fujisync.data.tether

import com.ilfforever.fujisync.data.ptp.PtpConstants
import com.ilfforever.fujisync.data.ptp.PtpDeviceInfo
import com.ilfforever.fujisync.data.ptp.decodePtpString
import com.ilfforever.fujisync.data.ptp.decodeUInt16Le
import com.ilfforever.fujisync.data.ptp.ptpResponseName
import com.ilfforever.fujisync.data.usb.OpenPtpConnection
import com.ilfforever.fujisync.data.uvc.WebcamLog
import kotlinx.coroutines.delay

/** Result of reading a tappable exposure control's supported options from the camera. */
data class TetherExposurePickerState(
    val control: TetherExposureControl,
    val options: List<TetherPropOption> = emptyList(),
    val writable: Boolean = true,
    val loading: Boolean = false,
    val error: String? = null,
)

/** Current live view size & quality settings read from the camera. */
data class TetherLiveViewSettings(
    val size: LiveViewSize? = null,
    val quality: LiveViewQuality? = null,
    val availableSizes: List<LiveViewSize> = emptyList(),
    val availableQualities: List<LiveViewQuality> = emptyList(),
) {
    val sizeSupported: Boolean get() = availableSizes.isNotEmpty()
    val qualitySupported: Boolean get() = availableQualities.isNotEmpty()
}

/**
 * Executes camera control commands over an open tether PTP session.
 *
 * All methods run synchronously on the session's single IO coroutine so they never race with the
 * live view frame loop. Key presses (AF-ON / S1) are always paired with a release in a `finally`
 * block so a cancellation or error cannot leave the camera's physical button stuck down.
 */
internal class TetherControls(
    private val connection: OpenPtpConnection,
    private val info: PtpDeviceInfo,
) {
    private val useExtendedRelease = TetherProtocol.RELEASE_CONTROL_EXT in info.supportedDeviceProperties
    private var movieAfBounds: Pair<Int, Int>? = null

    /** Full shutter release (still photo). Uses press+release single command, so no key is held. */
    fun triggerShutter(): Result<Unit> = runRelease(
        name = "shutter",
        extCode = TetherProtocol.EXT_SHUTTER_FULL,
        legCode = TetherProtocol.LEG_SHUTTER_FULL,
    )

    /** Start or stop movie recording via the dedicated Movie Rec key (0xD039) or shutter fallback. */
    fun toggleMovieRecord(currentlyRecording: Boolean): Result<Unit> = runRelease(
        name = if (currentlyRecording) "movie-rec-stop" else "movie-rec-start",
        extCode = if (currentlyRecording) TetherProtocol.EXT_MOVIE_REC_STOP else TetherProtocol.EXT_MOVIE_REC_START,
        legCode = if (currentlyRecording) TetherProtocol.LEG_MOVIE_REC_STOP else TetherProtocol.LEG_MOVIE_REC_START,
    )

    /** Half-press shutter (S1 ON) briefly to trigger AF, unconditionally releasing S1 in finally. */
    suspend fun triggerAf(): Result<Unit> {
        val press = runRelease(
            name = "s1-af-on",
            extCode = TetherProtocol.EXT_S1_ON,
            legCode = TetherProtocol.LEG_S1_ON,
        )
        if (press.isFailure) return press
        return try {
            delay(AF_HOLD_MS)
            Result.success(Unit)
        } finally {
            runCatching {
                runRelease(
                    name = "s1-af-off",
                    extCode = TetherProtocol.EXT_S1_OFF,
                    legCode = TetherProtocol.LEG_S1_OFF,
                )
            }
        }
    }

    /** Moves the camera's focus point to normalized [nx, ny] in [0..1] and triggers AF. */
    suspend fun tapToFocus(nx: Float, ny: Float, movieMode: Boolean): Result<Unit> {
        val moveResult = if (movieMode) moveMovieAfPoint(nx, ny) else moveStillAfPoint(nx, ny)
        if (moveResult.isFailure) return moveResult
        return triggerAf()
    }

    /** Reads legal options for shutter, aperture, or ISO via GetDevicePropDesc. */
    fun readExposureOptions(control: TetherExposureControl, movieMode: Boolean): TetherExposurePickerState {
        val prop = exposurePropCode(control, movieMode)
        if (prop !in info.supportedDeviceProperties) {
            return TetherExposurePickerState(control = control, writable = false, error = "Not supported by this camera.")
        }
        val tx = connection.executeCommand(PtpConstants.GET_DEVICE_PROP_DESC, listOf(prop))
        if (!tx.isOk || tx.data == null) {
            WebcamLog.w("tether: GetDevicePropDesc(0x%04X) failed: %s".format(prop, ptpResponseName(tx.response.code)))
            return TetherExposurePickerState(
                control = control,
                writable = false,
                error = "Camera did not list options (${ptpResponseName(tx.response.code)}).",
            )
        }
        val desc = TetherWire.parsePropDesc(tx.data.payload)
            ?: return TetherExposurePickerState(control = control, writable = false, error = "Could not read options from camera.")

        val rawOptions = desc.enumPayloads.mapNotNull { raw ->
            val label = TetherWire.formatOptionLabel(control, movieMode, raw) ?: return@mapNotNull null
            TetherPropOption(
                label = label,
                payload = raw,
                selected = raw.contentEquals(desc.currentPayload),
            )
        }
        // For ISO, put highest sensitivity at the top, lowest below, and Auto 1/2/3 at the bottom.
        val options = if (control == TetherExposureControl.Iso) {
            val (autos, numbers) = rawOptions.partition { it.label.startsWith("Auto") }
            numbers.reversed() + autos
        } else {
            rawOptions
        }
        if (control == TetherExposureControl.Iso) {
            val rawHex = desc.enumPayloads.joinToString(",") { p ->
                if (p.size >= 4) "0x%08X".format(java.nio.ByteBuffer.wrap(p).order(java.nio.ByteOrder.LITTLE_ENDIAN).int)
                else "?"
            }
            WebcamLog.i("tether: ISO raw enum(0x%04X): %s".format(prop, rawHex))
        }
        WebcamLog.i("tether: %s desc(0x%04X) writable=%s options=%d".format(control, prop, desc.writable, options.size))
        return TetherExposurePickerState(
            control = control,
            options = options,
            writable = desc.writable && options.isNotEmpty(),
            error = when {
                !desc.writable -> "Locked by camera dial or auto mode."
                options.isEmpty() -> "No adjustable steps reported."
                else -> null
            },
        )
    }

    /** Writes a chosen option payload back to the camera's active exposure property. */
    fun setExposureOption(control: TetherExposureControl, movieMode: Boolean, payload: ByteArray): Result<Unit> {
        val prop = exposurePropCode(control, movieMode)
        val tx = connection.executeCommandWithData(
            code = PtpConstants.SET_DEVICE_PROP_VALUE,
            params = listOf(prop),
            payload = payload,
        )
        WebcamLog.i("tether: set %s(0x%04X) -> %s".format(control, prop, ptpResponseName(tx.response.code)))
        return if (tx.isOk) Result.success(Unit)
        else Result.failure(IllegalStateException("Camera refused (${ptpResponseName(tx.response.code)})."))
    }

    /** Reads current live view size (0xD174) and quality (0xD173), plus the enum values the body accepts. */
    fun readLiveViewSettings(): TetherLiveViewSettings {
        val sizeDesc = readUint16Desc(TetherProtocol.LIVE_VIEW_SIZE)
        val qualityDesc = readUint16Desc(TetherProtocol.LIVE_VIEW_QUALITY)
        val availableSizes = sizeDesc?.enumValues?.mapNotNull(LiveViewSize::fromCode).orEmpty()
        val availableQualities = qualityDesc?.enumValues?.mapNotNull(LiveViewQuality::fromCode).orEmpty()
        WebcamLog.i(
            "tether: liveView desc size(0xD174)=cur:${sizeDesc?.current} enum:${sizeDesc?.enumValues} | quality(0xD173)=cur:${qualityDesc?.current} enum:${qualityDesc?.enumValues}",
        )
        return TetherLiveViewSettings(
            size = sizeDesc?.current?.let(LiveViewSize::fromCode),
            quality = qualityDesc?.current?.let(LiveViewQuality::fromCode),
            availableSizes = availableSizes,
            availableQualities = availableQualities,
        )
    }

    private data class Uint16Desc(val current: Int?, val enumValues: List<Int>)

    private fun readUint16Desc(prop: Int): Uint16Desc? {
        if (prop !in info.supportedDeviceProperties) return null
        val tx = connection.executeCommand(PtpConstants.GET_DEVICE_PROP_DESC, listOf(prop))
        val parsed = tx.data?.payload?.takeIf { tx.isOk }?.let(TetherWire::parsePropDesc) ?: return null
        val cur = decodeUInt16Le(parsed.currentPayload)
        val enums = parsed.enumPayloads.mapNotNull(::decodeUInt16Le)
        return Uint16Desc(cur, enums)
    }

    fun setLiveViewSize(size: LiveViewSize): Result<Unit> {
        val tx = connection.executeCommandWithData(
            code = PtpConstants.SET_DEVICE_PROP_VALUE,
            params = listOf(TetherProtocol.LIVE_VIEW_SIZE),
            payload = TetherWire.uint16Le(size.code),
        )
        WebcamLog.i("tether: set live view size=$size -> ${ptpResponseName(tx.response.code)}")
        return if (tx.isOk) Result.success(Unit)
        else Result.failure(IllegalStateException("Camera refused (${ptpResponseName(tx.response.code)})."))
    }

    fun setLiveViewQuality(quality: LiveViewQuality): Result<Unit> {
        val tx = connection.executeCommandWithData(
            code = PtpConstants.SET_DEVICE_PROP_VALUE,
            params = listOf(TetherProtocol.LIVE_VIEW_QUALITY),
            payload = TetherWire.uint16Le(quality.code),
        )
        WebcamLog.i("tether: set live view quality=$quality -> ${ptpResponseName(tx.response.code)}")
        return if (tx.isOk) Result.success(Unit)
        else Result.failure(IllegalStateException("Camera refused (${ptpResponseName(tx.response.code)})."))
    }

    private fun moveStillAfPoint(nx: Float, ny: Float): Result<Unit> {
        val prop = when {
            TetherProtocol.STILL_AF_POINT_ACTIVE in info.supportedDeviceProperties -> TetherProtocol.STILL_AF_POINT_ACTIVE
            TetherProtocol.STILL_AF_POINT_LANDSCAPE in info.supportedDeviceProperties -> TetherProtocol.STILL_AF_POINT_LANDSCAPE
            else -> return Result.failure(IllegalStateException("Focus point control not supported."))
        }
        val currentTx = connection.executeCommand(PtpConstants.GET_DEVICE_PROP_VALUE, listOf(prop))
        val currentText = if (currentTx.isOk) currentTx.data?.payload?.let(::decodePtpString) else null
        val boxSize = currentText?.let(TetherWire::parseStillAfSize) ?: 1

        // 117-point grid is 13x9 ([-6..6, -4..4]); 425-point grid is 25x17 ([-12..12, -8..8]).
        val focusCountRaw = if (TetherProtocol.FOCUS_POINT_COUNT in info.supportedDeviceProperties) {
            val tx = connection.executeCommand(PtpConstants.GET_DEVICE_PROP_VALUE, listOf(TetherProtocol.FOCUS_POINT_COUNT))
            tx.data?.payload?.takeIf { tx.isOk }?.let(::decodeUInt16Le)
        } else null
        val maxX = if (focusCountRaw == 2) 12 else 6
        val maxY = if (focusCountRaw == 2) 8 else 4

        val (x, y) = TetherWire.mapNormalizedToAfGrid(nx, ny, maxX, maxY)
        WebcamLog.i(
            "tether: still AF cur(0x%04X)='%s' (%s) focusCount=%s -> writing '%d,%d,%d'".format(
                prop,
                currentText ?: "<null>",
                ptpResponseName(currentTx.response.code),
                focusCountRaw?.toString() ?: "null",
                x,
                y,
                boxSize,
            ),
        )
        val tx = connection.executeCommandWithData(
            code = PtpConstants.SET_DEVICE_PROP_VALUE,
            params = listOf(prop),
            payload = TetherWire.encodeStillAfPoint(x, y, boxSize),
        )
        WebcamLog.i("tether: still AF point(0x%04X) -> (%d,%d,%d) [%s]".format(prop, x, y, boxSize, ptpResponseName(tx.response.code)))
        return if (tx.isOk) Result.success(Unit)
        else Result.failure(IllegalStateException("Focus point refused (${ptpResponseName(tx.response.code)})."))
    }

    private fun moveMovieAfPoint(nx: Float, ny: Float): Result<Unit> {
        if (TetherProtocol.MOVIE_AF_X !in info.supportedDeviceProperties ||
            TetherProtocol.MOVIE_AF_Y !in info.supportedDeviceProperties
        ) {
            return Result.failure(IllegalStateException("Movie focus point not supported."))
        }
        val (maxX, maxY) = movieAfBounds ?: queryMovieAfBounds().also { movieAfBounds = it }
        val (x, y) = TetherWire.mapNormalizedToAfGrid(nx, ny, maxX, maxY)
        val txX = connection.executeCommandWithData(
            code = PtpConstants.SET_DEVICE_PROP_VALUE,
            params = listOf(TetherProtocol.MOVIE_AF_X),
            payload = TetherWire.int16Le(x),
        )
        val txY = connection.executeCommandWithData(
            code = PtpConstants.SET_DEVICE_PROP_VALUE,
            params = listOf(TetherProtocol.MOVIE_AF_Y),
            payload = TetherWire.int16Le(y),
        )
        WebcamLog.i("tether: movie AF point -> (%d,%d) [%s/%s]".format(x, y, ptpResponseName(txX.response.code), ptpResponseName(txY.response.code)))
        return if (txX.isOk && txY.isOk) Result.success(Unit)
        else Result.failure(IllegalStateException("Focus point refused (${ptpResponseName(if (!txX.isOk) txX.response.code else txY.response.code)})."))
    }

    private fun queryMovieAfBounds(): Pair<Int, Int> {
        val xMax = connection.executeCommand(PtpConstants.GET_DEVICE_PROP_DESC, listOf(TetherProtocol.MOVIE_AF_X))
            .data?.payload?.let(TetherWire::parsePropDesc)?.maxInt?.takeIf { it > 0 } ?: 6
        val yMax = connection.executeCommand(PtpConstants.GET_DEVICE_PROP_DESC, listOf(TetherProtocol.MOVIE_AF_Y))
            .data?.payload?.let(TetherWire::parsePropDesc)?.maxInt?.takeIf { it > 0 } ?: 4
        return xMax to yMax
    }

    private fun runRelease(name: String, extCode: Int, legCode: Int): Result<Unit> {
        val setTx = if (useExtendedRelease) {
            connection.executeCommandWithData(
                code = PtpConstants.SET_DEVICE_PROP_VALUE,
                params = listOf(TetherProtocol.RELEASE_CONTROL_EXT),
                payload = TetherWire.uint32Le(extCode),
            )
        } else {
            connection.executeCommandWithData(
                code = PtpConstants.SET_DEVICE_PROP_VALUE,
                params = listOf(TetherProtocol.RELEASE_CONTROL),
                payload = TetherWire.uint16Le(legCode),
            )
        }
        if (!setTx.isOk) {
            WebcamLog.w("tether: $name set release failed: ${ptpResponseName(setTx.response.code)}")
            return Result.failure(IllegalStateException("Camera busy (${ptpResponseName(setTx.response.code)})."))
        }
        val capTx = connection.executeCommand(TetherProtocol.INITIATE_CAPTURE, listOf(0, 0))
        WebcamLog.i("tether: $name -> ${ptpResponseName(capTx.response.code)}")
        return if (capTx.isOk) Result.success(Unit)
        else Result.failure(IllegalStateException("Camera refused (${ptpResponseName(capTx.response.code)})."))
    }

    private fun exposurePropCode(control: TetherExposureControl, movieMode: Boolean): Int = when (control) {
        TetherExposureControl.Shutter -> if (movieMode) TetherProtocol.MOVIE_SHUTTER else TetherProtocol.EXPOSURE_TIME
        TetherExposureControl.Aperture -> if (movieMode) TetherProtocol.MOVIE_F_NUMBER else TetherProtocol.F_NUMBER
        TetherExposureControl.Iso -> if (movieMode) TetherProtocol.MOVIE_ISO else TetherProtocol.EXPOSURE_INDEX
    }

    private companion object {
        const val AF_HOLD_MS = 350L
    }
}
