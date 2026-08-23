package com.example.vitarose.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Fila persistente de Room que representa una comida o un cóctel favorito. */
@Entity(tableName = "favorite_recipes")
data class FavoriteRecipeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val type: String,
    val imageUrl: String,
    val ingredients: String,
    val instructions: String
)
