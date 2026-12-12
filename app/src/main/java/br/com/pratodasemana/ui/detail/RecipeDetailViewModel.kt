package br.com.pratodasemana.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.pratodasemana.domain.model.DataError
import br.com.pratodasemana.domain.model.Recipe
import br.com.pratodasemana.domain.repository.RecipeRepository
import br.com.pratodasemana.ui.common.ErrorReason
import br.com.pratodasemana.ui.common.toErrorReason
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface RecipeDetailUiState {
    data object Loading : RecipeDetailUiState

    data class Success(val recipe: Recipe) : RecipeDetailUiState

    data class Error(val reason: ErrorReason) : RecipeDetailUiState
}

/** Recebe só o id da receita (vindo da rota) e busca os detalhes na API. */
class RecipeDetailViewModel(
    private val recipeId: Int,
    private val recipeRepository: RecipeRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<RecipeDetailUiState>(RecipeDetailUiState.Loading)
    val uiState: StateFlow<RecipeDetailUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    fun onRetry() {
        load()
    }

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = RecipeDetailUiState.Loading
            _uiState.value = try {
                RecipeDetailUiState.Success(recipeRepository.getRecipe(recipeId))
            } catch (error: DataError) {
                RecipeDetailUiState.Error(error.toErrorReason())
            }
        }
    }
}
