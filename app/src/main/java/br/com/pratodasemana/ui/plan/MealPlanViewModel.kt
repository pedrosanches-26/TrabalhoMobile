package br.com.pratodasemana.ui.plan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.pratodasemana.domain.model.PlannedMeal
import br.com.pratodasemana.domain.model.WeekDay
import br.com.pratodasemana.domain.repository.MealPlanRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException

data class DayGroup(val day: WeekDay, val meals: List<PlannedMeal>)

sealed interface MealPlanUiState {
    data object Loading : MealPlanUiState

    data object Empty : MealPlanUiState

    data class Content(val groups: List<DayGroup>, val totalMeals: Int) : MealPlanUiState

    data object Error : MealPlanUiState
}

class MealPlanViewModel(
    private val mealPlanRepository: MealPlanRepository,
) : ViewModel() {

    private val reloadRequests = MutableStateFlow(0)

    /** Observa o plano salvo: qualquer alteração no DataStore atualiza a tela sozinha. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<MealPlanUiState> = reloadRequests
        .flatMapLatest {
            mealPlanRepository.plannedMeals
                .map { meals -> meals.toUiState() }
                .onStart { emit(MealPlanUiState.Loading) }
                .catch { error ->
                    if (error is IOException) emit(MealPlanUiState.Error) else throw error
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = MealPlanUiState.Loading,
        )

    fun onRetry() {
        reloadRequests.value += 1
    }

    fun onRemove(meal: PlannedMeal) {
        viewModelScope.launch { mealPlanRepository.removeMeal(meal.id) }
    }

    /** Desfazer: grava de novo a refeição removida (mesmo id). */
    fun onUndoRemove(meal: PlannedMeal) {
        viewModelScope.launch { mealPlanRepository.addMeal(meal) }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

/** Agrupa por dia, na ordem de segunda a domingo; dias sem refeição não aparecem. */
fun List<PlannedMeal>.toUiState(): MealPlanUiState {
    if (isEmpty()) return MealPlanUiState.Empty
    val byDay = groupBy { it.day }
    val groups = WeekDay.entries.mapNotNull { day -> byDay[day]?.let { DayGroup(day, it) } }
    return MealPlanUiState.Content(groups = groups, totalMeals = size)
}
