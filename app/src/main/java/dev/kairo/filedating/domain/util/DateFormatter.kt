package dev.kairo.filedating.domain.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Formats timestamps safely, avoiding 1970 epoch dates when usage stats return 0L.
 */
object DateFormatter {

    private val dateFormat = ThreadLocal.withInitial {
        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("ru"))
    }

    private val shortDateFormat = ThreadLocal.withInitial {
        SimpleDateFormat("dd.MM.yyyy", Locale.forLanguageTag("ru"))
    }

    fun formatDateTime(timestampMs: Long, fallback: String = "Нет данных"): String {
        if (timestampMs <= 0L) return fallback
        return dateFormat.get()?.format(Date(timestampMs)) ?: fallback
    }

    fun formatShortDate(timestampMs: Long, fallback: String = "Нет данных / Давно"): String {
        if (timestampMs <= 0L) return fallback
        return shortDateFormat.get()?.format(Date(timestampMs)) ?: fallback
    }

    fun formatDuration(durationMs: Long): String {
        if (durationMs <= 0L) return "0:00"
        val totalSeconds = durationMs / 1000L
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0L) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%d:%02d", minutes, seconds)
        }
    }
}
