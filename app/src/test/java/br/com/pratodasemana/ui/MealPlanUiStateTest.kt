package br.com.pratodasemana.ui

import br.com.pratodasemana.domain.model.PlannedMeal
import br.com.pratodasemana.domain.model.WeekDay
import br.com.pratodasemana.ui.plan.MealPlanUiState
import br.com.pratodasemana.ui.plan.toUiState
import org.junit.Assert.assertEquals
import org.junit.Test

class MealPlanUiStateTest {

    private fun meal(id: String, day: WeekDay) = PlannedMeal(id, 1, "Pizza", null, day, 2, null)

    @Test
    fun `lista vazia vira estado vazio`() {
        assertEquals(MealPlanUiState.Empty, emptyList<PlannedMeal>().toUiState())
    }

    @Test
    fun `refeicoes sao agrupadas na ordem dos dias da semana`() {
        val state = listOf(meal("a", WeekDay.FRIDAY), meal("b", WeekDay.MONDAY), meal("c", WeekDay.FRIDAY))
            .toUiState() as MealPlanUiState.Content

        assertEquals(listOf(WeekDay.MONDAY, WeekDay.FRIDAY), state.groups.map { it.day })
        assertEquals(listOf("a", "c"), state.groups[1].meals.map { it.id })
        assertEquals(3, state.totalMeals)
    }
}
