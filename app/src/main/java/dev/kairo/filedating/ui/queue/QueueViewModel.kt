package dev.kairo.filedating.ui.queue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import dev.kairo.filedating.domain.model.CleanableItem
import dev.kairo.filedating.domain.repository.DeletionQueueRepository
import dev.kairo.filedating.domain.util.ByteSizeFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Manages selection checkboxes and deletion execution on the queue confirmation screen.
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
        deletionQueueRepository.toggleSelection(itemId)
    }

    fun toggleSelectAll() {
        val targetState = !_uiState.value.allSelected
        deletionQueueRepository.setAllSelected(targetState)
    }

    fun removeFromQueue(itemId: String) {
        deletionQueueRepository.remove(itemId)
    }

    /**
     * Phase 1 simulated confirmation; Phase 3 replaces this with real Trash/File/Uninstall flows.
     */
    fun confirmSelectedMockDeletion() {
        val selected = _uiState.value.entries.filter { it.isSelected }
        if (selected.isEmpty()) return
        val freedBytes = selected.sumOf { it.item.sizeBytes }
        val ids = selected.mapTo(mutableSetOf()) { it.item.id }
        deletionQueueRepository.removeAll(ids)
        _uiState.update {
            it.copy(
                statusMessage = "Удалено (демо): ${selected.size} шт. (${ByteSizeFormatter.format(freedBytes)})",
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
