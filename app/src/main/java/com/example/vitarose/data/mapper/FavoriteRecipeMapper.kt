package com.example.vitarose.data.mapper

import com.example.vitarose.data.local.FavoriteRecipeEntity
import com.example.vitarose.ui.model.RecipeType
import com.example.vitarose.ui.model.RecipeUiModel

private const val INGREDIENT_SEPARATOR = "\u001F"

fun favoriteStorageId(type: RecipeType, remoteId: String): String = "${type.name}:$remoteId"

/** Separa el modelo de almacenamiento del modelo que consume Compose. */
fun RecipeUiModel.toFavoriteEntity() = FavoriteRecipeEntity(
    // La clave compuesta evita colisiones si ambas APIs reutilizan el mismo ID numérico.
    id = favoriteStorageId(type, id),
    name = name,
    category = category,
    type = type.name,
    imageUrl = image.orEmpty(),
    ingredients = ingredients.joinToString(INGREDIENT_SEPARATOR),
    instructions = instructions
)

fun FavoriteRecipeEntity.toUiModel(): RecipeUiModel {
    val recipeType = RecipeType.entries.firstOrNull { it.name == type } ?: RecipeType.FOOD
    val storagePrefix = "${recipeType.name}:"
    return RecipeUiModel(
    id = id.removePrefix(storagePrefix),
    name = name,
    category = category,
    type = recipeType,
    image = imageUrl.ifBlank { null },
    ingredients = ingredients.split(INGREDIENT_SEPARATOR).filter(String::isNotBlank),
    instructions = instructions,
    isFavorite = true
)
}
