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
    @SerializedName("updated_at") val updatedAt: String?,
    val label: List<DataLabel>?
)

/** Status daftar catatan yang diminta ke server. */
object StatusCatatan {
    const val AKTIF = "aktif"
    const val ARSIP = "arsip"
    const val SAMPAH = "sampah"
}
