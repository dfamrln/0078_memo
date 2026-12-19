package com.example.memo.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memo.modeldata.DataLabel
import com.example.memo.modeldata.DetailFormCatatan
import com.example.memo.modeldata.toDetailFormCatatan
import com.example.memo.modeldata.toRequestCatatan
import com.example.memo.modeldata.validasi
import com.example.memo.repositori.RepositoryCatatan
import com.example.memo.repositori.RepositoryLabel
import com.example.memo.repositori.RepositoryPin
import com.example.memo.repositori.toInfoError
import com.example.memo.repositori.toPesanError
import com.example.memo.route.DestinasiEdit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Halaman ubah catatan (REQ-CAT-5). Waktu perubahan diperbarui otomatis oleh server. */
class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryCatatan: RepositoryCatatan,
    private val repositoryLabel: RepositoryLabel,
    repositoryPin: RepositoryPin
) : ViewModel() {

    private val idCatatan: Int = checkNotNull(savedStateHandle[DestinasiEdit.itemIdArg])

    private val _uiState = MutableStateFlow(UIStateCatatan(sedangProses = true))
    val uiState: StateFlow<UIStateCatatan> = _uiState.asStateFlow()

    private val _daftarLabel = MutableStateFlow<List<DataLabel>>(emptyList())
    val daftarLabel: StateFlow<List<DataLabel>> = _daftarLabel.asStateFlow()

    /** Item checklist yang sudah ada hanya ditampilkan; pengelolaannya di fitur Checklist (3.5). */
    private val _jumlahItemChecklist = MutableStateFlow(0)
    val jumlahItemChecklist: StateFlow<Int> = _jumlahItemChecklist.asStateFlow()

    /** true jika catatan yang diubah adalah catatan terkunci: halaman memakai FLAG_SECURE (REQ-LOCK-9). */
    private val _catatanTerkunci = MutableStateFlow(false)
    val catatanTerkunci: StateFlow<Boolean> = _catatanTerkunci.asStateFlow()

    /** true jika form harus ditutup karena catatan terkunci kembali (REQ-LOCK-8). */
    private val _harusDitutup = MutableStateFlow(false)
    val harusDitutup: StateFlow<Boolean> = _harusDitutup.asStateFlow()

    init {
        repositoryPin.kunciUlang.drop(1).onEach {
            if (_catatanTerkunci.value) _harusDitutup.value = true
        }.launchIn(viewModelScope)
        viewModelScope.launch {
            try {
                val detail = repositoryCatatan.getSatuCatatan(idCatatan)
                _catatanTerkunci.value = detail.isLocked
                _jumlahItemChecklist.value = detail.checklist.orEmpty().size
                _uiState.value = if (detail.terkunci) {
                    UIStateCatatan(pesanError = "Catatan terkunci. Buka dengan PIN terlebih dahulu.", formSiap = false)
                } else {
                    UIStateCatatan(detailForm = detail.toDetailFormCatatan())
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = UIStateCatatan(pesanError = e.toPesanError(), formSiap = false)
            }
        }
        viewModelScope.launch {
            _daftarLabel.value = try {
                repositoryLabel.getDataLabel()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    fun updateForm(detailForm: DetailFormCatatan) {
        _uiState.update { it.copy(detailForm = detailForm, errorField = emptyMap(), pesanError = null) }
    }

    fun updateCatatan() {
        if (!_uiState.value.formSiap) return
        val form = _uiState.value.detailForm
        val error = form.validasi()
        if (error.isNotEmpty()) {
            _uiState.update { it.copy(errorField = error) }
            return
        }
        _uiState.update { it.copy(sedangProses = true, pesanError = null) }
        viewModelScope.launch {
            try {
                repositoryCatatan.editSatuCatatan(idCatatan, form.toRequestCatatan(sertakanChecklist = false))
                _uiState.update { it.copy(sedangProses = false, berhasil = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val info = e.toInfoError()
                _uiState.update {
                    it.copy(sedangProses = false, errorField = info.errorField, pesanError = info.pesan)
                }
            }
        }
    }
}
