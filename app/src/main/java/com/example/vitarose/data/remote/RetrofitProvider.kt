package com.example.vitarose.data.remote

import com.example.vitarose.data.remote.meal.MealApiService
import com.example.vitarose.data.remote.cocktail.CocktailApiService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** Configura una sola instancia Retrofit para los endpoints públicos de TheMealDB. */
object RetrofitProvider {
    private const val MEAL_BASE_URL = "https://www.themealdb.com/api/json/v1/1/"
    private const val COCKTAIL_BASE_URL = "https://www.thecocktaildb.com/api/json/v1/1/"

    private fun retrofit(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val mealApiService: MealApiService by lazy { retrofit(MEAL_BASE_URL).create(MealApiService::class.java) }
    val cocktailApiService: CocktailApiService by lazy { retrofit(COCKTAIL_BASE_URL).create(CocktailApiService::class.java) }
}
