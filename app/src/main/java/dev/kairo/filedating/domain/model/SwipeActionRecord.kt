package dev.kairo.filedating.domain.model

/**
 * Captures the most recent swipe decision so Undo can restore the card accurately.
 */
data class SwipeActionRecord(
    val item: CleanableItem,
    val direction: SwipeDirection,
)

enum class SwipeDirection {
    LEFT_QUEUE,
    RIGHT_KEEP,
}
