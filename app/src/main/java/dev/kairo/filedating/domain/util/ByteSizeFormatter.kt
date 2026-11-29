package dev.kairo.filedating.domain.util

import java.util.Locale

/**
 * Formats byte counts into compact human-readable KB / MB / GB strings.
 */
object ByteSizeFormatter {

    fun format(bytes: Long): String {
        if (bytes <= 0L) return "0 Б"
        val kb = 1024.0
        val mb = kb * 1024.0
        val gb = mb * 1024.0

        return when {
            bytes >= gb -> String.format(Locale.US, "%.2f ГБ", bytes / gb)
            bytes >= mb -> String.format(Locale.US, "%.1f МБ", bytes / mb)
            bytes >= kb -> String.format(Locale.US, "%.0f КБ", bytes / kb)
            else -> "$bytes Б"
        }
    }
}
