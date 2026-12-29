package com.ilfforever.fujisync.data.tether

import com.ilfforever.fujisync.data.ptp.PtpConstants
import com.ilfforever.fujisync.data.ptp.PtpDeviceInfo
import com.ilfforever.fujisync.data.ptp.decodePtpString
import com.ilfforever.fujisync.data.usb.OpenPtpConnection
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * What the camera reports while live view runs. Null where the body does not report it, or
 * turns the property down in the mode it is in.
 */
data class TetherReadouts(
    val shutter: String? = null,
    val aperture: String? = null,
    val iso: String? = null,
    val battery: String? = null,
    val exposureComp: String? = null,
    val whiteBalance: String? = null,
    val filmSimulation: String? = null,
    val movieMode: Boolean = false,
    val recordingElapsed: String? = null,
) {
    val isRecording: Boolean
        get() = !recordingElapsed.isNullOrBlank() && recordingElapsed != "00:00:00"
}

/**
 * Reads the exposure readouts. Only GetDevicePropValue and GetDevicePropDesc: nothing here
 * changes the camera. A property the body does not list is skipped, so it never errors.
 *
 * The X-H2 keeps separate exposure properties for stills and movie mode and turns down the
 * set that is not active. The reader asks the set that answered last time first, and falls
 * back to the other when the camera has been switched.
 */
class TetherReadoutReader(
    private val connection: OpenPtpConnection,
    private val info: PtpDeviceInfo,
) {
    private var movieMode = false

    fun read(): TetherReadouts {
        val exposure = if (movieMode) movie() ?: still() else still() ?: movie()
        return (exposure ?: TetherReadouts()).copy(
            battery = battery()?.let { "$it%" },
            exposureComp = value(TetherProtocol.EXPOSURE_BIAS)?.i16()?.let(CameraLookFormat::exposureComp),
            whiteBalance = value(TetherProtocol.WHITE_BALANCE)?.u16()?.let(CameraLookFormat::whiteBalance),
            filmSimulation = value(TetherProtocol.FILM_SIMULATION)?.u16()?.let(CameraLookFormat::filmSimulation),
        )
    }

    private fun still(): TetherReadouts? {
        val shutter = value(TetherProtocol.EXPOSURE_TIME)
        val aperture = value(TetherProtocol.F_NUMBER)
        val iso = value(TetherProtocol.EXPOSURE_INDEX)
        if (shutter == null && aperture == null && iso == null) return null
        movieMode = false
        return TetherReadouts(
            shutter = shutter?.let { ReadoutFormat.shutter(it.u32()) },
            aperture = aperture?.let { ReadoutFormat.aperture(it.u16()) },
            iso = iso?.let { ReadoutFormat.iso(it.i32()) },
        )
    }

    private fun movie(): TetherReadouts? {
        val shutter = value(TetherProtocol.MOVIE_SHUTTER)
        val aperture = value(TetherProtocol.MOVIE_F_NUMBER)
        val iso = value(TetherProtocol.MOVIE_ISO)
        if (shutter == null && aperture == null && iso == null) return null
        movieMode = true
        val elapsed = value(TetherProtocol.MOVIE_REC_ELAPSED)
            ?.let(::decodePtpString)
            ?.trim()
            ?.takeIf { it.isNotEmpty() && it != "00:00:00" }
        return TetherReadouts(
            shutter = shutter?.let(::decodePtpString)?.let(ReadoutFormat::movieShutter),
            aperture = aperture?.let { ReadoutFormat.aperture(it.u16()) },
            iso = iso?.let { ReadoutFormat.iso(it.i32()) },
            movieMode = true,
            recordingElapsed = elapsed,
        )
    }

    private fun value(code: Int): ByteArray? {
        if (code !in info.supportedDeviceProperties) return null
        val transaction = connection.executeCommand(PtpConstants.GET_DEVICE_PROP_VALUE, listOf(code))
        return transaction.data?.payload?.takeIf { transaction.isOk && it.isNotEmpty() }
    }

    /**
     * The X-H2 reports battery as a string of percentages, body first. Other bodies may only
     * list the standard UINT8, whose scale its description gives, so read that rather than guess.
     */
    private fun battery(): Int? {
        value(TetherProtocol.BATTERY_LEVELS)?.let(::decodePtpString)?.let(ReadoutFormat::bodyBattery)?.let { return it }
        if (TetherProtocol.BATTERY_LEVEL !in info.supportedDeviceProperties) return null
        val transaction = connection.executeCommand(PtpConstants.GET_DEVICE_PROP_DESC, listOf(TetherProtocol.BATTERY_LEVEL))
        val payload = transaction.data?.payload?.takeIf { transaction.isOk } ?: return null
        return ReadoutFormat.batteryPercent(payload)
    }

    private fun ByteArray.i16(): Int? = if (size >= 2) ByteBuffer.wrap(this).order(ByteOrder.LITTLE_ENDIAN).short.toInt() else null
    private fun ByteArray.u16(): Int = if (size >= 2) ByteBuffer.wrap(this).order(ByteOrder.LITTLE_ENDIAN).short.toInt() and 0xFFFF else -1
    private fun ByteArray.i32(): Int = if (size >= 4) ByteBuffer.wrap(this).order(ByteOrder.LITTLE_ENDIAN).int else -1
    private fun ByteArray.u32(): Long = i32().toLong() and 0xFFFFFFFFL
}
