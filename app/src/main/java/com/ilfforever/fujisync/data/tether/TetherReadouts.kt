package com.ilfforever.fujisync.data.tether

import com.ilfforever.fujisync.data.ptp.PtpConstants
import com.ilfforever.fujisync.data.ptp.PtpDeviceInfo
import com.ilfforever.fujisync.data.usb.OpenPtpConnection
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** What the camera reports while live view runs. Null where the body does not report it. */
data class TetherReadouts(
    val shutter: String? = null,
    val aperture: String? = null,
    val iso: String? = null,
    val battery: String? = null,
)

/**
 * Reads the exposure readouts. Only GetDevicePropValue and GetDevicePropDesc: nothing here
 * changes the camera. A property the body does not list is skipped, so it never errors.
 */
class TetherReadoutReader(
    private val connection: OpenPtpConnection,
    private val info: PtpDeviceInfo,
) {
    fun read(): TetherReadouts = TetherReadouts(
        shutter = value(TetherProtocol.EXPOSURE_TIME)?.let { ReadoutFormat.shutter(it.u32()) },
        aperture = value(TetherProtocol.F_NUMBER)?.let { ReadoutFormat.aperture(it.u16()) },
        iso = value(TetherProtocol.EXPOSURE_INDEX)?.let { ReadoutFormat.iso(it.i32()) },
        battery = batteryPercent()?.let { "$it%" },
    )

    private fun value(code: Int): ByteArray? {
        if (code !in info.supportedDeviceProperties) return null
        val transaction = connection.executeCommand(PtpConstants.GET_DEVICE_PROP_VALUE, listOf(code))
        return transaction.data?.payload?.takeIf { transaction.isOk && it.isNotEmpty() }
    }

    /**
     * Battery is a UINT8 whose scale varies by body: a percentage, a range, or a few steps.
     * The property's description says which, so read that rather than guess.
     */
    private fun batteryPercent(): Int? {
        if (TetherProtocol.BATTERY_LEVEL !in info.supportedDeviceProperties) return null
        val transaction = connection.executeCommand(PtpConstants.GET_DEVICE_PROP_DESC, listOf(TetherProtocol.BATTERY_LEVEL))
        val payload = transaction.data?.payload?.takeIf { transaction.isOk } ?: return null
        return ReadoutFormat.batteryPercent(payload)
    }

    private fun ByteArray.u16(): Int = if (size >= 2) ByteBuffer.wrap(this).order(ByteOrder.LITTLE_ENDIAN).short.toInt() and 0xFFFF else -1
    private fun ByteArray.i32(): Int = if (size >= 4) ByteBuffer.wrap(this).order(ByteOrder.LITTLE_ENDIAN).int else -1
    private fun ByteArray.u32(): Long = i32().toLong() and 0xFFFFFFFFL
}
