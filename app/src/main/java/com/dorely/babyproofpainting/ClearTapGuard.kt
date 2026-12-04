package com.dorely.babyproofpainting

sealed class ClearTapResult {
    data class NeedsMoreTaps(val remainingTaps: Int) : ClearTapResult()
    data object Cleared : ClearTapResult()
}

/**
 * Requires consecutive taps within [windowMs] before clearing the canvas, reducing accidental wipes
 * by young children without showing blocking confirmation dialogs.
 */
class ClearTapGuard(
    private val requiredTaps: Int = DEFAULT_REQUIRED_TAPS,
    private val windowMs: Long = DEFAULT_WINDOW_MS,
) {
    init {
        require(requiredTaps >= 1) { "requiredTaps must be at least 1" }
        require(windowMs > 0L) { "windowMs must be positive" }
    }

    private var tapCount: Int = 0
    private var lastTapAtMs: Long = Long.MIN_VALUE

    val pendingTapCount: Int
        get() = tapCount

    fun registerTap(nowMs: Long): ClearTapResult {
        if (tapCount > 0 && nowMs - lastTapAtMs > windowMs) {
            tapCount = 0
        }
        tapCount += 1
        lastTapAtMs = nowMs

        return if (tapCount >= requiredTaps) {
            reset()
            ClearTapResult.Cleared
        } else {
            ClearTapResult.NeedsMoreTaps(requiredTaps - tapCount)
        }
    }

    fun reset() {
        tapCount = 0
        lastTapAtMs = Long.MIN_VALUE
    }

    companion object {
        const val DEFAULT_REQUIRED_TAPS = 3
        const val DEFAULT_WINDOW_MS = 2500L
    }
}
