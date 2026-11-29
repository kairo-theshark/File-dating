package dev.kairo.filedating.ui.queue

import dev.kairo.filedating.domain.model.QueueEntry

/**
 * Immutable UI state for the deletion confirmation queue screen.
 */
data class QueueUiState(
    val entries: List<QueueEntry> = emptyList(),
    val selectedCount: Int = 0,
    val selectedBytes: Long = 0L,
    val hasSelectedFilesWarning: Boolean = false,
    val allSelected: Boolean = false,
    val isDeleting: Boolean = false,
    val showPermanentDeleteDialog: Boolean = false,
    val statusMessage: String? = null,
)
