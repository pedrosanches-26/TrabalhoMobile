package br.com.pratodasemana.data.local

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.IOException

/** Tradução de uma receita da API, lida do arquivo `assets/receitas_pt.json`. */
@Serializable
data class RecipeTranslationDto(
    val id: Int,
    val name: String,
    val ingredients: List<String> = emptyList(),
    val instructions: List<String> = emptyList(),
)

/**
 * A API DummyJSON só tem receitas em inglês. O app leva junto um arquivo com a tradução em português
 * de cada receita (pelo id) e a camada de dados troca os textos antes de entregar os modelos de domínio.
 *
 * O arquivo é lido uma única vez (na primeira busca) e fica guardado em memória. Se ele estiver
 * faltando ou inválido, o app continua funcionando com os textos originais da API.
 */
class RecipeTranslations(
    private val json: Json,
    private val readFile: () -> String,
) {
    private val mutex = Mutex()
    private var cache: Map<Int, RecipeTranslationDto>? = null

    /** Deve ser chamada fora da main thread, porque lê um arquivo. */
    suspend fun all(): Map<Int, RecipeTranslationDto> = mutex.withLock {
        cache ?: load().also { cache = it }
    }

    private fun load(): Map<Int, RecipeTranslationDto> = try {
        json.decodeFromString(ListSerializer(RecipeTranslationDto.serializer()), readFile())
            .associateBy { it.id }
    } catch (_: SerializationException) {
        emptyMap()
    } catch (_: IOException) {
        emptyMap()
    }
}

/** Nomes em português da origem e da dificuldade (a API só usa estes valores, em inglês). */
object PortugueseLabels {

    private val cuisines = mapOf(
        "American" to "Americana",
        "Asian" to "Asiática",
        "Brazilian" to "Brasileira",
        "Cocktail" to "Coquetel",
        "Greek" to "Grega",
        "Hawaiian" to "Havaiana",
        "Indian" to "Indiana",
        "Italian" to "Italiana",
        "Japanese" to "Japonesa",
        "Korean" to "Coreana",
        "Lebanese" to "Libanesa",
        "Mediterranean" to "Mediterrânea",
        "Mexican" to "Mexicana",
        "Moroccan" to "Marroquina",
        "Pakistani" to "Paquistanesa",
        "Russian" to "Russa",
        "Smoothie" to "Smoothie",
        "Spanish" to "Espanhola",
        "Thai" to "Tailandesa",
        "Turkish" to "Turca",
        "Vietnamese" to "Vietnamita",
    )

    private val difficulties = mapOf(
        "Easy" to "Fácil",
        "Medium" to "Média",
        "Hard" to "Difícil",
    )

    /** Valores desconhecidos continuam como vieram da API. */
    fun cuisine(value: String): String = cuisines[value] ?: value

    fun difficulty(value: String): String = difficulties[value] ?: value
}
