package com.example.vitarose.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/**
 * DAO que define las operaciones SQLite permitidas para favoritos.
 * Room vuelve a emitir sus Flow automáticamente cuando cambia la tabla observada.
 */
@Dao
interface FavoriteRecipeDao {
    @Query("SELECT * FROM favorite_recipes ORDER BY name")
    fun observeAll(): Flow<List<FavoriteRecipeEntity>>

    @Query("SELECT * FROM favorite_recipes WHERE (id = :storageId OR id = :legacyId) AND type = :type LIMIT 1")
    suspend fun findByIdentity(storageId: String, legacyId: String, type: String): FavoriteRecipeEntity?

    @Upsert
    suspend fun upsert(recipe: FavoriteRecipeEntity)

    @Delete
    suspend fun delete(recipe: FavoriteRecipeEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_recipes WHERE (id = :storageId OR id = :legacyId) AND type = :type)")
    fun observeIsFavorite(storageId: String, legacyId: String, type: String): Flow<Boolean>
}
