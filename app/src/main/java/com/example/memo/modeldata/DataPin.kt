package com.example.memo.modeldata

import com.google.gson.annotations.SerializedName

// ===== Data yang dikirim/diterima dari endpoint /api/pin (REQ-LOCK) =====

/** Membuat PIN: pinLama null. Mengubah PIN: pinLama diisi. */
data class RequestPin(
    val pin: String,
    @SerializedName("pin_lama") val pinLama: String? = null
)

/** Token buka yang dihasilkan hanya berlaku untuk catatan ini (REQ-LOCK-5, REQ-LOCK-7). */
data class RequestVerifikasiPin(
    val pin: String,
    @SerializedName("catatan_id") val catatanId: Int
)

data class RequestResetPin(val password: String)

data class DataUnlock(val unlockToken: String)

data class DataStatusPin(val hasPin: Boolean)

private val POLA_PIN = Regex("^\\d{4,6}$")

/** REQ-LOCK-1: PIN 4 sampai 6 digit angka. null berarti valid. */
fun validasiPin(pin: String): String? =
    if (POLA_PIN.matches(pin)) null else "PIN harus 4 sampai 6 digit angka"
