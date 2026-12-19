package com.example.memo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memo.repositori.RepositoryAuth
import com.example.memo.repositori.RepositoryPin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Status login berdasarkan sesi yang tersimpan. */
enum class StatusSesi { Memeriksa, Masuk, Keluar }

/**
 * Memantau sesi di DataStore. Dipakai PetaNavigasi untuk menentukan halaman awal (REQ-AUTH-9)
 * dan untuk pindah ke Login saat logout atau saat refresh token gagal (REQ-AUTH-7, REQ-OTO-2).
 */
class SesiViewModel(
    private val repositoryAuth: RepositoryAuth,
    private val repositoryPin: RepositoryPin
) : ViewModel() {

    private val _statusSesi = MutableStateFlow(StatusSesi.Memeriksa)
    val statusSesi: StateFlow<StatusSesi> = _statusSesi.asStateFlow()

    init {
        viewModelScope.launch {
            // Cek ke server sekali saat aplikasi dibuka.
            repositoryAuth.cekSesi()
            // Setelah itu ikuti perubahan token: login mengisi, logout/refresh gagal mengosongkan.
            repositoryAuth.token.collect { token ->
                _statusSesi.value = if (token.isNullOrBlank()) StatusSesi.Keluar else StatusSesi.Masuk
            }
        }
    }

    /** REQ-AUTH-8 */
    fun logout() {
        // Catatan yang sedang terbuka ikut dikunci kembali
        repositoryPin.kunciSemua()
        viewModelScope.launch { repositoryAuth.logout() }
    }
}
