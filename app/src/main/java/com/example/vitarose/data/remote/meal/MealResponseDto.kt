package com.example.vitarose.data.remote.meal

/** La API responde `meals: null` cuando no encuentra resultados. */
data class MealResponseDto(val meals: List<MealDto>?)
