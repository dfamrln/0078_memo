package com.example.memo.modeldata

import com.google.gson.annotations.SerializedName

/**
 * Item daftar catatan dari GET /api/catatan.
 * Untuk catatan terkunci, cuplikan bernilai null (REQ-LOCK-4).
 */
data class DataCatatan(
    val id: Int,
    val judul: String,
    val cuplikan: String?,
    val tipe: String,
    val warna: String,
    @SerializedName("is_pinned") val isPinned: Boolean,
    @SerializedName("is_archived") val isArchived: Boolean,
    @SerializedName("is_locked") val isLocked: Boolean,
    @SerializedName("ada_lampiran") val adaLampiran: Boolean,
    @SerializedName("ada_pengingat") val adaPengingat: Boolean,
    /** REQ-CHK-3: jumlah item dan item selesai; null untuk catatan terkunci. */
    @SerializedName("jumlah_item") val jumlahItem: Int? = null,
    @SerializedName("item_selesai") val itemSelesai: Int? = null,
    @SerializedName("updated_at") val updatedAt: String?,
    val label: List<DataLabel>?
)

/** Detail catatan dari GET /api/catatan/{id} (REQ-CAT-4). */
data class DetailCatatan(
    val id: Int,
    val judul: String,
    val tipe: String,
    val warna: String,
    @SerializedName("is_pinned") val isPinned: Boolean,
    @SerializedName("is_archived") val isArchived: Boolean,
    @SerializedName("is_locked") val isLocked: Boolean,
    @SerializedName("deleted_at") val deletedAt: String?,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("updated_at") val updatedAt: String?,
    val label: List<DataLabel>?,
    /** true jika catatan terkunci dan PIN belum diverifikasi: isi tidak dikirim server. */
    val terkunci: Boolean,
    val isi: String?,
    val lampiran: String?,
    val checklist: List<DataItemChecklist>?,
    val pengingat: List<DataPengingat>?
) {
    val diSampah: Boolean get() = deletedAt != null
}

data class DataItemChecklist(
    val id: Int,
    val teks: String,
    @SerializedName("is_checked") val isChecked: Boolean,
    val urutan: Int
)

data class DataPengingat(
    val id: Int,
    @SerializedName("waktu_pengingat") val waktuPengingat: String,
    val keterangan: String?,
    @SerializedName("is_active") val isActive: Boolean
)

// ===== Data yang dikirim ke server =====

/** Body POST/PUT /api/catatan. Field bernilai null tidak dikirim. */
data class RequestCatatan(
    val judul: String,
    val isi: String?,
    val tipe: String,
    val warna: String,
    @SerializedName("label_ids") val labelIds: List<Int>,
    /** Hanya dikirim saat membuat catatan checklist baru. */
    val checklist: List<RequestItemChecklist>? = null,
    /** Hanya dikirim saat membuat catatan baru; mengunci membutuhkan PIN (REQ-LOCK-3). */
    @SerializedName("is_locked") val isLocked: Boolean? = null
)

data class RequestItemChecklist(val teks: String)

/** Body PUT /api/checklist/{id}. Field bernilai null tidak dikirim (REQ-CHK-4). */
data class RequestUbahItem(
    val teks: String? = null,
    @SerializedName("is_checked") val isChecked: Boolean? = null,
    val urutan: Int? = null
)

/** REQ-CHK-2: teks item wajib diisi dan maksimal 200 karakter. null berarti valid. */
fun validasiTeksItem(teks: String): String? = when {
    teks.isBlank() -> "Teks item wajib diisi"
    teks.trim().length > 200 -> "Teks item maksimal 200 karakter"
    else -> null
}

/** Body PATCH /api/catatan/{id}/status. */
data class RequestStatus(val aksi: String)

data class DataId(val id: Int)

/** Status daftar catatan yang diminta ke server. */
object StatusCatatan {
    const val AKTIF = "aktif"
    const val ARSIP = "arsip"
    const val SAMPAH = "sampah"
}

object TipeCatatan {
    const val TEKS = "teks"
    const val CHECKLIST = "checklist"
}

/** Nilai aksi pada PATCH /api/catatan/{id}/status (REQ-CAT-6, REQ-CAT-7). */
object AksiCatatan {
    const val SEMATKAN = "sematkan"
    const val LEPAS_SEMATAN = "lepas_sematan"
    const val ARSIPKAN = "arsipkan"
    const val KELUARKAN_ARSIP = "keluarkan_arsip"
    const val SAMPAH = "sampah"
    const val PULIHKAN = "pulihkan"
    /** REQ-LOCK-3: mengunci butuh PIN; membuka kunci permanen butuh verifikasi PIN. */
    const val KUNCI = "kunci"
    const val BUKA_KUNCI = "buka_kunci"
}

/** REQ-CAT-1: pilihan warna tetap untuk catatan. */
object WarnaCatatan {
    const val BAWAAN = "#FFFFFF"
    val PILIHAN = listOf(
        "#FFFFFF", "#F28B82", "#FBBC04", "#FFF475",
        "#CCFF90", "#A7FFEB", "#CBF0F8", "#D7AEFB"
    )
}

// ===== State form catatan (dipakai halaman Entry dan Edit) =====

data class DetailFormCatatan(
    val judul: String = "",
    val isi: String = "",
    val tipe: String = TipeCatatan.TEKS,
    val warna: String = WarnaCatatan.BAWAAN,
    val labelIds: Set<Int> = emptySet(),
    /** Item checklist baru, hanya untuk catatan baru bertipe checklist. */
    val checklist: List<String> = emptyList(),
    /** Kunci catatan sejak dibuat (hanya pada form catatan baru). */
    val isLocked: Boolean = false
)

fun DetailFormCatatan.toRequestCatatan(sertakanChecklist: Boolean): RequestCatatan = RequestCatatan(
    judul = judul.trim(),
    isi = if (tipe == TipeCatatan.TEKS) isi else isi.ifBlank { null },
    tipe = tipe,
    warna = warna,
    labelIds = labelIds.toList(),
    checklist = if (sertakanChecklist && tipe == TipeCatatan.CHECKLIST) {
        checklist.filter { it.isNotBlank() }.map { RequestItemChecklist(it.trim()) }
    } else null,
    // sertakanChecklist bernilai true hanya untuk catatan baru; kunci diatur lewat menu pada catatan lama
    isLocked = if (sertakanChecklist && isLocked) true else null
)

fun DetailCatatan.toDetailFormCatatan(): DetailFormCatatan = DetailFormCatatan(
    judul = judul,
    isi = isi.orEmpty(),
    tipe = tipe,
    warna = warna,
    labelIds = label.orEmpty().map { it.id }.toSet()
)

/** REQ-CAT-2 dan REQ-CHK-2: validasi isian sebelum dikirim. Kunci = nama isian. */
fun DetailFormCatatan.validasi(): Map<String, String> {
    val error = mutableMapOf<String, String>()
    if (judul.isBlank()) error["judul"] = "Judul wajib diisi"
    else if (judul.trim().length > 100) error["judul"] = "Judul maksimal 100 karakter"
    if (isi.length > 5000) error["isi"] = "Isi maksimal 5.000 karakter"
    if (checklist.any { it.trim().length > 200 }) error["checklist"] = "Teks item checklist maksimal 200 karakter"
    return error
}
