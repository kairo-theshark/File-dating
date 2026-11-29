package dev.kairo.filedating.ui.home

import dev.kairo.filedating.domain.model.CategoryType
import dev.kairo.filedating.domain.model.KeepHistorySummary

/**
 * Immutable UI state for the initial category menu and keep-history summary screen.
 */
data class HomeUiState(
    val permissionStatus: Map<CategoryType, Boolean> = emptyMap(),
    val historySummary: KeepHistorySummary = KeepHistorySummary(),
    val favoritesCount: Int = 0,
    val queueCount: Int = 0,
    val queueTotalBytes: Long = 0L,
    val showPermissionsSheet: Boolean = false,
    val statusMessage: String? = null,
)
