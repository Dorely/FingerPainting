package com.dorely.babyproofpainting

import android.annotation.SuppressLint
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.SystemClock
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : ComponentActivity() {

    private lateinit var immersiveController: ImmersiveModeController
    private lateinit var paletteView: ColorPaletteView
    private lateinit var canvasView: DrawingCanvasView
    private lateinit var clearContainer: FrameLayout
    private lateinit var clearButton: TextView
    private lateinit var brushSizeView: BrushSizeView
    private lateinit var clearHintView: TextView

    private val clearTapGuard = ClearTapGuard()
    private val clearHintTimeoutRunnable = Runnable { resetClearPrompt() }

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val density = resources.displayMetrics.density
        val basePaletteWidthPx = (PALETTE_WIDTH_DP * density).toInt()
        val dividerPx = (1f * density).toInt().coerceAtLeast(1)
        val hintMarginPx = (CLEAR_HINT_MARGIN_DP * density).toInt()

        paletteView = ColorPaletteView(this)
        canvasView = DrawingCanvasView(this)
        brushSizeView = BrushSizeView(this)
        clearHintView = createClearHintPill(density)

        paletteView.selectColor(canvasView.selectedColor)
        brushSizeView.selectBrushSize(canvasView.selectedBrushSize)

        paletteView.onColorSelected = { color ->
            resetClearPrompt()
            canvasView.selectColor(color)
        }
        brushSizeView.onBrushSizeSelected = { size ->
            resetClearPrompt()
            canvasView.selectBrushSize(size)
        }
        canvasView.onStrokeStarted = {
            resetClearPrompt()
        }

        clearButton = createClearButton()
        clearContainer = FrameLayout(this).apply {
            setBackgroundColor(ContextCompat.getColor(context, R.color.palette_background))
            setPadding(0, 0, dividerPx, 0)
            addView(
                clearButton,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT,
                ),
            )
        }

        // Overlay the non-touchable clear hint directly over the canvas so it stays centered
        // above the bottom brush-size bar in every orientation without blocking drawing.
        val canvasContainer = FrameLayout(this).apply {
            addView(
                canvasView,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT,
                ),
            )
            addView(
                clearHintView,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL,
                ).apply {
                    setMargins(hintMarginPx, hintMarginPx, hintMarginPx, hintMarginPx)
                },
            )
        }

        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(
                paletteView,
                LinearLayout.LayoutParams(basePaletteWidthPx, LinearLayout.LayoutParams.MATCH_PARENT),
            )
            addView(
                canvasContainer,
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f),
            )
        }

        val bottomRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(
                clearContainer,
                LinearLayout.LayoutParams(basePaletteWidthPx, LinearLayout.LayoutParams.MATCH_PARENT),
            )
            addView(
                brushSizeView,
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f),
            )
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(
                topRow,
                LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, COLOR_ROW_WEIGHT),
            )
            addView(
                bottomRow,
                LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, BOTTOM_ROW_WEIGHT),
            )
        }

        setContentView(root)

        immersiveController = ImmersiveModeController(window, root)
        immersiveController.configure()

        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            val cutout = insets.getInsets(WindowInsetsCompat.Type.displayCutout())
            val boundingRects = insets.displayCutout?.boundingRects.orEmpty().map { rect ->
                EdgeRect(rect.left, rect.top, rect.right, rect.bottom)
            }
            val padding = computePaletteCutoutPadding(
                paletteWidthPx = basePaletteWidthPx,
                containerHeightPx = root.height.takeIf { it > 0 } ?: resources.displayMetrics.heightPixels,
                safeLeft = cutout.left,
                safeTop = cutout.top,
                safeRight = cutout.right,
                safeBottom = cutout.bottom,
                boundingRects = boundingRects,
            )

            paletteView.applyCutoutPadding(padding.left, padding.top)
            clearContainer.setPadding(padding.left, 0, dividerPx, padding.bottom)
            brushSizeView.applyCutoutPadding(padding.right, padding.bottom)

            val targetLeftWidth = basePaletteWidthPx + padding.left
            updateWidthIfChanged(paletteView, targetLeftWidth)
            updateWidthIfChanged(clearContainer, targetLeftWidth)

            immersiveController.onInsetsChanged(insets)
            insets
        }

        // Swallow Back button and edge Back gestures so toddlers cannot accidentally leave the canvas.
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    immersiveController.hideSystemBars()
                }
            },
        )
    }

    override fun onResume() {
        super.onResume()
        immersiveController.hideSystemBars()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            immersiveController.hideSystemBars()
        }
    }

    override fun onDestroy() {
        clearHintView.removeCallbacks(clearHintTimeoutRunnable)
        immersiveController.release()
        super.onDestroy()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun createClearButton(): TextView {
        return TextView(this).apply {
            text = getString(R.string.clear_canvas)
            contentDescription = getString(R.string.clear_canvas)
            gravity = Gravity.CENTER
            setTextColor(ContextCompat.getColor(context, R.color.clear_button_text))
            setBackgroundColor(ContextCompat.getColor(context, R.color.clear_button_background))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            typeface = Typeface.DEFAULT_BOLD
            setOnTouchListener { _, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        alpha = 0.78f
                        handleClearTap()
                    }

                    MotionEvent.ACTION_UP,
                    MotionEvent.ACTION_CANCEL,
                    -> {
                        alpha = 1f
                    }
                }
                true
            }
        }
    }

    private fun createClearHintPill(density: Float): TextView {
        val horizontalPadding = (16f * density).toInt()
        val verticalPadding = (10f * density).toInt()
        val pillBackground = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 24f * density
            setColor(ContextCompat.getColor(this@MainActivity, R.color.clear_hint_background))
        }
        return TextView(this).apply {
            visibility = View.GONE
            isClickable = false
            isFocusable = false
            gravity = Gravity.CENTER
            background = pillBackground
            setTextColor(ContextCompat.getColor(context, R.color.clear_hint_text))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(horizontalPadding, verticalPadding, horizontalPadding, verticalPadding)
            elevation = 6f * density
        }
    }

    private fun handleClearTap() {
        when (val result = clearTapGuard.registerTap(SystemClock.elapsedRealtime())) {
            ClearTapResult.Cleared -> {
                canvasView.clearCanvas()
                hideClearHintUi()
            }

            is ClearTapResult.NeedsMoreTaps -> {
                showClearHint(result.remainingTaps)
            }
        }
    }

    private fun showClearHint(remainingTaps: Int) {
        clearButton.setBackgroundColor(
            ContextCompat.getColor(this, R.color.clear_button_pending_background),
        )
        clearHintView.text = if (remainingTaps == 1) {
            getString(R.string.clear_tap_more_single)
        } else {
            getString(R.string.clear_tap_more_plural, remainingTaps)
        }
        clearHintView.visibility = View.VISIBLE
        clearHintView.removeCallbacks(clearHintTimeoutRunnable)
        clearHintView.postDelayed(clearHintTimeoutRunnable, ClearTapGuard.DEFAULT_WINDOW_MS)
    }

    private fun resetClearPrompt() {
        if (clearTapGuard.pendingTapCount == 0 && clearHintView.visibility != View.VISIBLE) {
            return
        }
        clearTapGuard.reset()
        hideClearHintUi()
    }

    private fun hideClearHintUi() {
        clearHintView.removeCallbacks(clearHintTimeoutRunnable)
        clearHintView.visibility = View.GONE
        clearButton.setBackgroundColor(
            ContextCompat.getColor(this, R.color.clear_button_background),
        )
    }

    private fun updateWidthIfChanged(view: View, targetWidth: Int) {
        val params = view.layoutParams
        if (params.width != targetWidth) {
            params.width = targetWidth
            view.layoutParams = params
        }
    }

    private companion object {
        const val PALETTE_WIDTH_DP = 88f
        const val COLOR_ROW_WEIGHT = 9f
        const val BOTTOM_ROW_WEIGHT = 1f
        const val CLEAR_HINT_MARGIN_DP = 14f
    }
}
