package br.com.pratodasemana.ui.planform

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.pratodasemana.domain.model.DataError
import br.com.pratodasemana.domain.model.PlannedMeal
import br.com.pratodasemana.domain.model.WeekDay
import br.com.pratodasemana.domain.repository.MealPlanRepository
import br.com.pratodasemana.domain.repository.RecipeRepository
import br.com.pratodasemana.ui.common.ErrorReason
import br.com.pratodasemana.ui.common.toErrorReason
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.util.UUID

/** Receita sendo agendada: precisa ser carregada antes de mostrar o formulário. */
sealed interface PlanFormRecipe {
    data object Loading : PlanFormRecipe

    data class Loaded(val name: String, val imageUrl: String?) : PlanFormRecipe

    data class Error(val reason: ErrorReason) : PlanFormRecipe
}

data class PlanFormUiState(
    val recipe: PlanFormRecipe = PlanFormRecipe.Loading,
    val day: WeekDay? = null,
    val servingsText: String = DEFAULT_SERVINGS,
    val note: String = "",
    val errors: PlanFormErrors = PlanFormErrors(),
    val isSaving: Boolean = false,
    val saveFailed: Boolean = false,
    val isSaved: Boolean = false,
) {
    companion object {
        const val DEFAULT_SERVINGS = "2"
    }
}

class PlanFormViewModel(
    private val recipeId: Int,
    private val recipeRepository: RecipeRepository,
    private val mealPlanRepository: MealPlanRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlanFormUiState())
    val uiState: StateFlow<PlanFormUiState> = _uiState.asStateFlow()

    /** Depois da primeira tentativa de salvar, os erros passam a ser atualizados enquanto a pessoa corrige. */
    private var showErrors = false
    private var loadJob: Job? = null

    init {
        loadRecipe()
    }

    fun onRetry() {
        loadRecipe()
    }

    fun onDaySelected(day: WeekDay) {
        _uiState.update { it.copy(day = day) }
        revalidate()
    }

    fun onServingsChange(text: String) {
        // Aceita só dígitos e no máximo 2 caracteres (a regra de 1 a 20 fica no validador).
        if (text.length > 2 || text.any { !it.isDigit() }) return
        _uiState.update { it.copy(servingsText = text) }
        revalidate()
    }

    fun onNoteChange(text: String) {
        if (text.length > PlanFormValidator.MAX_NOTE_LENGTH + NOTE_OVERFLOW_MARGIN) return
        _uiState.update { it.copy(note = text) }
        revalidate()
    }

    fun onSave() {
        val state = _uiState.value
        val recipe = state.recipe as? PlanFormRecipe.Loaded ?: return
        if (state.isSaving) return

        val errors = PlanFormValidator.validate(state.day, state.servingsText, state.note)
        showErrors = true
        if (errors.hasErrors || state.day == null) {
            _uiState.update { it.copy(errors = errors) }
            return
        }

        val meal = PlannedMeal(
            id = UUID.randomUUID().toString(),
            recipeId = recipeId,
            recipeName = recipe.name,
            imageUrl = recipe.imageUrl,
            day = state.day,
            servings = state.servingsText.trim().toInt(),
            note = state.note.trim().takeIf { it.isNotEmpty() },
        )
        _uiState.update { it.copy(errors = errors, isSaving = true, saveFailed = false) }
        viewModelScope.launch {
            try {
                mealPlanRepository.addMeal(meal)
                _uiState.update { it.copy(isSaving = false, isSaved = true) }
            } catch (_: IOException) {
                _uiState.update { it.copy(isSaving = false, saveFailed = true) }
            }
        }
    }

    fun onSaveFailureShown() {
        _uiState.update { it.copy(saveFailed = false) }
    }

    private fun revalidate() {
        if (!showErrors) return
        val state = _uiState.value
        _uiState.update { it.copy(errors = PlanFormValidator.validate(state.day, state.servingsText, state.note)) }
    }

    private fun loadRecipe() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(recipe = PlanFormRecipe.Loading) }
            val recipe = try {
                val loaded = recipeRepository.getRecipe(recipeId)
                PlanFormRecipe.Loaded(name = loaded.name, imageUrl = loaded.imageUrl)
            } catch (error: DataError) {
                PlanFormRecipe.Error(error.toErrorReason())
            }
            _uiState.update { it.copy(recipe = recipe) }
        }
    }

    private companion object {
        /** Deixa digitar um pouco além do limite para o erro "texto muito longo" aparecer. */
        const val NOTE_OVERFLOW_MARGIN = 10
    }
}
