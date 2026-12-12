package br.com.pratodasemana.data

import br.com.pratodasemana.data.local.RecipeTranslationDto
import br.com.pratodasemana.data.remote.RecipeDto
import br.com.pratodasemana.data.remote.RecipeListResponseDto
import br.com.pratodasemana.data.remote.toDomain
import br.com.pratodasemana.data.remote.toSummary
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RecipeMapperTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `JSON incompleto vira modelo com valores opcionais nulos`() {
        val dto = json.decodeFromString(RecipeDto.serializer(), """{"id": 7, "name": "  Soup  ", "extra": true}""")

        val recipe = dto.toDomain()

        assertEquals("Soup", recipe.name)
        assertNull(recipe.cuisine)
        assertNull(recipe.imageUrl)
        assertNull(recipe.totalTimeMinutes)
        assertEquals(emptyList<String>(), recipe.ingredients)
    }

    @Test
    fun `resposta de busca e convertida para resumos`() {
        val body = """
            {"recipes":[{"id":1,"name":"Pizza","image":"https://x/1.webp","cuisine":"Italian",
            "prepTimeMinutes":20,"cookTimeMinutes":15,"rating":4.6}],"total":1,"skip":0,"limit":1}
        """.trimIndent()

        val summary = json.decodeFromString(RecipeListResponseDto.serializer(), body).recipes.single().toSummary()

        assertEquals(35, summary.totalTimeMinutes)
        assertEquals("https://x/1.webp", summary.imageUrl)
        assertEquals(4.6, summary.rating!!, 0.0)
    }

    @Test
    fun `textos vazios e numeros invalidos viram null`() {
        val dto = RecipeDto(
            id = 1,
            name = "Cake",
            cuisine = "   ",
            prepTimeMinutes = -5,
            cookTimeMinutes = 30,
            servings = 0,
            rating = 9.0,
            ingredients = listOf("Flour", " "),
        )

        val recipe = dto.toDomain()

        assertNull(recipe.cuisine)
        assertNull(recipe.prepTimeMinutes)
        assertEquals(30, recipe.totalTimeMinutes)
        assertNull(recipe.servings)
        assertNull(recipe.rating)
        assertEquals(listOf("Flour"), recipe.ingredients)
    }

    @Test
    fun `traducao substitui nome, ingredientes, modo de preparo, origem e dificuldade`() {
        val dto = RecipeDto(
            id = 1,
            name = "Classic Margherita Pizza",
            cuisine = "Italian",
            difficulty = "Easy",
            ingredients = listOf("Pizza dough"),
            instructions = listOf("Bake it."),
        )
        val translation = RecipeTranslationDto(
            id = 1,
            name = "Pizza Margherita Clássica",
            ingredients = listOf("Massa de pizza"),
            instructions = listOf("Asse no forno."),
        )

        val recipe = dto.toDomain(translation)

        assertEquals("Pizza Margherita Clássica", recipe.name)
        assertEquals(listOf("Massa de pizza"), recipe.ingredients)
        assertEquals(listOf("Asse no forno."), recipe.instructions)
        assertEquals("Italiana", recipe.cuisine)
        assertEquals("Fácil", recipe.difficulty)
    }

    @Test
    fun `sem traducao os textos originais sao mantidos`() {
        val dto = RecipeDto(id = 99, name = "New Recipe", cuisine = "Unknown", ingredients = listOf("Rice"))

        val recipe = dto.toDomain(translation = null)

        assertEquals("New Recipe", recipe.name)
        assertEquals("Unknown", recipe.cuisine)
        assertEquals(listOf("Rice"), recipe.ingredients)
    }
}
