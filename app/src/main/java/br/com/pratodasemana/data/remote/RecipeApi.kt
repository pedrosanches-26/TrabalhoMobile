package br.com.pratodasemana.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** Endpoints públicos da DummyJSON (https://dummyjson.com/docs/recipes). Não exigem chave de API. */
interface RecipeApi {

    @GET("recipes/search")
    suspend fun searchRecipes(
        @Query("q") query: String,
        @Query("limit") limit: Int = 0,
        @Query("select") fields: String = SUMMARY_FIELDS,
    ): RecipeSearchResponseDto

    @GET("recipes/{id}")
    suspend fun getRecipe(@Path("id") id: Int): RecipeDto

    companion object {
        const val BASE_URL = "https://dummyjson.com/"

        /** Pede só os campos usados na lista, deixando a resposta menor. */
        private const val SUMMARY_FIELDS = "name,image,cuisine,prepTimeMinutes,cookTimeMinutes,rating"
    }
}
