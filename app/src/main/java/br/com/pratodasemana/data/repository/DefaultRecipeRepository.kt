package br.com.pratodasemana.data.repository

import br.com.pratodasemana.data.local.RecipeTranslations
import br.com.pratodasemana.data.remote.RecipeApi
import br.com.pratodasemana.data.remote.toDomain
import br.com.pratodasemana.data.remote.toSummary
import br.com.pratodasemana.domain.model.DataError
import br.com.pratodasemana.domain.model.Recipe
import br.com.pratodasemana.domain.model.RecipeSummary
import br.com.pratodasemana.domain.repository.RecipeRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.HttpURLConnection
import java.text.Normalizer
import java.util.Locale

class DefaultRecipeRepository(
    private val api: RecipeApi,
    private val translations: RecipeTranslations,
    private val ioDispatcher: CoroutineDispatcher,
) : RecipeRepository {

    /**
     * Busca pelo nome em português ou pelo nome original, sem diferenciar maiúsculas e acentos
     * ("file" encontra "Filé"). Uma busca vazia devolve todas as receitas.
     */
    override suspend fun searchRecipes(query: String): List<RecipeSummary> = request {
        val translated = translations.all()
        val term = query.normalizedForSearch()
        api.getRecipes().recipes
            .filter { dto ->
                term.isEmpty() ||
                    dto.name.normalizedForSearch().contains(term) ||
                    translated[dto.id]?.name?.normalizedForSearch()?.contains(term) == true
            }
            .map { dto -> dto.toSummary(translated[dto.id]) }
    }

    override suspend fun getRecipe(id: Int): Recipe = request {
        val translated = translations.all()
        api.getRecipe(id).toDomain(translated[id])
    }

    /**
     * Executa a chamada fora da main thread e traduz as falhas técnicas para [DataError].
     * O cancelamento (CancellationException) não é capturado: ele continua subindo normalmente.
     */
    private suspend fun <T> request(block: suspend () -> T): T = withContext(ioDispatcher) {
        try {
            block()
        } catch (_: IOException) {
            throw DataError.NoConnection()
        } catch (exception: HttpException) {
            throw if (exception.code() == HttpURLConnection.HTTP_NOT_FOUND) {
                DataError.NotFound()
            } else {
                DataError.Unexpected()
            }
        } catch (_: SerializationException) {
            throw DataError.Unexpected()
        }
    }
}

private val DIACRITICS = "\\p{Mn}+".toRegex()

/** Deixa o texto em minúsculas e sem acentos, para comparar "Macarrão" com "macarrao". */
internal fun String.normalizedForSearch(): String =
    Normalizer.normalize(trim().lowercase(Locale.ROOT), Normalizer.Form.NFD).replace(DIACRITICS, "")
