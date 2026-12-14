package com.example.memo.repositori

import com.example.memo.apiservice.ServiceApiMemo
import com.example.memo.modeldata.DataCatatan
import com.example.memo.modeldata.StatusCatatan

interface RepositoryCatatan {
    suspend fun getDataCatatan(
        kataKunci: String = "",
        labelId: Int? = null,
        status: String = StatusCatatan.AKTIF
    ): List<DataCatatan>
}

class JaringanRepositoryCatatan(
    private val serviceApiMemo: ServiceApiMemo
) : RepositoryCatatan {

    /** REQ-CAT-3 dan REQ-CAT-8: pencarian dilakukan di server. */
    override suspend fun getDataCatatan(
        kataKunci: String,
        labelId: Int?,
        status: String
    ): List<DataCatatan> =
        serviceApiMemo.getCatatan(kataKunci.trim().ifBlank { null }, labelId, status).data.orEmpty()
}
