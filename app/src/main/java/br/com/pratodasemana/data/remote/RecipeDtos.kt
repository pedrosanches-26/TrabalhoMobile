package br.com.pratodasemana.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Formato do JSON da API DummyJSON (desserializado com kotlinx.serialization).
 * Tudo que a API pode omitir tem valor padrão, para o JSON incompleto não quebrar o app.
 */
@Serializable
data class RecipeSearchResponseDto(
    val recipes: List<RecipeDto> = emptyList(),
)

@Serializable
data class RecipeDto(
    val id: Int,
    val name: String,
    val ingredients: List<String> = emptyList(),
    val instructions: List<String> = emptyList(),
    val prepTimeMinutes: Int? = null,
    val cookTimeMinutes: Int? = null,
    val servings: Int? = null,
    val difficulty: String? = null,
    val cuisine: String? = null,
    @SerialName("image") val imageUrl: String? = null,
    val rating: Double? = null,
)
