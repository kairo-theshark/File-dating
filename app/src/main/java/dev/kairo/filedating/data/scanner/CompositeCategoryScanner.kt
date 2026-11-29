package dev.kairo.filedating.data.scanner

import dev.kairo.filedating.domain.model.CategoryType
import dev.kairo.filedating.domain.model.CleanableItem
import dev.kairo.filedating.domain.model.SortOrder
import dev.kairo.filedating.domain.repository.CategoryScanner
import dev.kairo.filedating.domain.repository.DeletionQueueRepository
import dev.kairo.filedating.domain.repository.KeepHistoryRepository

/**
 * Coordinates the four category scanners, filters out kept/queued items, and applies sorting.
 */
class CompositeCategoryScanner(
    private val photoScanner: PhotoScanner,
    private val videoScanner: VideoScanner,
    private val fileScanner: FileScanner,
    private val appScanner: AppScanner,
    private val keepHistoryRepository: KeepHistoryRepository,
    private val deletionQueueRepository: DeletionQueueRepository,
) : CategoryScanner {

    override suspend fun scanCategory(
        category: CategoryType,
        sortOrder: SortOrder,
    ): List<CleanableItem> {
        val keptIds = keepHistoryRepository.getActiveKeptIds()
        val rawItems = when (category) {
            CategoryType.PHOTOS -> photoScanner.scan()
            CategoryType.VIDEOS -> videoScanner.scan()
            CategoryType.FILES -> fileScanner.scan()
            CategoryType.APPS -> appScanner.scan()
        }

        val filtered = rawItems.filter { item ->
            item.id !in keptIds && !deletionQueueRepository.contains(item.id)
        }

        return when (sortOrder) {
            SortOrder.LARGEST_FIRST -> filtered.sortedByDescending { it.sizeBytes }
            SortOrder.OLDEST_FIRST -> filtered.sortedBy { it.relevantTimestampMs }
            SortOrder.NEWEST_FIRST -> filtered.sortedByDescending { it.relevantTimestampMs }
        }
    }
}
