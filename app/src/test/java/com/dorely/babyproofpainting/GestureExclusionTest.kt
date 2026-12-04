package com.dorely.babyproofpainting

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GestureExclusionTest {

    @Test
    fun centersBandOnTallScreenAndRespectsMaxHeight() {
        val rects = computeGestureExclusionRects(
            widthPx = 1080,
            heightPx = 2400,
            edgeWidthPx = 120,
            maxBandHeightPx = 600,
        )

        assertEquals(2, rects.size)
        assertEquals(EdgeRect(left = 0, top = 900, right = 120, bottom = 1500), rects[0])
        assertEquals(EdgeRect(left = 960, top = 900, right = 1080, bottom = 1500), rects[1])
    }

    @Test
    fun clampsBandToFullHeightWhenScreenIsShorterThanMax() {
        val rects = computeGestureExclusionRects(
            widthPx = 800,
            heightPx = 400,
            edgeWidthPx = 80,
            maxBandHeightPx = 600,
        )

        assertEquals(2, rects.size)
        assertEquals(EdgeRect(left = 0, top = 0, right = 80, bottom = 400), rects[0])
        assertEquals(EdgeRect(left = 720, top = 0, right = 800, bottom = 400), rects[1])
    }

    @Test
    fun returnsEmptyListForZeroOrNegativeDimensions() {
        assertTrue(computeGestureExclusionRects(0, 1000, 100, 400).isEmpty())
        assertTrue(computeGestureExclusionRects(1000, 0, 100, 400).isEmpty())
        assertTrue(computeGestureExclusionRects(1000, 1000, 0, 400).isEmpty())
    }
}
