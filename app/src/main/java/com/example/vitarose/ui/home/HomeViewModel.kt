package com.example.vitarose.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.vitarose.data.repository.EmptyMealResultException
import com.example.vitarose.data.repository.MealRepository
import com.example.vitarose.data.repository.MealConnectionException
import com.example.vitarose.ui.model.RecipeUiModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface MealUiState {
    data object Loading : MealUiState
    data class Success(val meals: List<RecipeUiModel>) : MealUiState
    data class Error(val message: String) : MealUiState
}

sealed interface MealDetailUiState {
    data object Idle : MealDetailUiState
    data object Loading : MealDetailUiState
    data class Success(val meal: RecipeUiModel) : MealDetailUiState
    data class Error(val message: String) : MealDetailUiState
}

/** Expone Loading/Success/Error como StateFlow y ejecuta llamadas mediante el Repository. */
class HomeViewModel(private val repository: MealRepository) : ViewModel() {
    private val _mealState = MutableStateFlow<MealUiState>(MealUiState.Loading)
    val mealState: StateFlow<MealUiState> = _mealState.asStateFlow()

    private val _detailState = MutableStateFlow<MealDetailUiState>(MealDetailUiState.Idle)
    val detailState: StateFlow<MealDetailUiState> = _detailState.asStateFlow()

    private val _selectedCategory = MutableStateFlow(DEFAULT_CATEGORY)
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()
    private var lastSearch: String? = null

    init { selectCategory(DEFAULT_CATEGORY) }

    fun searchMeals(query: String) {
        val normalized = query.trim()
        if (normalized.isEmpty()) selectCategory(DEFAULT_CATEGORY)
        else {
            lastSearch = normalized
            loadMeals { repository.searchMeals(normalized) }
        }
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
        lastSearch = null
        loadMeals { repository.filterByCategory(category) }
    }

    fun retry() {
        lastSearch?.let(::searchMeals) ?: selectCategory(_selectedCategory.value)
    }

    fun loadMealDetail(id: String) {
        viewModelScope.launch {
            _detailState.value = MealDetailUiState.Loading
            _detailState.value = try {
                MealDetailUiState.Success(repository.getMealById(id))
            } catch (error: Exception) {
                MealDetailUiState.Error(error.toFriendlyMessage())
            }
        }
    }

    private fun loadMeals(request: suspend () -> List<RecipeUiModel>) {
        viewModelScope.launch {
            _mealState.value = MealUiState.Loading
            _mealState.value = try {
                MealUiState.Success(request())
            } catch (error: Exception) {
                MealUiState.Error(error.toFriendlyMessage())
            }
        }
    }

    private fun Exception.toFriendlyMessage(): String = when (this) {
        is EmptyMealResultException -> "No encontramos recetas para esta selección."
        is MealConnectionException -> "No pudimos cargar las recetas. Verifica tu conexión e inténtalo nuevamente."
        else -> "Ocurrió un error inesperado. Inténtalo nuevamente."
    }

    class Factory(private val repository: MealRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(HomeViewModel::class.java))
            return HomeViewModel(repository) as T
        }
    }

    companion object { const val DEFAULT_CATEGORY = "Seafood" }
}
