package com.example.vitarose.data.repository

import androidx.room.withTransaction
import com.example.vitarose.data.local.FavoriteRecipeDao
import com.example.vitarose.data.local.VitaRoseDatabase
import com.example.vitarose.data.mapper.toFavoriteEntity
import com.example.vitarose.data.mapper.toUiModel
import com.example.vitarose.ui.model.RecipeUiModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Media entre los ViewModels y Room; ningún ViewModel conoce el DAO. */
class FavoritesRepository(
    private val database: VitaRoseDatabase,
    private val dao: FavoriteRecipeDao = database.favoriteRecipeDao()
) {
    val favorites: Flow<List<RecipeUiModel>> = dao.observeAll().map { entities ->
        entities.map { it.toUiModel() }
    }

    fun observeIsFavorite(id: String): Flow<Boolean> = dao.observeIsFavorite(id)

    suspend fun toggle(recipe: RecipeUiModel) = database.withTransaction {
        val stored = dao.findById(recipe.id)
        if (stored == null) dao.upsert(recipe.toFavoriteEntity()) else dao.delete(stored)
    }

    suspend fun remove(recipe: RecipeUiModel) {
        dao.findById(recipe.id)?.let { dao.delete(it) }
    }
}
