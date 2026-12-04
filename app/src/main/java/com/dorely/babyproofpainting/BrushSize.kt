package com.dorely.babyproofpainting

/**
 * Available finger-painting brush sizes, stepping down by half from the default Large size.
 */
enum class BrushSize(
    val widthDp: Float,
    val dotPreviewDp: Float,
) {
    SMALL(widthDp = 3f, dotPreviewDp = 7f),
    MEDIUM(widthDp = 6f, dotPreviewDp = 14f),
    LARGE(widthDp = 12f, dotPreviewDp = 26f),
    ;

    companion object {
        val DEFAULT: BrushSize = LARGE
    }
}
