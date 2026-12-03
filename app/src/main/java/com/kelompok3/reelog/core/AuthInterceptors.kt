package com.kelompok3.reelog.core

import com.kelompok3.reelog.BuildConfig
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Injects the TMDB API key into outgoing TMDB API requests.
 * Supports both TMDB v3 API keys (query parameter) and v4 Bearer tokens.
 */
class TmdbAuthInterceptor(
    apiKey: String = BuildConfig.TMDB_API_KEY
) : Interceptor {

    private val cleanedApiKey = NetworkModule.sanitizeConfigString(apiKey)

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        if (cleanedApiKey.isBlank()) {
            return chain.proceed(originalRequest)
        }

        val updatedRequest = if (cleanedApiKey.startsWith("eyJ")) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $cleanedApiKey")
                .build()
        } else {
            val updatedUrl = originalRequest.url.newBuilder()
                .addQueryParameter("api_key", cleanedApiKey)
                .build()
            originalRequest.newBuilder()
                .url(updatedUrl)
                .build()
        }

        return chain.proceed(updatedRequest)
    }
}

/**
 * Attaches the user's JWT Bearer token from [SessionManager] to Reelog backend requests
 * when a session token is present.
 */
class ReelogAuthInterceptor(
    private val sessionManager: SessionManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val token = runBlocking { sessionManager.getAuthToken() }

        val updatedRequest = if (!token.isNullOrBlank()) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            originalRequest
        }

        return chain.proceed(updatedRequest)
    }
}
