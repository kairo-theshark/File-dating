package dev.kairo.filedating.di

import android.content.Context
import dev.kairo.filedating.data.deleter.AppUninstaller
import dev.kairo.filedating.data.deleter.FileDeleter
import dev.kairo.filedating.data.deleter.MediaTrashDeleter
import dev.kairo.filedating.data.metadata.ExifMetadataReader
import dev.kairo.filedating.data.permissions.PermissionChecker
import dev.kairo.filedating.data.queue.InMemoryDeletionQueueRepository
import dev.kairo.filedating.data.scanner.AppScanner
import dev.kairo.filedating.data.scanner.CompositeCategoryScanner
import dev.kairo.filedating.data.scanner.FileScanner
import dev.kairo.filedating.data.scanner.PhotoScanner
import dev.kairo.filedating.data.scanner.VideoScanner
import dev.kairo.filedating.data.storage.KeepDatabaseHelper
import dev.kairo.filedating.data.storage.SqliteFavoritesRepository
import dev.kairo.filedating.data.storage.SqliteKeepHistoryRepository
import dev.kairo.filedating.domain.repository.CategoryScanner
import dev.kairo.filedating.domain.repository.DeletionQueueRepository
import dev.kairo.filedating.domain.repository.FavoritesRepository
import dev.kairo.filedating.domain.repository.KeepHistoryRepository

/**
 * Manual dependency injection container scoped to the application lifecycle.
 */
class AppContainer(context: Context) {
    val applicationContext: Context = context.applicationContext

    val permissionChecker: PermissionChecker = PermissionChecker(applicationContext)
    val deletionQueueRepository: DeletionQueueRepository = InMemoryDeletionQueueRepository()

    private val keepDbHelper = KeepDatabaseHelper(applicationContext)
    val keepHistoryRepository: KeepHistoryRepository = SqliteKeepHistoryRepository(keepDbHelper)
    val favoritesRepository: FavoritesRepository = SqliteFavoritesRepository(keepDbHelper)

    private val photoScanner = PhotoScanner(applicationContext)
    private val videoScanner = VideoScanner(applicationContext)
    private val fileScanner = FileScanner()
    private val appScanner = AppScanner(applicationContext)

    val categoryScanner: CategoryScanner = CompositeCategoryScanner(
        photoScanner = photoScanner,
        videoScanner = videoScanner,
        fileScanner = fileScanner,
        appScanner = appScanner,
        keepHistoryRepository = keepHistoryRepository,
        favoritesRepository = favoritesRepository,
        deletionQueueRepository = deletionQueueRepository,
        permissionChecker = permissionChecker,
    )

    val exifMetadataReader: ExifMetadataReader = ExifMetadataReader(applicationContext)
    val mediaTrashDeleter: MediaTrashDeleter = MediaTrashDeleter(applicationContext)
    val fileDeleter: FileDeleter = FileDeleter()
    val appUninstaller: AppUninstaller = AppUninstaller(applicationContext)
}
