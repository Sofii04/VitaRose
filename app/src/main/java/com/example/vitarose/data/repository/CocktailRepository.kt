package com.example.vitarose.data.repository

import com.example.vitarose.data.mapper.toUiModel
import com.example.vitarose.data.remote.cocktail.CocktailApiService
import com.example.vitarose.data.remote.cocktail.CocktailDto
import com.example.vitarose.ui.model.RecipeUiModel
import java.io.IOException
import retrofit2.HttpException

class EmptyCocktailResultException : Exception()
class CocktailConnectionException : Exception()

/** Traduce respuestas y errores de CocktailDB antes de entregarlos al ViewModel. */
class CocktailRepository(private val api: CocktailApiService) {
    suspend fun searchCocktails(name: String): List<RecipeUiModel> = request {
        api.searchCocktails(name).drinks.toUiModels()
    }

    suspend fun filterByCategory(category: String): List<RecipeUiModel> = request {
        api.filterByCategory(category).drinks.toUiModels()
    }

    suspend fun getCocktailById(id: String): RecipeUiModel = request {
        api.getCocktailById(id).drinks?.firstNotNullOfOrNull { it.toUiModel() }
            ?: throw EmptyCocktailResultException()
    }

    private fun List<CocktailDto>?.toUiModels(): List<RecipeUiModel> =
        this?.mapNotNull { it.toUiModel() }?.takeIf(List<RecipeUiModel>::isNotEmpty)
            ?: throw EmptyCocktailResultException()

    private suspend fun <T> request(block: suspend () -> T): T = try {
        block()
    } catch (error: Exception) {
        if (error is IOException || error is HttpException) throw CocktailConnectionException()
        throw error
    }
}
