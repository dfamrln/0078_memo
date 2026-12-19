package com.example.memo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memo.modeldata.validasiPin
import com.example.memo.repositori.RepositoryPin
import com.example.memo.repositori.toInfoError
import com.example.memo.repositori.toPesanError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Bagian yang sedang tampil di halaman Pengaturan Keamanan. */
enum class ModeKeamanan { Memuat, Gagal, BuatPin, UbahPin, ResetPin }

data class UIStateKeamanan(
    val mode: ModeKeamanan = ModeKeamanan.Memuat,
    val pinLama: String = "",
    val pinBaru: String = "",
    val konfirmasi: String = "",
    val password: String = "",
    /** Pesan kesalahan per isian: pin_lama, pin, konfirmasi, password. */
    val errorField: Map<String, String> = emptyMap(),
    val pesanError: String? = null,
    val sedangProses: Boolean = false
)

/** Pengaturan Keamanan: buat PIN, ubah PIN, dan reset PIN dengan password (REQ-LOCK-1, 2, 10). */
class KeamananViewModel(private val repositoryPin: RepositoryPin) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateKeamanan())
    val uiState: StateFlow<UIStateKeamanan> = _uiState.asStateFlow()

    /** Pesan singkat hasil aksi (ditampilkan sebagai snackbar). */
    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    init {
        muatStatus()
    }

    fun muatStatus() {
        _uiState.value = UIStateKeamanan(mode = ModeKeamanan.Memuat)
        viewModelScope.launch {
            _uiState.value = try {
                UIStateKeamanan(mode = if (repositoryPin.punyaPin()) ModeKeamanan.UbahPin else ModeKeamanan.BuatPin)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                UIStateKeamanan(mode = ModeKeamanan.Gagal, pesanError = e.toPesanError())
            }
        }
    }

    fun updatePinLama(v: String) = ubah { it.copy(pinLama = v.filter(Char::isDigit).take(6)) }
    fun updatePinBaru(v: String) = ubah { it.copy(pinBaru = v.filter(Char::isDigit).take(6)) }
    fun updateKonfirmasi(v: String) = ubah { it.copy(konfirmasi = v.filter(Char::isDigit).take(6)) }
    fun updatePassword(v: String) = ubah { it.copy(password = v) }

    private fun ubah(f: (UIStateKeamanan) -> UIStateKeamanan) =
        _uiState.update { f(it).copy(errorField = emptyMap(), pesanError = null) }

    fun bukaReset() = _uiState.update { UIStateKeamanan(mode = ModeKeamanan.ResetPin) }

    fun batalReset() = _uiState.update { UIStateKeamanan(mode = ModeKeamanan.UbahPin) }

    /** REQ-LOCK-1: buat PIN baru atau ubah PIN dengan PIN lama, konfirmasi dua kali. */
    fun simpanPin() {
        val s = _uiState.value
        val error = mutableMapOf<String, String>()
        if (s.mode == ModeKeamanan.UbahPin && s.pinLama.isBlank()) error["pin_lama"] = "Masukkan PIN lama"
        validasiPin(s.pinBaru)?.let { error["pin"] = it }
        if (s.konfirmasi != s.pinBaru) error["konfirmasi"] = "Konfirmasi PIN tidak sama"
        if (error.isNotEmpty()) {
            _uiState.update { it.copy(errorField = error) }
            return
        }
        _uiState.update { it.copy(sedangProses = true) }
        viewModelScope.launch {
            try {
                _pesan.value = if (s.mode == ModeKeamanan.UbahPin) {
                    repositoryPin.ubahPin(s.pinLama, s.pinBaru)
                } else {
                    repositoryPin.buatPin(s.pinBaru)
                }
                _uiState.value = UIStateKeamanan(mode = ModeKeamanan.UbahPin)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val info = e.toInfoError()
                _uiState.update {
                    it.copy(
                        sedangProses = false,
                        errorField = info.errorField,
                        pesanError = if (info.errorField.isEmpty()) info.pesan else null
                    )
                }
            }
        }
    }

    /** REQ-LOCK-10: reset PIN dengan password akun, lalu pengguna membuat PIN baru. */
    fun resetPin() {
        val s = _uiState.value
        if (s.password.isEmpty()) {
            _uiState.update { it.copy(errorField = mapOf("password" to "Masukkan password akun")) }
            return
        }
        _uiState.update { it.copy(sedangProses = true) }
        viewModelScope.launch {
            try {
                _pesan.value = repositoryPin.resetPin(s.password)
                _uiState.value = UIStateKeamanan(mode = ModeKeamanan.BuatPin)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val info = e.toInfoError()
                _uiState.update {
                    it.copy(
                        sedangProses = false,
                        errorField = info.errorField,
                        pesanError = if (info.errorField.isEmpty()) info.pesan else null
                    )
                }
            }
        }
    }

    fun pesanDitampilkan() {
        _pesan.value = null
    }
}
