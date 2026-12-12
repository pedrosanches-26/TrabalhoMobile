package br.com.pratodasemana.ui.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.pratodasemana.domain.model.DataError
import br.com.pratodasemana.domain.model.RecipeSummary
import br.com.pratodasemana.domain.repository.RecipeRepository
import br.com.pratodasemana.ui.common.ErrorReason
import br.com.pratodasemana.ui.common.toErrorReason
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecipeListUiState(
    val query: String = "",
    val content: RecipeListContent = RecipeListContent.Loading,
)

/** Os quatro estados possíveis da busca. */
sealed interface RecipeListContent {
    data object Loading : RecipeListContent

    data class Success(val recipes: List<RecipeSummary>) : RecipeListContent

    data class Empty(val query: String) : RecipeListContent

    data class Error(val reason: ErrorReason) : RecipeListContent
}

class RecipeListViewModel(
    private val recipeRepository: RecipeRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecipeListUiState())
    val uiState: StateFlow<RecipeListUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        search(debounce = false)
    }

    fun onQueryChange(query: String) {
        if (query.length > MAX_QUERY_LENGTH) return
        _uiState.update { it.copy(query = query) }
        search(debounce = true)
    }

    fun onRetry() {
        search(debounce = false)
    }

    /**
     * Cancela a busca anterior antes de começar outra: só o resultado da última consulta chega à tela.
     * O `delay` funciona como debounce: enquanto a pessoa digita, as buscas intermediárias são canceladas.
     */
    private fun search(debounce: Boolean) {
        searchJob?.cancel()
        val query = _uiState.value.query.trim()
        searchJob = viewModelScope.launch {
            if (debounce) delay(SEARCH_DEBOUNCE_MILLIS)
            _uiState.update { it.copy(content = RecipeListContent.Loading) }
            val content = try {
                val recipes = recipeRepository.searchRecipes(query)
                if (recipes.isEmpty()) RecipeListContent.Empty(query) else RecipeListContent.Success(recipes)
            } catch (error: DataError) {
                RecipeListContent.Error(error.toErrorReason())
            }
            _uiState.update { it.copy(content = content) }
        }
    }

    companion object {
        const val SEARCH_DEBOUNCE_MILLIS = 400L
        const val MAX_QUERY_LENGTH = 50
    }
}
