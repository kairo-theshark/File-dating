package dev.kairo.filedating

import dev.kairo.filedating.data.queue.InMemoryDeletionQueueRepository
import dev.kairo.filedating.domain.model.CleanableItem
import dev.kairo.filedating.domain.util.ByteSizeFormatter
import dev.kairo.filedating.domain.util.DateFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FormatterAndQueueTest {

    @Test
    fun dateFormatter_zeroTimestamp_returnsFallbackInsteadOfEpoch() {
        assertEquals("Нет данных / Давно", DateFormatter.formatShortDate(0L))
        assertEquals("Нет данных", DateFormatter.formatDateTime(0L))
        assertEquals("0:00", DateFormatter.formatDuration(0L))
    }

    @Test
    fun byteSizeFormatter_formatsUnitsCorrectly() {
        assertEquals("0 Б", ByteSizeFormatter.format(0L))
        assertEquals("512 Б", ByteSizeFormatter.format(512L))
        assertEquals("10 КБ", ByteSizeFormatter.format(10L * 1024L))
        assertEquals("5.5 МБ", ByteSizeFormatter.format((5.5 * 1024.0 * 1024.0).toLong()))
    }

    @Test
    fun deletionQueue_togglesSelectionAndDeduplicates() {
        val repo = InMemoryDeletionQueueRepository()
        val file = CleanableItem.FileItem(
            id = "file_1",
            displayName = "archive.zip",
            sizeBytes = 10_000_000L,
            relevantTimestampMs = 1_700_000_000_000L,
            absolutePath = "/storage/emulated/0/Download/archive.zip",
            extension = "zip",
            parentFolder = "Download",
        )

        repo.enqueue(file)
        repo.enqueue(file)
        assertEquals(1, repo.entries.value.size)
        assertTrue(repo.entries.value.first().isSelected)

        repo.toggleSelection(file.id)
        assertFalse(repo.entries.value.first().isSelected)

        repo.removeAll(setOf(file.id))
        assertTrue(repo.entries.value.isEmpty())
    }
}
