package com.example.memo.repositori

import com.google.gson.JsonParser
import java.io.IOException
import java.net.SocketTimeoutException
import retrofit2.HttpException

/** Pesan umum dan pesan per isian (field) dari respons error server. */
data class InfoError(
    val pesan: String,
    val kodeHttp: Int? = null,
    val errorField: Map<String, String> = emptyMap()
)

/** Mengubah exception dari Retrofit/OkHttp menjadi pesan yang bisa ditampilkan ke user. */
fun Throwable.toInfoError(): InfoError = when (this) {
    is HttpException -> infoDariServer(this)
    // SocketTimeoutException turunan IOException, jadi harus dicek lebih dulu.
    is SocketTimeoutException -> InfoError("Server terlalu lama merespons. Coba lagi.")
    is IOException -> InfoError("Tidak dapat terhubung ke server. Periksa koneksi dan pastikan server menyala.")
    else -> InfoError("Terjadi kesalahan tak terduga.")
}

fun Throwable.toPesanError(): String = toInfoError().pesan

/** Membaca {message, data} dari body error. Body hanya bisa dibaca sekali. */
private fun infoDariServer(e: HttpException): InfoError {
    var pesan: String? = null
    var field: Map<String, String> = emptyMap()
    try {
        val body = e.response()?.errorBody()?.string()
        if (!body.isNullOrBlank()) {
            val json = JsonParser.parseString(body).asJsonObject
            pesan = json.get("message")?.takeIf { !it.isJsonNull }?.asString
            val data = json.get("data")
            if (data != null && data.isJsonObject) {
                field = data.asJsonObject.entrySet()
                    .filter { it.value.isJsonPrimitive }
                    .associate { it.key to it.value.asString }
            }
        }
    } catch (ex: Exception) {
        // body bukan JSON: pakai pesan cadangan di bawah
    }
    val cadangan = when (e.code()) {
        400 -> "Data yang dikirim tidak valid."
        401 -> "Sesi berakhir. Silakan login kembali."
        404 -> "Data tidak ditemukan."
        409 -> "Data sudah ada."
        in 500..599 -> "Server sedang bermasalah. Coba lagi nanti."
        else -> "Permintaan gagal (kode ${e.code()})."
    }
    return InfoError(pesan?.takeIf { it.isNotBlank() } ?: cadangan, e.code(), field)
}
