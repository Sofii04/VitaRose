package com.example.vitarose.data.remote

import com.example.vitarose.data.remote.meal.MealApiService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** Configura una sola instancia Retrofit para los endpoints públicos de TheMealDB. */
object RetrofitProvider {
    private const val MEAL_BASE_URL = "https://www.themealdb.com/api/json/v1/1/"

    val mealApiService: MealApiService by lazy {
        Retrofit.Builder()
            .baseUrl(MEAL_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MealApiService::class.java)
    }
}
