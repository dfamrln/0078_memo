package com.example.memo.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memo.modeldata.AksiCatatan
import com.example.memo.modeldata.DetailCatatan
import com.example.memo.repositori.RepositoryCatatan
import com.example.memo.repositori.toPesanError
import com.example.memo.route.DestinasiDetail
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface StatusUiDetail {
    data class Success(val catatan: DetailCatatan) : StatusUiDetail
    data class Error(val pesan: String) : StatusUiDetail
    object Loading : StatusUiDetail
}

/** Halaman detail catatan beserta aksi status (REQ-CAT-4, REQ-CAT-6, REQ-CAT-7). */
class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryCatatan: RepositoryCatatan
) : ViewModel() {

    val idCatatan: Int = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])

    private val _statusUi = MutableStateFlow<StatusUiDetail>(StatusUiDetail.Loading)
    val statusUi: StateFlow<StatusUiDetail> = _statusUi.asStateFlow()

    /** Pesan singkat hasil aksi (ditampilkan sebagai snackbar). */
    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    /** true setelah catatan dipindah ke Sampah atau dihapus permanen: halaman ditutup. */
    private val _selesai = MutableStateFlow(false)
    val selesai: StateFlow<Boolean> = _selesai.asStateFlow()

    private val _sedangProses = MutableStateFlow(false)
    val sedangProses: StateFlow<Boolean> = _sedangProses.asStateFlow()

    fun loadCatatan() {
        viewModelScope.launch {
            if (_statusUi.value !is StatusUiDetail.Success) _statusUi.value = StatusUiDetail.Loading
            _statusUi.value = try {
                StatusUiDetail.Success(repositoryCatatan.getSatuCatatan(idCatatan))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                StatusUiDetail.Error(e.toPesanError())
            }
        }
    }

    /** Sematkan, lepas sematan, arsipkan, keluarkan dari arsip, pindah ke sampah, pulihkan. */
    fun ubahStatus(aksi: String) {
        if (_sedangProses.value) return
        _sedangProses.value = true
        viewModelScope.launch {
            try {
                repositoryCatatan.ubahStatusCatatan(idCatatan, aksi)
                _pesan.value = when (aksi) {
                    AksiCatatan.SEMATKAN -> "Catatan disematkan"
                    AksiCatatan.LEPAS_SEMATAN -> "Sematan dilepas"
                    AksiCatatan.ARSIPKAN -> "Catatan dipindah ke Arsip"
                    AksiCatatan.KELUARKAN_ARSIP -> "Catatan dikeluarkan dari Arsip"
                    AksiCatatan.SAMPAH -> "Catatan dipindah ke Sampah"
                    AksiCatatan.PULIHKAN -> "Catatan dipulihkan"
                    else -> "Status catatan diperbarui"
                }
                if (aksi == AksiCatatan.SAMPAH) _selesai.value = true else loadCatatan()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _pesan.value = e.toPesanError()
            } finally {
                _sedangProses.value = false
            }
        }
    }

    /** REQ-CAT-7: hapus permanen, dipanggil setelah dialog konfirmasi. */
    fun hapusPermanen() {
        if (_sedangProses.value) return
        _sedangProses.value = true
        viewModelScope.launch {
            try {
                repositoryCatatan.hapusSatuCatatan(idCatatan)
                _pesan.value = "Catatan dihapus permanen"
                _selesai.value = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _pesan.value = e.toPesanError()
            } finally {
                _sedangProses.value = false
            }
        }
    }

    fun pesanDitampilkan() {
        _pesan.value = null
    }
}
