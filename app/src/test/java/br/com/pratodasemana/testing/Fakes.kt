package br.com.pratodasemana.testing

import br.com.pratodasemana.domain.model.DataError
import br.com.pratodasemana.domain.model.PlannedMeal
import br.com.pratodasemana.domain.model.Recipe
import br.com.pratodasemana.domain.model.RecipeSummary
import br.com.pratodasemana.domain.repository.MealPlanRepository
import br.com.pratodasemana.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeRecipeRepository : RecipeRepository {
    var recipes: List<RecipeSummary> = emptyList()
    var recipe: Recipe = sampleRecipe()
    var error: DataError? = null
    val searchedQueries = mutableListOf<String>()

    override suspend fun searchRecipes(query: String): List<RecipeSummary> {
        searchedQueries += query
        error?.let { throw it }
        return recipes.filter { it.name.contains(query, ignoreCase = true) }
    }

    override suspend fun getRecipe(id: Int): Recipe {
        error?.let { throw it }
        return recipe.copy(id = id)
    }
}

class FakeMealPlanRepository : MealPlanRepository {
    private val meals = MutableStateFlow<List<PlannedMeal>>(emptyList())
    override val plannedMeals: Flow<List<PlannedMeal>> = meals
    val current: List<PlannedMeal> get() = meals.value

    override suspend fun addMeal(meal: PlannedMeal) {
        meals.update { it + meal }
    }

    override suspend fun removeMeal(id: String) {
        meals.update { list -> list.filterNot { it.id == id } }
    }
}

fun sampleSummary(id: Int, name: String) = RecipeSummary(
    id = id,
    name = name,
    imageUrl = null,
    cuisine = null,
    totalTimeMinutes = null,
    rating = null,
)

fun sampleRecipe() = Recipe(
    id = 1,
    name = "Classic Margherita Pizza",
    imageUrl = "https://example.com/pizza.webp",
    cuisine = "Italian",
    difficulty = "Easy",
    prepTimeMinutes = 20,
    cookTimeMinutes = 15,
    servings = 4,
    rating = 4.6,
    ingredients = listOf("Pizza dough", "Tomato sauce"),
    instructions = listOf("Preheat the oven.", "Bake."),
)
