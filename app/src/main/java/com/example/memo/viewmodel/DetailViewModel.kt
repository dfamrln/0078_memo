package com.example.memo.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memo.modeldata.AksiCatatan
import com.example.memo.modeldata.DataItemChecklist
import com.example.memo.modeldata.DetailCatatan
import com.example.memo.modeldata.RequestUbahItem
import com.example.memo.modeldata.TipeCatatan
import com.example.memo.modeldata.validasiPin
import com.example.memo.modeldata.validasiTeksItem
import com.example.memo.repositori.RepositoryCatatan
import com.example.memo.repositori.RepositoryPin
import com.example.memo.repositori.toInfoError
import com.example.memo.repositori.toPesanError
import com.example.memo.route.DestinasiDetail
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

sealed interface StatusUiDetail {
    data class Success(val catatan: DetailCatatan) : StatusUiDetail
    data class Error(val pesan: String) : StatusUiDetail
    object Loading : StatusUiDetail
}

/** State bagian item checklist di halaman detail (REQ-CHK-1 s.d. 6). */
data class UIStateChecklist(
    val items: List<DataItemChecklist> = emptyList(),
    val kataKunci: String = "",
    /** Teks pada kolom tambah item. */
    val teksBaru: String = "",
    val errorTeksBaru: String? = null,
    val sedangProses: Boolean = false
) {
    val jumlahSelesai: Int get() = items.count { it.isChecked }

    /** Urutan hanya bisa diubah saat semua item tampil (tidak sedang mencari). */
    val bisaDiurutkan: Boolean get() = kataKunci.isBlank()
}

/** Tujuan dialog PIN di halaman detail. */
enum class TujuanPin { Buka, BukaPermanen }

/** State dialog input PIN (REQ-LOCK-5). */
data class UIStateDialogPin(
    val tujuan: TujuanPin,
    val pin: String = "",
    val error: String? = null,
    val sedangProses: Boolean = false
)

