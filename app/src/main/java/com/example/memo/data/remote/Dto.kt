package com.example.memo.data.remote

import com.google.gson.annotations.SerializedName

// ---------- Autentikasi ----------
data class RegisterRequest(val nama: String, val email: String, val password: String)

data class LoginRequest(val email: String, val password: String)

data class RefreshRequest(val refreshToken: String)

data class UserDto(
    val id: Int,
    val nama: String,
    val email: String,
    val role: String,
    val hasPin: Boolean = false
)

data class LoginData(
    val accessToken: String,
    val refreshToken: String,
    val user: UserDto
)

data class RefreshData(val accessToken: String)

// ---------- Label ----------
data class LabelDto(
    val id: Int,
    val nama: String,
    val warna: String,
    @SerializedName("jumlah_catatan") val jumlahCatatan: Int? = null
)

// ---------- Catatan (item daftar) ----------
data class CatatanItemDto(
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
    val label: List<LabelDto>?
)
