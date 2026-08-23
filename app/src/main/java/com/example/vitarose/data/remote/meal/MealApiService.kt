package com.example.vitarose.data.remote.meal

import retrofit2.http.GET
import retrofit2.http.Query

/** Retrofit convierte estas funciones suspend en solicitudes HTTP fuera del hilo de UI. */
interface MealApiService {
    @GET("search.php")
    suspend fun searchMeals(@Query("s") name: String): MealResponseDto

    @GET("filter.php")
    suspend fun filterByCategory(@Query("c") category: String): MealResponseDto

    @GET("lookup.php")
    suspend fun getMealById(@Query("i") id: String): MealResponseDto
}
