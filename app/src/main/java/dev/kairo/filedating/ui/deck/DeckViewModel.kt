package dev.kairo.filedating.ui.deck

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import dev.kairo.filedating.data.permissions.PermissionChecker
import dev.kairo.filedating.domain.model.CategoryType
import dev.kairo.filedating.domain.model.CleanableItem
import dev.kairo.filedating.domain.model.SortOrder
import dev.kairo.filedating.domain.model.SwipeActionRecord
import dev.kairo.filedating.domain.model.SwipeDirection
import dev.kairo.filedating.domain.repository.CategoryScanner
import dev.kairo.filedating.domain.repository.DeletionQueueRepository
import dev.kairo.filedating.domain.repository.FavoritesRepository
import dev.kairo.filedating.domain.repository.KeepHistoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Coordinates permissions, scanning, swipe/star decisions, undo stack, and details inspection.
 */
class DeckViewModel(
    private val categoryScanner: CategoryScanner,
    private val deletionQueueRepository: DeletionQueueRepository,
    private val keepHistoryRepository: KeepHistoryRepository,
    private val favoritesRepository: FavoritesRepository,
    private val permissionChecker: PermissionChecker,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DeckUiState())
    val uiState: StateFlow<DeckUiState> = _uiState.asStateFlow()

    private val undoStack = ArrayDeque<SwipeActionRecord>()

    init {
        observeQueue()
        val initialStatus = computePermissionStatus()
        _uiState.update {
            it.copy(
                permissionStatus = initialStatus,
                hasCategoryAccess = initialStatus[it.selectedCategory] == true,
            )
        }
        loadCurrentCategory()
    }

    fun selectCategory(category: CategoryType) {
        if (_uiState.value.selectedCategory == category) return
        _uiState.update { it.copy(selectedCategory = category, inspectedItem = null) }
        refreshPermissionsAndReload()
    }

    fun selectSortOrder(sortOrder: SortOrder) {
        if (_uiState.value.sortOrder == sortOrder) return
        _uiState.update { it.copy(sortOrder = sortOrder) }
        loadCurrentCategory()
    }

    fun refreshPermissionsAndReload() {
        val status = computePermissionStatus()
        val activeCategory = _uiState.value.selectedCategory
        _uiState.update {
            it.copy(
                permissionStatus = status,
                hasCategoryAccess = status[activeCategory] == true,
            )
        }
        loadCurrentCategory()
    }

    fun openPermissionsSheet() {
        _uiState.update { it.copy(permissionStatus = computePermissionStatus(), showPermissionsSheet = true) }
    }

    fun closePermissionsSheet() {
        _uiState.update { it.copy(showPermissionsSheet = false) }
    }

    fun onSwipedLeft(item: CleanableItem) {
        viewModelScope.launch {
            val fromFavorites = _uiState.value.selectedCategory == CategoryType.FAVORITES
            if (fromFavorites) {
                favoritesRepository.removeFavorite(item.id)
            }
            deletionQueueRepository.enqueue(item)
            undoStack.addLast(
                SwipeActionRecord(
                    item = item,
                    direction = SwipeDirection.LEFT_QUEUE,
                    fromFavorites = fromFavorites,
                ),
            )
            removeTopCardAndUpdateUndo(item.id)
        }
    }

    fun onSwipedRight(item: CleanableItem) {
        if (_uiState.value.selectedCategory == CategoryType.FAVORITES) {
            // Starred favorites are kept permanently; skipping moves to the next card without expiring.
            removeTopCardAndUpdateUndo(item.id)
            return
        }
        viewModelScope.launch {
            keepHistoryRepository.markKept(item.id)
            undoStack.addLast(SwipeActionRecord(item = item, direction = SwipeDirection.RIGHT_KEEP))
            removeTopCardAndUpdateUndo(item.id)
        }
    }

    fun onToggleFavorite(item: CleanableItem) {
        viewModelScope.launch {
            if (_uiState.value.selectedCategory == CategoryType.FAVORITES) {
                favoritesRepository.removeFavorite(item.id)
                undoStack.addLast(SwipeActionRecord(item = item, direction = SwipeDirection.UNSTAR_FAVORITE))
                removeTopCardAndUpdateUndo(item.id)
                _uiState.update { it.copy(statusMessage = "Убрано из Любимого") }
            } else {
                favoritesRepository.addFavorite(item)
                undoStack.addLast(SwipeActionRecord(item = item, direction = SwipeDirection.STAR_FAVORITE))
                removeTopCardAndUpdateUndo(item.id)
                _uiState.update { it.copy(statusMessage = "Добавлено в Любимое навсегда") }
            }
        }
    }

    fun undoLastSwipe() {
        val lastAction = undoStack.removeLastOrNull() ?: return
        viewModelScope.launch {
            when (lastAction.direction) {
                SwipeDirection.LEFT_QUEUE -> {
                    deletionQueueRepository.remove(lastAction.item.id)
                    if (lastAction.fromFavorites) {
                        favoritesRepository.addFavorite(lastAction.item)
                    }
                }
                SwipeDirection.RIGHT_KEEP -> keepHistoryRepository.unmarkKept(lastAction.item.id)
                SwipeDirection.STAR_FAVORITE -> favoritesRepository.removeFavorite(lastAction.item.id)
                SwipeDirection.UNSTAR_FAVORITE -> favoritesRepository.addFavorite(lastAction.item)
            }

            _uiState.update { state ->
                val belongsInActiveDeck = if (lastAction.fromFavorites || lastAction.direction == SwipeDirection.UNSTAR_FAVORITE) {
                    state.selectedCategory == CategoryType.FAVORITES
                } else {
                    state.selectedCategory == lastAction.item.category
                }
                val updatedCards = if (belongsInActiveDeck) {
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
                    statusMessage = "Временная история сброшена (Любимое сохранено)",
                )
            }
            loadCurrentCategory()
        }
    }

    fun consumeStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    private fun computePermissionStatus(): Map<CategoryType, Boolean> {
        return CategoryType.entries.associateWith { permissionChecker.hasCategoryAccess(it) }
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
        val state = _uiState.value
        if (!state.hasCategoryAccess) {
            _uiState.update { it.copy(cards = emptyList(), isLoading = false) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val scanned = categoryScanner.scanCategory(
                category = state.selectedCategory,
                sortOrder = state.sortOrder,
            )
            _uiState.update {
                it.copy(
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
        private val favoritesRepository: FavoritesRepository,
        private val permissionChecker: PermissionChecker,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DeckViewModel(
                categoryScanner = categoryScanner,
                deletionQueueRepository = deletionQueueRepository,
                keepHistoryRepository = keepHistoryRepository,
                favoritesRepository = favoritesRepository,
                permissionChecker = permissionChecker,
            ) as T
        }
    }
}
