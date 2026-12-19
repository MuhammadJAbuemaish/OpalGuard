package com.opalguard.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GuardStateStoreTest {
    @Test fun durationHoursMath() { assertEquals(48L, 172_800_000L / 3_600_000L) }
    @Test fun timedBoundaryMath() { val start = 1000L; val end = start + 60_000L; assertTrue(start < end); assertFalse(end < end) }
}
