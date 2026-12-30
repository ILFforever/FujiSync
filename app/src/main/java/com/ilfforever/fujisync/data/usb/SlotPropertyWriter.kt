package com.ilfforever.fujisync.data.usb

import com.ilfforever.fujisync.data.capability.PlannedWrite
import com.ilfforever.fujisync.data.ptp.PtpConstants
import com.ilfforever.fujisync.data.ptp.PtpTransaction
import com.ilfforever.fujisync.data.ptp.decodeInt16Le
import com.ilfforever.fujisync.data.ptp.decodeUInt16Le
import com.ilfforever.fujisync.data.ptp.uint16Le
import com.ilfforever.fujisync.domain.model.DynamicRangeValue
import com.ilfforever.fujisync.domain.model.FujiPropertyCode
import kotlinx.coroutines.delay

/**
 * Sends a planned set of properties to the slot that is already selected.
 *
 * Works in two passes because a refusal is not always final. An X100VI and an X-T30 III refused
 * D Range Priority and Dynamic Range, which are the first writes after the film simulation, and
 * took everything after them. So whatever was refused is sent once more when the rest is in place.
 * If the camera still refuses, the slot is read: a setting that already holds the wanted value
 * needs no write, and is not a failure.
 */
internal class SlotPropertyWriter(
    private val connection: OpenPtpConnection,
    private val writeDelayMs: Long = 0L,
) {
    /** One outcome per write, in the order given. */
    suspend fun write(writes: List<PlannedWrite>): List<PropertyWriteOutcome> {
        val firstTry = writes.map { write ->
            val tx = sendWithRetries(write)
            if (writeDelayMs > 0) delay(writeDelayMs)
            PropertyWriteOutcome.attempted(write, tx.isOk, tx.response.code)
        }
        if (firstTry.all { it.status == WriteStatus.Written }) return firstTry

        delay(SETTLE_MS)
        return writes.zip(firstTry) { write, outcome ->
            if (outcome.status == WriteStatus.Written) outcome else secondTry(write, outcome)
        }
    }

    private suspend fun sendWithRetries(write: PlannedWrite): PtpTransaction {
        var tx = send(write.property, write.value)
        repeat(QUICK_RETRIES) {
            if (tx.isOk) return tx
            if (writeDelayMs > 0) delay(writeDelayMs)
            tx = send(write.property, write.value)
        }
        return tx
    }

    private fun secondTry(write: PlannedWrite, first: PropertyWriteOutcome): PropertyWriteOutcome {
        val tx = send(write.property, write.value)
        val accepted = tx.isOk || (
            write.property == FujiPropertyCode.DynamicRange &&
                write.value == DynamicRangeValue.AUTO &&
                send(write.property, DynamicRangeValue.AUTO_LEGACY).isOk
            )
        return when {
            accepted -> first.copy(status = WriteStatus.Written, note = WriteNote.SecondTry)
            alreadyHolds(write) -> first.copy(status = WriteStatus.Written, note = WriteNote.AlreadySet)
            else -> first.copy(responseCode = tx.response.code)
        }
    }

    private fun alreadyHolds(write: PlannedWrite): Boolean {
        val tx = connection.executeCommand(
            code = PtpConstants.GET_DEVICE_PROP_VALUE,
            params = listOf(write.property.code),
        )
        if (!tx.isOk) return false
        val payload = tx.data?.payload ?: return false
        val held = if (write.property.signed) decodeInt16Le(payload) else decodeUInt16Le(payload)
        return held == write.value
    }

    private fun send(property: FujiPropertyCode, value: Int): PtpTransaction =
        connection.executeCommandWithData(
            code = PtpConstants.SET_DEVICE_PROP_VALUE,
            params = listOf(property.code),
            payload = uint16Le(value),
        )

    private companion object {
        const val QUICK_RETRIES = 2

        /** Time for the camera to finish what the first pass started before asking again. */
        const val SETTLE_MS = 100L
    }
}
