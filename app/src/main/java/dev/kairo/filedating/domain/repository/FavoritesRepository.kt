package dev.kairo.filedating.domain.repository

import dev.kairo.filedating.domain.model.CategoryType
import dev.kairo.filedating.domain.model.CleanableItem

/**
 * Persists starred ("Favorites") items permanently without expiration or history reset.
 */
interface FavoritesRepository {
    suspend fun addFavorite(item: CleanableItem, timestampMs: Long = System.currentTimeMillis())
    suspend fun removeFavorite(itemId: String)
    suspend fun getFavoriteIds(): Set<String>
    suspend fun getFavoritesByCategory(): Map<CategoryType, Set<String>>
    suspend fun getFavoriteCount(): Int
}
