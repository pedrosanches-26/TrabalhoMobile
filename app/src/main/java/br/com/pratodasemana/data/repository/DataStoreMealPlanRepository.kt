package br.com.pratodasemana.data.repository

import androidx.datastore.core.DataStore
import br.com.pratodasemana.data.local.MealPlanRecord
import br.com.pratodasemana.data.local.toDomainOrNull
import br.com.pratodasemana.data.local.toRecord
import br.com.pratodasemana.domain.model.PlannedMeal
import br.com.pratodasemana.domain.repository.MealPlanRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DataStoreMealPlanRepository(
    private val dataStore: DataStore<MealPlanRecord>,
) : MealPlanRepository {

    override val plannedMeals: Flow<List<PlannedMeal>> =
        dataStore.data.map { record -> record.meals.mapNotNull { it.toDomainOrNull() } }

    override suspend fun addMeal(meal: PlannedMeal) {
        dataStore.updateData { record -> record.copy(meals = record.meals + meal.toRecord()) }
    }

    override suspend fun removeMeal(id: String) {
        dataStore.updateData { record -> record.copy(meals = record.meals.filterNot { it.id == id }) }
    }
}
