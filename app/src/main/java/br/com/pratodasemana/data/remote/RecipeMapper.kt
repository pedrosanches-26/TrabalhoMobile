package br.com.pratodasemana.data.remote

import br.com.pratodasemana.domain.model.Recipe
import br.com.pratodasemana.domain.model.RecipeSummary
import br.com.pratodasemana.domain.model.totalTimeOf

/** Converte os DTOs da API para os modelos de domínio, limpando textos vazios. */
fun RecipeDto.toDomain(): Recipe = Recipe(
    id = id,
    name = name.trim(),
    imageUrl = imageUrl.orNullIfBlank(),
    cuisine = cuisine.orNullIfBlank(),
    difficulty = difficulty.orNullIfBlank(),
    prepTimeMinutes = prepTimeMinutes?.takeIf { it >= 0 },
    cookTimeMinutes = cookTimeMinutes?.takeIf { it >= 0 },
    servings = servings?.takeIf { it > 0 },
    rating = rating?.takeIf { it in 0.0..5.0 },
    ingredients = ingredients.map { it.trim() }.filter { it.isNotEmpty() },
    instructions = instructions.map { it.trim() }.filter { it.isNotEmpty() },
)

fun RecipeDto.toSummary(): RecipeSummary = RecipeSummary(
    id = id,
    name = name.trim(),
    imageUrl = imageUrl.orNullIfBlank(),
    cuisine = cuisine.orNullIfBlank(),
    totalTimeMinutes = totalTimeOf(
        prepTimeMinutes?.takeIf { it >= 0 },
        cookTimeMinutes?.takeIf { it >= 0 },
    ),
    rating = rating?.takeIf { it in 0.0..5.0 },
)

private fun String?.orNullIfBlank(): String? = this?.trim()?.takeIf { it.isNotEmpty() }
