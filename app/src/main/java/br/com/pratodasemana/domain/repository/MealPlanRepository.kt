package br.com.pratodasemana.domain.repository

import br.com.pratodasemana.domain.model.PlannedMeal
import kotlinx.coroutines.flow.Flow

/** Plano semanal salvo no aparelho. O [Flow] emite de novo a cada alteração. */
interface MealPlanRepository {
    val plannedMeals: Flow<List<PlannedMeal>>

    suspend fun addMeal(meal: PlannedMeal)

    suspend fun removeMeal(id: String)
}
