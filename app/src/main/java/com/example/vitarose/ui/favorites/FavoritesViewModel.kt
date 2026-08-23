package com.example.vitarose.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.vitarose.data.repository.FavoritesRepository
import com.example.vitarose.ui.model.RecipeType
import com.example.vitarose.ui.model.RecipeUiModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class FavoritesFilter { ALL, MEALS, COCKTAILS }

/** Convierte el Flow reactivo de Room en estado filtrado y observable por Compose. */
class FavoritesViewModel(private val repository: FavoritesRepository) : ViewModel() {
    private val filter = MutableStateFlow(FavoritesFilter.ALL)

    val allFavorites: StateFlow<List<RecipeUiModel>> = repository.favorites.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val favorites: StateFlow<List<RecipeUiModel>> = combine(repository.favorites, filter) { recipes, selected ->
        recipes.filter { recipe ->
            when (selected) {
                FavoritesFilter.ALL -> true
                FavoritesFilter.MEALS -> recipe.type == RecipeType.FOOD
                FavoritesFilter.COCKTAILS -> recipe.type == RecipeType.COCKTAIL
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val selectedFilter: StateFlow<FavoritesFilter> = filter

    fun setFilter(value: FavoritesFilter) { filter.value = value }
    fun toggle(recipe: RecipeUiModel) = viewModelScope.launch { repository.toggle(recipe) }
    fun remove(recipe: RecipeUiModel) = viewModelScope.launch { repository.remove(recipe) }

    class Factory(private val repository: FavoritesRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(FavoritesViewModel::class.java))
            return FavoritesViewModel(repository) as T
        }
    }
}
