package com.example.memo.route

/** Setiap halaman memiliki route unik dan judul yang tampil di top app bar. */
interface DestinasiNavigasi {
    val route: String
    val titleRes: Int
}
