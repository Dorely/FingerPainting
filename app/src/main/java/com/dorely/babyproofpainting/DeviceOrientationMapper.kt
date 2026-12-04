package com.dorely.babyproofpainting

import kotlin.math.abs

/**
 * Pure Kotlin helpers for snapping raw accelerometer orientation degrees (0..359) into cardinal
 * angles with hysteresis, and computing the shortest upright rotation for views like the Clear
 * glyph while the activity stays locked without OS rotation animations.
 */
object DeviceOrientationMapper {

    const val ORIENTATION_UNKNOWN = -1
    const val DEFAULT_HYSTERESIS_DEGREES = 15
    const val TABLET_SMALLEST_WIDTH_DP = 600

    /**
     * Locks orientation to portrait on phones (< 600dp) so turning a phone never triggers OS
     * rotation animations, while leaving tablets (>= 600dp) free to fill landscape edge-to-edge
     * without letterboxing on Android 12L–16.
     */
    fun shouldLockPortrait(smallestScreenWidthDp: Int): Boolean {
        return smallestScreenWidthDp in 1 until TABLET_SMALLEST_WIDTH_DP
    }

    fun snapDeviceOrientation(
        sensorDegrees: Int,
        currentSnappedDegrees: Int,
        hysteresisDegrees: Int = DEFAULT_HYSTERESIS_DEGREES,
    ): Int {
        if (sensorDegrees == ORIENTATION_UNKNOWN) {
            return normalizeCardinal(currentSnappedDegrees)
        }
        val normalized = ((sensorDegrees % 360) + 360) % 360
        val current = normalizeCardinal(currentSnappedDegrees)
        val distanceFromCurrent = angularDistance(normalized, current)

        // Stay on the current cardinal angle until clearly past the 45° midpoint + hysteresis.
        if (distanceFromCurrent <= 45 + hysteresisDegrees) {
            return current
        }

        return when {
            normalized >= 315 || normalized < 45 -> 0
            normalized in 45 until 135 -> 90
            normalized in 135 until 225 -> 180
            else -> 270
        }
    }

    /**
     * Converts a snapped clockwise device orientation and the window's own CCW display rotation
     * (0, 90, 180, or 270) into the clockwise View.rotation angle needed to keep a glyph upright.
     */
    fun computeUprightViewRotation(
        snappedDeviceDegrees: Int,
        windowRotationDegrees: Int = 0,
    ): Int {
        val raw = 360 - normalizeCardinal(snappedDeviceDegrees) - normalizeCardinal(windowRotationDegrees)
        return ((raw % 360) + 360) % 360
    }

    /**
     * Picks the rotation target equivalent to [desiredAngleDegrees] that requires the shortest
     * angular travel from [currentVisualRotation] (at most 180°).
     */
    fun shortestRotationTarget(
        currentVisualRotation: Float,
        desiredAngleDegrees: Int,
    ): Float {
        val desired = normalizeCardinal(desiredAngleDegrees).toFloat()
        var delta = ((desired - currentVisualRotation) % 360f + 540f) % 360f - 180f
        if (delta == -180f) {
            delta = 180f
        }
        return currentVisualRotation + delta
    }

    private fun normalizeCardinal(angle: Int): Int {
        val mod = ((angle % 360) + 360) % 360
        return when {
            mod < 45 || mod >= 315 -> 0
            mod < 135 -> 90
            mod < 225 -> 180
            else -> 270
        }
    }

    private fun angularDistance(a: Int, b: Int): Int {
        val diff = abs(a - b) % 360
        return if (diff > 180) 360 - diff else diff
    }
}
