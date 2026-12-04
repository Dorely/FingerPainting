package com.dorely.babyproofpainting

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import kotlin.math.min

/**
 * Dot-based brush size selector bar perpendicular to the Clear button.
 * Runs horizontally along the bottom in portrait (Small -> Large, left to right) and vertically
 * along the right edge in landscape (Large -> Small, top to bottom, keeping Small next to Clear).
 */
class BrushSizeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : LinearLayout(context, attrs) {

    var onBrushSizeSelected: ((BrushSize) -> Unit)? = null

    private val dotViews = LinkedHashMap<BrushSize, SizeDotView>()
    private var selectedSize: BrushSize = BrushSize.DEFAULT
    private var isLandscapeMode: Boolean = false
    private val dividerPx = (1f * resources.displayMetrics.density).toInt().coerceAtLeast(1)

    init {
        isMotionEventSplittingEnabled = false
        setBackgroundColor(ContextCompat.getColor(context, R.color.palette_background))

        for (size in BrushSize.entries) {
            val dotView = SizeDotView(context, size).apply {
                isSelectedSize = (size == selectedSize)
                contentDescription = resolveSizeLabel(size)
                setOnTouchListener { _, event ->
                    if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                        selectBrushSize(size, notifyListener = true)
                    }
                    true
                }
            }
            dotViews[size] = dotView
        }

        setLandscapeMode(false)
    }

    fun setLandscapeMode(landscape: Boolean) {
        isLandscapeMode = landscape
        orientation = if (landscape) VERTICAL else HORIZONTAL
        removeAllViews()

        val orderedSizes = if (landscape) {
            listOf(BrushSize.LARGE, BrushSize.MEDIUM, BrushSize.SMALL)
        } else {
            listOf(BrushSize.SMALL, BrushSize.MEDIUM, BrushSize.LARGE)
        }

        orderedSizes.forEachIndexed { index, size ->
            val dotView = dotViews.getValue(size)
            val lp = if (landscape) {
                LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f).apply {
                    if (index < orderedSizes.lastIndex) {
                        bottomMargin = dividerPx
                    }
                }
            } else {
                LayoutParams(0, LayoutParams.MATCH_PARENT, 1f).apply {
                    if (index < orderedSizes.lastIndex) {
                        marginEnd = dividerPx
                    }
                }
            }
            addView(dotView, lp)
        }

        applyCutoutPadding(topPx = 0, rightPx = 0, bottomPx = 0)
    }

    fun applyCutoutPadding(topPx: Int, rightPx: Int, bottomPx: Int) {
        if (isLandscapeMode) {
            setPadding(dividerPx, topPx, rightPx, 0)
        } else {
            setPadding(0, dividerPx, rightPx, bottomPx)
        }
    }

    fun selectBrushSize(size: BrushSize, notifyListener: Boolean = false) {
        if (selectedSize != size) {
            dotViews[selectedSize]?.isSelectedSize = false
            selectedSize = size
            dotViews[selectedSize]?.isSelectedSize = true
        }
        if (notifyListener) {
            onBrushSizeSelected?.invoke(size)
        }
    }

    private fun resolveSizeLabel(size: BrushSize): String {
        val resId = when (size) {
            BrushSize.SMALL -> R.string.brush_size_small
            BrushSize.MEDIUM -> R.string.brush_size_medium
            BrushSize.LARGE -> R.string.brush_size_large
        }
        return context.getString(resId)
    }

    @SuppressLint("ClickableViewAccessibility")
    private class SizeDotView(
        context: Context,
        brushSize: BrushSize,
    ) : View(context) {

        private val unselectedBgPaint = Paint().apply {
            style = Paint.Style.FILL
            color = ContextCompat.getColor(context, R.color.size_button_background)
        }

        private val selectedBgPaint = Paint().apply {
            style = Paint.Style.FILL
            color = ContextCompat.getColor(context, R.color.size_button_selected_background)
        }

        private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = ContextCompat.getColor(context, R.color.size_dot_color)
        }

        private val borderWidthPx = 4f * resources.displayMetrics.density
        private val selectedBorderPaint = Paint().apply {
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.MITER
            color = ContextCompat.getColor(context, R.color.size_dot_color)
            strokeWidth = borderWidthPx
        }

        private val desiredDotDiameterPx = brushSize.dotPreviewDp * resources.displayMetrics.density

        var isSelectedSize: Boolean = false
            set(value) {
                if (field != value) {
                    field = value
                    invalidate()
                }
            }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val w = width.toFloat()
            val h = height.toFloat()

            canvas.drawRect(0f, 0f, w, h, if (isSelectedSize) selectedBgPaint else unselectedBgPaint)

            if (isSelectedSize) {
                val half = borderWidthPx * 0.5f
                canvas.drawRect(half, half, w - half, h - half, selectedBorderPaint)
            }

            val maxDiameter = min(w, h) * 0.62f
            val radius = min(desiredDotDiameterPx, maxDiameter) * 0.5f
            canvas.drawCircle(w * 0.5f, h * 0.5f, radius, dotPaint)
        }
    }
}
