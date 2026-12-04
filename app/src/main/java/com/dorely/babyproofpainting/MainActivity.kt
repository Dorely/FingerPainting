package com.dorely.babyproofpainting

import android.os.Bundle
import android.widget.LinearLayout
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : ComponentActivity() {

    private lateinit var immersiveController: ImmersiveModeController
    private lateinit var paletteView: ColorPaletteView
    private lateinit var canvasView: DrawingCanvasView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val density = resources.displayMetrics.density
        val basePaletteWidthPx = (PALETTE_WIDTH_DP * density).toInt()

        paletteView = ColorPaletteView(this)
        canvasView = DrawingCanvasView(this)

        paletteView.selectColor(canvasView.selectedColor)
        paletteView.onColorSelected = { color ->
            canvasView.selectColor(color)
        }
        paletteView.onClearRequested = {
            canvasView.clearCanvas()
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(
                paletteView,
                LinearLayout.LayoutParams(basePaletteWidthPx, LinearLayout.LayoutParams.MATCH_PARENT),
            )
            addView(
                canvasView,
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f),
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
                safeBottom = cutout.bottom,
                boundingRects = boundingRects,
            )
            paletteView.setPadding(padding.left, padding.top, 0, padding.bottom)
            val params = paletteView.layoutParams
            val targetWidth = basePaletteWidthPx + padding.left
            if (params.width != targetWidth) {
                params.width = targetWidth
                paletteView.layoutParams = params
            }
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
        immersiveController.release()
        super.onDestroy()
    }

    private companion object {
        const val PALETTE_WIDTH_DP = 88f
    }
}
