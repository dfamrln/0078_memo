package com.example.memo.repositori

import com.example.memo.apiservice.ServiceApiMemo
import com.example.memo.modeldata.DataCatatan
import com.example.memo.modeldata.DetailCatatan
import com.example.memo.modeldata.RequestCatatan
import com.example.memo.modeldata.RequestStatus
import com.example.memo.modeldata.StatusCatatan

interface RepositoryCatatan {
    suspend fun getDataCatatan(
        kataKunci: String = "",
        labelId: Int? = null,
        status: String = StatusCatatan.AKTIF
    ): List<DataCatatan>
    suspend fun getSatuCatatan(id: Int): DetailCatatan
    suspend fun postDataCatatan(requestCatatan: RequestCatatan): Int
    suspend fun editSatuCatatan(id: Int, requestCatatan: RequestCatatan)
    suspend fun ubahStatusCatatan(id: Int, aksi: String): String
    suspend fun hapusSatuCatatan(id: Int): String
}

/** Error dilempar ke ViewModel sebagai exception, lalu diubah jadi pesan lewat toInfoError(). */
class JaringanRepositoryCatatan(
    private val serviceApiMemo: ServiceApiMemo
) : RepositoryCatatan {

    /** REQ-CAT-3, REQ-CAT-6, REQ-CAT-8: daftar per status, pencarian dan filter label di server. */
    override suspend fun getDataCatatan(
        kataKunci: String,
        labelId: Int?,
        status: String
    ): List<DataCatatan> =
        serviceApiMemo.getCatatan(kataKunci.trim().ifBlank { null }, labelId, status).data.orEmpty()

    /** REQ-CAT-4 */
    override suspend fun getSatuCatatan(id: Int): DetailCatatan =
        checkNotNull(serviceApiMemo.getSatuCatatan(id).data)

    /** REQ-CAT-1. Mengembalikan id catatan baru. */
    override suspend fun postDataCatatan(requestCatatan: RequestCatatan): Int =
        checkNotNull(serviceApiMemo.postCatatan(requestCatatan).data).id

    /** REQ-CAT-5 */
    override suspend fun editSatuCatatan(id: Int, requestCatatan: RequestCatatan) {
        serviceApiMemo.editSatuCatatan(id, requestCatatan)
    }

    /** REQ-CAT-6, REQ-CAT-7 (sampah dan pulihkan). Mengembalikan pesan dari server. */
    override suspend fun ubahStatusCatatan(id: Int, aksi: String): String =
        serviceApiMemo.ubahStatusCatatan(id, RequestStatus(aksi)).message

    /** REQ-CAT-7: hapus permanen dari Sampah. */
    override suspend fun hapusSatuCatatan(id: Int): String =
        serviceApiMemo.hapusSatuCatatan(id).message
}
