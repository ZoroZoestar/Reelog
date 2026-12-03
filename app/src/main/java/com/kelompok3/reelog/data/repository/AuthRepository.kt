package com.kelompok3.reelog.data.repository

import com.kelompok3.reelog.core.NetworkResult
import com.kelompok3.reelog.core.SessionManager
import com.kelompok3.reelog.core.safeApiCall
import com.kelompok3.reelog.data.remote.AuthResponse
import com.kelompok3.reelog.data.remote.LoginRequest
import com.kelompok3.reelog.data.remote.ReelogApiService
import com.kelompok3.reelog.data.remote.RegisterRequest
import com.kelompok3.reelog.domain.model.UserSession
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val reelogApiService: ReelogApiService,
    private val sessionManager: SessionManager
) {
    val userSessionFlow: Flow<UserSession> = sessionManager.sessionFlow

    suspend fun login(email: String, password: String): NetworkResult<UserSession> {
        return authenticate {
            reelogApiService.login(
                LoginRequest(email = email.trim(), password = password)
            )
        }
    }

    suspend fun register(name: String, email: String, password: String): NetworkResult<UserSession> {
        return authenticate {
            reelogApiService.register(
                RegisterRequest(name = name.trim(), email = email.trim(), password = password)
            )
        }
    }

    suspend fun logout() {
        sessionManager.clearSession()
    }

    private suspend inline fun authenticate(
        crossinline call: suspend () -> AuthResponse
    ): NetworkResult<UserSession> {
        return when (val result = safeApiCall { call() }) {
            is NetworkResult.Success -> {
                val response = result.data
                val userId = response.resolvedUserId
                val userName = response.resolvedUserName
                if (response.token.isBlank() || userId <= 0) {
                    NetworkResult.Error(
                        response.message ?: "Respons autentikasi dari server tidak lengkap."
                    )
                } else {
                    sessionManager.saveSession(
                        token = response.token,
                        userId = userId,
                        userName = userName
                    )
                    NetworkResult.Success(
                        UserSession(
                            token = response.token,
                            userId = userId,
                            userName = userName
                        )
                    )
                }
            }
            is NetworkResult.Error -> result
        }
    }
}
