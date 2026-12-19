package com.example.memo.route

import com.example.memo.R

object DestinasiLabel : DestinasiNavigasi {
    override val route = "label"
    override val titleRes = R.string.kelola_label

    /** Kunci SavedStateHandle untuk mengirim id label yang diketuk kembali ke Home. */
    const val hasilFilterLabel = "filterLabel"
}
