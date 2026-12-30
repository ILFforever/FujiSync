package com.ilfforever.fujisync.ui.camera

import org.junit.Assert.assertEquals
import org.junit.Test

class RearrangeSwapTest {
    @Test
    fun swap_movesOnlyTheTwoSlots() {
        assertEquals(listOf("a", "d", "c", "b", "e"), listOf("a", "b", "c", "d", "e").swapped(1, 3))
    }

    @Test
    fun swap_outsideTheSlots_changesNothing() {
        assertEquals(listOf("a", "b"), listOf("a", "b").swapped(0, 5))
    }
}
