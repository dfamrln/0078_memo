package com.example.memo.repositori

import com.example.memo.apiservice.ServiceApiMemo
import com.example.memo.local.TokenManager
import com.example.memo.modeldata.RequestLogin
import com.example.memo.modeldata.RequestRefresh
import com.example.memo.modeldata.RequestRegister
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException

interface RepositoryAuth {
    /** Refresh token tersimpan; null berarti belum login. */
    val token: Flow<String?>
    suspend fun register(requestRegister: RequestRegister): String
    suspend fun login(requestLogin: RequestLogin)
    suspend fun cekSesi(): Boolean
    suspend fun logout()
}

/** Error dilempar ke ViewModel sebagai exception, lalu diubah jadi pesan lewat toInfoError(). */
class JaringanRepositoryAuth(
    private val serviceApiMemo: ServiceApiMemo,
    private val tokenManager: TokenManager
) : RepositoryAuth {

    override val token: Flow<String?> = tokenManager.token

    /** REQ-AUTH-1 s.d. 3. Mengembalikan pesan sukses dari server. */
    override suspend fun register(requestRegister: RequestRegister): String =
        serviceApiMemo.register(requestRegister).message

    /** REQ-AUTH-4: token disimpan di DataStore agar tetap login setelah aplikasi ditutup. */
    override suspend fun login(requestLogin: RequestLogin) {
        val data = checkNotNull(serviceApiMemo.login(requestLogin).data)
        tokenManager.simpanSesi(data.accessToken, data.refreshToken)
    }

    /**
     * REQ-AUTH-9: sesi dianggap berlaku jika server menerima token.
     * Access token kedaluwarsa diperbarui otomatis oleh TokenAuthenticator.
     */
    override suspend fun cekSesi(): Boolean {
        tokenManager.muatSesi()
        if (tokenManager.refreshToken == null) return false
        return try {
            serviceApiMemo.me()
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            if (e.code() == 401) {
                tokenManager.hapusSesi()
                false
            } else true
        } catch (e: Exception) {
            true // tidak ada koneksi: sesi tetap dipakai, halaman akan menampilkan error
        }
    }

    /** REQ-AUTH-8: cabut refresh token di server, lalu hapus token di perangkat. */
    override suspend fun logout() {
        val refresh = tokenManager.refreshToken
        try {
            if (refresh != null) serviceApiMemo.logout(RequestRefresh(refresh))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // server tidak terjangkau: token di perangkat tetap dihapus
        }
        tokenManager.hapusSesi()
    }
}
