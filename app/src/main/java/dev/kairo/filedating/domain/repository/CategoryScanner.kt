package dev.kairo.filedating.domain.repository

import dev.kairo.filedating.domain.model.CategoryType
import dev.kairo.filedating.domain.model.CleanableItem
import dev.kairo.filedating.domain.model.SortOrder

/**
 * Provides cleanable items for a given category, applying filtering and sorting.
 */
interface CategoryScanner {
    suspend fun scanCategory(
        category: CategoryType,
        sortOrder: SortOrder,
    ): List<CleanableItem>
}
