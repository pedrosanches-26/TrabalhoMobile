package br.com.pratodasemana.data.repository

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

class DefaultRecipeRepository(
    private val api: RecipeApi,
    private val ioDispatcher: CoroutineDispatcher,
) : RecipeRepository {

    override suspend fun searchRecipes(query: String): List<RecipeSummary> =
        request { api.searchRecipes(query.trim()).recipes.map { it.toSummary() } }

    override suspend fun getRecipe(id: Int): Recipe =
        request { api.getRecipe(id).toDomain() }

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
