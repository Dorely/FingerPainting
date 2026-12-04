package com.dorely.babyproofpainting

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DrawingBoardStateTest {

    @Test
    fun defaultColorIsBlackAndPaletteHasNineColors() {
        val state = DrawingBoardState()
        assertEquals(PaletteColor.BLACK, state.selectedColor)
        assertEquals(9, PaletteColor.entries.size)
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
        assertEquals(listOf(CanvasPoint(120f, 240f)), finished.points)
        assertEquals(1, state.completedStrokes.size)
        assertTrue(state.activePointerIds.isEmpty())
    }

    @Test
    fun multiTouchTracksSimultaneousPointersWithIndependentColors() {
        val state = DrawingBoardState()
        state.selectColor(PaletteColor.BLUE)
        state.startStroke(pointerId = 1, x = 10f, y = 10f, strokeWidthPx = 20f)
        state.extendStroke(pointerId = 1, x = 30f, y = 40f)

        state.selectColor(PaletteColor.GREEN)
        state.startStroke(pointerId = 2, x = 100f, y = 100f, strokeWidthPx = 20f)
        state.extendStroke(pointerId = 2, x = 140f, y = 160f)

        val first = state.finishStroke(pointerId = 1)!!
        val second = state.finishStroke(pointerId = 2)!!

        assertEquals(PaletteColor.BLUE.argb, first.colorArgb)
        assertEquals(PaletteColor.GREEN.argb, second.colorArgb)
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
    fun clearRemovesCompletedAndActiveStrokesButKeepsSelectedColor() {
        val state = DrawingBoardState()
        state.selectColor(PaletteColor.PURPLE)
        state.startStroke(pointerId = 0, x = 5f, y = 5f, strokeWidthPx = 16f)
        state.finishStroke(pointerId = 0)
        state.startStroke(pointerId = 1, x = 25f, y = 25f, strokeWidthPx = 16f)

        state.clear()

        assertTrue(state.completedStrokes.isEmpty())
        assertTrue(state.activePointerIds.isEmpty())
        assertEquals(PaletteColor.PURPLE, state.selectedColor)
    }

    @Test
    fun reusingActivePointerIdFinalizesPreviousStrokeCleanly() {
        val state = DrawingBoardState()
        state.startStroke(pointerId = 0, x = 10f, y = 10f, strokeWidthPx = 16f)
        state.startStroke(pointerId = 0, x = 90f, y = 90f, strokeWidthPx = 16f)

        assertEquals(1, state.completedStrokes.size)
        assertEquals(setOf(0), state.activePointerIds)
    }
}
