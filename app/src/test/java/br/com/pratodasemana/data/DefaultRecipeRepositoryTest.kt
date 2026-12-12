package br.com.pratodasemana.data

import br.com.pratodasemana.data.local.RecipeTranslations
import br.com.pratodasemana.data.remote.RecipeApi
import br.com.pratodasemana.data.remote.RecipeDto
import br.com.pratodasemana.data.remote.RecipeListResponseDto
import br.com.pratodasemana.data.repository.DefaultRecipeRepository
import br.com.pratodasemana.domain.model.DataError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class DefaultRecipeRepositoryTest {

    private val recipes = listOf(
        RecipeDto(id = 1, name = "Classic Margherita Pizza", cuisine = "Italian"),
        RecipeDto(id = 2, name = "Chicken Alfredo Pasta", cuisine = "Italian"),
        RecipeDto(id = 3, name = "Beef Stew"),
    )

    private val translationsJson = """
        [
          {"id": 1, "name": "Pizza Margherita Clássica"},
          {"id": 2, "name": "Macarrão Alfredo com Frango"}
        ]
    """.trimIndent()

    private class FakeApi(private val recipes: List<RecipeDto>, private val fail: Boolean = false) : RecipeApi {
        override suspend fun getRecipes(limit: Int, fields: String): RecipeListResponseDto {
            if (fail) throw IOException("sem internet")
            return RecipeListResponseDto(recipes)
        }

        override suspend fun getRecipe(id: Int): RecipeDto = recipes.first { it.id == id }
    }

    private fun repository(api: RecipeApi = FakeApi(recipes), translations: String = translationsJson) =
        DefaultRecipeRepository(
            api = api,
            translations = RecipeTranslations(Json { ignoreUnknownKeys = true }) { translations },
            ioDispatcher = Dispatchers.Unconfined,
        )

    @Test
    fun `busca em portugues ignora maiusculas e acentos`() = runTest {
        val result = repository().searchRecipes("MACARRAO")

        assertEquals(listOf("Macarrão Alfredo com Frango"), result.map { it.name })
        assertEquals("Italiana", result.single().cuisine)
    }

    @Test
    fun `busca tambem encontra pelo nome original e vazia devolve tudo`() = runTest {
        assertEquals(listOf(1), repository().searchRecipes("margherita").map { it.id })
        assertEquals(listOf(1, 2, 3), repository().searchRecipes("  ").map { it.id })
    }

    @Test
    fun `receita sem traducao e arquivo invalido mantem o texto da API`() = runTest {
        assertEquals("Beef Stew", repository().searchRecipes("stew").single().name)
        assertEquals("Classic Margherita Pizza", repository(translations = "isso não é JSON").getRecipe(1).name)
    }

    @Test
    fun `falha de rede vira erro de conexao`() = runTest {
        val error = runCatching { repository(api = FakeApi(recipes, fail = true)).searchRecipes("pizza") }.exceptionOrNull()

        assertTrue(error is DataError.NoConnection)
    }
}
