package com.example.memo.modeldata

// ===== Data yang dikirim/diterima dari endpoint /api/auth =====

data class RequestRegister(
    val nama: String,
    val email: String,
    val password: String
)

data class RequestLogin(
    val email: String,
    val password: String
)

data class RequestRefresh(
    val refreshToken: String
)

/** Akun pengguna. Peran selalu "user" (REQ-OTO-1). */
data class DataUser(
    val id: Int,
    val nama: String,
    val email: String,
    val role: String,
    val hasPin: Boolean = false
)

data class DataLogin(
    val accessToken: String,
    val refreshToken: String,
    val user: DataUser
)

data class DataRefresh(
    val accessToken: String
)
