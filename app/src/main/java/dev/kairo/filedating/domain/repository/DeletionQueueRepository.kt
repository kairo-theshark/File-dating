package dev.kairo.filedating.domain.repository

import dev.kairo.filedating.domain.model.CleanableItem
import dev.kairo.filedating.domain.model.QueueEntry
import kotlinx.coroutines.flow.StateFlow

/**
 * Holds items marked for deletion until the user confirms removal on the queue screen.
 */
interface DeletionQueueRepository {
    val entries: StateFlow<List<QueueEntry>>

    fun enqueue(item: CleanableItem)
    fun remove(itemId: String)
    fun removeAll(itemIds: Set<String>)
    fun toggleSelection(itemId: String)
    fun setAllSelected(selected: Boolean)
    fun contains(itemId: String): Boolean
    fun clear()
}
