package dev.kairo.filedating.domain.model

/**
 * Captures the most recent card action so Undo can restore the card accurately.
 */
data class SwipeActionRecord(
    val item: CleanableItem,
    val direction: SwipeDirection,
    val fromFavorites: Boolean = false,
)

enum class SwipeDirection {
    LEFT_QUEUE,
    RIGHT_KEEP,
    STAR_FAVORITE,
    UNSTAR_FAVORITE,
}
