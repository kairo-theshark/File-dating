package dev.kairo.filedating.data.storage

import android.content.ContentValues
import android.database.DatabaseUtils
import android.database.sqlite.SQLiteDatabase
import dev.kairo.filedating.domain.model.CategoryType
import dev.kairo.filedating.domain.model.CleanableItem
import dev.kairo.filedating.domain.repository.FavoritesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * SQLite implementation of FavoritesRepository. Records have no TTL and survive keep-history resets.
 */
class SqliteFavoritesRepository(
    private val dbHelper: KeepDatabaseHelper,
) : FavoritesRepository {

    override suspend fun addFavorite(item: CleanableItem, timestampMs: Long) {
        withContext(Dispatchers.IO) {
            val values = ContentValues().apply {
                put(KeepDatabaseHelper.COL_ITEM_ID, item.id)
                put(KeepDatabaseHelper.COL_SOURCE_CATEGORY, item.category.name)
                put(KeepDatabaseHelper.COL_STARRED_AT_MS, timestampMs)
            }
            dbHelper.writableDatabase.insertWithOnConflict(
                KeepDatabaseHelper.TABLE_FAVORITE_ITEMS,
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE,
            )
        }
    }

    override suspend fun removeFavorite(itemId: String) {
        withContext(Dispatchers.IO) {
            dbHelper.writableDatabase.delete(
                KeepDatabaseHelper.TABLE_FAVORITE_ITEMS,
                "${KeepDatabaseHelper.COL_ITEM_ID} = ?",
                arrayOf(itemId),
            )
        }
    }

    override suspend fun getFavoriteIds(): Set<String> {
        return withContext(Dispatchers.IO) {
            val result = mutableSetOf<String>()
            dbHelper.readableDatabase.query(
                KeepDatabaseHelper.TABLE_FAVORITE_ITEMS,
                arrayOf(KeepDatabaseHelper.COL_ITEM_ID),
                null,
                null,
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

    override suspend fun getFavoritesByCategory(): Map<CategoryType, Set<String>> {
        return withContext(Dispatchers.IO) {
            val result = mutableMapOf<CategoryType, MutableSet<String>>()
            dbHelper.readableDatabase.query(
                KeepDatabaseHelper.TABLE_FAVORITE_ITEMS,
                arrayOf(KeepDatabaseHelper.COL_ITEM_ID, KeepDatabaseHelper.COL_SOURCE_CATEGORY),
                null,
                null,
                null,
                null,
                null,
            ).use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(KeepDatabaseHelper.COL_ITEM_ID)
                val catIdx = cursor.getColumnIndexOrThrow(KeepDatabaseHelper.COL_SOURCE_CATEGORY)
                while (cursor.moveToNext()) {
                    val id = cursor.getString(idIdx)
                    val category = runCatching {
                        CategoryType.valueOf(cursor.getString(catIdx))
                    }.getOrNull() ?: continue
                    if (category != CategoryType.FAVORITES) {
                        result.getOrPut(category) { mutableSetOf() }.add(id)
                    }
                }
            }
            result
        }
    }

    override suspend fun getFavoriteCount(): Int {
        return withContext(Dispatchers.IO) {
            DatabaseUtils.queryNumEntries(
                dbHelper.readableDatabase,
                KeepDatabaseHelper.TABLE_FAVORITE_ITEMS,
            ).toInt()
        }
    }
}
