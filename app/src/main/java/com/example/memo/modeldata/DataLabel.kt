package com.example.memo.modeldata

import com.google.gson.annotations.SerializedName

/** Label milik pengguna (tabel label). */
data class DataLabel(
    val id: Int,
    val nama: String,
    val warna: String,
    /** Jumlah catatan yang memakai label ini, tidak termasuk catatan di Sampah (REQ-LBL-3). */
    @SerializedName("jumlah_catatan") val jumlahCatatan: Int? = null
)

/** Body POST/PUT /api/label. */
data class RequestLabel(
    val nama: String,
    val warna: String
)

/** REQ-LBL-1: pilihan warna tetap untuk label. */
object WarnaLabel {
    const val BAWAAN = "#9E9E9E"
    val PILIHAN = listOf(
        "#9E9E9E", "#F44336", "#FF9800", "#FFEB3B",
        "#4CAF50", "#2196F3", "#9C27B0", "#795548"
    )
}

// ===== State form label (dialog tambah dan ubah) =====

data class DetailFormLabel(
    /** null berarti label baru; selain itu id label yang diubah. */
    val id: Int? = null,
    val nama: String = "",
    val warna: String = WarnaLabel.BAWAAN
)

fun DataLabel.toDetailFormLabel(): DetailFormLabel = DetailFormLabel(id = id, nama = nama, warna = warna)

fun DetailFormLabel.toRequestLabel(): RequestLabel = RequestLabel(nama = nama.trim(), warna = warna)

/** REQ-LBL-2: nama wajib diisi dan maksimal 30 karakter. Nama ganda dicek oleh server (409). */
fun DetailFormLabel.validasi(): Map<String, String> {
    val error = mutableMapOf<String, String>()
    if (nama.isBlank()) error["nama"] = "Nama label wajib diisi"
    else if (nama.trim().length > 30) error["nama"] = "Nama label maksimal 30 karakter"
    return error
}
