package br.com.pratodasemana.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import br.com.pratodasemana.di.AppContainer
import br.com.pratodasemana.ui.detail.RecipeDetailScreen
import br.com.pratodasemana.ui.detail.RecipeDetailViewModel
import br.com.pratodasemana.ui.plan.MealPlanScreen
import br.com.pratodasemana.ui.plan.MealPlanViewModel
import br.com.pratodasemana.ui.planform.PlanFormScreen
import br.com.pratodasemana.ui.planform.PlanFormViewModel
import br.com.pratodasemana.ui.recipes.RecipeListScreen
import br.com.pratodasemana.ui.recipes.RecipeListViewModel

/**
 * Navegação de todo o app (Navigation 3). O back stack é uma lista de rotas controlada aqui:
 * navegar é adicionar uma rota e voltar é remover a última.
 * Cada entrada tem o próprio ViewModelStore, então cada tela ganha o seu ViewModel,
 * que sobrevive à rotação e é descartado quando a tela sai da pilha.
 */
@Composable
fun AppNavigation(container: AppContainer) {
    val backStack = rememberNavBackStack(RecipeListRoute)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<RecipeListRoute> {
                RecipeListScreen(
                    viewModel = viewModel { RecipeListViewModel(container.recipeRepository) },
                    onRecipeClick = { recipeId -> backStack.add(RecipeDetailRoute(recipeId)) },
                    onOpenMealPlan = { backStack.add(MealPlanRoute) },
                )
            }
            entry<RecipeDetailRoute> { route ->
                RecipeDetailScreen(
                    viewModel = viewModel { RecipeDetailViewModel(route.recipeId, container.recipeRepository) },
                    onBack = { backStack.removeLastOrNull() },
                    onPlanRecipe = { backStack.add(PlanFormRoute(route.recipeId)) },
                )
            }
            entry<PlanFormRoute> { route ->
                PlanFormScreen(
                    viewModel = viewModel {
                        PlanFormViewModel(route.recipeId, container.recipeRepository, container.mealPlanRepository)
                    },
                    onBack = { backStack.removeLastOrNull() },
                    onSaved = { backStack.showMealPlanAfterSave() },
                )
            }
            entry<MealPlanRoute> {
                MealPlanScreen(
                    viewModel = viewModel { MealPlanViewModel(container.mealPlanRepository) },
                    onBack = { backStack.removeLastOrNull() },
                    onMealClick = { recipeId -> backStack.add(RecipeDetailRoute(recipeId)) },
                    onBrowseRecipes = { backStack.popUntil { it is RecipeListRoute } },
                )
            }
        },
    )
}

/**
 * Depois de salvar no formulário: se o plano já está na pilha, volta até ele;
 * senão, troca o formulário pelo plano (voltar do plano leva aos detalhes da receita).
 */
private fun NavBackStack<NavKey>.showMealPlanAfterSave() {
    if (any { it is MealPlanRoute }) {
        popUntil { it is MealPlanRoute }
    } else {
        removeLastOrNull()
        add(MealPlanRoute)
    }
}

/** Remove rotas do topo até encontrar a desejada (a primeira tela nunca é removida). */
private fun NavBackStack<NavKey>.popUntil(predicate: (NavKey) -> Boolean) {
    while (size > 1 && !predicate(last())) {
        removeAt(lastIndex)
    }
}
