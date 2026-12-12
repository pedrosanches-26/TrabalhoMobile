package br.com.pratodasemana.ui

import br.com.pratodasemana.domain.model.DataError
import br.com.pratodasemana.testing.FakeRecipeRepository
import br.com.pratodasemana.testing.MainDispatcherRule
import br.com.pratodasemana.testing.sampleSummary
import br.com.pratodasemana.ui.common.ErrorReason
import br.com.pratodasemana.ui.recipes.RecipeListContent
import br.com.pratodasemana.ui.recipes.RecipeListViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecipeListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeRecipeRepository().apply {
        recipes = listOf(sampleSummary(1, "Pizza"), sampleSummary(2, "Pasta"))
    }

    @Test
    fun `comeca carregando e depois mostra a lista`() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = RecipeListViewModel(repository)
        assertEquals(RecipeListContent.Loading, viewModel.uiState.value.content)

        advanceUntilIdle()

        val content = viewModel.uiState.value.content as RecipeListContent.Success
        assertEquals(2, content.recipes.size)
    }

    @Test
    fun `busca sem resultado mostra estado vazio`() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = RecipeListViewModel(repository)
        viewModel.onQueryChange("sushi")
        advanceUntilIdle()

        assertEquals(RecipeListContent.Empty("sushi"), viewModel.uiState.value.content)
    }

    @Test
    fun `falha de rede mostra erro e tentar novamente recupera`() = runTest(mainDispatcherRule.testDispatcher) {
        repository.error = DataError.NoConnection()
        val viewModel = RecipeListViewModel(repository)
        advanceUntilIdle()
        assertEquals(RecipeListContent.Error(ErrorReason.NO_CONNECTION), viewModel.uiState.value.content)

        repository.error = null
        viewModel.onRetry()
        advanceUntilIdle()
        assertEquals(2, (viewModel.uiState.value.content as RecipeListContent.Success).recipes.size)
    }

    @Test
    fun `digitacao rapida cancela as buscas intermediarias`() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = RecipeListViewModel(repository)
        advanceUntilIdle()
        repository.searchedQueries.clear()

        viewModel.onQueryChange("p")
        advanceTimeBy(100)
        viewModel.onQueryChange("pi")
        advanceTimeBy(100)
        viewModel.onQueryChange("piz")
        advanceUntilIdle()

        assertEquals(listOf("piz"), repository.searchedQueries)
        assertEquals(1, (viewModel.uiState.value.content as RecipeListContent.Success).recipes.size)
    }
}
