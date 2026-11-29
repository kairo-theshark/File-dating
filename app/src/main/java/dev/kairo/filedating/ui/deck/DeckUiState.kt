package dev.kairo.filedating.ui.deck

import dev.kairo.filedating.domain.model.CategoryType
import dev.kairo.filedating.domain.model.CleanableItem
import dev.kairo.filedating.domain.model.SortOrder

/**
 * Immutable UI state for the main swipe deck screen.
 */
data class DeckUiState(
    val selectedCategory: CategoryType = CategoryType.PHOTOS,
    val sortOrder: SortOrder = SortOrder.LARGEST_FIRST,
    val cards: List<CleanableItem> = emptyList(),
    val isLoading: Boolean = true,
    val hasCategoryAccess: Boolean = false,
    val permissionStatus: Map<CategoryType, Boolean> = emptyMap(),
    val showPermissionsSheet: Boolean = false,
    val canUndo: Boolean = false,
    val queueCount: Int = 0,
    val queueTotalBytes: Long = 0L,
    val inspectedItem: CleanableItem? = null,
    val statusMessage: String? = null,
)
