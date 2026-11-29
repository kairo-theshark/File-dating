package dev.kairo.filedating.di

import android.content.Context
import dev.kairo.filedating.data.mock.InMemoryKeepHistoryRepository
import dev.kairo.filedating.data.mock.MockCategoryScanner
import dev.kairo.filedating.data.queue.InMemoryDeletionQueueRepository
import dev.kairo.filedating.domain.repository.CategoryScanner
import dev.kairo.filedating.domain.repository.DeletionQueueRepository
import dev.kairo.filedating.domain.repository.KeepHistoryRepository

/**
 * Manual dependency injection container scoped to the application lifecycle.
 */
class AppContainer(context: Context) {
    val applicationContext: Context = context.applicationContext

    val deletionQueueRepository: DeletionQueueRepository = InMemoryDeletionQueueRepository()
    val keepHistoryRepository: KeepHistoryRepository = InMemoryKeepHistoryRepository()
    val categoryScanner: CategoryScanner = MockCategoryScanner(
        keepHistoryRepository = keepHistoryRepository,
        deletionQueueRepository = deletionQueueRepository,
    )
}
