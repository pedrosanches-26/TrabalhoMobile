package br.com.pratodasemana.domain.model

/**
 * Receita completa, usada na tela de detalhes.
 * Modelo de domínio: Kotlin puro, sem dependência de Android, de JSON ou de UI.
 * Campos que a API pode não informar são opcionais (`null`) e tratados pela UI.
 */
data class Recipe(
    val id: Int,
    val name: String,
    val imageUrl: String?,
    val cuisine: String?,
    val difficulty: String?,
    val prepTimeMinutes: Int?,
    val cookTimeMinutes: Int?,
    val servings: Int?,
    val rating: Double?,
    val ingredients: List<String>,
    val instructions: List<String>,
) {
    /** Soma dos tempos informados; `null` quando a API não informou nenhum dos dois. */
    val totalTimeMinutes: Int?
        get() = totalTimeOf(prepTimeMinutes, cookTimeMinutes)
}

/** Resumo de uma receita, usado na lista de resultados da busca. */
data class RecipeSummary(
    val id: Int,
    val name: String,
    val imageUrl: String?,
    val cuisine: String?,
    val totalTimeMinutes: Int?,
    val rating: Double?,
)

/** Soma apenas os tempos que existem; se nenhum existir, o total também é desconhecido. */
fun totalTimeOf(prepTimeMinutes: Int?, cookTimeMinutes: Int?): Int? =
    if (prepTimeMinutes == null && cookTimeMinutes == null) {
        null
    } else {
        (prepTimeMinutes ?: 0) + (cookTimeMinutes ?: 0)
    }
