package dev.kairo.filedating.data.mock

import android.net.Uri
import dev.kairo.filedating.domain.model.CategoryType
import dev.kairo.filedating.domain.model.CleanableItem
import dev.kairo.filedating.domain.model.SortOrder
import dev.kairo.filedating.domain.repository.CategoryScanner
import dev.kairo.filedating.domain.repository.DeletionQueueRepository
import dev.kairo.filedating.domain.repository.KeepHistoryRepository
import java.util.concurrent.TimeUnit

/**
 * Provides deterministic mock cards for all four categories in Phase 1.
 */
class MockCategoryScanner(
    private val keepHistoryRepository: KeepHistoryRepository,
    private val deletionQueueRepository: DeletionQueueRepository,
) : CategoryScanner {

    override suspend fun scanCategory(
        category: CategoryType,
        sortOrder: SortOrder,
    ): List<CleanableItem> {
        val keptIds = keepHistoryRepository.getActiveKeptIds()
        val rawItems = when (category) {
            CategoryType.PHOTOS -> mockPhotos()
            CategoryType.VIDEOS -> mockVideos()
            CategoryType.FILES -> mockFiles()
            CategoryType.APPS -> mockApps()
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

    private fun daysAgo(days: Long): Long {
        return System.currentTimeMillis() - TimeUnit.DAYS.toMillis(days)
    }

    private fun mockPhotos(): List<CleanableItem.PhotoItem> = listOf(
        CleanableItem.PhotoItem(
            id = "photo_1",
            displayName = "IMG_20251014_BURST01.jpg",
            sizeBytes = 14_800_000L,
            relevantTimestampMs = daysAgo(45),
            contentUri = Uri.parse("content://mock/photos/1"),
            filePath = "/storage/emulated/0/DCIM/Camera/IMG_20251014_BURST01.jpg",
            width = 4000,
            height = 3000,
            mimeType = "image/jpeg",
        ),
        CleanableItem.PhotoItem(
            id = "photo_2",
            displayName = "Screenshot_Receipt_Old.png",
            sizeBytes = 6_450_000L,
            relevantTimestampMs = daysAgo(120),
            contentUri = Uri.parse("content://mock/photos/2"),
            filePath = "/storage/emulated/0/Pictures/Screenshots/Screenshot_Receipt_Old.png",
            width = 1440,
            height = 3120,
            mimeType = "image/png",
        ),
        CleanableItem.PhotoItem(
            id = "photo_3",
            displayName = "PANO_20260201_MOUNTAIN.jpg",
            sizeBytes = 28_400_000L,
            relevantTimestampMs = daysAgo(18),
            contentUri = Uri.parse("content://mock/photos/3"),
            filePath = "/storage/emulated/0/DCIM/Camera/PANO_20260201_MOUNTAIN.jpg",
            width = 9600,
            height = 2400,
            mimeType = "image/jpeg",
        ),
    )

    private fun mockVideos(): List<CleanableItem.VideoItem> = listOf(
        CleanableItem.VideoItem(
            id = "video_1",
            displayName = "VID_20250919_CONCERT_4K.mp4",
            sizeBytes = 482_000_000L,
            relevantTimestampMs = daysAgo(72),
            contentUri = Uri.parse("content://mock/videos/1"),
            filePath = "/storage/emulated/0/DCIM/Camera/VID_20250919_CONCERT_4K.mp4",
            durationMs = 94_000L,
            width = 3840,
            height = 2160,
            mimeType = "video/mp4",
        ),
        CleanableItem.VideoItem(
            id = "video_2",
            displayName = "Screen_Recording_20260110.mp4",
            sizeBytes = 136_500_000L,
            relevantTimestampMs = daysAgo(29),
            contentUri = Uri.parse("content://mock/videos/2"),
            filePath = "/storage/emulated/0/Movies/Screen_Recording_20260110.mp4",
            durationMs = 48_000L,
            width = 1080,
            height = 2400,
            mimeType = "video/mp4",
        ),
    )

    private fun mockFiles(): List<CleanableItem.FileItem> = listOf(
        CleanableItem.FileItem(
            id = "file_1",
            displayName = "ubuntu-24.04-netboot.iso",
            sizeBytes = 890_000_000L,
            relevantTimestampMs = daysAgo(90),
            absolutePath = "/storage/emulated/0/Download/ubuntu-24.04-netboot.iso",
            extension = "iso",
            parentFolder = "Download",
        ),
        CleanableItem.FileItem(
            id = "file_2",
            displayName = "backup_notes_archive.zip",
            sizeBytes = 42_300_000L,
            relevantTimestampMs = daysAgo(210),
            absolutePath = "/storage/emulated/0/Documents/backup_notes_archive.zip",
            extension = "zip",
            parentFolder = "Documents",
        ),
        CleanableItem.FileItem(
            id = "file_3",
            displayName = "Android_Studio_CheatSheet.pdf",
            sizeBytes = 12_700_000L,
            relevantTimestampMs = daysAgo(15),
            absolutePath = "/storage/emulated/0/Download/Android_Studio_CheatSheet.pdf",
            extension = "pdf",
            parentFolder = "Download",
        ),
    )

    private fun mockApps(): List<CleanableItem.AppItem> = listOf(
        CleanableItem.AppItem(
            id = "app_com.demo.heavygame",
            displayName = "Pixel Odyssey RPG",
            sizeBytes = 1_640_000_000L,
            relevantTimestampMs = daysAgo(134),
            packageName = "com.demo.heavygame",
            versionName = "2.14.0",
            apkSizeBytes = 140_000_000L,
            dataSizeBytes = 1_180_000_000L,
            cacheSizeBytes = 320_000_000L,
            installedAtMs = daysAgo(300),
            updatedAtMs = daysAgo(140),
            lastUsedAtMs = daysAgo(134),
        ),
        CleanableItem.AppItem(
            id = "app_com.demo.forgotten",
            displayName = "Old QR Scanner Pro",
            sizeBytes = 68_200_000L,
            relevantTimestampMs = 0L,
            packageName = "com.demo.forgotten",
            versionName = "1.0.8",
            apkSizeBytes = 24_000_000L,
            dataSizeBytes = 32_200_000L,
            cacheSizeBytes = 12_000_000L,
            installedAtMs = daysAgo(410),
            updatedAtMs = daysAgo(380),
            lastUsedAtMs = 0L,
        ),
    )
}
