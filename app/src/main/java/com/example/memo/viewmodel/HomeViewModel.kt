package com.example.memo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memo.modeldata.DataCatatan
import com.example.memo.repositori.RepositoryCatatan
import com.example.memo.repositori.toPesanError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

sealed interface StatusUiCatatan {
    data class Success(val catatan: List<DataCatatan> = listOf()) : StatusUiCatatan
    data class Error(val pesan: String) : StatusUiCatatan
    object Loading : StatusUiCatatan
}

@OptIn(FlowPreview::class)
class HomeViewModel(private val repositoryCatatan: RepositoryCatatan) : ViewModel() {

    private val _listCatatan = MutableStateFlow<StatusUiCatatan>(StatusUiCatatan.Loading)
    val listCatatan: StateFlow<StatusUiCatatan> = _listCatatan.asStateFlow()

    private val _kataKunci = MutableStateFlow("")
    val kataKunci: StateFlow<String> = _kataKunci.asStateFlow()

    private var jobMuat: Job? = null

    init {
        // REQ-CAT-8: hasil pencarian diperbarui saat pengguna mengetik (jeda 300 ms)
        _kataKunci.drop(1).debounce(300).onEach { loadCatatan() }.launchIn(viewModelScope)
    }

    fun updateKataKunci(kata: String) {
        _kataKunci.value = kata
    }

    /**
     * Mengambil data dari server. Dipanggil dari HalamanHome setiap kali halaman tampil,
     * agar data selalu sinkron setelah tambah/edit/hapus. Juga untuk tombol "Coba lagi" (REQ-CAT-9).
     */
    fun loadCatatan() {
        // Request lama dibatalkan agar hasil yang sudah usang tidak menimpa yang baru.
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            _listCatatan.value = StatusUiCatatan.Loading
            _listCatatan.value = try {
                StatusUiCatatan.Success(repositoryCatatan.getDataCatatan(_kataKunci.value))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                StatusUiCatatan.Error(e.toPesanError())
            }
        }
    }
}
