package com.example.memo.di

import android.content.Context
import com.example.memo.BuildConfig
import com.example.memo.data.local.TokenManager
import com.example.memo.data.remote.ApiService
import com.example.memo.data.remote.AuthInterceptor
import com.example.memo.data.remote.RefreshApi
import com.example.memo.data.remote.TokenAuthenticator
import com.example.memo.data.repository.AuthRepository
import com.example.memo.data.repository.CatatanRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Penyedia dependensi sederhana untuk seluruh aplikasi (dibuat sekali di MemoApplication). */
class AppContainer(context: Context) {

    val tokenManager = TokenManager(context.applicationContext)

    private val logging = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
    }

    // Batas waktu permintaan 30 detik (SRS Bab 4.4)
    private fun baseClient() = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(logging)

    private val refreshApi: RefreshApi = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(baseClient().build())
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(RefreshApi::class.java)

    private val okHttpClient = baseClient()
        .addInterceptor(AuthInterceptor(tokenManager))
        .authenticator(TokenAuthenticator(tokenManager, refreshApi))
        .build()

    val apiService: ApiService = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)

    val authRepository = AuthRepository(apiService, tokenManager)
    val catatanRepository = CatatanRepository(apiService)
}
