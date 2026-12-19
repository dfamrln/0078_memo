package com.example.memo.repositori

import com.example.memo.apiservice.ServiceApiMemo
import com.example.memo.modeldata.DataLabel
import com.example.memo.modeldata.RequestLabel

interface RepositoryLabel {
    suspend fun getDataLabel(kataKunci: String = ""): List<DataLabel>
    suspend fun postDataLabel(requestLabel: RequestLabel): DataLabel
    suspend fun editSatuLabel(id: Int, requestLabel: RequestLabel): DataLabel
    suspend fun hapusSatuLabel(id: Int): String
}

/** Error dilempar ke ViewModel sebagai exception, lalu diubah jadi pesan lewat toInfoError(). */
class JaringanRepositoryLabel(
    private val serviceApiMemo: ServiceApiMemo
) : RepositoryLabel {

    /** REQ-LBL-3 dan REQ-LBL-6: daftar label beserta jumlah catatan, pencarian di server. */
    override suspend fun getDataLabel(kataKunci: String): List<DataLabel> =
        serviceApiMemo.getLabel(kataKunci.trim().ifBlank { null }).data.orEmpty()

    /** REQ-LBL-1, REQ-LBL-2 (nama ganda dijawab 409 oleh server). */
    override suspend fun postDataLabel(requestLabel: RequestLabel): DataLabel =
        checkNotNull(serviceApiMemo.postLabel(requestLabel).data)

    /** REQ-LBL-4 */
    override suspend fun editSatuLabel(id: Int, requestLabel: RequestLabel): DataLabel =
        checkNotNull(serviceApiMemo.editSatuLabel(id, requestLabel).data)

    /** REQ-LBL-5: hanya melepas label dari catatan, catatan tidak ikut terhapus. */
    override suspend fun hapusSatuLabel(id: Int): String =
        serviceApiMemo.hapusSatuLabel(id).message
}
