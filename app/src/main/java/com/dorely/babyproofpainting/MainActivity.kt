package com.dorely.babyproofpainting

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.SystemClock
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : ComponentActivity() {

    private lateinit var immersiveController: ImmersiveModeController
    private lateinit var rootLayout: LinearLayout
    private lateinit var paletteView: ColorPaletteView
    private lateinit var canvasView: DrawingCanvasView
    private lateinit var canvasContainer: FrameLayout
    private lateinit var clearContainer: FrameLayout
    private lateinit var clearButton: ImageView
    private lateinit var brushSizeView: BrushSizeView
    private lateinit var clearHintView: TextView

    private var baseControlBarThicknessPx: Int = 0
    private var dividerPx: Int = 1
    private var isLandscapeMode: Boolean = false

    private val clearTapGuard = ClearTapGuard()
    private val clearHintTimeoutRunnable = Runnable { resetClearPrompt() }

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val density = resources.displayMetrics.density
        baseControlBarThicknessPx = (CONTROL_BAR_THICKNESS_DP * density).toInt()
        dividerPx = (1f * density).toInt().coerceAtLeast(1)
        val hintMarginPx = (CLEAR_HINT_MARGIN_DP * density).toInt()

        paletteView = ColorPaletteView(this)
        canvasView = DrawingCanvasView(this)
        brushSizeView = BrushSizeView(this)
        clearHintView = createClearHintPill(density)
        clearButton = createClearButton(density)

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

        clearContainer = FrameLayout(this).apply {
            setBackgroundColor(ContextCompat.getColor(context, R.color.palette_background))
            addView(
                clearButton,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT,
                ),
            )
        }

        canvasContainer = FrameLayout(this).apply {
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

        rootLayout = LinearLayout(this)
        applyOrientationLayout(isCurrentlyLandscape(resources.configuration))

        setContentView(rootLayout)

        immersiveController = ImmersiveModeController(window, rootLayout)
        immersiveController.configure()

        ViewCompat.setOnApplyWindowInsetsListener(rootLayout) { _, insets ->
            applyWindowInsets(insets)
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

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val landscape = isCurrentlyLandscape(newConfig)
        if (landscape != isLandscapeMode) {
            applyOrientationLayout(landscape)
            ViewCompat.requestApplyInsets(rootLayout)
        }
        immersiveController.hideSystemBars()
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

    private fun isCurrentlyLandscape(config: Configuration): Boolean {
        return config.orientation == Configuration.ORIENTATION_LANDSCAPE
    }

    private fun applyOrientationLayout(landscape: Boolean) {
        isLandscapeMode = landscape

        detachFromParent(paletteView)
        detachFromParent(canvasContainer)
        detachFromParent(clearContainer)
        detachFromParent(brushSizeView)
        rootLayout.removeAllViews()

        paletteView.setLandscapeMode(landscape)
        brushSizeView.setLandscapeMode(landscape)

        if (!landscape) {
            // Portrait: 9 colors on left, Clear bottom-left, 3 brush dots along bottom.
            clearContainer.setPadding(0, 0, dividerPx, 0)

            val topRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                addView(
                    paletteView,
                    LinearLayout.LayoutParams(
                        baseControlBarThicknessPx,
                        LinearLayout.LayoutParams.MATCH_PARENT,
                    ),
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
                    LinearLayout.LayoutParams(
                        baseControlBarThicknessPx,
                        LinearLayout.LayoutParams.MATCH_PARENT,
                    ),
                )
                addView(
                    brushSizeView,
                    LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f),
                )
            }

            rootLayout.orientation = LinearLayout.VERTICAL
            rootLayout.addView(
                topRow,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    0,
                    PRIMARY_SECTION_WEIGHT,
                ),
            )
            rootLayout.addView(
                bottomRow,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    0,
                    SECONDARY_SECTION_WEIGHT,
                ),
            )
        } else {
            // Landscape: 9 colors on bottom, Clear bottom-right, 3 brush dots along right edge.
            clearContainer.setPadding(dividerPx, dividerPx, 0, 0)

            val leftColumn = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                addView(
                    canvasContainer,
                    LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f),
                )
                addView(
                    paletteView,
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        baseControlBarThicknessPx,
                    ),
                )
            }

            val rightColumn = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                addView(
                    brushSizeView,
                    LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f),
                )
                addView(
                    clearContainer,
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        baseControlBarThicknessPx,
                    ),
                )
            }

            rootLayout.orientation = LinearLayout.HORIZONTAL
            rootLayout.addView(
                leftColumn,
                LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    PRIMARY_SECTION_WEIGHT,
                ),
            )
            rootLayout.addView(
                rightColumn,
                LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    SECONDARY_SECTION_WEIGHT,
                ),
            )
        }
    }

    private fun applyWindowInsets(insets: WindowInsetsCompat) {
        val cutout = insets.getInsets(WindowInsetsCompat.Type.displayCutout())
        val boundingRects = insets.displayCutout?.boundingRects.orEmpty().map { rect ->
            EdgeRect(rect.left, rect.top, rect.right, rect.bottom)
        }
        val widthPx = rootLayout.width.takeIf { it > 0 } ?: resources.displayMetrics.widthPixels
        val heightPx = rootLayout.height.takeIf { it > 0 } ?: resources.displayMetrics.heightPixels

        val padding = computePaletteCutoutPadding(
            isLandscape = isLandscapeMode,
            controlBarThicknessPx = baseControlBarThicknessPx,
            containerWidthPx = widthPx,
            containerHeightPx = heightPx,
            safeLeft = cutout.left,
            safeTop = cutout.top,
            safeRight = cutout.right,
            safeBottom = cutout.bottom,
            boundingRects = boundingRects,
        )

        if (!isLandscapeMode) {
            paletteView.applyCutoutPadding(leftPx = padding.left, topPx = padding.top, bottomPx = 0)
            clearContainer.setPadding(padding.left, 0, dividerPx, padding.bottom)
            brushSizeView.applyCutoutPadding(topPx = 0, rightPx = padding.right, bottomPx = padding.bottom)

            val targetLeftWidth = baseControlBarThicknessPx + padding.left
            updateWidthIfChanged(paletteView, targetLeftWidth)
            updateWidthIfChanged(clearContainer, targetLeftWidth)
        } else {
            paletteView.applyCutoutPadding(leftPx = padding.left, topPx = 0, bottomPx = padding.bottom)
            clearContainer.setPadding(dividerPx, dividerPx, padding.right, padding.bottom)
            brushSizeView.applyCutoutPadding(topPx = padding.top, rightPx = padding.right, bottomPx = 0)

            val targetBottomHeight = baseControlBarThicknessPx + padding.bottom
            updateHeightIfChanged(paletteView, targetBottomHeight)
            updateHeightIfChanged(clearContainer, targetBottomHeight)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun createClearButton(density: Float): ImageView {
        val iconPaddingPx = (12f * density).toInt()
        return ImageView(this).apply {
            setImageResource(R.drawable.ic_clear_canvas)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            setPadding(iconPaddingPx, iconPaddingPx, iconPaddingPx, iconPaddingPx)
            contentDescription = getString(R.string.clear_canvas)
            setBackgroundColor(ContextCompat.getColor(context, R.color.clear_button_background))
            imageTintList = ColorStateList.valueOf(
                ContextCompat.getColor(context, R.color.clear_button_text),
            )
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
        clearButton.imageTintList = ColorStateList.valueOf(
            ContextCompat.getColor(this, R.color.clear_button_pending_tint),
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
        clearButton.imageTintList = ColorStateList.valueOf(
            ContextCompat.getColor(this, R.color.clear_button_text),
        )
    }

    private fun detachFromParent(view: View) {
        (view.parent as? ViewGroup)?.removeView(view)
    }

    private fun updateWidthIfChanged(view: View, targetWidth: Int) {
        val params = view.layoutParams
        if (params.width != targetWidth) {
            params.width = targetWidth
            view.layoutParams = params
        }
    }

    private fun updateHeightIfChanged(view: View, targetHeight: Int) {
        val params = view.layoutParams
        if (params.height != targetHeight) {
            params.height = targetHeight
            view.layoutParams = params
        }
    }

    private companion object {
        const val CONTROL_BAR_THICKNESS_DP = 88f
        const val PRIMARY_SECTION_WEIGHT = 9f
        const val SECONDARY_SECTION_WEIGHT = 1f
        const val CLEAR_HINT_MARGIN_DP = 14f
    }
}
