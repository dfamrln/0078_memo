package com.example.memo.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStoreSesi: DataStore<Preferences> by preferencesDataStore(name = "sesi_memo")

/**
 * Menyimpan access token dan refresh token di DataStore, bukan Room (REQ-AUTH-6).
 * Token juga disimpan di memori agar interceptor OkHttp bisa membacanya langsung.
 */
class TokenManager(private val context: Context) {

    private val kunciAccess = stringPreferencesKey("access_token")
    private val kunciRefresh = stringPreferencesKey("refresh_token")

    @Volatile var accessToken: String? = null
        private set

    @Volatile var refreshToken: String? = null
        private set

    /** Refresh token tersimpan; null berarti belum login atau sesi sudah dihapus. */
    val token: Flow<String?> = context.dataStoreSesi.data.map { it[kunciRefresh] }

    suspend fun muatSesi() {
        val prefs = context.dataStoreSesi.data.first()
        accessToken = prefs[kunciAccess]
        refreshToken = prefs[kunciRefresh]
    }

    suspend fun simpanSesi(access: String, refresh: String) {
        accessToken = access
        refreshToken = refresh
        context.dataStoreSesi.edit {
            it[kunciAccess] = access
            it[kunciRefresh] = refresh
        }
    }

    suspend fun simpanAccessToken(access: String) {
        accessToken = access
        context.dataStoreSesi.edit { it[kunciAccess] = access }
    }

    suspend fun hapusSesi() {
        accessToken = null
        refreshToken = null
        context.dataStoreSesi.edit { it.clear() }
    }
}
