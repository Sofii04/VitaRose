package com.example.vitarose.data.repository

import com.example.vitarose.data.mapper.toUiModel
import com.example.vitarose.data.remote.meal.MealApiService
import com.example.vitarose.ui.model.RecipeUiModel
import java.io.IOException
import retrofit2.HttpException

class EmptyMealResultException : Exception()
class MealConnectionException : Exception()

/** Mantiene Retrofit fuera del ViewModel y entrega modelos listos para la capa de UI. */
class MealRepository(private val api: MealApiService) {
    suspend fun searchMeals(name: String): List<RecipeUiModel> = request {
        api.searchMeals(name).meals.toUiModels()
    }

    suspend fun filterByCategory(category: String): List<RecipeUiModel> = request {
        api.filterByCategory(category).meals.toUiModels()
    }

    suspend fun getMealById(id: String): RecipeUiModel = request {
        api.getMealById(id).meals?.firstNotNullOfOrNull { it.toUiModel() }
            ?: throw EmptyMealResultException()
    }

    private fun List<com.example.vitarose.data.remote.meal.MealDto>?.toUiModels(): List<RecipeUiModel> =
        this?.mapNotNull { it.toUiModel() }?.takeIf(List<RecipeUiModel>::isNotEmpty)
            ?: throw EmptyMealResultException()

    private suspend fun <T> request(block: suspend () -> T): T = try {
        block()
    } catch (error: Exception) {
        if (error is IOException || error is HttpException) throw MealConnectionException()
        throw error
    }
}
