package com.example.memo.route

import com.example.memo.R

object DestinasiDetail : DestinasiNavigasi {
    override val route = "detail_catatan"
    override val titleRes = R.string.detail_catatan
    const val itemIdArg = "idCatatan"
    val routeWithArgs = "$route/{$itemIdArg}"
}
