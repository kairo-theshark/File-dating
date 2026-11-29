package dev.kairo.filedating.domain.model

/**
 * Summarizes the active 14-day keep-history state and its latest expiration timestamp.
 */
data class KeepHistorySummary(
    val activeCount: Int = 0,
    val latestExpirationMs: Long? = null,
    val retentionDays: Int = 14,
)
