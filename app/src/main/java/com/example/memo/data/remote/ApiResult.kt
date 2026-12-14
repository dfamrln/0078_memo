package com.example.memo.data.remote

import com.google.gson.JsonParser
import retrofit2.Response
import java.io.IOException

/** Hasil pemanggilan API yang sudah diterjemahkan untuk ViewModel. */
sealed class ApiResult<out T> {
    data class Success<T>(val data: T?, val message: String) : ApiResult<T>()
    data class Error(
        val message: String,
        val code: Int? = null,
        val fieldErrors: Map<String, String> = emptyMap()
    ) : ApiResult<Nothing>()
}

suspend fun <T> safeApiCall(call: suspend () -> Response<ApiResponse<T>>): ApiResult<T> {
    return try {
        val response = call()
        val body = response.body()
        if (response.isSuccessful && body != null && body.success) {
            ApiResult.Success(body.data, body.message.orEmpty())
        } else {
            parseError(response)
        }
    } catch (e: IOException) {
        ApiResult.Error("Tidak dapat terhubung ke server. Periksa koneksi internet lalu coba lagi.")
    } catch (e: Exception) {
        ApiResult.Error("Terjadi kesalahan: ${e.message}")
    }
}

private fun <T> parseError(response: Response<ApiResponse<T>>): ApiResult.Error {
    val code = response.code()
    return try {
        val json = JsonParser.parseString(response.errorBody()?.string().orEmpty()).asJsonObject
        val message = json.get("message")?.takeIf { !it.isJsonNull }?.asString ?: "Terjadi kesalahan ($code)"
        val data = json.get("data")
        val fields = if (data != null && data.isJsonObject) {
            data.asJsonObject.entrySet()
                .filter { it.value.isJsonPrimitive }
                .associate { it.key to it.value.asString }
        } else emptyMap()
        ApiResult.Error(message, code, fields)
    } catch (e: Exception) {
        ApiResult.Error("Terjadi kesalahan ($code)", code)
    }
}
