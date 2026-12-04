package com.dorely.babyproofpainting

import org.junit.Assert.assertEquals
import org.junit.Test

class ClearTapGuardTest {

    @Test
    fun requiresThreeConsecutiveTapsWithinWindowToClear() {
        val guard = ClearTapGuard(requiredTaps = 3, windowMs = 2500L)

        assertEquals(ClearTapResult.NeedsMoreTaps(2), guard.registerTap(1000L))
        assertEquals(1, guard.pendingTapCount)

        assertEquals(ClearTapResult.NeedsMoreTaps(1), guard.registerTap(1500L))
        assertEquals(2, guard.pendingTapCount)

        assertEquals(ClearTapResult.Cleared, guard.registerTap(2200L))
        assertEquals(0, guard.pendingTapCount)
    }

    @Test
    fun resetsCountAfterTimeoutWindowExpires() {
        val guard = ClearTapGuard(requiredTaps = 3, windowMs = 2500L)

        assertEquals(ClearTapResult.NeedsMoreTaps(2), guard.registerTap(1000L))
        assertEquals(ClearTapResult.NeedsMoreTaps(1), guard.registerTap(2000L))
        // 2501ms later -> window expired, starts over at tap 1 of 3
        assertEquals(ClearTapResult.NeedsMoreTaps(2), guard.registerTap(4501L))
        assertEquals(1, guard.pendingTapCount)
    }

    @Test
    fun explicitResetClearsPendingTaps() {
        val guard = ClearTapGuard(requiredTaps = 3, windowMs = 2500L)

        guard.registerTap(1000L)
        guard.registerTap(1200L)
        guard.reset()

        assertEquals(0, guard.pendingTapCount)
        assertEquals(ClearTapResult.NeedsMoreTaps(2), guard.registerTap(1300L))
    }
}
