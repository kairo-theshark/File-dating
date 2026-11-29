package dev.kairo.filedating.data.scanner

import dev.kairo.filedating.data.permissions.PermissionChecker
import dev.kairo.filedating.domain.model.CategoryType
import dev.kairo.filedating.domain.model.CleanableItem
import dev.kairo.filedating.domain.model.SortOrder
import dev.kairo.filedating.domain.repository.CategoryScanner
import dev.kairo.filedating.domain.repository.DeletionQueueRepository
import dev.kairo.filedating.domain.repository.FavoritesRepository
import dev.kairo.filedating.domain.repository.KeepHistoryRepository

/**
 * Coordinates category scanners, separates starred Favorites from 14-day kept items, and sorts cards.
 */
class CompositeCategoryScanner(
    private val photoScanner: PhotoScanner,
    private val videoScanner: VideoScanner,
    private val fileScanner: FileScanner,
    private val appScanner: AppScanner,
    private val keepHistoryRepository: KeepHistoryRepository,
    private val favoritesRepository: FavoritesRepository,
    private val deletionQueueRepository: DeletionQueueRepository,
    private val permissionChecker: PermissionChecker,
) : CategoryScanner {

    override suspend fun scanCategory(
        category: CategoryType,
        sortOrder: SortOrder,
    ): List<CleanableItem> {
        val filtered = if (category == CategoryType.FAVORITES) {
            scanFavorites()
        } else {
            val keptIds = keepHistoryRepository.getActiveKeptIds()
            val favoriteIds = favoritesRepository.getFavoriteIds()
            scanSourceCategory(category).filter { item ->
                item.id !in keptIds &&
                    item.id !in favoriteIds &&
                    !deletionQueueRepository.contains(item.id)
            }
        }

        return when (sortOrder) {
            SortOrder.LARGEST_FIRST -> filtered.sortedByDescending { it.sizeBytes }
            SortOrder.OLDEST_FIRST -> filtered.sortedBy { it.relevantTimestampMs }
            SortOrder.NEWEST_FIRST -> filtered.sortedByDescending { it.relevantTimestampMs }
        }
    }

    private suspend fun scanFavorites(): List<CleanableItem> {
        val byCategory = favoritesRepository.getFavoritesByCategory()
        if (byCategory.isEmpty()) return emptyList()

        val result = ArrayList<CleanableItem>()
        for ((sourceCategory, targetIds) in byCategory) {
            if (targetIds.isEmpty() || !permissionChecker.hasCategoryAccess(sourceCategory)) continue
            val items = scanSourceCategory(sourceCategory)
            items.filterTo(result) { item ->
                item.id in targetIds && !deletionQueueRepository.contains(item.id)
            }
        }
        return result
    }

    private suspend fun scanSourceCategory(category: CategoryType): List<CleanableItem> {
        return when (category) {
            CategoryType.PHOTOS -> photoScanner.scan()
            CategoryType.VIDEOS -> videoScanner.scan()
            CategoryType.FILES -> fileScanner.scan()
            CategoryType.APPS -> appScanner.scan()
            CategoryType.FAVORITES -> emptyList()
        }
    }
}
