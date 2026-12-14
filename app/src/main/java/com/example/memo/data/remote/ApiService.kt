package com.example.memo.data.remote

import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/** Endpoint REST API sesuai SRS Bab 4.4. */
interface ApiService {

    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<UserDto>>

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<LoginData>>

    @POST("api/auth/logout")
    suspend fun logout(@Body body: RefreshRequest): Response<ApiResponse<Unit>>

    @GET("api/auth/me")
    suspend fun me(): Response<ApiResponse<UserDto>>

    @GET("api/catatan")
    suspend fun getCatatan(
        @Query("search") search: String? = null,
        @Query("label") labelId: Int? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<CatatanItemDto>>>

    @GET("api/label")
    suspend fun getLabel(@Query("search") search: String? = null): Response<ApiResponse<List<LabelDto>>>
}

/** Dipakai TokenAuthenticator secara sinkron, tanpa interceptor token. */
interface RefreshApi {
    @POST("api/auth/refresh")
    fun refresh(@Body body: RefreshRequest): Call<ApiResponse<RefreshData>>
}
