package com.cometchat.uikit.core.utils

import org.junit.Assert.assertEquals
import org.junit.Test

/** The core copy of `bidiIsolated()` behaves like the kits' copies. */
class BidiIsolatesTest {

    @Test
    fun wrapsTheValueInFsiAndPdi() {
        assertEquals("⁨George⁩", "George".bidiIsolated())
        assertEquals("⁨جورج⁩", "جورج".bidiIsolated())
    }

    @Test
    fun leavesNothingAroundNullOrEmpty() {
        assertEquals("", (null as String?).bidiIsolated())
        assertEquals("", "".bidiIsolated())
    }
}
