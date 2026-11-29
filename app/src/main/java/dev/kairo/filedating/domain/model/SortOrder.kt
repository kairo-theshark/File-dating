package dev.kairo.filedating.domain.model

/**
 * Ordering options for cards in the swipe deck.
 */
enum class SortOrder(val label: String) {
    LARGEST_FIRST("Сначала тяжёлые"),
    OLDEST_FIRST("Сначала старые"),
    NEWEST_FIRST("Сначала новые"),
}
