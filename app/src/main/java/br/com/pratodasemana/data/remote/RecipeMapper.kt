package br.com.pratodasemana.data.remote

import br.com.pratodasemana.data.local.PortugueseLabels
import br.com.pratodasemana.data.local.RecipeTranslationDto
import br.com.pratodasemana.domain.model.Recipe
import br.com.pratodasemana.domain.model.RecipeSummary
import br.com.pratodasemana.domain.model.totalTimeOf

/**
 * Converte os DTOs da API para os modelos de domínio, limpando textos vazios.
 * Quando existe [translation], os textos em português substituem os originais em inglês.
 */
fun RecipeDto.toDomain(translation: RecipeTranslationDto? = null): Recipe = Recipe(
    id = id,
    name = translatedName(translation),
    imageUrl = imageUrl.orNullIfBlank(),
    cuisine = cuisine.orNullIfBlank()?.let(PortugueseLabels::cuisine),
    difficulty = difficulty.orNullIfBlank()?.let(PortugueseLabels::difficulty),
    prepTimeMinutes = prepTimeMinutes?.takeIf { it >= 0 },
    cookTimeMinutes = cookTimeMinutes?.takeIf { it >= 0 },
    servings = servings?.takeIf { it > 0 },
    rating = rating?.takeIf { it in 0.0..5.0 },
    ingredients = translation?.ingredients.orIfEmpty(ingredients).cleaned(),
    instructions = translation?.instructions.orIfEmpty(instructions).cleaned(),
)

fun RecipeDto.toSummary(translation: RecipeTranslationDto? = null): RecipeSummary = RecipeSummary(
    id = id,
    name = translatedName(translation),
    imageUrl = imageUrl.orNullIfBlank(),
    cuisine = cuisine.orNullIfBlank()?.let(PortugueseLabels::cuisine),
    totalTimeMinutes = totalTimeOf(
        prepTimeMinutes?.takeIf { it >= 0 },
        cookTimeMinutes?.takeIf { it >= 0 },
    ),
    rating = rating?.takeIf { it in 0.0..5.0 },
)

private fun RecipeDto.translatedName(translation: RecipeTranslationDto?): String =
    translation?.name.orNullIfBlank() ?: name.trim()

private fun List<String>?.orIfEmpty(fallback: List<String>): List<String> =
    if (this.isNullOrEmpty()) fallback else this

private fun List<String>.cleaned(): List<String> = map { it.trim() }.filter { it.isNotEmpty() }

private fun String?.orNullIfBlank(): String? = this?.trim()?.takeIf { it.isNotEmpty() }
