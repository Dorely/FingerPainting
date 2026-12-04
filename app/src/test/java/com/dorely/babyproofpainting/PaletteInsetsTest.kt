package com.dorely.babyproofpainting

import org.junit.Assert.assertEquals
import org.junit.Test

class PaletteInsetsTest {

    @Test
    fun portraitIgnoresCenteredTopPunchHoleOverCanvas() {
        val padding = computePaletteCutoutPadding(
            isLandscape = false,
            controlBarThicknessPx = 264,
            containerWidthPx = 1080,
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
    fun portraitAppliesTopPaddingWhenCornerCutoutOverlapsPaletteRail() {
        val padding = computePaletteCutoutPadding(
            isLandscape = false,
            controlBarThicknessPx = 264,
            containerWidthPx = 1080,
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
    fun landscapeIgnoresCenteredLeftPunchHoleOverCanvas() {
        val padding = computePaletteCutoutPadding(
            isLandscape = true,
            controlBarThicknessPx = 264,
            containerWidthPx = 2400,
            containerHeightPx = 1080,
            safeLeft = 80,
            safeTop = 0,
            safeRight = 0,
            safeBottom = 0,
            boundingRects = listOf(EdgeRect(left = 0, top = 510, right = 80, bottom = 570)),
        )

        assertEquals(CutoutPadding(left = 0, top = 0, right = 0, bottom = 0), padding)
    }

    @Test
    fun landscapeAppliesRightPaddingWhenCutoutOverlapsBrushBar() {
        val padding = computePaletteCutoutPadding(
            isLandscape = true,
            controlBarThicknessPx = 264,
            containerWidthPx = 2400,
            containerHeightPx = 1080,
            safeLeft = 0,
            safeTop = 0,
            safeRight = 80,
            safeBottom = 0,
            boundingRects = listOf(EdgeRect(left = 2320, top = 510, right = 2400, bottom = 570)),
        )

        assertEquals(CutoutPadding(left = 0, top = 0, right = 80, bottom = 0), padding)
    }

    @Test
    fun landscapeAppliesLeftPaddingWhenBottomLeftCornerCutoutOverlapsColorBar() {
        val padding = computePaletteCutoutPadding(
            isLandscape = true,
            controlBarThicknessPx = 264,
            containerWidthPx = 2400,
            containerHeightPx = 1080,
            safeLeft = 80,
            safeTop = 0,
            safeRight = 0,
            safeBottom = 0,
            boundingRects = listOf(EdgeRect(left = 0, top = 900, right = 80, bottom = 1000)),
        )

        assertEquals(CutoutPadding(left = 80, top = 0, right = 0, bottom = 0), padding)
    }
}
