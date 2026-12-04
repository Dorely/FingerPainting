package com.dorely.babyproofpainting

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat

/**
 * Fixed vertical rail holding the nine bright painting colors and the clear button.
 * Color swatches respond on ACTION_DOWN so young children who press-and-drag still switch colors.
 */
class ColorPaletteView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : LinearLayout(context, attrs) {

    var onColorSelected: ((PaletteColor) -> Unit)? = null
    var onClearRequested: (() -> Unit)? = null

    private val swatchViews = LinkedHashMap<PaletteColor, SwatchView>()
    private var selectedColor: PaletteColor = PaletteColor.DEFAULT

    init {
        orientation = VERTICAL
        isMotionEventSplittingEnabled = false
        setBackgroundColor(ContextCompat.getColor(context, R.color.palette_background))

        val dividerPx = (1f * resources.displayMetrics.density).toInt().coerceAtLeast(1)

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
            addView(
                swatch,
                LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f).apply {
                    bottomMargin = dividerPx
                },
            )
        }

        val clearButton = createClearButton()
        addView(
            clearButton,
            LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f),
        )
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

    @SuppressLint("ClickableViewAccessibility")
    private fun createClearButton(): TextView {
        return TextView(context).apply {
            text = context.getString(R.string.clear_canvas)
            contentDescription = context.getString(R.string.clear_canvas)
            gravity = Gravity.CENTER
            setTextColor(ContextCompat.getColor(context, R.color.clear_button_text))
            setBackgroundColor(ContextCompat.getColor(context, R.color.clear_button_background))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            typeface = Typeface.DEFAULT_BOLD
            setOnTouchListener { _, event ->
                if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                    alpha = 0.75f
                    onClearRequested?.invoke()
                } else if (
                    event.actionMasked == MotionEvent.ACTION_UP ||
                    event.actionMasked == MotionEvent.ACTION_CANCEL
                ) {
                    alpha = 1f
                }
                true
            }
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

    private class SwatchView(
        context: Context,
        private val paletteColor: PaletteColor,
    ) : View(context) {

        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = paletteColor.argb
        }

        private val outerRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = if (paletteColor.usesDarkSelectionRing) Color.BLACK else Color.WHITE
            strokeWidth = 4f * resources.displayMetrics.density
        }

        private val innerRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = if (paletteColor.usesDarkSelectionRing) Color.WHITE else Color.BLACK
            strokeWidth = 1.5f * resources.displayMetrics.density
        }

        private val ringRect = RectF()
        private val ringInsetPx = 6f * resources.displayMetrics.density
        private val cornerRadiusPx = 8f * resources.displayMetrics.density

        var isSelectedSwatch: Boolean = false
            set(value) {
                if (field != value) {
                    field = value
                    invalidate()
                }
            }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), fillPaint)

            if (isSelectedSwatch) {
                ringRect.set(
                    ringInsetPx,
                    ringInsetPx,
                    width.toFloat() - ringInsetPx,
                    height.toFloat() - ringInsetPx,
                )
                canvas.drawRoundRect(ringRect, cornerRadiusPx, cornerRadiusPx, outerRingPaint)
                val innerInset = ringInsetPx + outerRingPaint.strokeWidth * 0.6f
                ringRect.set(
                    innerInset,
                    innerInset,
                    width.toFloat() - innerInset,
                    height.toFloat() - innerInset,
                )
                canvas.drawRoundRect(ringRect, cornerRadiusPx * 0.6f, cornerRadiusPx * 0.6f, innerRingPaint)
            }
        }
    }
}
