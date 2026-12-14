package com.example.memo.modeldata

/** Pembungkus respons REST API Memo (SRS Bab 4.4): {success, message, data}. */
data class ResponseData<T>(
    val success: Boolean = true,
    val message: String = "",
    val data: T? = null
)
