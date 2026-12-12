package br.com.pratodasemana.ui

import br.com.pratodasemana.domain.model.WeekDay
import br.com.pratodasemana.testing.FakeMealPlanRepository
import br.com.pratodasemana.testing.FakeRecipeRepository
import br.com.pratodasemana.testing.MainDispatcherRule
import br.com.pratodasemana.ui.planform.FieldError
import br.com.pratodasemana.ui.planform.PlanFormViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlanFormViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val mealPlanRepository = FakeMealPlanRepository()

    // Criado só dentro do teste, depois que a regra já trocou o Dispatchers.Main.
    private fun createViewModel() = PlanFormViewModel(
        recipeId = 5,
        recipeRepository = FakeRecipeRepository(),
        mealPlanRepository = mealPlanRepository,
    )

    @Test
    fun `salvar sem escolher o dia mostra erro e nao grava`() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onSave()
        advanceUntilIdle()

        assertEquals(FieldError.REQUIRED, viewModel.uiState.value.errors.day)
        assertFalse(viewModel.uiState.value.isSaved)
        assertTrue(mealPlanRepository.current.isEmpty())
    }

    @Test
    fun `formulario valido grava a refeicao`() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onDaySelected(WeekDay.WEDNESDAY)
        viewModel.onServingsChange("3")
        viewModel.onNoteChange("   ")
        viewModel.onSave()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isSaved)
        val saved = mealPlanRepository.current.single()
        assertEquals(5, saved.recipeId)
        assertEquals(WeekDay.WEDNESDAY, saved.day)
        assertEquals(3, saved.servings)
        assertNull(saved.note)
    }

    @Test
    fun `campo de porcoes ignora letras`() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = createViewModel()
        viewModel.onServingsChange("1a")
        assertEquals("2", viewModel.uiState.value.servingsText)
    }
}
