package com.example.tappay.data.network

import com.example.tappay.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    @Volatile var token: String? = null
    private val authInterceptor = Interceptor { chain ->
        val request = chain.request().newBuilder().apply { token?.takeIf { it.isNotBlank() }?.let { header("Authorization", "Bearer $it") } }.build()
        chain.proceed(request)
    }
    private val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
    private val client = OkHttpClient.Builder().addInterceptor(authInterceptor).addInterceptor(logging).build()
    val api: TapPayApi = Retrofit.Builder().baseUrl(BuildConfig.API_BASE_URL).client(client).addConverterFactory(GsonConverterFactory.create()).build().create(TapPayApi::class.java)
}
