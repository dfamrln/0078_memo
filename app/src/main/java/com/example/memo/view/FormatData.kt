package com.example.memo.view

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/** Mengubah waktu ISO dari server (UTC) menjadi teks waktu lokal, contoh "14 Des 2026, 18.20". */
fun formatWaktu(iso: String?): String {
    if (iso.isNullOrBlank()) return "-"
    val pola = listOf("yyyy-MM-dd'T'HH:mm:ss.SSSX", "yyyy-MM-dd'T'HH:mm:ssX")
    for (p in pola) {
        try {
            val masuk = SimpleDateFormat(p, Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
            val tanggal = masuk.parse(iso) ?: continue
            return SimpleDateFormat("d MMM yyyy, HH.mm", Locale("id", "ID")).format(tanggal)
        } catch (e: Exception) {
            // coba pola berikutnya
        }
    }
    return iso
}
