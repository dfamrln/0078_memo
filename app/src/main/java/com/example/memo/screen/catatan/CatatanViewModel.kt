package com.example.memo.screen.catatan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.memo.MemoApplication
import com.example.memo.data.remote.ApiResult
import com.example.memo.data.remote.CatatanItemDto
import com.example.memo.data.repository.CatatanRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CatatanListUiState(
    val query: String = "",
    val isLoading: Boolean = true,
    val items: List<CatatanItemDto> = emptyList(),
    val errorMessage: String? = null
)

@OptIn(FlowPreview::class)
class CatatanViewModel(private val repository: CatatanRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(CatatanListUiState())
    val uiState: StateFlow<CatatanListUiState> = _uiState.asStateFlow()

    private val queryFlow = MutableStateFlow("")

    init {
        // REQ-CAT-8: hasil pencarian diperbarui saat pengguna mengetik (jeda 300 ms)
        viewModelScope.launch {
            queryFlow.debounce(300).collectLatest { load(it) }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
        queryFlow.value = query
    }

    /** Tombol "Coba lagi" dan muat ulang setelah kembali dari form (REQ-CAT-9). */
    fun refresh() {
        viewModelScope.launch { load(queryFlow.value) }
    }

    private suspend fun load(query: String) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        when (val result = repository.getCatatan(search = query)) {
            is ApiResult.Success -> _uiState.update {
                it.copy(isLoading = false, items = result.data.orEmpty())
            }
            is ApiResult.Error -> _uiState.update {
                it.copy(isLoading = false, errorMessage = result.message)
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as MemoApplication
                CatatanViewModel(app.container.catatanRepository)
            }
        }
    }
}
