package com.example.themes.repository

import com.example.themes.model.ApiResponse
import com.example.themes.network.ApiService
import com.example.themes.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class WallpaperRepository {

    private val apiService: ApiService by lazy {
        RetrofitClient.instance.create(ApiService::class.java)
    }

    fun getWallpapers(
        page: Int,
        perPage: Int,
        onSuccess: (ApiResponse) -> Unit,
        onError: (String) -> Unit
    ) {
        val call = apiService.getWallpapers(page, perPage)
        call.enqueue(object : Callback<ApiResponse> {
            override fun onResponse(call: Call<ApiResponse>, response: Response<ApiResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    onSuccess(response.body()!!)
                } else {
                    onError("Error: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                onError(t.message ?: "Unknown error")
            }
        })
    }
}
