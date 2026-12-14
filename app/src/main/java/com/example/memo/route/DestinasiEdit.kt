package com.example.memo.route

import com.example.memo.R

object DestinasiEdit : DestinasiNavigasi {
    override val route = "edit_catatan"
    override val titleRes = R.string.edit_catatan
    const val itemIdArg = "idCatatan"
    val routeWithArgs = "$route/{$itemIdArg}"
}
