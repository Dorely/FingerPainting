package com.dorely.babyproofpainting

data class CutoutPadding(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
)

/**
 * Computes safe cutout padding for the left-aligned color rail and bottom controls bar.
 * Left/right cutouts shift the left rail or right edge of the bottom bar; top cutouts only pad the
 * color rail when a cutout rect actually intersects the rail's horizontal span.
 */
fun computePaletteCutoutPadding(
    paletteWidthPx: Int,
    containerHeightPx: Int,
    safeLeft: Int,
    safeTop: Int,
    safeRight: Int,
    safeBottom: Int,
    boundingRects: List<EdgeRect>,
): CutoutPadding {
    val clampedLeft = safeLeft.coerceAtLeast(0)
    val clampedRight = safeRight.coerceAtLeast(0)
    val railRightEdge = clampedLeft + paletteWidthPx
    val topOverlapsRail = safeTop > 0 && boundingRects.any { rect ->
        rect.top < safeTop && rect.left < railRightEdge && rect.right > 0
    }
    val bottomOverlapsControls = safeBottom > 0 && containerHeightPx > 0 && boundingRects.any { rect ->
        rect.bottom > containerHeightPx - safeBottom
    }
    return CutoutPadding(
        left = clampedLeft,
        top = if (topOverlapsRail) safeTop else 0,
        right = clampedRight,
        bottom = if (bottomOverlapsControls) safeBottom else 0,
    )
}
