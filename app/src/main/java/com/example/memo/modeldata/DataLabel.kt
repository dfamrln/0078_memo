package com.example.memo.modeldata

import com.google.gson.annotations.SerializedName

/** Label milik pengguna (tabel label). */
data class DataLabel(
    val id: Int,
    val nama: String,
    val warna: String,
    @SerializedName("jumlah_catatan") val jumlahCatatan: Int? = null
)
