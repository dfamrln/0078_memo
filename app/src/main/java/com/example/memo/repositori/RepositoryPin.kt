package com.example.memo.repositori

import com.example.memo.apiservice.ServiceApiMemo
import com.example.memo.local.SesiBuka
import com.example.memo.modeldata.RequestPin
import com.example.memo.modeldata.RequestResetPin
import com.example.memo.modeldata.RequestVerifikasiPin
import kotlinx.coroutines.flow.StateFlow

interface RepositoryPin {
    /** Bertambah setiap kali semua catatan dikunci kembali (REQ-LOCK-8). */
    val kunciUlang: StateFlow<Int>
    suspend fun punyaPin(): Boolean
    suspend fun buatPin(pin: String): String
    suspend fun ubahPin(pinLama: String, pinBaru: String): String
    suspend fun verifikasiPin(pin: String, idCatatan: Int)
    suspend fun resetPin(password: String): String
    fun kunciSemua()
}

/** Error dilempar ke ViewModel sebagai exception, lalu diubah jadi pesan lewat toInfoError(). */
class JaringanRepositoryPin(
    private val serviceApiMemo: ServiceApiMemo,
    private val sesiBuka: SesiBuka
) : RepositoryPin {

    override val kunciUlang: StateFlow<Int> = sesiBuka.kunciUlang

    override suspend fun punyaPin(): Boolean = serviceApiMemo.me().data?.hasPin == true

    /** REQ-LOCK-1, REQ-LOCK-2: PIN disimpan server sebagai hash bcrypt. */
    override suspend fun buatPin(pin: String): String =
        serviceApiMemo.simpanPin(RequestPin(pin = pin)).message

    override suspend fun ubahPin(pinLama: String, pinBaru: String): String =
        serviceApiMemo.simpanPin(RequestPin(pin = pinBaru, pinLama = pinLama)).message

    /** REQ-LOCK-7: verifikasi di server; token buka (khusus satu catatan) disimpan di memori. PIN salah dijawab 400. */
    override suspend fun verifikasiPin(pin: String, idCatatan: Int) {
        val data = checkNotNull(serviceApiMemo.verifikasiPin(RequestVerifikasiPin(pin, idCatatan)).data)
        sesiBuka.simpan(data.unlockToken)
    }

    /** REQ-LOCK-10: lupa PIN, verifikasi dengan password akun, lalu buat PIN baru. */
    override suspend fun resetPin(password: String): String {
        val pesan = serviceApiMemo.resetPin(RequestResetPin(password)).message
        sesiBuka.kunciSemua()
        return pesan
    }

    override fun kunciSemua() = sesiBuka.kunciSemua()
}
