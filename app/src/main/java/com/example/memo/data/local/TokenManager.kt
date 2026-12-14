package com.example.memo.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "memo_auth")

/**
 * Menyimpan access token dan refresh token di DataStore (REQ-AUTH-6).
 * Nilai juga disimpan di memori agar interceptor OkHttp bisa membacanya tanpa menunggu.
 */
class TokenManager(private val context: Context) {

    private val accessKey = stringPreferencesKey("access_token")
    private val refreshKey = stringPreferencesKey("refresh_token")

    @Volatile var accessToken: String? = null
        private set

    @Volatile var refreshToken: String? = null
        private set

    private val _sessionExpired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    /** Dipancarkan saat refresh token gagal, sehingga aplikasi kembali ke Login (REQ-AUTH-7). */
    val sessionExpired: SharedFlow<Unit> = _sessionExpired.asSharedFlow()

    suspend fun load() {
        val prefs = context.authDataStore.data.first()
        accessToken = prefs[accessKey]
        refreshToken = prefs[refreshKey]
    }

    suspend fun saveTokens(access: String, refresh: String) {
        accessToken = access
        refreshToken = refresh
        context.authDataStore.edit {
            it[accessKey] = access
            it[refreshKey] = refresh
        }
    }

    suspend fun saveAccessToken(access: String) {
        accessToken = access
        context.authDataStore.edit { it[accessKey] = access }
    }

    suspend fun clear() {
        accessToken = null
        refreshToken = null
        context.authDataStore.edit { it.clear() }
    }

    fun notifySessionExpired() {
        _sessionExpired.tryEmit(Unit)
    }
}
