package com.example.memo.apiservice

import com.example.memo.local.TokenManager
import com.example.memo.modeldata.RequestRefresh
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

/**
 * REQ-AUTH-7: jika server menjawab 401, panggil endpoint refresh satu kali lalu ulangi permintaan.
 * Jika refresh gagal, token dihapus sehingga SesiViewModel memindahkan aplikasi ke Login.
 */
class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val serviceApiRefresh: ServiceApiRefresh
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val request = response.request
        if (AuthInterceptor.isPublik(request.url.encodedPath)) return null
        if (response.priorResponse != null) return null // sudah pernah diulang satu kali

        synchronized(this) {
            val tokenTerkirim = request.header("Authorization")?.removePrefix("Bearer ")
            val tokenSekarang = tokenManager.accessToken
            // Token sudah diperbarui oleh request lain: cukup ulangi dengan token baru
            if (tokenSekarang != null && tokenSekarang != tokenTerkirim) {
                return request.denganToken(tokenSekarang)
            }

            val refreshToken = tokenManager.refreshToken ?: return hapusSesi()
            val tokenBaru = try {
                val hasil = serviceApiRefresh.refresh(RequestRefresh(refreshToken)).execute()
                hasil.body()?.takeIf { hasil.isSuccessful && it.success }?.data?.accessToken
            } catch (e: Exception) {
                return null // gangguan jaringan: sesi tidak dihapus
            }
            if (tokenBaru == null) return hapusSesi()

            runBlocking { tokenManager.simpanAccessToken(tokenBaru) }
            return request.denganToken(tokenBaru)
        }
    }

    private fun hapusSesi(): Request? {
        runBlocking { tokenManager.hapusSesi() }
        return null
    }

    private fun Request.denganToken(token: String): Request =
        newBuilder().header("Authorization", "Bearer $token").build()
}
