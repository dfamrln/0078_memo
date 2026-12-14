package com.example.memo.data.repository

import com.example.memo.data.local.TokenManager
import com.example.memo.data.remote.ApiResult
import com.example.memo.data.remote.ApiService
import com.example.memo.data.remote.LoginRequest
import com.example.memo.data.remote.RefreshRequest
import com.example.memo.data.remote.RegisterRequest
import com.example.memo.data.remote.UserDto
import com.example.memo.data.remote.safeApiCall

class AuthRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    val sessionExpired = tokenManager.sessionExpired

    suspend fun register(nama: String, email: String, password: String): ApiResult<UserDto> =
        safeApiCall { api.register(RegisterRequest(nama.trim(), email.trim(), password)) }

    /** REQ-AUTH-4: simpan access token dan refresh token setelah login berhasil. */
    suspend fun login(email: String, password: String): ApiResult<UserDto> {
        return when (val result = safeApiCall { api.login(LoginRequest(email.trim(), password)) }) {
            is ApiResult.Success -> {
                val data = result.data ?: return ApiResult.Error("Respons login kosong")
                tokenManager.saveTokens(data.accessToken, data.refreshToken)
                ApiResult.Success(data.user, result.message)
            }
            is ApiResult.Error -> result
        }
    }

    /**
     * REQ-AUTH-9: jika masih ada sesi tersimpan, cek ke server.
     * Access token kedaluwarsa diperbarui otomatis oleh TokenAuthenticator.
     */
    suspend fun hasValidSession(): Boolean {
        tokenManager.load()
        if (tokenManager.refreshToken == null) return false
        return when (val result = safeApiCall { api.me() }) {
            is ApiResult.Success -> true
            // 401 berarti refresh gagal; tanpa kode berarti gangguan jaringan, sesi tetap dipakai
            is ApiResult.Error -> result.code != 401
        }
    }

    /** REQ-AUTH-8: cabut refresh token di server lalu hapus token di perangkat. */
    suspend fun logout() {
        tokenManager.refreshToken?.let { token ->
            safeApiCall { api.logout(RefreshRequest(token)) }
        }
        tokenManager.clear()
    }
}
