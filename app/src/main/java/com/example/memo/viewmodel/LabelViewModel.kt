package com.example.memo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memo.modeldata.DataLabel
import com.example.memo.modeldata.DetailFormLabel
import com.example.memo.modeldata.toDetailFormLabel
import com.example.memo.modeldata.toRequestLabel
import com.example.memo.modeldata.validasi
import com.example.memo.repositori.RepositoryLabel
import com.example.memo.repositori.toInfoError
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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface StatusUiLabel {
    data class Success(val label: List<DataLabel> = listOf()) : StatusUiLabel
    data class Error(val pesan: String) : StatusUiLabel
    object Loading : StatusUiLabel
}

/** State dialog tambah/ubah label. null pada UIStateLabel berarti dialog tertutup. */
data class UIStateFormLabel(
    val detailForm: DetailFormLabel = DetailFormLabel(),
    /** Pesan kesalahan per isian, tampil di bawah isian (REQ-LBL-2). */
    val errorField: Map<String, String> = emptyMap(),
    val pesanError: String? = null,
    val sedangProses: Boolean = false
)

/** Halaman kelola label (REQ-LBL-1 s.d. 6). */
@OptIn(FlowPreview::class)
class LabelViewModel(private val repositoryLabel: RepositoryLabel) : ViewModel() {

    private val _listLabel = MutableStateFlow<StatusUiLabel>(StatusUiLabel.Loading)
    val listLabel: StateFlow<StatusUiLabel> = _listLabel.asStateFlow()

    private val _kataKunci = MutableStateFlow("")
    val kataKunci: StateFlow<String> = _kataKunci.asStateFlow()

    private val _form = MutableStateFlow<UIStateFormLabel?>(null)
    val form: StateFlow<UIStateFormLabel?> = _form.asStateFlow()

    /** Label yang menunggu konfirmasi hapus (REQ-LBL-5). */
    private val _labelDihapus = MutableStateFlow<DataLabel?>(null)
    val labelDihapus: StateFlow<DataLabel?> = _labelDihapus.asStateFlow()

    /** Pesan singkat hasil aksi (ditampilkan sebagai snackbar). */
    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    private var jobMuat: Job? = null

    init {
        // REQ-LBL-6: hasil pencarian diperbarui saat pengguna mengetik (jeda 300 ms)
        _kataKunci.drop(1).debounce(300).onEach { loadLabel() }.launchIn(viewModelScope)
    }

    fun updateKataKunci(kata: String) {
        _kataKunci.value = kata
    }

    fun loadLabel() {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            if (_listLabel.value !is StatusUiLabel.Success) _listLabel.value = StatusUiLabel.Loading
            _listLabel.value = try {
                StatusUiLabel.Success(repositoryLabel.getDataLabel(_kataKunci.value))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                StatusUiLabel.Error(e.toPesanError())
            }
        }
    }

    // ===== Dialog tambah / ubah =====

    fun bukaFormTambah() {
        _form.value = UIStateFormLabel()
    }

    fun bukaFormUbah(label: DataLabel) {
        _form.value = UIStateFormLabel(detailForm = label.toDetailFormLabel())
    }

    fun tutupForm() {
        if (_form.value?.sedangProses == true) return
        _form.value = null
    }

    fun updateForm(detailForm: DetailFormLabel) {
        _form.update { it?.copy(detailForm = detailForm, errorField = emptyMap(), pesanError = null) }
    }

    fun simpanLabel() {
        val state = _form.value ?: return
        val error = state.detailForm.validasi()
        if (error.isNotEmpty()) {
            _form.value = state.copy(errorField = error)
            return
        }
        _form.value = state.copy(sedangProses = true, pesanError = null)
        viewModelScope.launch {
            try {
                val id = state.detailForm.id
                val request = state.detailForm.toRequestLabel()
                if (id == null) repositoryLabel.postDataLabel(request)
                else repositoryLabel.editSatuLabel(id, request)
                _form.value = null
                _pesan.value = if (id == null) "Label ditambahkan" else "Label diperbarui"
                loadLabel()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // 409: nama label sudah dipakai, tampil di bawah isian nama
                val info = e.toInfoError()
                _form.update {
                    it?.copy(
                        sedangProses = false,
                        errorField = info.errorField,
                        pesanError = if (info.errorField.isEmpty()) info.pesan else null
                    )
                }
            }
        }
    }

    // ===== Hapus =====

    fun mintaHapus(label: DataLabel) {
        _labelDihapus.value = label
    }

    fun batalHapus() {
        _labelDihapus.value = null
    }

    fun hapusLabel() {
        val label = _labelDihapus.value ?: return
        _labelDihapus.value = null
        viewModelScope.launch {
            try {
                repositoryLabel.hapusSatuLabel(label.id)
                _pesan.value = "Label \"${label.nama}\" dihapus"
                loadLabel()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _pesan.value = e.toPesanError()
            }
        }
    }

    fun pesanDitampilkan() {
        _pesan.value = null
    }
}
