package com.example.memo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memo.modeldata.DataLabel
import com.example.memo.modeldata.DetailFormCatatan
import com.example.memo.modeldata.toRequestCatatan
import com.example.memo.modeldata.validasi
import com.example.memo.repositori.RepositoryCatatan
import com.example.memo.repositori.RepositoryLabel
import com.example.memo.repositori.toInfoError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** State form catatan, dipakai halaman Entry dan Edit. */
data class UIStateCatatan(
    val detailForm: DetailFormCatatan = DetailFormCatatan(),
    /** Pesan kesalahan per isian, tampil di bawah isian (REQ-CAT-2). */
    val errorField: Map<String, String> = emptyMap(),
    val pesanError: String? = null,
    val sedangProses: Boolean = false,
    val berhasil: Boolean = false,
    /** false jika data catatan gagal dimuat atau catatan terkunci: tombol Simpan dinonaktifkan. */
    val formSiap: Boolean = true
)

/** Halaman tambah catatan (REQ-CAT-1, REQ-CAT-2). */
class EntryViewModel(
    private val repositoryCatatan: RepositoryCatatan,
    private val repositoryLabel: RepositoryLabel
) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateCatatan())
    val uiState: StateFlow<UIStateCatatan> = _uiState.asStateFlow()

    private val _daftarLabel = MutableStateFlow<List<DataLabel>>(emptyList())
    val daftarLabel: StateFlow<List<DataLabel>> = _daftarLabel.asStateFlow()

    init {
        viewModelScope.launch {
            // Label bersifat opsional: jika gagal dimuat, form tetap bisa dipakai.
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

    fun simpanCatatan() {
        val form = _uiState.value.detailForm
        val error = form.validasi()
        if (error.isNotEmpty()) {
            _uiState.update { it.copy(errorField = error) }
            return
        }
        _uiState.update { it.copy(sedangProses = true, pesanError = null) }
        viewModelScope.launch {
            try {
                repositoryCatatan.postDataCatatan(form.toRequestCatatan(sertakanChecklist = true))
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
