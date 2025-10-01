package com.example.themes.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.OkHttpClient
import okhttp3.Interceptor

object RetrofitClient {

    private const val BASE_URL = "https://api.pexels.com/v1/"

    // 🔹 Replace with your actual Pexels API Key
    private const val API_KEY = "OIOK2lsVq1kEe92ZAXuxfDrEweNxB0rO44E9TUHB9NuiJcS2jLW1Pzbl"

    private val client = OkHttpClient.Builder().addInterceptor { chain: Interceptor.Chain ->
        val request = chain.request().newBuilder()
            .addHeader("Authorization", API_KEY) // Pexels requires header
            .build()
        chain.proceed(request)
    }.build()

    val instance: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}
