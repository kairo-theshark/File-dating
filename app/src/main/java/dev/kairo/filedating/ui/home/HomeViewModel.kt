package dev.kairo.filedating.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import dev.kairo.filedating.data.permissions.PermissionChecker
import dev.kairo.filedating.domain.model.CategoryType
import dev.kairo.filedating.domain.repository.DeletionQueueRepository
import dev.kairo.filedating.domain.repository.FavoritesRepository
import dev.kairo.filedating.domain.repository.KeepHistoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Manages home screen state: category access, permanent favorites count, keep-history expiry, and reset.
 */
class HomeViewModel(
    private val keepHistoryRepository: KeepHistoryRepository,
    private val favoritesRepository: FavoritesRepository,
    private val deletionQueueRepository: DeletionQueueRepository,
    private val permissionChecker: PermissionChecker,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        observeQueue()
        refresh()
    }

    fun refresh() {
        val status = CategoryType.entries.associateWith { permissionChecker.hasCategoryAccess(it) }
        _uiState.update { it.copy(permissionStatus = status) }

        viewModelScope.launch {
            val summary = keepHistoryRepository.getHistorySummary()
            val favCount = favoritesRepository.getFavoriteCount()
            _uiState.update {
                it.copy(
                    historySummary = summary,
                    favoritesCount = favCount,
                )
            }
        }
    }

    fun resetHistory() {
        viewModelScope.launch {
            keepHistoryRepository.clearAll()
            val summary = keepHistoryRepository.getHistorySummary()
            _uiState.update {
                it.copy(
                    historySummary = summary,
                    statusMessage = "Временная история сброшена (Любимое сохранено)",
                )
            }
        }
    }

    fun openPermissionsSheet() {
        _uiState.update {
            it.copy(
                permissionStatus = CategoryType.entries.associateWith { cat ->
                    permissionChecker.hasCategoryAccess(cat)
                },
                showPermissionsSheet = true,
            )
        }
    }

    fun closePermissionsSheet() {
        _uiState.update { it.copy(showPermissionsSheet = false) }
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

    class Factory(
        private val keepHistoryRepository: KeepHistoryRepository,
        private val favoritesRepository: FavoritesRepository,
        private val deletionQueueRepository: DeletionQueueRepository,
        private val permissionChecker: PermissionChecker,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(
                keepHistoryRepository = keepHistoryRepository,
                favoritesRepository = favoritesRepository,
                deletionQueueRepository = deletionQueueRepository,
                permissionChecker = permissionChecker,
            ) as T
        }
    }
}
