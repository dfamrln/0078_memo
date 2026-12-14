package com.example.memo.data.repository

import com.example.memo.data.remote.ApiResult
import com.example.memo.data.remote.ApiService
import com.example.memo.data.remote.CatatanItemDto
import com.example.memo.data.remote.safeApiCall

class CatatanRepository(private val api: ApiService) {

    /** REQ-CAT-3 dan REQ-CAT-8: daftar catatan dengan pencarian di server. */
    suspend fun getCatatan(
        search: String? = null,
        labelId: Int? = null,
        status: String = "aktif"
    ): ApiResult<List<CatatanItemDto>> =
        safeApiCall { api.getCatatan(search?.takeIf { it.isNotBlank() }, labelId, status) }
}
