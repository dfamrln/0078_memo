package com.example.memo.repositori

import com.example.memo.apiservice.ServiceApiMemo
import com.example.memo.modeldata.DataLabel

interface RepositoryLabel {
    suspend fun getDataLabel(kataKunci: String = ""): List<DataLabel>
}

class JaringanRepositoryLabel(
    private val serviceApiMemo: ServiceApiMemo
) : RepositoryLabel {

    /** Dipakai untuk pilihan label di form dan filter label di Home (REQ-CAT-8). */
    override suspend fun getDataLabel(kataKunci: String): List<DataLabel> =
        serviceApiMemo.getLabel(kataKunci.trim().ifBlank { null }).data.orEmpty()
}
