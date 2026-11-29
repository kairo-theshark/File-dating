package dev.kairo.filedating.data.deleter

import dev.kairo.filedating.domain.model.CleanableItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class FileDeletionResult(
    val deletedIds: Set<String>,
    val deletedBytes: Long,
    val failedCount: Int,
)

/**
 * Permanently deletes selected non-media files from internal storage.
 */
class FileDeleter {

    suspend fun deleteFiles(files: List<CleanableItem.FileItem>): FileDeletionResult =
        withContext(Dispatchers.IO) {
            val deletedIds = mutableSetOf<String>()
            var deletedBytes = 0L
            var failedCount = 0

            for (item in files) {
                val target = File(item.absolutePath)
                val deleted = if (!target.exists()) true else target.delete()
                if (deleted) {
                    deletedIds.add(item.id)
                    deletedBytes += item.sizeBytes
                } else {
                    failedCount++
                }
            }

            FileDeletionResult(
                deletedIds = deletedIds,
                deletedBytes = deletedBytes,
                failedCount = failedCount,
            )
        }
}
