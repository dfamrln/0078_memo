package com.example.memo.repositori

import com.example.memo.apiservice.ServiceApiMemo
import com.example.memo.modeldata.DataCatatan
import com.example.memo.modeldata.DataItemChecklist
import com.example.memo.modeldata.DetailCatatan
import com.example.memo.modeldata.RequestCatatan
import com.example.memo.modeldata.RequestItemChecklist
import com.example.memo.modeldata.RequestUbahItem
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

    // Item checklist milik sebuah catatan (REQ-CHK-1 s.d. 6)
    suspend fun getChecklist(idCatatan: Int, kataKunci: String = ""): List<DataItemChecklist>
    suspend fun tambahItemChecklist(idCatatan: Int, teks: String): DataItemChecklist
    suspend fun ubahItemChecklist(idItem: Int, request: RequestUbahItem): DataItemChecklist
    suspend fun hapusItemChecklist(idItem: Int)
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

    /** REQ-CHK-3 dan REQ-CHK-6: item berurutan, pencarian teks item di server. */
    override suspend fun getChecklist(idCatatan: Int, kataKunci: String): List<DataItemChecklist> =
        serviceApiMemo.getChecklist(idCatatan, kataKunci.trim().ifBlank { null }).data.orEmpty()

    /** REQ-CHK-1: item baru ditaruh di bagian bawah daftar oleh server. */
    override suspend fun tambahItemChecklist(idCatatan: Int, teks: String): DataItemChecklist =
        checkNotNull(serviceApiMemo.postItemChecklist(idCatatan, RequestItemChecklist(teks.trim())).data)

    /** REQ-CHK-4: ubah teks, centang, atau urutan. */
    override suspend fun ubahItemChecklist(idItem: Int, request: RequestUbahItem): DataItemChecklist =
        checkNotNull(serviceApiMemo.editItemChecklist(idItem, request).data)

    /** REQ-CHK-5 */
    override suspend fun hapusItemChecklist(idItem: Int) {
        serviceApiMemo.hapusItemChecklist(idItem)
    }
}
