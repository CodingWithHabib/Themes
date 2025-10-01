package com.example.themes.network

import com.example.themes.model.ApiResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {

    // Fetch curated wallpapers
    @GET("curated")
    fun getWallpapers(
        @Query("page") page: Int,
        @Query("per_page") perPage: Int
    ): Call<ApiResponse>

    // Fetch wallpapers by search query
    @GET("search")
    fun searchWallpapers(
        @Query("query") query: String,
        @Query("page") page: Int,
        @Query("per_page") perPage: Int
    ): Call<ApiResponse>
}
