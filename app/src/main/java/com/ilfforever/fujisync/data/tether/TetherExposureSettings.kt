package com.ilfforever.fujisync.data.tether

import com.ilfforever.fujisync.data.ptp.PtpConstants
import com.ilfforever.fujisync.data.ptp.PtpDeviceInfo
import com.ilfforever.fujisync.data.ptp.ptpResponseName
import com.ilfforever.fujisync.data.usb.OpenPtpConnection
import com.ilfforever.fujisync.data.uvc.WebcamLog

/** Result of reading a tappable camera setting's supported options from the camera. */
data class TetherExposurePickerState(
    val control: TetherExposureControl,
    val options: List<TetherPropOption> = emptyList(),
    val writable: Boolean = true,
    val loading: Boolean = false,
    val error: String? = null,
)

/**
 * Reads and sets the camera settings the Monitor page can change: shutter speed, aperture, ISO,
 * exposure compensation, white balance and film simulation. Each one's legal values come from
 * the camera's own property description, so the picker only ever offers what the body accepts.
 * Runs on the session's IO coroutine, between frames.
 */
internal class TetherExposureSettings(
    private val connection: OpenPtpConnection,
    private val info: PtpDeviceInfo,
) {
    /** Reads the legal options for [control] via GetDevicePropDesc. */
    fun readOptions(control: TetherExposureControl, movieMode: Boolean): TetherExposurePickerState {
        val prop = propCode(control, movieMode)
        if (prop !in info.supportedDeviceProperties) {
            return TetherExposurePickerState(control = control, writable = false, error = "Not supported by this camera.")
        }
        val tx = connection.executeCommand(PtpConstants.GET_DEVICE_PROP_DESC, listOf(prop))
        if (!tx.isOk || tx.data == null) {
            WebcamLog.w("tether: GetDevicePropDesc(0x%04X) failed: %s".format(prop, ptpResponseName(tx.response.code)))
            val hint = if (tx.response.code == TetherProtocol.RESPONSE_ACCESS_DENIED) " It may not apply in this mode." else ""
            return TetherExposurePickerState(
                control = control,
                writable = false,
                error = "Camera did not list options (${ptpResponseName(tx.response.code)}).$hint",
            )
        }
        val desc = TetherWire.parsePropDesc(tx.data.payload)
            ?: return TetherExposurePickerState(control = control, writable = false, error = "Could not read options from camera.")

        val options = labelled(control, movieMode, payloadsOf(control, desc), desc.currentPayload)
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

    /** Writes a chosen option payload back to the camera's property for [control]. */
    fun setOption(control: TetherExposureControl, movieMode: Boolean, payload: ByteArray): Result<Unit> {
        val prop = propCode(control, movieMode)
        val tx = connection.executeCommandWithData(
            code = PtpConstants.SET_DEVICE_PROP_VALUE,
            params = listOf(prop),
            payload = payload,
        )
        WebcamLog.i("tether: set %s(0x%04X) -> %s".format(control, prop, ptpResponseName(tx.response.code)))
        return if (tx.isOk) Result.success(Unit)
        else Result.failure(IllegalStateException("Camera refused (${ptpResponseName(tx.response.code)})."))
    }

    /**
     * The raw values to offer. A list comes as it is; exposure compensation sent as a range
     * becomes steps of a third of a stop.
     */
    private fun payloadsOf(control: TetherExposureControl, desc: TetherPropDesc): List<ByteArray> {
        if (desc.enumPayloads.isNotEmpty()) return desc.enumPayloads
        val min = desc.minInt
        val max = desc.maxInt
        if (control != TetherExposureControl.ExposureComp || min == null || max == null) return emptyList()
        return CameraLookFormat.exposureCompThirds(min, max).map(TetherWire::int16Le)
    }

    private fun labelled(
        control: TetherExposureControl,
        movieMode: Boolean,
        payloads: List<ByteArray>,
        current: ByteArray,
    ): List<TetherPropOption> {
        val raw = payloads.mapNotNull { payload ->
            val label = TetherWire.formatOptionLabel(control, movieMode, payload) ?: return@mapNotNull null
            TetherPropOption(label = label, payload = payload, selected = payload.contentEquals(current))
        }
        // ISO comes highest first; keep the numbers high to low with Auto 1/2/3 last.
        if (control != TetherExposureControl.Iso) return raw
        val (autos, numbers) = raw.partition { it.label.startsWith("Auto") }
        return numbers.reversed() + autos
    }

    /**
     * The X-H2 keeps separate shutter, aperture and ISO properties for movie mode. Exposure
     * compensation, white balance and film simulation use one code in both; the camera says
     * so if one does not apply in the mode it is in.
     */
    private fun propCode(control: TetherExposureControl, movieMode: Boolean): Int = when (control) {
        TetherExposureControl.Shutter -> if (movieMode) TetherProtocol.MOVIE_SHUTTER else TetherProtocol.EXPOSURE_TIME
        TetherExposureControl.Aperture -> if (movieMode) TetherProtocol.MOVIE_F_NUMBER else TetherProtocol.F_NUMBER
        TetherExposureControl.Iso -> if (movieMode) TetherProtocol.MOVIE_ISO else TetherProtocol.EXPOSURE_INDEX
        TetherExposureControl.ExposureComp -> TetherProtocol.EXPOSURE_BIAS
        TetherExposureControl.WhiteBalance -> TetherProtocol.WHITE_BALANCE
        TetherExposureControl.FilmSimulation -> TetherProtocol.FILM_SIMULATION
    }
}
