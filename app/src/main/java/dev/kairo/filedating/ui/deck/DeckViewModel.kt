package dev.kairo.filedating.ui.deck

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import dev.kairo.filedating.domain.model.CategoryType
import dev.kairo.filedating.domain.model.CleanableItem
import dev.kairo.filedating.domain.model.SortOrder
import dev.kairo.filedating.domain.model.SwipeActionRecord
import dev.kairo.filedating.domain.model.SwipeDirection
import dev.kairo.filedating.domain.repository.CategoryScanner
import dev.kairo.filedating.domain.repository.DeletionQueueRepository
import dev.kairo.filedating.domain.repository.KeepHistoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Coordinates category scanning, swipe decisions, undo stack, and details sheet state.
 */
class DeckViewModel(
    private val categoryScanner: CategoryScanner,
    private val deletionQueueRepository: DeletionQueueRepository,
    private val keepHistoryRepository: KeepHistoryRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DeckUiState())
    val uiState: StateFlow<DeckUiState> = _uiState.asStateFlow()

    private val undoStack = ArrayDeque<SwipeActionRecord>()

    init {
        observeQueue()
        loadCurrentCategory()
    }

    fun selectCategory(category: CategoryType) {
        if (_uiState.value.selectedCategory == category) return
        _uiState.update { it.copy(selectedCategory = category) }
        loadCurrentCategory()
    }

    fun selectSortOrder(sortOrder: SortOrder) {
        if (_uiState.value.sortOrder == sortOrder) return
        _uiState.update { it.copy(sortOrder = sortOrder) }
        loadCurrentCategory()
    }

    fun refresh() {
        loadCurrentCategory()
    }

    fun onSwipedLeft(item: CleanableItem) {
        deletionQueueRepository.enqueue(item)
        undoStack.addLast(SwipeActionRecord(item = item, direction = SwipeDirection.LEFT_QUEUE))
        removeTopCardAndUpdateUndo(item.id)
    }

    fun onSwipedRight(item: CleanableItem) {
        viewModelScope.launch {
            keepHistoryRepository.markKept(item.id)
            undoStack.addLast(SwipeActionRecord(item = item, direction = SwipeDirection.RIGHT_KEEP))
            removeTopCardAndUpdateUndo(item.id)
        }
    }

    fun undoLastSwipe() {
        val lastAction = undoStack.removeLastOrNull() ?: return
        viewModelScope.launch {
            when (lastAction.direction) {
                SwipeDirection.LEFT_QUEUE -> deletionQueueRepository.remove(lastAction.item.id)
                SwipeDirection.RIGHT_KEEP -> keepHistoryRepository.unmarkKept(lastAction.item.id)
            }

            _uiState.update { state ->
                val updatedCards = if (state.selectedCategory == lastAction.item.category) {
                    listOf(lastAction.item) + state.cards.filterNot { it.id == lastAction.item.id }
                } else {
                    state.cards
                }
                state.copy(
                    cards = updatedCards,
                    canUndo = undoStack.isNotEmpty(),
                )
            }
        }
    }

    fun openDetails(item: CleanableItem) {
        _uiState.update { it.copy(inspectedItem = item) }
    }

    fun closeDetails() {
        _uiState.update { it.copy(inspectedItem = null) }
    }

    fun resetKeepHistory() {
        viewModelScope.launch {
            keepHistoryRepository.clearAll()
            undoStack.removeAll { it.direction == SwipeDirection.RIGHT_KEEP }
            _uiState.update {
                it.copy(
                    canUndo = undoStack.isNotEmpty(),
                    statusMessage = "История оставленных карточек сброшена",
                )
            }
            loadCurrentCategory()
        }
    }

    fun consumeStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    private fun observeQueue() {
        viewModelScope.launch {
            deletionQueueRepository.entries.collect { entries ->
                _uiState.update { state ->
                    state.copy(
                        queueCount = entries.size,
                        queueTotalBytes = entries.sumOf { it.item.sizeBytes },
                    )
                }
            }
        }
    }

    private fun removeTopCardAndUpdateUndo(itemId: String) {
        _uiState.update { state ->
            state.copy(
                cards = state.cards.filterNot { it.id == itemId },
                canUndo = undoStack.isNotEmpty(),
            )
        }
    }

    private fun loadCurrentCategory() {
        val category = _uiState.value.selectedCategory
        val sortOrder = _uiState.value.sortOrder
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val scanned = categoryScanner.scanCategory(category = category, sortOrder = sortOrder)
            _uiState.update { state ->
                state.copy(
                    cards = scanned,
                    isLoading = false,
                )
            }
        }
    }

    class Factory(
        private val categoryScanner: CategoryScanner,
        private val deletionQueueRepository: DeletionQueueRepository,
        private val keepHistoryRepository: KeepHistoryRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DeckViewModel(
                categoryScanner = categoryScanner,
                deletionQueueRepository = deletionQueueRepository,
                keepHistoryRepository = keepHistoryRepository,
            ) as T
        }
    }
}
