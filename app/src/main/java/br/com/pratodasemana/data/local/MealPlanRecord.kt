package br.com.pratodasemana.data.local

import kotlinx.serialization.Serializable

/**
 * Formato salvo em disco (arquivo JSON gerenciado pelo DataStore).
 * Fica separado do modelo de domínio para o arquivo poder mudar sem afetar o resto do app.
 */
@Serializable
data class MealPlanRecord(
    val meals: List<PlannedMealRecord> = emptyList(),
)

@Serializable
data class PlannedMealRecord(
    val id: String,
    val recipeId: Int,
    val recipeName: String,
    val imageUrl: String? = null,
    val day: String,
    val servings: Int,
    val note: String? = null,
)
