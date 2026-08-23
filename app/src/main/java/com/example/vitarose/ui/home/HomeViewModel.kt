package com.example.vitarose.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.vitarose.data.repository.CocktailConnectionException
import com.example.vitarose.data.repository.CocktailRepository
import com.example.vitarose.data.repository.EmptyCocktailResultException
import com.example.vitarose.data.repository.EmptyMealResultException
import com.example.vitarose.data.repository.MealConnectionException
import com.example.vitarose.data.repository.MealRepository
import com.example.vitarose.ui.model.RecipeUiModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.CancellationException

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

sealed interface CocktailUiState {
    data object Loading : CocktailUiState
    data class Success(val cocktails: List<RecipeUiModel>) : CocktailUiState
    data class Error(val message: String) : CocktailUiState
}

sealed interface CocktailDetailUiState {
    data object Idle : CocktailDetailUiState
    data object Loading : CocktailDetailUiState
    data class Success(val cocktail: RecipeUiModel) : CocktailDetailUiState
    data class Error(val message: String) : CocktailDetailUiState
}

/** Coordina las dos fuentes remotas sin exponer Retrofit a Compose. */
class HomeViewModel(
    private val mealRepository: MealRepository,
    private val cocktailRepository: CocktailRepository
) : ViewModel() {
    private val _mealState = MutableStateFlow<MealUiState>(MealUiState.Loading)
    val mealState: StateFlow<MealUiState> = _mealState.asStateFlow()
    private val _mealDetailState = MutableStateFlow<MealDetailUiState>(MealDetailUiState.Idle)
    val mealDetailState: StateFlow<MealDetailUiState> = _mealDetailState.asStateFlow()
    private val _selectedMealCategory = MutableStateFlow(DEFAULT_MEAL_CATEGORY)
    val selectedMealCategory: StateFlow<String> = _selectedMealCategory.asStateFlow()

    private val _cocktailState = MutableStateFlow<CocktailUiState>(CocktailUiState.Loading)
    val cocktailState: StateFlow<CocktailUiState> = _cocktailState.asStateFlow()
    private val _cocktailDetailState = MutableStateFlow<CocktailDetailUiState>(CocktailDetailUiState.Idle)
    val cocktailDetailState: StateFlow<CocktailDetailUiState> = _cocktailDetailState.asStateFlow()
    private val _selectedCocktailCategory = MutableStateFlow(DEFAULT_COCKTAIL_CATEGORY)
    val selectedCocktailCategory: StateFlow<String> = _selectedCocktailCategory.asStateFlow()

    private var lastMealSearch: String? = null
    private var lastCocktailSearch: String? = null
    private var mealListJob: Job? = null
    private var cocktailListJob: Job? = null
    private var mealDetailJob: Job? = null
    private var cocktailDetailJob: Job? = null

    init {
        selectMealCategory(DEFAULT_MEAL_CATEGORY)
        selectCocktailCategory(DEFAULT_COCKTAIL_CATEGORY)
    }

    fun searchMeals(query: String) {
        val value = query.trim()
        if (value.isEmpty()) selectMealCategory(DEFAULT_MEAL_CATEGORY) else {
            lastMealSearch = value
            loadMeals { mealRepository.searchMeals(value) }
        }
    }

    fun selectMealCategory(category: String) {
        _selectedMealCategory.value = category
        lastMealSearch = null
        loadMeals { mealRepository.filterByCategory(category) }
    }

    fun retryMeals() {
        lastMealSearch?.let(::searchMeals) ?: selectMealCategory(_selectedMealCategory.value)
    }

    fun searchCocktails(query: String) {
        val value = query.trim()
        if (value.isEmpty()) selectCocktailCategory(DEFAULT_COCKTAIL_CATEGORY) else {
            lastCocktailSearch = value
            loadCocktails { cocktailRepository.searchCocktails(value) }
        }
    }

    fun selectCocktailCategory(category: String) {
        _selectedCocktailCategory.value = category
        lastCocktailSearch = null
        loadCocktails { cocktailRepository.filterByCategory(category) }
    }

    fun retryCocktails() {
        lastCocktailSearch?.let(::searchCocktails) ?: selectCocktailCategory(_selectedCocktailCategory.value)
    }

    fun loadMealDetail(id: String) {
        _mealDetailState.value = MealDetailUiState.Loading
        mealDetailJob?.cancel()
        mealDetailJob = viewModelScope.launch {
            _mealDetailState.value = try {
                MealDetailUiState.Success(mealRepository.getMealById(id))
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                MealDetailUiState.Error(error.toFriendlyMessage())
            }
        }
    }

    fun loadCocktailDetail(id: String) {
        _cocktailDetailState.value = CocktailDetailUiState.Loading
        cocktailDetailJob?.cancel()
        cocktailDetailJob = viewModelScope.launch {
            _cocktailDetailState.value = try {
                CocktailDetailUiState.Success(cocktailRepository.getCocktailById(id))
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                CocktailDetailUiState.Error(error.toFriendlyMessage())
            }
        }
    }

    private fun loadMeals(request: suspend () -> List<RecipeUiModel>) {
        mealListJob?.cancel()
        mealListJob = viewModelScope.launch {
            _mealState.value = MealUiState.Loading
            _mealState.value = try { MealUiState.Success(request()) }
            catch (error: CancellationException) { throw error }
            catch (error: Exception) { MealUiState.Error(error.toFriendlyMessage()) }
        }
    }

    private fun loadCocktails(request: suspend () -> List<RecipeUiModel>) {
        cocktailListJob?.cancel()
        cocktailListJob = viewModelScope.launch {
            _cocktailState.value = CocktailUiState.Loading
            _cocktailState.value = try { CocktailUiState.Success(request()) }
            catch (error: CancellationException) { throw error }
            catch (error: Exception) { CocktailUiState.Error(error.toFriendlyMessage()) }
        }
    }

    private fun Exception.toFriendlyMessage(): String = when (this) {
        is EmptyMealResultException, is EmptyCocktailResultException -> "No encontramos resultados para esta selección."
        is MealConnectionException, is CocktailConnectionException -> "No pudimos cargar las recetas. Verifica tu conexión e inténtalo nuevamente."
        else -> "Ocurrió un error inesperado. Inténtalo nuevamente."
    }

    class Factory(
        private val mealRepository: MealRepository,
        private val cocktailRepository: CocktailRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(HomeViewModel::class.java))
            return HomeViewModel(mealRepository, cocktailRepository) as T
        }
    }

    companion object {
        const val DEFAULT_MEAL_CATEGORY = "Seafood"
        const val DEFAULT_COCKTAIL_CATEGORY = "Cocktail"
    }
}
