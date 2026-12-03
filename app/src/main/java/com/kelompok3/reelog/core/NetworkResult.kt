package com.kelompok3.reelog.core

import android.util.Log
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
        val detail = "${e.javaClass.simpleName}: HTTP ${e.code()} - ${e.message()}"
        Log.e("REELOG_NET", "API call failed with $detail", e)
        val friendlyMessage = when (e.code()) {
            400 -> "Permintaan tidak valid. Periksa kembali data yang dikirim. ($detail)"
            401 -> "Sesi berakhir atau email/kata sandi salah. Silakan masuk kembali. ($detail)"
            403 -> "Akses ditolak. Periksa API key atau izin akunmu. ($detail)"
            404 -> "Data tidak ditemukan di server. ($detail)"
            409 -> "Data sudah terdaftar sebelumnya. ($detail)"
            in 500..599 -> "Server sedang mengalami gangguan. Coba lagi beberapa saat. ($detail)"
            else -> "Terjadi kesalahan jaringan ($detail)."
        }
        NetworkResult.Error(message = friendlyMessage, code = e.code(), cause = e)
    } catch (e: SocketTimeoutException) {
        val detail = "${e.javaClass.simpleName}: ${e.message}"
        Log.e("REELOG_NET", "API call timeout: $detail", e)
        NetworkResult.Error(
            message = "Koneksi ke server timeout ($detail). Pastikan server aktif dan coba lagi.",
            cause = e
        )
    } catch (e: UnknownHostException) {
        val detail = "${e.javaClass.simpleName}: ${e.message}"
        Log.e("REELOG_NET", "API call unknown host: $detail", e)
        NetworkResult.Error(
            message = "Tidak dapat terhubung ke server ($detail). Periksa koneksi internetmu.",
            cause = e
        )
    } catch (e: IOException) {
        val detail = "${e.javaClass.simpleName}: ${e.message}"
        Log.e("REELOG_NET", "API call IO error: $detail", e)
        NetworkResult.Error(
            message = "Gagal terhubung ke jaringan ($detail). Periksa koneksi internetmu.",
            cause = e
        )
    } catch (e: Exception) {
        val detail = "${e.javaClass.simpleName}: ${e.message}"
        Log.e("REELOG_NET", "API call unexpected error: $detail", e)
        NetworkResult.Error(
            message = "Terjadi kesalahan yang tidak terduga ($detail).",
            cause = e
        )
    }
}
