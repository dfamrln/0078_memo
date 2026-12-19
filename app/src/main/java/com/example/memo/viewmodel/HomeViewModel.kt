package com.example.memo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memo.modeldata.DataCatatan
import com.example.memo.modeldata.DataLabel
import com.example.memo.modeldata.StatusCatatan
import com.example.memo.repositori.RepositoryCatatan
import com.example.memo.repositori.RepositoryLabel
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
class HomeViewModel(
    private val repositoryCatatan: RepositoryCatatan,
    private val repositoryLabel: RepositoryLabel
) : ViewModel() {

    private val _listCatatan = MutableStateFlow<StatusUiCatatan>(StatusUiCatatan.Loading)
    val listCatatan: StateFlow<StatusUiCatatan> = _listCatatan.asStateFlow()

    private val _kataKunci = MutableStateFlow("")
    val kataKunci: StateFlow<String> = _kataKunci.asStateFlow()

    /** Aktif, Arsip, atau Sampah (REQ-CAT-6, REQ-CAT-7). */
    private val _status = MutableStateFlow(StatusCatatan.AKTIF)
    val status: StateFlow<String> = _status.asStateFlow()

    /** Filter label; null berarti semua label (REQ-CAT-8). */
    private val _filterLabel = MutableStateFlow<Int?>(null)
    val filterLabel: StateFlow<Int?> = _filterLabel.asStateFlow()

    private val _daftarLabel = MutableStateFlow<List<DataLabel>>(emptyList())
    val daftarLabel: StateFlow<List<DataLabel>> = _daftarLabel.asStateFlow()

    private var jobMuat: Job? = null

    init {
        // REQ-CAT-8: hasil pencarian diperbarui saat pengguna mengetik (jeda 300 ms)
        _kataKunci.drop(1).debounce(300).onEach { loadCatatan() }.launchIn(viewModelScope)
    }

    fun updateKataKunci(kata: String) {
        _kataKunci.value = kata
    }

    fun updateStatus(status: String) {
        if (_status.value == status) return
        _status.value = status
        loadCatatan()
    }

    /** Dari halaman Label: tampilkan catatan aktif yang memiliki label ini (REQ-LBL-7). */
    fun tampilkanLabel(labelId: Int) {
        _status.value = StatusCatatan.AKTIF
        _filterLabel.value = labelId
        loadCatatan()
    }

    fun updateFilterLabel(labelId: Int?) {
        _filterLabel.value = labelId
        loadCatatan()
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
                StatusUiCatatan.Success(
                    repositoryCatatan.getDataCatatan(_kataKunci.value, _filterLabel.value, _status.value)
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                StatusUiCatatan.Error(e.toPesanError())
            }
        }
        muatLabel()
    }

    private fun muatLabel() {
        viewModelScope.launch {
            try {
                val label = repositoryLabel.getDataLabel()
                _daftarLabel.value = label
                // Label yang dipakai sebagai filter sudah dihapus: kembali ke semua label
                if (_filterLabel.value != null && label.none { it.id == _filterLabel.value }) {
                    _filterLabel.value = null
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Filter label opsional; daftar catatan tetap tampil.
            }
        }
    }
}
