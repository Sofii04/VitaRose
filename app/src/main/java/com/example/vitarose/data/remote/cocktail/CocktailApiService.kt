package com.example.vitarose.data.remote.cocktail

import retrofit2.http.GET
import retrofit2.http.Query

interface CocktailApiService {
    @GET("search.php")
    suspend fun searchCocktails(@Query("s") name: String): CocktailResponseDto

    @GET("filter.php")
    suspend fun filterByCategory(@Query("c") category: String): CocktailResponseDto

    @GET("lookup.php")
    suspend fun getCocktailById(@Query("i") id: String): CocktailResponseDto
}
