package dev.kairo.filedating.data.storage

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Lightweight SQLiteOpenHelper backing the 14-day keep-history store without Room/KSP.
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
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_KEPT_ITEMS")
        onCreate(db)
    }

    companion object {
        private const val DATABASE_NAME = "file_dating_keep.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_KEPT_ITEMS = "kept_items"
        const val COL_ITEM_ID = "item_id"
        const val COL_KEPT_AT_MS = "kept_at_ms"
    }
}
