package com.dorely.babyproofpainting

data class CutoutPadding(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
)

/**
 * Computes safe display-cutout padding for the controls bars in either portrait (colors left,
 * brush sizes bottom) or landscape (colors bottom, brush sizes right).
 * Cutouts that sit only over the white canvas (such as a centered punch-hole camera) do not add
 * dead space to the bars.
 */
fun computePaletteCutoutPadding(
    isLandscape: Boolean,
    controlBarThicknessPx: Int,
    containerWidthPx: Int,
    containerHeightPx: Int,
    safeLeft: Int,
    safeTop: Int,
    safeRight: Int,
    safeBottom: Int,
    boundingRects: List<EdgeRect>,
): CutoutPadding {
    val clampedLeft = safeLeft.coerceAtLeast(0)
    val clampedTop = safeTop.coerceAtLeast(0)
    val clampedRight = safeRight.coerceAtLeast(0)
    val clampedBottom = safeBottom.coerceAtLeast(0)

    if (!isLandscape) {
        val railRightEdge = clampedLeft + controlBarThicknessPx
        val topOverlapsRail = clampedTop > 0 && boundingRects.any { rect ->
            rect.top < clampedTop && rect.left < railRightEdge && rect.right > 0
        }
        val bottomOverlapsControls = clampedBottom > 0 && containerHeightPx > 0 && boundingRects.any { rect ->
            rect.bottom > containerHeightPx - clampedBottom
        }
        return CutoutPadding(
            left = clampedLeft,
            top = if (topOverlapsRail) clampedTop else 0,
            right = clampedRight,
            bottom = if (bottomOverlapsControls) clampedBottom else 0,
        )
    }

    // Landscape: color bar along the bottom edge (height = controlBarThicknessPx),
    // brush sizes + clear along the right edge.
    val bottomBarTop = (containerHeightPx - controlBarThicknessPx - clampedBottom).coerceAtLeast(0)
    val leftOverlapsBottomBar = clampedLeft > 0 && containerHeightPx > 0 && boundingRects.any { rect ->
        rect.left < clampedLeft && rect.bottom > bottomBarTop
    }
    val rightBarLeft = (containerWidthPx - controlBarThicknessPx - clampedRight).coerceAtLeast(0)
    val topOverlapsRightBar = clampedTop > 0 && containerWidthPx > 0 && boundingRects.any { rect ->
        rect.top < clampedTop && rect.right > rightBarLeft
    }
    val rightOverlapsRightBar = clampedRight > 0 && containerWidthPx > 0 && boundingRects.any { rect ->
        rect.right > containerWidthPx - clampedRight
    }
    return CutoutPadding(
        left = if (leftOverlapsBottomBar) clampedLeft else 0,
        top = if (topOverlapsRightBar) clampedTop else 0,
        right = if (rightOverlapsRightBar) clampedRight else 0,
        bottom = clampedBottom,
    )
}
