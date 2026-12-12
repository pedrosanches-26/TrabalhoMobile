package br.com.pratodasemana.domain.model

/** Dias da semana do plano, na ordem em que aparecem na tela. */
enum class WeekDay {
    MONDAY,
    TUESDAY,
    WEDNESDAY,
    THURSDAY,
    FRIDAY,
    SATURDAY,
    SUNDAY,
}

/** Uma receita agendada em um dia da semana. A observação é opcional. */
data class PlannedMeal(
    val id: String,
    val recipeId: Int,
    val recipeName: String,
    val imageUrl: String?,
    val day: WeekDay,
    val servings: Int,
    val note: String?,
)
