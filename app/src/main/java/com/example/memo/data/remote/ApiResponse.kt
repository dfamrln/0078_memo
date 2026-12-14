package com.example.memo.data.remote

/** Format respons seragam REST API Memo (SRS Bab 4.4): { success, message, data }. */
data class ApiResponse<T>(
    val success: Boolean,
    val message: String?,
    val data: T?
)
