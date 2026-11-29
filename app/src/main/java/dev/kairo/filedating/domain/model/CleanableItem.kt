package dev.kairo.filedating.domain.model

import android.net.Uri

/**
 * Unified domain model for any item that can be reviewed in the swipe deck.
 */
sealed interface CleanableItem {
    val id: String
    val category: CategoryType
    val displayName: String
    val sizeBytes: Long
    val relevantTimestampMs: Long

    data class PhotoItem(
        override val id: String,
        override val displayName: String,
        override val sizeBytes: Long,
        override val relevantTimestampMs: Long,
        val contentUri: Uri,
        val filePath: String?,
        val width: Int,
        val height: Int,
        val mimeType: String,
    ) : CleanableItem {
        override val category: CategoryType = CategoryType.PHOTOS
    }

    data class VideoItem(
        override val id: String,
        override val displayName: String,
        override val sizeBytes: Long,
        override val relevantTimestampMs: Long,
        val contentUri: Uri,
        val filePath: String?,
        val durationMs: Long,
        val width: Int,
        val height: Int,
        val mimeType: String,
    ) : CleanableItem {
        override val category: CategoryType = CategoryType.VIDEOS
    }

    data class FileItem(
        override val id: String,
        override val displayName: String,
        override val sizeBytes: Long,
        override val relevantTimestampMs: Long,
        val absolutePath: String,
        val extension: String,
        val parentFolder: String,
    ) : CleanableItem {
        override val category: CategoryType = CategoryType.FILES
    }

    data class AppItem(
        override val id: String,
        override val displayName: String,
        override val sizeBytes: Long,
        override val relevantTimestampMs: Long,
        val packageName: String,
        val versionName: String,
        val apkSizeBytes: Long,
        val dataSizeBytes: Long,
        val cacheSizeBytes: Long,
        val installedAtMs: Long,
        val updatedAtMs: Long,
        val lastUsedAtMs: Long,
    ) : CleanableItem {
        override val category: CategoryType = CategoryType.APPS
    }
}
