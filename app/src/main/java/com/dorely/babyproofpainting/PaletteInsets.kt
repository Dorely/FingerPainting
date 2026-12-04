package com.dorely.babyproofpainting

data class CutoutPadding(
    val left: Int,
    val top: Int,
    val bottom: Int,
)

/**
 * Computes safe padding for the left-aligned color palette rail.
 * Left cutouts always shift the rail right; top/bottom cutouts only add padding if a cutout
 * bounding rect actually intersects the palette's horizontal span (ignoring centered punch-holes).
 */
fun computePaletteCutoutPadding(
    paletteWidthPx: Int,
    containerHeightPx: Int,
    safeLeft: Int,
    safeTop: Int,
    safeBottom: Int,
    boundingRects: List<EdgeRect>,
): CutoutPadding {
    val railRightEdge = safeLeft.coerceAtLeast(0) + paletteWidthPx
    val topOverlapsRail = safeTop > 0 && boundingRects.any { rect ->
        rect.top < safeTop && rect.left < railRightEdge && rect.right > 0
    }
    val bottomOverlapsRail = safeBottom > 0 && containerHeightPx > 0 && boundingRects.any { rect ->
        rect.bottom > containerHeightPx - safeBottom && rect.left < railRightEdge && rect.right > 0
    }
    return CutoutPadding(
        left = safeLeft.coerceAtLeast(0),
        top = if (topOverlapsRail) safeTop else 0,
        bottom = if (bottomOverlapsRail) safeBottom else 0,
    )
}
