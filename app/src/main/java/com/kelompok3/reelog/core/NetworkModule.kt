package com.kelompok3.reelog.core

import android.util.Log
import com.kelompok3.reelog.BuildConfig
import com.kelompok3.reelog.data.remote.ReelogApiService
import com.kelompok3.reelog.data.remote.TmdbApiService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {
    const val TMDB_BASE_URL = "https://api.themoviedb.org/3/"
    const val TMDB_IMAGE_BASE_URL = "https://image.tmdb.org/t/p/w500"
    const val TMDB_BACKDROP_BASE_URL = "https://image.tmdb.org/t/p/w780"
    private const val TIMEOUT_SECONDS = 30L

    fun sanitizeConfigString(raw: String): String {
        return raw.trim()
            .replace("\"", "")
            .replace("'", "")
            .replace("[", "")
            .replace("]", "")
            .trim()
    }

    fun normalizeBaseUrl(rawUrl: String): String {
        var cleaned = sanitizeConfigString(rawUrl)

        if (cleaned.isBlank()) {
            return "http://10.0.2.2:3000/"
        }

        if (!cleaned.startsWith("http://") && !cleaned.startsWith("https://")) {
            cleaned = "http://$cleaned"
        }

        if (!cleaned.endsWith("/")) {
            cleaned = "$cleaned/"
        }

        return cleaned
    }

    fun buildTmdbImageUrl(path: String?, useBackdropSize: Boolean = false): String? {
        if (path.isNullOrBlank()) return null
        if (path.startsWith("http://") || path.startsWith("https://")) return path
        val base = if (useBackdropSize) TMDB_BACKDROP_BASE_URL else TMDB_IMAGE_BASE_URL
        val normalizedPath = if (path.startsWith("/")) path else "/$path"
        return "$base$normalizedPath"
    }

    fun createLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
    }

    fun createTmdbOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor = createLoggingInterceptor()
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(TmdbAuthInterceptor())
            .addInterceptor(loggingInterceptor)
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
    }

    fun createReelogOkHttpClient(
        sessionManager: SessionManager,
        loggingInterceptor: HttpLoggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(ReelogAuthInterceptor(sessionManager))
            .addInterceptor(loggingInterceptor)
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
    }

    fun createTmdbApiService(
        okHttpClient: OkHttpClient = createTmdbOkHttpClient()
    ): TmdbApiService {
        return Retrofit.Builder()
            .baseUrl(TMDB_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TmdbApiService::class.java)
    }

    fun createReelogApiService(
        sessionManager: SessionManager,
        baseUrl: String = BuildConfig.REELOG_BASE_URL
    ): ReelogApiService {
        val finalUrl = normalizeBaseUrl(baseUrl)
        Log.d("REELOG_NET", "Reelog API Base URL: $finalUrl (raw: $baseUrl)")
        val okHttpClient = createReelogOkHttpClient(sessionManager)
        return Retrofit.Builder()
            .baseUrl(finalUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ReelogApiService::class.java)
    }
}
