package dev.kairo.filedating.ui.queue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import dev.kairo.filedating.domain.model.CleanableItem
import dev.kairo.filedating.domain.repository.DeletionQueueRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Manages selection checkboxes and deletion state on the queue confirmation screen.
 */
class QueueViewModel(
    private val deletionQueueRepository: DeletionQueueRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(QueueUiState())
    val uiState: StateFlow<QueueUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            deletionQueueRepository.entries.collect { entries ->
                val selectedEntries = entries.filter { it.isSelected }
                _uiState.update { state ->
                    state.copy(
                        entries = entries,
                        selectedCount = selectedEntries.size,
                        selectedBytes = selectedEntries.sumOf { it.item.sizeBytes },
                        hasSelectedFilesWarning = selectedEntries.any { it.item is CleanableItem.FileItem },
                        allSelected = entries.isNotEmpty() && selectedEntries.size == entries.size,
                    )
                }
            }
        }
    }

    fun toggleItem(itemId: String) {
        if (_uiState.value.isDeleting) return
        deletionQueueRepository.toggleSelection(itemId)
    }

    fun toggleSelectAll() {
        if (_uiState.value.isDeleting) return
        val targetState = !_uiState.value.allSelected
        deletionQueueRepository.setAllSelected(targetState)
    }

    fun removeFromQueue(itemId: String) {
        if (_uiState.value.isDeleting) return
        deletionQueueRepository.remove(itemId)
    }

    fun showPermanentDeleteDialog() {
        _uiState.update { it.copy(showPermanentDeleteDialog = true) }
    }

    fun dismissPermanentDeleteDialog() {
        _uiState.update { it.copy(showPermanentDeleteDialog = false) }
    }

    fun setDeleting(deleting: Boolean) {
        _uiState.update { it.copy(isDeleting = deleting, showPermanentDeleteDialog = false) }
    }

    fun onDeletionFinished(removedIds: Set<String>, message: String) {
        if (removedIds.isNotEmpty()) {
            deletionQueueRepository.removeAll(removedIds)
        }
        _uiState.update {
            it.copy(
                isDeleting = false,
                statusMessage = message,
            )
        }
    }

    fun consumeStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    class Factory(
        private val deletionQueueRepository: DeletionQueueRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return QueueViewModel(deletionQueueRepository) as T
        }
    }
}
