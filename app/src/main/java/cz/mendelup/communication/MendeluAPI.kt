package cz.mendelup.communication

import cz.mendelup.model.FacilityListResponse
import cz.mendelup.model.MenuResponse
import cz.mendelup.model.NewsResponse
import cz.mendelup.model.WarningsResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path

interface MendeluAPI {

    @Headers("Content-Type: application/json")
    @GET("food/facilities/")
    suspend fun getFacilities(): Response<FacilityListResponse>

    @Headers("Content-Type: application/json")
    @GET("food/weekly/{id}")
    suspend fun getMenu(@Path("id") id: Int): Response<MenuResponse>

    @Headers("Content-Type: application/json")
    @GET("newsfeed/news/all/")
    suspend fun getNews(): Response<NewsResponse>

    @Headers("Content-Type: application/json")
    @GET("warnings/?activeOnly=true")
    suspend fun getWarnings(): Response<WarningsResponse>
}
