package com.example.memo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memo.modeldata.RequestRegister
import com.example.memo.repositori.RepositoryAuth
import com.example.memo.repositori.toInfoError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UIStateRegister(
    val nama: String = "",
    val email: String = "",
    val password: String = "",
    val konfirmasi: String = "",
    /** Pesan kesalahan per isian: nama, email, password, konfirmasi (REQ-AUTH-2). */
    val errorField: Map<String, String> = emptyMap(),
    val pesanError: String? = null,
    val sedangProses: Boolean = false,
    val berhasil: Boolean = false
)

class RegisterViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateRegister())
    val uiState: StateFlow<UIStateRegister> = _uiState.asStateFlow()

    fun updateNama(v: String) = _uiState.update { it.copy(nama = v, errorField = it.errorField - "nama", pesanError = null) }
    fun updateEmail(v: String) = _uiState.update { it.copy(email = v, errorField = it.errorField - "email", pesanError = null) }
    fun updatePassword(v: String) = _uiState.update { it.copy(password = v, errorField = it.errorField - "password", pesanError = null) }
    fun updateKonfirmasi(v: String) = _uiState.update { it.copy(konfirmasi = v, errorField = it.errorField - "konfirmasi", pesanError = null) }

    fun register() {
        val s = _uiState.value
        val error = validasi(s)
        if (error.isNotEmpty()) {
            _uiState.update { it.copy(errorField = error) }
            return
        }
        _uiState.update { it.copy(sedangProses = true, pesanError = null) }
        viewModelScope.launch {
            try {
                repositoryAuth.register(RequestRegister(s.nama.trim(), s.email.trim(), s.password))
                _uiState.update { it.copy(sedangProses = false, berhasil = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Error dari server (misalnya 409 email sudah terdaftar) tampil di bawah isiannya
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

    fun selesai() {
        _uiState.value = UIStateRegister()
    }

    companion object {
        private val POLA_EMAIL = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

        /** REQ-AUTH-2 */
        fun validasi(s: UIStateRegister): Map<String, String> {
            val error = mutableMapOf<String, String>()
            if (s.nama.isBlank()) error["nama"] = "Nama tidak boleh kosong"
            else if (s.nama.trim().length > 100) error["nama"] = "Nama maksimal 100 karakter"
            if (!POLA_EMAIL.matches(s.email.trim())) error["email"] = "Format email tidak valid"
            if (s.password.length < 8) error["password"] = "Password minimal 8 karakter"
            if (s.konfirmasi != s.password) error["konfirmasi"] = "Konfirmasi password tidak sama"
            return error
        }
    }
}
