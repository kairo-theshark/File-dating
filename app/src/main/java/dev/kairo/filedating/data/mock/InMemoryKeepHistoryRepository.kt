package dev.kairo.filedating.data.mock

import dev.kairo.filedating.domain.repository.KeepHistoryRepository
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Temporary in-memory keep-history implementation used in Phase 1 before SQLite persistence.
 */
class InMemoryKeepHistoryRepository : KeepHistoryRepository {

    private val keptTimestamps = ConcurrentHashMap<String, Long>()

    override suspend fun markKept(itemId: String, timestampMs: Long) {
        keptTimestamps[itemId] = timestampMs
    }

    override suspend fun unmarkKept(itemId: String) {
        keptTimestamps.remove(itemId)
    }

    override suspend fun getActiveKeptIds(nowMs: Long): Set<String> {
        val cutoff = nowMs - TTL_MS
        return keptTimestamps.entries
            .filter { (_, keptAt) -> keptAt >= cutoff }
            .mapTo(mutableSetOf()) { it.key }
    }

    override suspend fun clearAll() {
        keptTimestamps.clear()
    }

    private companion object {
        val TTL_MS = TimeUnit.DAYS.toMillis(14)
    }
}
