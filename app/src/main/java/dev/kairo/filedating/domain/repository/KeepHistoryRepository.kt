package dev.kairo.filedating.domain.repository

import dev.kairo.filedating.domain.model.KeepHistorySummary

/**
 * Persists items swiped right ("Keep") with a 14-day TTL so they stay hidden temporarily.
 */
interface KeepHistoryRepository {
    suspend fun markKept(itemId: String, timestampMs: Long = System.currentTimeMillis())
    suspend fun unmarkKept(itemId: String)
    suspend fun getActiveKeptIds(nowMs: Long = System.currentTimeMillis()): Set<String>
    suspend fun getHistorySummary(nowMs: Long = System.currentTimeMillis()): KeepHistorySummary
    suspend fun clearAll()
}
