package com.dorely.babyproofpainting

import android.graphics.Rect
import android.os.Build
import android.view.View
import android.view.Window
import android.view.WindowManager
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * Applies sticky fullscreen immersive behavior and edge-gesture exclusion so accidental toddler
 * swipes are far less likely to surface system bars or bounce out of the canvas.
 */
class ImmersiveModeController(
    private val window: Window,
    private val rootView: View,
) {
    private val rehideRunnable = Runnable { hideSystemBars() }

    fun configure() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.attributes = window.attributes.apply {
            rotationAnimation = WindowManager.LayoutParams.ROTATION_ANIMATION_JUMPCUT
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        hideSystemBars()

        rootView.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            applyEdgeGestureExclusion()
        }
    }

    fun hideSystemBars() {
        val controller = WindowCompat.getInsetsController(window, rootView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    fun onInsetsChanged(insets: WindowInsetsCompat) {
        val systemBarsVisible = insets.isVisible(WindowInsetsCompat.Type.statusBars()) ||
            insets.isVisible(WindowInsetsCompat.Type.navigationBars())
        if (systemBarsVisible) {
            rootView.removeCallbacks(rehideRunnable)
            rootView.postDelayed(rehideRunnable, REHIDE_DELAY_MS)
        }
    }

    fun release() {
        rootView.removeCallbacks(rehideRunnable)
    }

    private fun applyEdgeGestureExclusion() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
        val density = rootView.resources.displayMetrics.density
        val edgeWidthPx = (EDGE_EXCLUSION_WIDTH_DP * density).toInt()
        val maxBandHeightPx = (ANDROID_MAX_EDGE_EXCLUSION_DP * density).toInt()
        val rects = computeGestureExclusionRects(
            widthPx = rootView.width,
            heightPx = rootView.height,
            edgeWidthPx = edgeWidthPx,
            maxBandHeightPx = maxBandHeightPx,
        ).map { Rect(it.left, it.top, it.right, it.bottom) }

        ViewCompat.setSystemGestureExclusionRects(rootView, rects)
    }

    private companion object {
        const val EDGE_EXCLUSION_WIDTH_DP = 40f
        const val ANDROID_MAX_EDGE_EXCLUSION_DP = 200f
        const val REHIDE_DELAY_MS = 1200L
    }
}
