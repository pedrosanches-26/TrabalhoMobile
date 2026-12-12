package br.com.pratodasemana.domain.repository

import br.com.pratodasemana.domain.model.DataError
import br.com.pratodasemana.domain.model.Recipe
import br.com.pratodasemana.domain.model.RecipeSummary

/** Fonte das receitas. As funções lançam [DataError] em caso de falha. */
interface RecipeRepository {
    /** Busca receitas pelo nome; consulta vazia devolve o catálogo inteiro. */
    suspend fun searchRecipes(query: String): List<RecipeSummary>

    suspend fun getRecipe(id: Int): Recipe
}
