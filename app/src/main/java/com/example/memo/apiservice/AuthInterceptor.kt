package com.example.memo.apiservice

import com.example.memo.local.SesiBuka
import com.example.memo.local.TokenManager
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Menambahkan header "Authorization: Bearer <access token>" jika sudah login (REQ-AUTH-6),
 * dan "X-Unlock-Token" jika PIN sudah diverifikasi untuk membuka catatan terkunci (REQ-LOCK-7).
 */
class AuthInterceptor(
    private val tokenManager: TokenManager,
    private val sesiBuka: SesiBuka? = null
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val token = tokenManager.accessToken
        if (token.isNullOrBlank() || isPublik(request.url.encodedPath)) {
            return chain.proceed(request)
        }
        val builder = request.newBuilder().header("Authorization", "Bearer $token")
        sesiBuka?.unlockToken?.let { builder.header("X-Unlock-Token", it) }
        return chain.proceed(builder.build())
    }

    companion object {
        /** Endpoint yang tidak membutuhkan token (REQ-OTO-3). */
        fun isPublik(path: String): Boolean =
            path.endsWith("/api/auth/login") ||
                path.endsWith("/api/auth/register") ||
                path.endsWith("/api/auth/refresh")
    }
}
