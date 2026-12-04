package com.dorely.babyproofpainting

import kotlin.math.hypot

data class CanvasPoint(
    val x: Float,
    val y: Float,
)

data class Stroke(
    val colorArgb: Int,
    val strokeWidthPx: Float,
    val points: List<CanvasPoint>,
) {
    val isDot: Boolean
        get() = points.size <= 1
}

/**
 * Pure Kotlin state holder for multi-touch finger painting.
 * Decoupled from Android views so pointer lifecycle, color, brush-size, and rotation transforms
 * are directly unit-testable.
 */
class DrawingBoardState(
    initialColor: PaletteColor = PaletteColor.DEFAULT,
    initialBrushSize: BrushSize = BrushSize.DEFAULT,
    private val minPointDistancePx: Float = 0.5f,
) {
    var selectedColor: PaletteColor = initialColor
        private set

    var selectedBrushSize: BrushSize = initialBrushSize
        private set

    private val _completedStrokes = mutableListOf<Stroke>()
    private val activeStrokes = LinkedHashMap<Int, MutableStroke>()

    val completedStrokes: List<Stroke>
        get() = _completedStrokes

    val activePointerIds: Set<Int>
        get() = activeStrokes.keys

    fun selectColor(color: PaletteColor) {
        selectedColor = color
    }

    fun selectBrushSize(size: BrushSize) {
        selectedBrushSize = size
    }

    fun startStroke(pointerId: Int, x: Float, y: Float, strokeWidthPx: Float) {
        if (activeStrokes.containsKey(pointerId)) {
            finishStroke(pointerId)
        }
        activeStrokes[pointerId] = MutableStroke(
            colorArgb = selectedColor.argb,
            strokeWidthPx = strokeWidthPx,
            points = mutableListOf(CanvasPoint(x, y)),
        )
    }

    fun extendStroke(pointerId: Int, x: Float, y: Float): Boolean {
        val stroke = activeStrokes[pointerId] ?: return false
        val last = stroke.points.lastOrNull()
        if (last != null && hypot(x - last.x, y - last.y) < minPointDistancePx) {
            return false
        }
        stroke.points.add(CanvasPoint(x, y))
        return true
    }

    fun finishStroke(pointerId: Int): Stroke? {
        val active = activeStrokes.remove(pointerId) ?: return null
        val finished = Stroke(
            colorArgb = active.colorArgb,
            strokeWidthPx = active.strokeWidthPx,
            points = active.points.toList(),
        )
        _completedStrokes.add(finished)
        return finished
    }

    fun cancelStroke(pointerId: Int): Boolean {
        return activeStrokes.remove(pointerId) != null
    }

    fun cancelAllActiveStrokes() {
        activeStrokes.clear()
    }

    fun clear() {
        _completedStrokes.clear()
        activeStrokes.clear()
    }

    /**
     * Rotates all stored stroke coordinates when toggling between portrait and landscape so the
     * drawing stays aligned with the physical glass (portrait <-> landscape CCW 90° transpose).
     */
    fun rotateForOrientationChange(
        fromWidth: Float,
        fromHeight: Float,
        toWidth: Float,
        toHeight: Float,
        toLandscape: Boolean,
    ) {
        if (fromWidth <= 0f || fromHeight <= 0f || toWidth <= 0f || toHeight <= 0f) return

        val scaleX = toWidth / fromHeight
        val scaleY = toHeight / fromWidth

        fun mapPoint(pt: CanvasPoint): CanvasPoint = if (toLandscape) {
            CanvasPoint(
                x = pt.y * scaleX,
                y = (fromWidth - pt.x) * scaleY,
            )
        } else {
            CanvasPoint(
                x = (fromHeight - pt.y) * scaleX,
                y = pt.x * scaleY,
            )
        }

        for (i in _completedStrokes.indices) {
            val stroke = _completedStrokes[i]
            _completedStrokes[i] = stroke.copy(points = stroke.points.map(::mapPoint))
        }
        for (active in activeStrokes.values) {
            for (i in active.points.indices) {
                active.points[i] = mapPoint(active.points[i])
            }
        }
    }

    fun getActiveStrokesSnapshot(): List<Stroke> {
        return activeStrokes.values.map { active ->
            Stroke(
                colorArgb = active.colorArgb,
                strokeWidthPx = active.strokeWidthPx,
                points = active.points.toList(),
            )
        }
    }

    private class MutableStroke(
        val colorArgb: Int,
        val strokeWidthPx: Float,
        val points: MutableList<CanvasPoint>,
    )
}
