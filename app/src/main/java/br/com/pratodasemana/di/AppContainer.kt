package br.com.pratodasemana.di

import android.content.Context
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStoreFile
import br.com.pratodasemana.data.local.MealPlanRecord
import br.com.pratodasemana.data.local.MealPlanSerializer
import br.com.pratodasemana.data.local.RecipeTranslations
import br.com.pratodasemana.data.remote.RecipeApi
import br.com.pratodasemana.data.repository.DataStoreMealPlanRepository
import br.com.pratodasemana.data.repository.DefaultRecipeRepository
import br.com.pratodasemana.domain.repository.MealPlanRepository
import br.com.pratodasemana.domain.repository.RecipeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Injeção de dependências manual: cria cada dependência uma única vez e entrega as interfaces.
 * Não há interceptor de log no OkHttp, então URLs e respostas não vão para o Logcat.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    private val json = Json { ignoreUnknownKeys = true }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val recipeApi: RecipeApi = Retrofit.Builder()
        .baseUrl(RecipeApi.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(RecipeApi::class.java)

    private val mealPlanDataStore = DataStoreFactory.create(
        serializer = MealPlanSerializer,
        corruptionHandler = ReplaceFileCorruptionHandler { MealPlanRecord() },
        produceFile = { appContext.dataStoreFile("meal_plan.json") },
    )

    private val recipeTranslations = RecipeTranslations(json) {
        appContext.assets.open("receitas_pt.json").bufferedReader().use { it.readText() }
    }

    val recipeRepository: RecipeRepository =
        DefaultRecipeRepository(recipeApi, recipeTranslations, Dispatchers.IO)

    val mealPlanRepository: MealPlanRepository = DataStoreMealPlanRepository(mealPlanDataStore)
}
