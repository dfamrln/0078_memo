package com.example.memo.repositori

import android.app.Application
import android.content.Context
import com.example.memo.BuildConfig
import com.example.memo.apiservice.AuthInterceptor
import com.example.memo.apiservice.ServiceApiMemo
import com.example.memo.apiservice.ServiceApiRefresh
import com.example.memo.apiservice.TokenAuthenticator
import com.example.memo.local.SesiBuka
import com.example.memo.local.TokenManager
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

interface AppContainer {
    val repositoryAuth: RepositoryAuth
    val repositoryCatatan: RepositoryCatatan
    val repositoryLabel: RepositoryLabel
    val repositoryPin: RepositoryPin
}

class DefaultAppContainer(context: Context) : AppContainer {

    // Alamat backend 0078_API_memo, harus diakhiri "/".
    // - HP fisik : IP laptop di jaringan yang sama (cek dengan ipconfig).
    // - Emulator : "http://10.0.2.2:3000/" (10.0.2.2 = localhost laptop).
    private val baseUrl = "http://192.168.100.2:3000/"

    private val tokenManager = TokenManager(context.applicationContext)

    // Token buka catatan terkunci, hanya di memori (REQ-LOCK-7, REQ-LOCK-8)
    private val sesiBuka = SesiBuka()

    private val logging = HttpLoggingInterceptor().apply {
        // Body berisi password dan token, jadi hanya dicatat pada build debug.
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
    }

    // Batas waktu permintaan 30 detik (SRS Bab 4.4).
    private fun clientDasar(): OkHttpClient.Builder = OkHttpClient.Builder()
        .addInterceptor(logging)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)

    private val serviceApiRefresh: ServiceApiRefresh = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(clientDasar().build())
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ServiceApiRefresh::class.java)

    private val okHttpClient: OkHttpClient = clientDasar()
        .addInterceptor(AuthInterceptor(tokenManager, sesiBuka))
        .authenticator(TokenAuthenticator(tokenManager, serviceApiRefresh))
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val serviceApiMemo: ServiceApiMemo by lazy {
        retrofit.create(ServiceApiMemo::class.java)
    }

    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(serviceApiMemo, tokenManager)
    }

    override val repositoryCatatan: RepositoryCatatan by lazy {
        JaringanRepositoryCatatan(serviceApiMemo)
    }

    override val repositoryLabel: RepositoryLabel by lazy {
        JaringanRepositoryLabel(serviceApiMemo)
    }

    override val repositoryPin: RepositoryPin by lazy {
        JaringanRepositoryPin(serviceApiMemo, sesiBuka)
    }
}

class AplikasiMemo : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