/** Halaman detail catatan beserta aksi status (REQ-CAT-4, REQ-CAT-6, REQ-CAT-7) dan item checklist. */
@OptIn(FlowPreview::class)
class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryCatatan: RepositoryCatatan,
    private val repositoryPin: RepositoryPin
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

    private val kataKunciItem = MutableStateFlow("")

    private val _checklist = MutableStateFlow(UIStateChecklist())
    val checklist: StateFlow<UIStateChecklist> = _checklist.asStateFlow()

    private var jobItem: Job? = null

    private val _dialogPin = MutableStateFlow<UIStateDialogPin?>(null)
    val dialogPin: StateFlow<UIStateDialogPin?> = _dialogPin.asStateFlow()

    /** Dialog PIN otomatis dibuka sekali saat catatan terkunci tampil; tidak dibuka lagi jika dibatalkan. */
    private var dialogPinSudahDitawarkan = false

    init {
        // REQ-CHK-6: hasil pencarian item diperbarui saat pengguna mengetik (jeda 300 ms)
        kataKunciItem.drop(1).debounce(300).onEach { loadItem() }.launchIn(viewModelScope)
        // REQ-LOCK-8: saat aplikasi ke background, catatan terkunci yang sedang terbuka ditutup lagi
        repositoryPin.kunciUlang.drop(1).onEach {
            val detail = detailSekarang()
            if (detail != null && detail.isLocked && !detail.terkunci) {
                dialogPinSudahDitawarkan = false
                _checklist.update { it.copy(items = emptyList(), kataKunci = "") }
                kataKunciItem.value = ""
                loadCatatan()
            }
        }.launchIn(viewModelScope)
    }

    fun loadCatatan() {
        viewModelScope.launch {
            if (_statusUi.value !is StatusUiDetail.Success) _statusUi.value = StatusUiDetail.Loading
            _statusUi.value = try {
                val detail = repositoryCatatan.getSatuCatatan(idCatatan)
                // Item dari detail dipakai langsung jika tidak sedang mencari
                if (_checklist.value.kataKunci.isBlank()) {
                    _checklist.update { it.copy(items = detail.checklist.orEmpty()) }
                } else if (bisaKelolaItem(detail)) {
                    loadItem()
                }
                // REQ-LOCK-5: catatan terkunci langsung menampilkan dialog input PIN
                if (detail.terkunci && !detail.diSampah && !dialogPinSudahDitawarkan) {
                    dialogPinSudahDitawarkan = true
                    _dialogPin.value = UIStateDialogPin(TujuanPin.Buka)
                }
                StatusUiDetail.Success(detail)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                StatusUiDetail.Error(e.toPesanError())
            }
        }
    }

    // ===== Item checklist =====

    private fun detailSekarang(): DetailCatatan? = (_statusUi.value as? StatusUiDetail.Success)?.catatan

    /** Item hanya dikelola pada catatan checklist yang aktif dan tidak terkunci. */
    private fun bisaKelolaItem(detail: DetailCatatan? = detailSekarang()): Boolean =
        detail != null && detail.tipe == TipeCatatan.CHECKLIST && !detail.diSampah && !detail.terkunci

    fun updateKataKunciItem(kata: String) {
        _checklist.update { it.copy(kataKunci = kata) }
        kataKunciItem.value = kata
    }

    fun updateTeksBaru(teks: String) {
        _checklist.update { it.copy(teksBaru = teks, errorTeksBaru = null) }
    }

    private fun loadItem() {
        if (!bisaKelolaItem()) return
        jobItem?.cancel()
        jobItem = viewModelScope.launch {
            try {
                val items = repositoryCatatan.getChecklist(idCatatan, _checklist.value.kataKunci)
                _checklist.update { it.copy(items = items) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _pesan.value = e.toPesanError()
            }
        }
    }

    /** REQ-CHK-1, REQ-CHK-2: item baru muncul di bagian bawah daftar. */
    fun tambahItem() {
        val teks = _checklist.value.teksBaru
        validasiTeksItem(teks)?.let { error ->
            _checklist.update { it.copy(errorTeksBaru = error) }
            return
        }
        _checklist.update { it.copy(sedangProses = true) }
        viewModelScope.launch {
            try {
                repositoryCatatan.tambahItemChecklist(idCatatan, teks)
                _checklist.update { it.copy(teksBaru = "", sedangProses = false) }
                muatUlangItem()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val info = e.toInfoError()
                _checklist.update {
                    it.copy(sedangProses = false, errorTeksBaru = info.errorField["teks"] ?: info.pesan)
                }
            }
        }
    }

    /** REQ-CHK-4: centang langsung tampil, lalu disimpan ke server; dibatalkan jika gagal. */
    fun centangItem(item: DataItemChecklist) {
        val baru = !item.isChecked
        gantiItem(item.copy(isChecked = baru))
        viewModelScope.launch {
            try {
                repositoryCatatan.ubahItemChecklist(item.id, RequestUbahItem(isChecked = baru))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                gantiItem(item)
                _pesan.value = e.toPesanError()
            }
        }
    }

    /** REQ-CHK-4: ubah teks item. Mengembalikan pesan kesalahan jika teks tidak valid. */
    fun ubahTeksItem(item: DataItemChecklist, teks: String): String? {
        validasiTeksItem(teks)?.let { return it }
        viewModelScope.launch {
            try {
                gantiItem(repositoryCatatan.ubahItemChecklist(item.id, RequestUbahItem(teks = teks.trim())))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _pesan.value = e.toPesanError()
            }
        }
        return null
    }

    /** REQ-CHK-5 */
    fun hapusItem(item: DataItemChecklist) {
        viewModelScope.launch {
            try {
                repositoryCatatan.hapusItemChecklist(item.id)
                _checklist.update { s -> s.copy(items = s.items.filterNot { it.id == item.id }) }
                _pesan.value = "Item dihapus"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _pesan.value = e.toPesanError()
            }
        }
    }

    /**
     * REQ-CHK-4: pindahkan item satu langkah ke atas (-1) atau ke bawah (+1).
     * Urutan baru disimpan sebagai posisi 0, 1, 2, ... untuk item yang posisinya berubah.
     */
    fun pindahItem(item: DataItemChecklist, arah: Int) {
        val state = _checklist.value
        if (!state.bisaDiurutkan || state.sedangProses) return
        val daftar = state.items.toMutableList()
        val asal = daftar.indexOfFirst { it.id == item.id }
        val tujuan = asal + arah
        if (asal < 0 || tujuan !in daftar.indices) return
        daftar.add(tujuan, daftar.removeAt(asal))
        val diubah = daftar.mapIndexedNotNull { i, it -> if (it.urutan != i) it.copy(urutan = i) else null }
        val hasil = daftar.mapIndexed { i, it -> it.copy(urutan = i) }
        _checklist.update { it.copy(items = hasil, sedangProses = true) }
        viewModelScope.launch {
            try {
                diubah.forEach { repositoryCatatan.ubahItemChecklist(it.id, RequestUbahItem(urutan = it.urutan)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _pesan.value = e.toPesanError()
                muatUlangItem()
            } finally {
                _checklist.update { it.copy(sedangProses = false) }
            }
        }
    }

    private fun gantiItem(item: DataItemChecklist) {
        _checklist.update { s -> s.copy(items = s.items.map { if (it.id == item.id) item else it }) }
    }

    private fun muatUlangItem() {
        if (_checklist.value.kataKunci.isBlank()) loadCatatan() else loadItem()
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
                    AksiCatatan.KUNCI -> "Catatan dikunci"
                    AksiCatatan.BUKA_KUNCI -> "Kunci catatan dibuka permanen"
                    else -> "Status catatan diperbarui"
                }
                if (aksi == AksiCatatan.KUNCI) {
                    // Langsung tertutup setelah dikunci; dialog PIN tidak dibuka otomatis
                    dialogPinSudahDitawarkan = true
                    repositoryPin.kunciSemua()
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

    // ===== Kunci catatan dengan PIN (REQ-LOCK) =====

    /** Tombol "Buka dengan PIN" pada catatan terkunci. */
    fun mintaBukaDenganPin() {
        _dialogPin.value = UIStateDialogPin(TujuanPin.Buka)
    }

    /** Menu "Buka kunci permanen": butuh verifikasi PIN dulu (REQ-LOCK-3). */
    fun mintaBukaKunciPermanen() {
        _dialogPin.value = UIStateDialogPin(TujuanPin.BukaPermanen)
    }

    fun updatePin(pin: String) {
        _dialogPin.update { it?.copy(pin = pin.filter(Char::isDigit).take(6), error = null) }
    }

    fun tutupDialogPin() {
        if (_dialogPin.value?.sedangProses == true) return
        _dialogPin.value = null
    }

    /** REQ-LOCK-7: PIN diverifikasi server. Jika salah, tampil pesan "PIN salah". */
    fun kirimPin() {
        val state = _dialogPin.value ?: return
        validasiPin(state.pin)?.let { error ->
            _dialogPin.value = state.copy(error = error)
            return
        }
        _dialogPin.value = state.copy(sedangProses = true, error = null)
        viewModelScope.launch {
            try {
                repositoryPin.verifikasiPin(state.pin, idCatatan)
                _dialogPin.value = null
                when (state.tujuan) {
                    TujuanPin.Buka -> loadCatatan()
                    TujuanPin.BukaPermanen -> ubahStatus(AksiCatatan.BUKA_KUNCI)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val info = e.toInfoError()
                _dialogPin.update { it?.copy(sedangProses = false, pin = "", error = info.errorField["pin"] ?: info.pesan) }
            }
        }
    }

    /**
     * REQ-LOCK-5: token buka dibuang saat halaman detail ditutup, sehingga membuka
     * catatan terkunci dari daftar selalu meminta PIN lagi.
     */
    override fun onCleared() {
        repositoryPin.kunciSemua()
        super.onCleared()
    }

    fun pesanDitampilkan() {
        _pesan.value = null
    }
}
