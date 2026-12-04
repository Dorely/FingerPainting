package com.dorely.babyproofpainting

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DrawingBoardStateTest {

    @Test
    fun defaultColorIsBlackDefaultBrushIsLargeAndSizesHalvePerStep() {
        val state = DrawingBoardState()
        assertEquals(PaletteColor.BLACK, state.selectedColor)
        assertEquals(BrushSize.LARGE, state.selectedBrushSize)
        assertEquals(9, PaletteColor.entries.size)
        assertEquals(12f, BrushSize.LARGE.widthDp, 0.001f)
        assertEquals(6f, BrushSize.MEDIUM.widthDp, 0.001f)
        assertEquals(3f, BrushSize.SMALL.widthDp, 0.001f)
    }

    @Test
    fun singleTapProducesCompletedDotStroke() {
        val state = DrawingBoardState()
        state.selectColor(PaletteColor.RED)

        state.startStroke(pointerId = 0, x = 120f, y = 240f, strokeWidthPx = 24f)
        val finished = state.finishStroke(pointerId = 0)

        assertNotNull(finished)
        assertTrue(finished!!.isDot)
        assertEquals(PaletteColor.RED.argb, finished.colorArgb)
        assertEquals(24f, finished.strokeWidthPx, 0.001f)
        assertEquals(listOf(CanvasPoint(120f, 240f)), finished.points)
        assertEquals(1, state.completedStrokes.size)
        assertTrue(state.activePointerIds.isEmpty())
    }

    @Test
    fun multiTouchTracksSimultaneousPointersWithIndependentColorsAndWidths() {
        val state = DrawingBoardState()
        state.selectColor(PaletteColor.BLUE)
        state.startStroke(pointerId = 1, x = 10f, y = 10f, strokeWidthPx = 36f)
        state.extendStroke(pointerId = 1, x = 30f, y = 40f)

        state.selectColor(PaletteColor.GREEN)
        state.selectBrushSize(BrushSize.SMALL)
        state.startStroke(pointerId = 2, x = 100f, y = 100f, strokeWidthPx = 9f)
        state.extendStroke(pointerId = 2, x = 140f, y = 160f)

        val first = state.finishStroke(pointerId = 1)!!
        val second = state.finishStroke(pointerId = 2)!!

        assertEquals(PaletteColor.BLUE.argb, first.colorArgb)
        assertEquals(36f, first.strokeWidthPx, 0.001f)
        assertEquals(PaletteColor.GREEN.argb, second.colorArgb)
        assertEquals(9f, second.strokeWidthPx, 0.001f)
        assertFalse(first.isDot)
        assertFalse(second.isDot)
        assertEquals(2, state.completedStrokes.size)
    }

    @Test
    fun duplicatePointsWithinThresholdAreIgnored() {
        val state = DrawingBoardState(minPointDistancePx = 1.0f)
        state.startStroke(pointerId = 0, x = 50f, y = 50f, strokeWidthPx = 16f)

        assertFalse(state.extendStroke(pointerId = 0, x = 50.2f, y = 50.2f))
        assertTrue(state.extendStroke(pointerId = 0, x = 55f, y = 50f))

        val finished = state.finishStroke(pointerId = 0)!!
        assertEquals(2, finished.points.size)
    }

    @Test
    fun cancelDiscardsOnlyActiveStroke() {
        val state = DrawingBoardState()
        state.startStroke(pointerId = 0, x = 0f, y = 0f, strokeWidthPx = 16f)
        state.finishStroke(pointerId = 0)

        state.startStroke(pointerId = 1, x = 20f, y = 20f, strokeWidthPx = 16f)
        assertTrue(state.cancelStroke(pointerId = 1))

        assertEquals(1, state.completedStrokes.size)
        assertTrue(state.activePointerIds.isEmpty())
    }

    @Test
    fun clearRemovesCompletedAndActiveStrokesButKeepsSelectedColorAndBrushSize() {
        val state = DrawingBoardState()
        state.selectColor(PaletteColor.PURPLE)
        state.selectBrushSize(BrushSize.MEDIUM)
        state.startStroke(pointerId = 0, x = 5f, y = 5f, strokeWidthPx = 18f)
        state.finishStroke(pointerId = 0)
        state.startStroke(pointerId = 1, x = 25f, y = 25f, strokeWidthPx = 18f)

        state.clear()

        assertTrue(state.completedStrokes.isEmpty())
        assertTrue(state.activePointerIds.isEmpty())
        assertEquals(PaletteColor.PURPLE, state.selectedColor)
        assertEquals(BrushSize.MEDIUM, state.selectedBrushSize)
    }

    @Test
    fun reusingActivePointerIdFinalizesPreviousStrokeCleanly() {
        val state = DrawingBoardState()
        state.startStroke(pointerId = 0, x = 10f, y = 10f, strokeWidthPx = 16f)
        state.startStroke(pointerId = 0, x = 90f, y = 90f, strokeWidthPx = 16f)

        assertEquals(1, state.completedStrokes.size)
        assertEquals(setOf(0), state.activePointerIds)
    }

    @Test
    fun portraitLandscapeRoundTripPreservesExactStrokeCoordinates() {
        val state = DrawingBoardState()
        state.selectColor(PaletteColor.ORANGE)
        state.startStroke(pointerId = 0, x = 120f, y = 400f, strokeWidthPx = 24f)
        state.extendStroke(pointerId = 0, x = 600f, y = 1800f)
        state.finishStroke(pointerId = 0)

        // Portrait (816 x 2160) -> Landscape (2160 x 816)
        state.rotateForOrientationChange(
            fromWidth = 816f,
            fromHeight = 2160f,
            toWidth = 2160f,
            toHeight = 816f,
            toLandscape = true,
        )

        val rotated = state.completedStrokes.single().points
        assertEquals(400f, rotated[0].x, 0.01f)
        assertEquals(816f - 120f, rotated[0].y, 0.01f)
        assertEquals(1800f, rotated[1].x, 0.01f)
        assertEquals(816f - 600f, rotated[1].y, 0.01f)

        // Landscape (2160 x 816) -> Portrait (816 x 2160)
        state.rotateForOrientationChange(
            fromWidth = 2160f,
            fromHeight = 816f,
            toWidth = 816f,
            toHeight = 2160f,
            toLandscape = false,
        )

        val restored = state.completedStrokes.single().points
        assertEquals(120f, restored[0].x, 0.01f)
        assertEquals(400f, restored[0].y, 0.01f)
        assertEquals(600f, restored[1].x, 0.01f)
        assertEquals(1800f, restored[1].y, 0.01f)
    }
}
