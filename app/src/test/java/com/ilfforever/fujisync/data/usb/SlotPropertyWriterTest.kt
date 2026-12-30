package com.ilfforever.fujisync.data.usb

import com.ilfforever.fujisync.data.capability.PlannedWrite
import com.ilfforever.fujisync.data.ptp.PtpConstants
import com.ilfforever.fujisync.data.ptp.PtpContainer
import com.ilfforever.fujisync.data.ptp.PtpTransaction
import com.ilfforever.fujisync.data.ptp.decodeUInt16Le
import com.ilfforever.fujisync.data.ptp.uint16Le
import com.ilfforever.fujisync.domain.model.DynamicRangeValue
import com.ilfforever.fujisync.domain.model.FujiPropertyCode
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Refusals that are not final: seen on an X100VI and an X-T30 III, 2026-12-23. */
class SlotPropertyWriterTest {
    private val connection: OpenPtpConnection = mockk()
    private val slot = mutableMapOf<Int, Int>()
    private val sent = mutableListOf<Pair<Int, Int>>()

    /** Decides whether the camera takes a write, given how many writes came before it. */
    private var accepts: (code: Int, value: Int, earlier: Int) -> Boolean = { _, _, _ -> true }

    init {
        every { connection.executeCommandWithData(PtpConstants.SET_DEVICE_PROP_VALUE, any(), any()) } answers {
            val code = secondArg<List<Int>>().single()
            val value = decodeUInt16Le(thirdArg())!!
            val ok = accepts(code, value, sent.size)
            sent += code to value
            if (ok) slot[code] = value
            reply(if (ok) PtpConstants.RESPONSE_OK else REFUSED)
        }
        every { connection.executeCommand(PtpConstants.GET_DEVICE_PROP_VALUE, any()) } answers {
            reply(PtpConstants.RESPONSE_OK, uint16Le(slot.getValue(secondArg<List<Int>>().single())))
        }
    }

    @Test
    fun acceptedWrites_areSentOnce() = runTest {
        val outcomes = write(DR to 200, GRAIN to 2)
        assertEquals(listOf(DR.code to 200, GRAIN.code to 2), sent)
        outcomes.forEach { assertNull(it.note) }
    }

    @Test
    fun refusedWhileCameraIsBusy_isTakenOnSecondTry() = runTest {
        accepts = { code, _, earlier -> code == GRAIN.code || earlier > 6 }
        val outcomes = write(DRP to 0, DR to 200, GRAIN to 2)
        assertEquals(List(3) { WriteStatus.Written }, outcomes.map { it.status })
        assertEquals(listOf(WriteNote.SecondTry, WriteNote.SecondTry, null), outcomes.map { it.note })
        assertEquals(200, slot[DR.code])
    }

    @Test
    fun refusedButAlreadySet_isNotAFailure() = runTest {
        slot[DRP.code] = 0
        accepts = { _, _, _ -> false }
        val outcome = write(DRP to 0).single()
        assertEquals(WriteStatus.Written, outcome.status)
        assertEquals(WriteNote.AlreadySet, outcome.note)
    }

    @Test
    fun refusedAndDifferent_staysAFailureWithTheCamerasAnswer() = runTest {
        slot[DR.code] = 100
        accepts = { _, _, _ -> false }
        val outcome = write(DR to 400).single()
        assertEquals(WriteStatus.Failed, outcome.status)
        assertEquals(REFUSED, outcome.responseCode)
    }

    @Test
    fun dynamicRangeAuto_fallsBackToZero() = runTest {
        accepts = { _, value, _ -> value == DynamicRangeValue.AUTO_LEGACY }
        assertEquals(WriteStatus.Written, write(DR to DynamicRangeValue.AUTO).single().status)
        assertEquals(0, slot[DR.code])
    }

    private suspend fun write(vararg writes: Pair<FujiPropertyCode, Int>) = SlotPropertyWriter(connection)
        .write(writes.map { (property, value) -> PlannedWrite(property, value, value, null, null) })

    private fun reply(code: Int, payload: ByteArray? = null) = PtpTransaction(
        data = payload?.let { PtpContainer(12 + it.size, 2, PtpConstants.GET_DEVICE_PROP_VALUE, 1, it) },
        response = PtpContainer(12, 3, code, 1),
    )

    private companion object {
        const val REFUSED = 0x201C
        val DR = FujiPropertyCode.DynamicRange
        val DRP = FujiPropertyCode.DRangePriority
        val GRAIN = FujiPropertyCode.GrainEffect
    }
}
