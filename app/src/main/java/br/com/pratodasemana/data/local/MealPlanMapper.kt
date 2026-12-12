package br.com.pratodasemana.data.local

import br.com.pratodasemana.domain.model.PlannedMeal
import br.com.pratodasemana.domain.model.WeekDay

fun PlannedMeal.toRecord(): PlannedMealRecord = PlannedMealRecord(
    id = id,
    recipeId = recipeId,
    recipeName = recipeName,
    imageUrl = imageUrl,
    day = day.name,
    servings = servings,
    note = note,
)

/** Devolve `null` para registros com dia desconhecido, que são ignorados em vez de derrubar o app. */
fun PlannedMealRecord.toDomainOrNull(): PlannedMeal? {
    val weekDay = WeekDay.entries.firstOrNull { it.name == day } ?: return null
    return PlannedMeal(
        id = id,
        recipeId = recipeId,
        recipeName = recipeName,
        imageUrl = imageUrl,
        day = weekDay,
        servings = servings,
        note = note,
    )
}
