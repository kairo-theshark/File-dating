package dev.kairo.filedating.data.storage

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import dev.kairo.filedating.domain.model.KeepHistorySummary
import dev.kairo.filedating.domain.repository.KeepHistoryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

/**
 * SQLite implementation of KeepHistoryRepository with a 14-day TTL for right-swiped items.
 */
class SqliteKeepHistoryRepository(
    private val dbHelper: KeepDatabaseHelper,
) : KeepHistoryRepository {

    override suspend fun markKept(itemId: String, timestampMs: Long) {
        withContext(Dispatchers.IO) {
            val values = ContentValues().apply {
                put(KeepDatabaseHelper.COL_ITEM_ID, itemId)
                put(KeepDatabaseHelper.COL_KEPT_AT_MS, timestampMs)
            }
            dbHelper.writableDatabase.insertWithOnConflict(
                KeepDatabaseHelper.TABLE_KEPT_ITEMS,
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE,
            )
        }
    }

    override suspend fun unmarkKept(itemId: String) {
        withContext(Dispatchers.IO) {
            dbHelper.writableDatabase.delete(
                KeepDatabaseHelper.TABLE_KEPT_ITEMS,
                "${KeepDatabaseHelper.COL_ITEM_ID} = ?",
                arrayOf(itemId),
            )
        }
    }

    override suspend fun getActiveKeptIds(nowMs: Long): Set<String> {
        return withContext(Dispatchers.IO) {
            val cutoffMs = nowMs - TTL_MS
            val db = dbHelper.writableDatabase
            pruneExpired(db, cutoffMs)

            val result = mutableSetOf<String>()
            db.query(
                KeepDatabaseHelper.TABLE_KEPT_ITEMS,
                arrayOf(KeepDatabaseHelper.COL_ITEM_ID),
                "${KeepDatabaseHelper.COL_KEPT_AT_MS} >= ?",
                arrayOf(cutoffMs.toString()),
                null,
                null,
                null,
            ).use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(KeepDatabaseHelper.COL_ITEM_ID)
                while (cursor.moveToNext()) {
                    result.add(cursor.getString(idIdx))
                }
            }
            result
        }
    }

    override suspend fun getHistorySummary(nowMs: Long): KeepHistorySummary {
        return withContext(Dispatchers.IO) {
            val cutoffMs = nowMs - TTL_MS
            val db = dbHelper.writableDatabase
            pruneExpired(db, cutoffMs)

            db.rawQuery(
                """
                SELECT COUNT(*), MAX(${KeepDatabaseHelper.COL_KEPT_AT_MS})
                FROM ${KeepDatabaseHelper.TABLE_KEPT_ITEMS}
                WHERE ${KeepDatabaseHelper.COL_KEPT_AT_MS} >= ?
                """.trimIndent(),
                arrayOf(cutoffMs.toString()),
            ).use { cursor ->
                if (cursor.moveToFirst()) {
                    val count = cursor.getInt(0)
                    val latestKeptMs = if (cursor.isNull(1)) null else cursor.getLong(1)
                    KeepHistorySummary(
                        activeCount = count,
                        latestExpirationMs = latestKeptMs?.let { it + TTL_MS },
                        retentionDays = RETENTION_DAYS,
                    )
                } else {
                    KeepHistorySummary(retentionDays = RETENTION_DAYS)
                }
            }
        }
    }

    override suspend fun clearAll() {
        withContext(Dispatchers.IO) {
            dbHelper.writableDatabase.delete(KeepDatabaseHelper.TABLE_KEPT_ITEMS, null, null)
        }
    }

    private fun pruneExpired(db: SQLiteDatabase, cutoffMs: Long) {
        db.delete(
            KeepDatabaseHelper.TABLE_KEPT_ITEMS,
            "${KeepDatabaseHelper.COL_KEPT_AT_MS} < ?",
            arrayOf(cutoffMs.toString()),
        )
    }

    private companion object {
        const val RETENTION_DAYS = 14
        val TTL_MS = TimeUnit.DAYS.toMillis(RETENTION_DAYS.toLong())
    }
}
