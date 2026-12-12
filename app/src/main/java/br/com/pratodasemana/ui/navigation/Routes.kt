package br.com.pratodasemana.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Rotas do Navigation 3. São @Serializable para a pilha de navegação ser salva e restaurada
 * (rotação, processo recriado). Entre as telas passa só o id da receita, nunca o objeto inteiro.
 */
@Serializable
data object RecipeListRoute : NavKey

@Serializable
data class RecipeDetailRoute(val recipeId: Int) : NavKey

@Serializable
data class PlanFormRoute(val recipeId: Int) : NavKey

@Serializable
data object MealPlanRoute : NavKey
