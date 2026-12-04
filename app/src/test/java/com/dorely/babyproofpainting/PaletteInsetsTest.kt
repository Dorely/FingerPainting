package com.dorely.babyproofpainting

import org.junit.Assert.assertEquals
import org.junit.Test

class PaletteInsetsTest {

    @Test
    fun ignoresCenteredTopPunchHoleThatDoesNotOverlapPaletteRail() {
        val padding = computePaletteCutoutPadding(
            paletteWidthPx = 264,
            containerHeightPx = 2400,
            safeLeft = 0,
            safeTop = 80,
            safeRight = 0,
            safeBottom = 0,
            boundingRects = listOf(EdgeRect(left = 510, top = 0, right = 570, bottom = 80)),
        )

        assertEquals(CutoutPadding(left = 0, top = 0, right = 0, bottom = 0), padding)
    }

    @Test
    fun appliesTopPaddingWhenCornerCutoutOverlapsPaletteRail() {
        val padding = computePaletteCutoutPadding(
            paletteWidthPx = 264,
            containerHeightPx = 2400,
            safeLeft = 0,
            safeTop = 80,
            safeRight = 0,
            safeBottom = 0,
            boundingRects = listOf(EdgeRect(left = 20, top = 0, right = 100, bottom = 80)),
        )

        assertEquals(CutoutPadding(left = 0, top = 80, right = 0, bottom = 0), padding)
    }

    @Test
    fun appliesLeftAndRightPaddingForLandscapeEdgeCutouts() {
        val leftCutout = computePaletteCutoutPadding(
            paletteWidthPx = 264,
            containerHeightPx = 1080,
            safeLeft = 80,
            safeTop = 0,
            safeRight = 0,
            safeBottom = 0,
            boundingRects = listOf(EdgeRect(left = 0, top = 510, right = 80, bottom = 570)),
        )
        val rightCutout = computePaletteCutoutPadding(
            paletteWidthPx = 264,
            containerHeightPx = 1080,
            safeLeft = 0,
            safeTop = 0,
            safeRight = 80,
            safeBottom = 0,
            boundingRects = listOf(EdgeRect(left = 2320, top = 510, right = 2400, bottom = 570)),
        )

        assertEquals(CutoutPadding(left = 80, top = 0, right = 0, bottom = 0), leftCutout)
        assertEquals(CutoutPadding(left = 0, top = 0, right = 80, bottom = 0), rightCutout)
    }

    @Test
    fun appliesBottomPaddingWhenBottomCutoutExists() {
        val padding = computePaletteCutoutPadding(
            paletteWidthPx = 264,
            containerHeightPx = 1080,
            safeLeft = 0,
            safeTop = 0,
            safeRight = 0,
            safeBottom = 60,
            boundingRects = listOf(EdgeRect(left = 900, top = 1020, right = 980, bottom = 1080)),
        )

        assertEquals(CutoutPadding(left = 0, top = 0, right = 0, bottom = 60), padding)
    }
}
