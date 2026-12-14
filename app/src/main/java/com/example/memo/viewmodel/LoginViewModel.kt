package com.example.memo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memo.modeldata.RequestLogin
import com.example.memo.repositori.RepositoryAuth
import com.example.memo.repositori.toPesanError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UIStateLogin(
    val email: String = "",
    val password: String = "",
    val sedangProses: Boolean = false,
    val pesanError: String? = null
)

class LoginViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateLogin())
    val uiState: StateFlow<UIStateLogin> = _uiState.asStateFlow()

    fun updateEmail(email: String) = _uiState.update { it.copy(email = email, pesanError = null) }

    fun updatePassword(password: String) = _uiState.update { it.copy(password = password, pesanError = null) }

    /** Setelah token tersimpan, SesiViewModel otomatis memindahkan ke halaman Home. */
    fun login() {
        val state = _uiState.value
        if (state.email.isBlank() || state.password.isBlank()) {
            _uiState.update { it.copy(pesanError = "Email dan password wajib diisi") }
            return
        }
        _uiState.update { it.copy(sedangProses = true, pesanError = null) }
        viewModelScope.launch {
            try {
                repositoryAuth.login(RequestLogin(state.email.trim(), state.password))
                _uiState.value = UIStateLogin()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // REQ-AUTH-5: server menjawab "Email atau password salah" tanpa menyebut isian mana
                _uiState.update { it.copy(sedangProses = false, pesanError = e.toPesanError()) }
            }
        }
    }
}
