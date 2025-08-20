package com.example.firstapp

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Path

interface PantryApiService {
    @GET("ApiTest/api/Pantry")
    suspend fun getPantryItems(): List<PantryItem>

    @GET("ApiTest/api/Pantry")
    suspend fun getPantryItemsRaw(): ResponseBody

    @DELETE("ApiTest/api/Pantry/{id}")
    suspend fun deletePantryItem(@Path("id") id: Int): Response<ResponseBody>
}
