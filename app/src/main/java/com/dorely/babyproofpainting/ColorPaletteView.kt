package com.dorely.babyproofpainting

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.widget.LinearLayout
import androidx.core.content.ContextCompat

/**
 * Color palette bar holding the nine bright painting colors.
 * Runs vertically on the left edge in portrait and horizontally along the bottom edge in landscape,
 * highlighting the active swatch with a sharp square border hugging the swatch edges.
 */
class ColorPaletteView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : LinearLayout(context, attrs) {

    var onColorSelected: ((PaletteColor) -> Unit)? = null

    private val swatchViews = LinkedHashMap<PaletteColor, SwatchView>()
    private var selectedColor: PaletteColor = PaletteColor.DEFAULT
    private var isLandscapeMode: Boolean = false
    private val dividerPx = (1f * resources.displayMetrics.density).toInt().coerceAtLeast(1)

    init {
        isMotionEventSplittingEnabled = false
        setBackgroundColor(ContextCompat.getColor(context, R.color.palette_background))

        for (color in PaletteColor.entries) {
            val swatch = SwatchView(context, color).apply {
                isSelectedSwatch = (color == selectedColor)
                contentDescription = resolveColorLabel(color)
                setOnTouchListener { _, event ->
                    if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                        selectColor(color, notifyListener = true)
                    }
                    true
                }
            }
            swatchViews[color] = swatch
            addView(swatch)
        }

        setLandscapeMode(false)
    }

    fun setLandscapeMode(landscape: Boolean) {
        isLandscapeMode = landscape
        orientation = if (landscape) HORIZONTAL else VERTICAL

        val colors = PaletteColor.entries
        colors.forEachIndexed { index, color ->
            val swatch = swatchViews.getValue(color)
            swatch.layoutParams = if (landscape) {
                LayoutParams(0, LayoutParams.MATCH_PARENT, 1f).apply {
                    if (index < colors.lastIndex) {
                        marginEnd = dividerPx
                    }
                }
            } else {
                LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f).apply {
                    bottomMargin = dividerPx
                }
            }
        }
        applyCutoutPadding(leftPx = 0, topPx = 0, bottomPx = 0)
    }

    fun applyCutoutPadding(leftPx: Int, topPx: Int, bottomPx: Int) {
        if (isLandscapeMode) {
            setPadding(leftPx, dividerPx, 0, bottomPx)
        } else {
            setPadding(leftPx, topPx, dividerPx, 0)
        }
    }

    fun selectColor(color: PaletteColor, notifyListener: Boolean = false) {
        if (selectedColor != color) {
            swatchViews[selectedColor]?.isSelectedSwatch = false
            selectedColor = color
            swatchViews[selectedColor]?.isSelectedSwatch = true
        }
        if (notifyListener) {
            onColorSelected?.invoke(color)
        }
    }

    private fun resolveColorLabel(color: PaletteColor): String {
        val resId = when (color) {
            PaletteColor.RED -> R.string.color_red
            PaletteColor.BLUE -> R.string.color_blue
            PaletteColor.ORANGE -> R.string.color_orange
            PaletteColor.GREEN -> R.string.color_green
            PaletteColor.PINK -> R.string.color_pink
            PaletteColor.PURPLE -> R.string.color_purple
            PaletteColor.BROWN -> R.string.color_brown
            PaletteColor.YELLOW -> R.string.color_yellow
            PaletteColor.BLACK -> R.string.color_black
        }
        return context.getString(resId)
    }

    @SuppressLint("ClickableViewAccessibility")
    private class SwatchView(
        context: Context,
        paletteColor: PaletteColor,
    ) : View(context) {

        private val fillPaint = Paint().apply {
            style = Paint.Style.FILL
            color = paletteColor.argb
        }

        private val outerBorderWidthPx = 5f * resources.displayMetrics.density
        private val innerHairlineWidthPx = 1.5f * resources.displayMetrics.density

        private val outerBorderPaint = Paint().apply {
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.MITER
            color = if (paletteColor.usesDarkSelectionRing) Color.BLACK else Color.WHITE
            strokeWidth = outerBorderWidthPx
        }

        private val innerHairlinePaint = Paint().apply {
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.MITER
            color = if (paletteColor.usesDarkSelectionRing) Color.WHITE else Color.BLACK
            strokeWidth = innerHairlineWidthPx
        }

        var isSelectedSwatch: Boolean = false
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
            canvas.drawRect(0f, 0f, w, h, fillPaint)

            if (isSelectedSwatch) {
                val outerHalf = outerBorderWidthPx * 0.5f
                canvas.drawRect(
                    outerHalf,
                    outerHalf,
                    w - outerHalf,
                    h - outerHalf,
                    outerBorderPaint,
                )

                val innerCenter = outerBorderWidthPx + innerHairlineWidthPx * 0.5f
                canvas.drawRect(
                    innerCenter,
                    innerCenter,
                    w - innerCenter,
                    h - innerCenter,
                    innerHairlinePaint,
                )
            }
        }
    }
}
