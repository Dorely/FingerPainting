package com.dorely.babyproofpainting

enum class PaletteColor(
    val argb: Int,
    val labelResName: String,
    val usesDarkSelectionRing: Boolean = false,
) {
    RED(0xFFFF0000.toInt(), "color_red"),
    BLUE(0xFF4169E1.toInt(), "color_blue"),
    ORANGE(0xFFFF8C00.toInt(), "color_orange"),
    GREEN(0xFF008000.toInt(), "color_green"),
    PINK(0xFFFF69B4.toInt(), "color_pink"),
    PURPLE(0xFF800080.toInt(), "color_purple"),
    BROWN(0xFF8B4513.toInt(), "color_brown"),
    YELLOW(0xFFFFFF00.toInt(), "color_yellow", usesDarkSelectionRing = true),
    BLACK(0xFF000000.toInt(), "color_black"),
    ;

    companion object {
        val DEFAULT: PaletteColor = BLACK
    }
}
