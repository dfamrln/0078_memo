package com.example.memo.data.remote

import com.example.memo.data.local.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

/**
 * REQ-AUTH-7: jika server menjawab 401, panggil endpoint refresh satu kali lalu ulangi permintaan.
 * Jika refresh gagal, token dihapus dan aplikasi diarahkan ke halaman Login.
 */
class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val refreshApi: RefreshApi
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val request = response.request
        if (AuthInterceptor.isPublic(request.url.encodedPath)) return null
        if (response.priorResponse != null) return null // sudah pernah dicoba ulang

        synchronized(this) {
            val sentToken = request.header("Authorization")?.removePrefix("Bearer ")
            val currentToken = tokenManager.accessToken
            // Token sudah diperbarui oleh permintaan lain: cukup ulangi dengan token baru
            if (currentToken != null && currentToken != sentToken) {
                return request.withToken(currentToken)
            }

            val refreshToken = tokenManager.refreshToken ?: return expire()
            val newToken = try {
                val result = refreshApi.refresh(RefreshRequest(refreshToken)).execute()
                result.body()?.takeIf { result.isSuccessful && it.success }?.data?.accessToken
            } catch (e: Exception) {
                return null // gangguan jaringan: jangan hapus sesi
            }
            if (newToken == null) return expire()

            runBlocking { tokenManager.saveAccessToken(newToken) }
            return request.withToken(newToken)
        }
    }

    private fun expire(): Request? {
        runBlocking { tokenManager.clear() }
        tokenManager.notifySessionExpired()
        return null
    }

    private fun Request.withToken(token: String): Request =
        newBuilder().header("Authorization", "Bearer $token").build()
}
