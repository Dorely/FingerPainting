package com.dorely.babyproofpainting

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

/**
 * Full-bleed multi-touch finger painting canvas.
 * Supports simultaneous fingers, historical touch sampling for smooth curves, variable brush
 * widths, tap-to-dot marks, and lossless portrait <-> landscape stroke rotation.
 */
class DrawingCanvasView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    var onStrokeStarted: (() -> Unit)? = null

    private val boardState = DrawingBoardState()
    private val completedDrawables = mutableListOf<RenderedStroke>()
    private val activeDrawables = LinkedHashMap<Int, ActiveRenderedStroke>()

    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    init {
        setBackgroundColor(Color.WHITE)
        contentDescription = context.getString(R.string.canvas_description)
    }

    val selectedColor: PaletteColor
        get() = boardState.selectedColor

    val selectedBrushSize: BrushSize
        get() = boardState.selectedBrushSize

    fun selectColor(color: PaletteColor) {
        boardState.selectColor(color)
    }

    fun selectBrushSize(size: BrushSize) {
        boardState.selectBrushSize(size)
    }

    fun clearCanvas() {
        boardState.clear()
        completedDrawables.clear()
        activeDrawables.clear()
        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (oldw <= 0 || oldh <= 0 || w <= 0 || h <= 0) return

        val wasLandscape = oldw > oldh
        val isLandscape = w > h
        if (wasLandscape != isLandscape) {
            for (pointerId in activeDrawables.keys.toList()) {
                boardState.finishStroke(pointerId)
            }
            activeDrawables.clear()

            boardState.rotateForOrientationChange(
                fromWidth = oldw.toFloat(),
                fromHeight = oldh.toFloat(),
                toWidth = w.toFloat(),
                toHeight = h.toFloat(),
                toLandscape = isLandscape,
            )
            rebuildCompletedDrawables()
            invalidate()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        for (stroke in completedDrawables) {
            drawRenderedStroke(canvas, stroke)
        }
        for (active in activeDrawables.values) {
            drawActiveStroke(canvas, active)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                onStrokeStarted?.invoke()
                handlePointerDown(event, event.actionIndex)
            }

            MotionEvent.ACTION_POINTER_DOWN -> {
                handlePointerDown(event, event.actionIndex)
            }

            MotionEvent.ACTION_MOVE -> {
                handleMove(event)
            }

            MotionEvent.ACTION_POINTER_UP -> {
                handlePointerUp(event, event.actionIndex)
            }

            MotionEvent.ACTION_UP -> {
                handlePointerUp(event, event.actionIndex)
            }

            MotionEvent.ACTION_CANCEL -> {
                boardState.cancelAllActiveStrokes()
                activeDrawables.clear()
                invalidate()
            }
        }
        return true
    }

    private fun currentBrushWidthPx(): Float {
        return boardState.selectedBrushSize.widthDp * resources.displayMetrics.density
    }

    private fun handlePointerDown(event: MotionEvent, pointerIndex: Int) {
        val pointerId = event.getPointerId(pointerIndex)
        val x = event.getX(pointerIndex)
        val y = event.getY(pointerIndex)
        val strokeWidthPx = currentBrushWidthPx()

        if (activeDrawables.containsKey(pointerId)) {
            finalizeDrawable(pointerId)
        }

        boardState.startStroke(pointerId, x, y, strokeWidthPx)
        val path = Path().apply { moveTo(x, y) }
        activeDrawables[pointerId] = ActiveRenderedStroke(
            colorArgb = boardState.selectedColor.argb,
            strokeWidthPx = strokeWidthPx,
            startX = x,
            startY = y,
            lastX = x,
            lastY = y,
            pointCount = 1,
            path = path,
        )
        invalidate()
    }

    private fun handleMove(event: MotionEvent) {
        var changed = false
        val historySize = event.historySize
        val pointerCount = event.pointerCount

        for (p in 0 until pointerCount) {
            val pointerId = event.getPointerId(p)
            for (h in 0 until historySize) {
                if (appendPoint(pointerId, event.getHistoricalX(p, h), event.getHistoricalY(p, h))) {
                    changed = true
                }
            }
            if (appendPoint(pointerId, event.getX(p), event.getY(p))) {
                changed = true
            }
        }

        if (changed) {
            invalidate()
        }
    }

    private fun handlePointerUp(event: MotionEvent, pointerIndex: Int) {
        val pointerId = event.getPointerId(pointerIndex)
        appendPoint(pointerId, event.getX(pointerIndex), event.getY(pointerIndex))
        boardState.finishStroke(pointerId)
        finalizeDrawable(pointerId)
        invalidate()
    }

    private fun appendPoint(pointerId: Int, x: Float, y: Float): Boolean {
        if (!boardState.extendStroke(pointerId, x, y)) {
            return false
        }
        val active = activeDrawables[pointerId] ?: return false
        val midX = (active.lastX + x) * 0.5f
        val midY = (active.lastY + y) * 0.5f
        active.path.quadTo(active.lastX, active.lastY, midX, midY)
        active.lastX = x
        active.lastY = y
        active.pointCount += 1
        return true
    }

    private fun finalizeDrawable(pointerId: Int) {
        val active = activeDrawables.remove(pointerId) ?: return
        if (active.pointCount > 1) {
            active.path.lineTo(active.lastX, active.lastY)
        }
        completedDrawables.add(
            RenderedStroke(
                colorArgb = active.colorArgb,
                strokeWidthPx = active.strokeWidthPx,
                isDot = active.pointCount <= 1,
                dotX = active.startX,
                dotY = active.startY,
                path = active.path,
            ),
        )
    }

    private fun rebuildCompletedDrawables() {
        completedDrawables.clear()
        for (stroke in boardState.completedStrokes) {
            val first = stroke.points.firstOrNull() ?: continue
            val path = Path().apply { moveTo(first.x, first.y) }
            if (stroke.points.size > 1) {
                var prevX = first.x
                var prevY = first.y
                for (i in 1 until stroke.points.size) {
                    val pt = stroke.points[i]
                    path.quadTo(prevX, prevY, (prevX + pt.x) * 0.5f, (prevY + pt.y) * 0.5f)
                    prevX = pt.x
                    prevY = pt.y
                }
                path.lineTo(prevX, prevY)
            }
            completedDrawables.add(
                RenderedStroke(
                    colorArgb = stroke.colorArgb,
                    strokeWidthPx = stroke.strokeWidthPx,
                    isDot = stroke.isDot,
                    dotX = first.x,
                    dotY = first.y,
                    path = path,
                ),
            )
        }
    }

    private fun drawRenderedStroke(canvas: Canvas, stroke: RenderedStroke) {
        if (stroke.isDot) {
            dotPaint.color = stroke.colorArgb
            canvas.drawCircle(stroke.dotX, stroke.dotY, stroke.strokeWidthPx * 0.5f, dotPaint)
        } else {
            strokePaint.color = stroke.colorArgb
            strokePaint.strokeWidth = stroke.strokeWidthPx
            canvas.drawPath(stroke.path, strokePaint)
        }
    }

    private fun drawActiveStroke(canvas: Canvas, active: ActiveRenderedStroke) {
        if (active.pointCount <= 1) {
            dotPaint.color = active.colorArgb
            canvas.drawCircle(active.startX, active.startY, active.strokeWidthPx * 0.5f, dotPaint)
        } else {
            strokePaint.color = active.colorArgb
            strokePaint.strokeWidth = active.strokeWidthPx
            canvas.drawPath(active.path, strokePaint)
        }
    }

    private class RenderedStroke(
        val colorArgb: Int,
        val strokeWidthPx: Float,
        val isDot: Boolean,
        val dotX: Float,
        val dotY: Float,
        val path: Path,
    )

    private class ActiveRenderedStroke(
        val colorArgb: Int,
        val strokeWidthPx: Float,
        val startX: Float,
        val startY: Float,
        var lastX: Float,
        var lastY: Float,
        var pointCount: Int,
        val path: Path,
    )
}
