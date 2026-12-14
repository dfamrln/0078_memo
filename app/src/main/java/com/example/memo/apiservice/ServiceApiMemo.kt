package com.example.memo.apiservice

import com.example.memo.modeldata.DataCatatan
import com.example.memo.modeldata.DataLabel
import com.example.memo.modeldata.DataLogin
import com.example.memo.modeldata.DataRefresh
import com.example.memo.modeldata.DataUser
import com.example.memo.modeldata.RequestLogin
import com.example.memo.modeldata.RequestRefresh
import com.example.memo.modeldata.RequestRegister
import com.example.memo.modeldata.ResponseData
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * Daftar endpoint REST API Memo (SRS Bab 4.4), relatif terhadap BASE_URL.
 * Jika server membalas status selain 2xx, Retrofit melempar HttpException.
 */
interface ServiceApiMemo {

    @POST("api/auth/register")
    suspend fun register(@Body requestRegister: RequestRegister): ResponseData<DataUser>

    @POST("api/auth/login")
    suspend fun login(@Body requestLogin: RequestLogin): ResponseData<DataLogin>

    @POST("api/auth/logout")
    suspend fun logout(@Body requestRefresh: RequestRefresh): ResponseData<Unit>

    @GET("api/auth/me")
    suspend fun me(): ResponseData<DataUser>

    @GET("api/catatan")
    suspend fun getCatatan(
        @Query("search") search: String? = null,
        @Query("label") labelId: Int? = null,
        @Query("status") status: String? = null
    ): ResponseData<List<DataCatatan>>

    @GET("api/label")
    suspend fun getLabel(@Query("search") search: String? = null): ResponseData<List<DataLabel>>
}

/** Khusus refresh token. Dipanggil sinkron oleh TokenAuthenticator tanpa interceptor token. */
interface ServiceApiRefresh {
    @POST("api/auth/refresh")
    fun refresh(@Body requestRefresh: RequestRefresh): Call<ResponseData<DataRefresh>>
}
