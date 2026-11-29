package dev.kairo.filedating.data.storage

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Lightweight SQLiteOpenHelper storing 14-day kept items and permanent starred favorites.
 */
class KeepDatabaseHelper(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    DATABASE_NAME,
    null,
    DATABASE_VERSION,
) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_KEPT_ITEMS (
                $COL_ITEM_ID TEXT PRIMARY KEY,
                $COL_KEPT_AT_MS INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        createFavoritesTable(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            createFavoritesTable(db)
        }
    }

    private fun createFavoritesTable(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_FAVORITE_ITEMS (
                $COL_ITEM_ID TEXT PRIMARY KEY,
                $COL_SOURCE_CATEGORY TEXT NOT NULL,
                $COL_STARRED_AT_MS INTEGER NOT NULL
            )
            """.trimIndent(),
        )
    }

    companion object {
        private const val DATABASE_NAME = "file_dating_keep.db"
        private const val DATABASE_VERSION = 2

        const val TABLE_KEPT_ITEMS = "kept_items"
        const val COL_ITEM_ID = "item_id"
        const val COL_KEPT_AT_MS = "kept_at_ms"

        const val TABLE_FAVORITE_ITEMS = "favorite_items"
        const val COL_SOURCE_CATEGORY = "source_category"
        const val COL_STARRED_AT_MS = "starred_at_ms"
    }
}
