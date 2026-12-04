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
 * Horizontal bottom bar perpendicular to the Clear button showing Small, Medium, and Large brush
 * dot selectors. Responds on ACTION_DOWN and highlights the active selector along its outer edges.
 */
class BrushSizeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : LinearLayout(context, attrs) {

    var onBrushSizeSelected: ((BrushSize) -> Unit)? = null

    private val dotViews = LinkedHashMap<BrushSize, SizeDotView>()
    private var selectedSize: BrushSize = BrushSize.DEFAULT
    private val dividerPx = (1f * resources.displayMetrics.density).toInt().coerceAtLeast(1)

    init {
        orientation = HORIZONTAL
        isMotionEventSplittingEnabled = false
        setBackgroundColor(ContextCompat.getColor(context, R.color.palette_background))
        setPadding(0, dividerPx, 0, 0)

        val sizes = BrushSize.entries
        sizes.forEachIndexed { index, size ->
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
            addView(
                dotView,
                LayoutParams(0, LayoutParams.MATCH_PARENT, 1f).apply {
                    if (index < sizes.lastIndex) {
                        marginEnd = dividerPx
                    }
                },
            )
        }
    }

    fun applyCutoutPadding(rightPx: Int, bottomPx: Int) {
        setPadding(0, dividerPx, rightPx, bottomPx)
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
        private val brushSize: BrushSize,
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
