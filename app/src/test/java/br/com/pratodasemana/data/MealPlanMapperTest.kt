package br.com.pratodasemana.data

import br.com.pratodasemana.data.local.MealPlanRecord
import br.com.pratodasemana.data.local.MealPlanSerializer
import br.com.pratodasemana.data.local.PlannedMealRecord
import br.com.pratodasemana.data.local.toDomainOrNull
import br.com.pratodasemana.data.local.toRecord
import br.com.pratodasemana.domain.model.PlannedMeal
import br.com.pratodasemana.domain.model.WeekDay
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class MealPlanMapperTest {

    private val meal = PlannedMeal(
        id = "abc",
        recipeId = 3,
        recipeName = "Cookies",
        imageUrl = null,
        day = WeekDay.FRIDAY,
        servings = 2,
        note = null,
    )

    @Test
    fun `refeicao vai e volta do formato salvo sem perder dados`() {
        assertEquals(meal, meal.toRecord().toDomainOrNull())
    }

    @Test
    fun `registro com dia desconhecido e ignorado`() {
        val record = meal.toRecord().copy(day = "HOLIDAY")
        assertNull(record.toDomainOrNull())
    }

    @Test
    fun `serializer grava e le o plano em JSON`() = runTest {
        val original = MealPlanRecord(listOf(meal.toRecord(), PlannedMealRecord("x", 1, "Pizza", day = "MONDAY", servings = 4)))
        val output = ByteArrayOutputStream()

        MealPlanSerializer.writeTo(original, output)
        val restored = MealPlanSerializer.readFrom(ByteArrayInputStream(output.toByteArray()))

        assertEquals(original, restored)
    }
}
