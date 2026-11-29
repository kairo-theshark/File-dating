package dev.kairo.filedating.domain.model

/**
 * Wraps a queued item together with its selection state on the confirmation screen.
 */
data class QueueEntry(
    val item: CleanableItem,
    val isSelected: Boolean = true,
)
