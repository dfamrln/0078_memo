package com.example.memo.apiservice

import com.example.memo.modeldata.DataCatatan
import com.example.memo.modeldata.DataId
import com.example.memo.modeldata.DataItemChecklist
import com.example.memo.modeldata.DetailCatatan
import com.example.memo.modeldata.RequestCatatan
import com.example.memo.modeldata.RequestItemChecklist
import com.example.memo.modeldata.RequestUbahItem
import com.example.memo.modeldata.RequestLabel
import com.example.memo.modeldata.RequestStatus
import com.example.memo.modeldata.DataLabel
import com.example.memo.modeldata.DataLogin
import com.example.memo.modeldata.DataStatusPin
import com.example.memo.modeldata.DataUnlock
import com.example.memo.modeldata.DataRefresh
import com.example.memo.modeldata.DataUser
import com.example.memo.modeldata.RequestLogin
import com.example.memo.modeldata.RequestPin
import com.example.memo.modeldata.RequestResetPin
import com.example.memo.modeldata.RequestVerifikasiPin
import com.example.memo.modeldata.RequestRefresh
import com.example.memo.modeldata.RequestRegister
import com.example.memo.modeldata.ResponseData
import com.google.gson.JsonElement
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Daftar endpoint REST API Memo (SRS Bab 4.4), relatif terhadap baseUrl di ContainerApp.
 * Jika server membalas status selain 2xx, Retrofit melempar HttpException.
 */
interface ServiceApiMemo {

    @POST("api/auth/register")
    suspend fun register(@Body requestRegister: RequestRegister): ResponseData<DataUser>

    @POST("api/auth/login")
    suspend fun login(@Body requestLogin: RequestLogin): ResponseData<DataLogin>

    @POST("api/auth/logout")
    suspend fun logout(@Body requestRefresh: RequestRefresh): ResponseData<JsonElement>

    @GET("api/auth/me")
    suspend fun me(): ResponseData<DataUser>

    @GET("api/catatan")
    suspend fun getCatatan(
        @Query("search") search: String? = null,
        @Query("label") labelId: Int? = null,
        @Query("status") status: String? = null
    ): ResponseData<List<DataCatatan>>

    @GET("api/catatan/{id}")
    suspend fun getSatuCatatan(@Path("id") id: Int): ResponseData<DetailCatatan>

    @POST("api/catatan")
    suspend fun postCatatan(@Body requestCatatan: RequestCatatan): ResponseData<DataId>

    @PUT("api/catatan/{id}")
    suspend fun editSatuCatatan(
        @Path("id") id: Int,
        @Body requestCatatan: RequestCatatan
    ): ResponseData<DataId>

    @PATCH("api/catatan/{id}/status")
    suspend fun ubahStatusCatatan(
        @Path("id") id: Int,
        @Body requestStatus: RequestStatus
    ): ResponseData<JsonElement>

    @DELETE("api/catatan/{id}")
    suspend fun hapusSatuCatatan(@Path("id") id: Int): ResponseData<JsonElement>

    // ===== Item checklist (REQ-CHK) =====

    @GET("api/catatan/{id}/checklist")
    suspend fun getChecklist(
        @Path("id") idCatatan: Int,
        @Query("search") search: String? = null
    ): ResponseData<List<DataItemChecklist>>

    @POST("api/catatan/{id}/checklist")
    suspend fun postItemChecklist(
        @Path("id") idCatatan: Int,
        @Body requestItem: RequestItemChecklist
    ): ResponseData<DataItemChecklist>

    @PUT("api/checklist/{id}")
    suspend fun editItemChecklist(
        @Path("id") id: Int,
        @Body requestUbahItem: RequestUbahItem
    ): ResponseData<DataItemChecklist>

    @DELETE("api/checklist/{id}")
    suspend fun hapusItemChecklist(@Path("id") id: Int): ResponseData<JsonElement>

    // ===== PIN kunci catatan (REQ-LOCK) =====

    @POST("api/pin")
    suspend fun simpanPin(@Body requestPin: RequestPin): ResponseData<DataStatusPin>

    @POST("api/pin/verify")
    suspend fun verifikasiPin(@Body requestVerifikasiPin: RequestVerifikasiPin): ResponseData<DataUnlock>

    @POST("api/pin/reset")
    suspend fun resetPin(@Body requestResetPin: RequestResetPin): ResponseData<DataStatusPin>

    @GET("api/label")
    suspend fun getLabel(@Query("search") search: String? = null): ResponseData<List<DataLabel>>

    @POST("api/label")
    suspend fun postLabel(@Body requestLabel: RequestLabel): ResponseData<DataLabel>

    @PUT("api/label/{id}")
    suspend fun editSatuLabel(
        @Path("id") id: Int,
        @Body requestLabel: RequestLabel
    ): ResponseData<DataLabel>

    @DELETE("api/label/{id}")
    suspend fun hapusSatuLabel(@Path("id") id: Int): ResponseData<JsonElement>
}

/** Khusus refresh token. Dipanggil sinkron oleh TokenAuthenticator tanpa interceptor token. */
interface ServiceApiRefresh {
    @POST("api/auth/refresh")
    fun refresh(@Body requestRefresh: RequestRefresh): Call<ResponseData<DataRefresh>>
}
