package dev.kairo.filedating.data.queue

import dev.kairo.filedating.domain.model.CleanableItem
import dev.kairo.filedating.domain.model.QueueEntry
import dev.kairo.filedating.domain.repository.DeletionQueueRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Thread-safe in-memory queue storing items selected for deletion during the active session.
 */
class InMemoryDeletionQueueRepository : DeletionQueueRepository {

    private val _entries = MutableStateFlow<List<QueueEntry>>(emptyList())
    override val entries: StateFlow<List<QueueEntry>> = _entries.asStateFlow()

    override fun enqueue(item: CleanableItem) {
        _entries.update { current ->
            if (current.any { it.item.id == item.id }) {
                current
            } else {
                current + QueueEntry(item = item, isSelected = true)
            }
        }
    }

    override fun remove(itemId: String) {
        _entries.update { current -> current.filterNot { it.item.id == itemId } }
    }

    override fun removeAll(itemIds: Set<String>) {
        if (itemIds.isEmpty()) return
        _entries.update { current -> current.filterNot { it.item.id in itemIds } }
    }

    override fun toggleSelection(itemId: String) {
        _entries.update { current ->
            current.map { entry ->
                if (entry.item.id == itemId) {
                    entry.copy(isSelected = !entry.isSelected)
                } else {
                    entry
                }
            }
        }
    }

    override fun setAllSelected(selected: Boolean) {
        _entries.update { current ->
            current.map { it.copy(isSelected = selected) }
        }
    }

    override fun contains(itemId: String): Boolean {
        return _entries.value.any { it.item.id == itemId }
    }

    override fun clear() {
        _entries.value = emptyList()
    }
}
