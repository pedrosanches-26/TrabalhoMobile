package br.com.pratodasemana.data

import br.com.pratodasemana.data.local.RecipeTranslationDto
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Confere o arquivo de traduções que vai dentro do app. */
class TranslationsFileTest {

    @Test
    fun `arquivo tem as 50 receitas da API, sem textos vazios`() {
        val file = File("src/main/assets/receitas_pt.json")
        val translations = Json.decodeFromString(ListSerializer(RecipeTranslationDto.serializer()), file.readText())

        assertEquals((1..50).toList(), translations.map { it.id })
        translations.forEach { recipe ->
            assertTrue("receita ${recipe.id}", recipe.name.isNotBlank())
            assertTrue("receita ${recipe.id}", recipe.ingredients.isNotEmpty() && recipe.instructions.isNotEmpty())
            assertTrue("receita ${recipe.id}", (recipe.ingredients + recipe.instructions).none { it.isBlank() })
        }
    }
}
