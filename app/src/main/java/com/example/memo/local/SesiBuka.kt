package com.example.memo.local

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Menyimpan token buka (unlockToken) dari POST /api/pin/verify hanya di memori,
 * tidak di DataStore, sehingga catatan terkunci kembali saat aplikasi ditutup.
 * Token dikirim lewat header X-Unlock-Token oleh AuthInterceptor (REQ-LOCK-7).
 */
class SesiBuka {

    @Volatile var unlockToken: String? = null
        private set

    private val _kunciUlang = MutableStateFlow(0)

    /** Bertambah setiap kali semua catatan dikunci kembali; diamati halaman detail dan edit. */
    val kunciUlang: StateFlow<Int> = _kunciUlang.asStateFlow()

    fun simpan(token: String) {
        unlockToken = token
    }

    /** REQ-LOCK-8: dipanggil saat aplikasi masuk ke background, layar mati, atau logout. */
    fun kunciSemua() {
        if (unlockToken != null) {
            unlockToken = null
            _kunciUlang.value += 1
        }
    }
}
