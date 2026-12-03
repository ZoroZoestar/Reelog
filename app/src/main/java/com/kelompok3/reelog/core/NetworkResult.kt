package com.kelompok3.reelog.core

import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

sealed interface NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>
    data class Error(
        val message: String,
        val code: Int? = null,
        val cause: Throwable? = null
    ) : NetworkResult<Nothing>
}

suspend inline fun <T> safeApiCall(
    crossinline apiCall: suspend () -> T
): NetworkResult<T> {
    return try {
        NetworkResult.Success(apiCall())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        val friendlyMessage = when (e.code()) {
            400 -> "Permintaan tidak valid. Periksa kembali data yang dikirim."
            401 -> "Sesi berakhir atau email/kata sandi salah. Silakan masuk kembali."
            403 -> "Akses ditolak. Periksa API key atau izin akunmu."
            404 -> "Data tidak ditemukan di server."
            409 -> "Data sudah terdaftar sebelumnya."
            in 500..599 -> "Server sedang mengalami gangguan. Coba lagi beberapa saat."
            else -> "Terjadi kesalahan jaringan (${e.code()})."
        }
        NetworkResult.Error(message = friendlyMessage, code = e.code(), cause = e)
    } catch (e: SocketTimeoutException) {
        NetworkResult.Error(
            message = "Koneksi ke server timeout. Pastikan server aktif dan coba lagi.",
            cause = e
        )
    } catch (e: UnknownHostException) {
        NetworkResult.Error(
            message = "Tidak dapat terhubung ke server. Periksa koneksi internetmu.",
            cause = e
        )
    } catch (e: IOException) {
        NetworkResult.Error(
            message = "Gagal terhubung ke jaringan. Periksa koneksi internetmu.",
            cause = e
        )
    } catch (e: Exception) {
        NetworkResult.Error(
            message = e.localizedMessage ?: "Terjadi kesalahan yang tidak terduga.",
            cause = e
        )
    }
}
