package com.dorely.babyproofpainting

data class EdgeRect(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
)

/**
 * Computes left and right vertical edge bands to exclude from Android's back-swipe gesture.
 * Android caps gesture exclusion to 200dp per vertical edge, so each band is centered vertically
 * and clamped to [maxBandHeightPx].
 */
fun computeGestureExclusionRects(
    widthPx: Int,
    heightPx: Int,
    edgeWidthPx: Int,
    maxBandHeightPx: Int,
): List<EdgeRect> {
    if (widthPx <= 0 || heightPx <= 0 || edgeWidthPx <= 0 || maxBandHeightPx <= 0) {
        return emptyList()
    }
    val clampedEdgeWidth = edgeWidthPx.coerceAtMost(widthPx / 2).coerceAtLeast(1)
    val bandHeight = heightPx.coerceAtMost(maxBandHeightPx)
    val top = (heightPx - bandHeight) / 2
    val bottom = top + bandHeight

    return listOf(
        EdgeRect(left = 0, top = top, right = clampedEdgeWidth, bottom = bottom),
        EdgeRect(left = widthPx - clampedEdgeWidth, top = top, right = widthPx, bottom = bottom),
    )
}
