package com.kelompok3.reelog.domain.model

data class UserSession(
    val token: String = "",
    val userId: Int = -1,
    val userName: String = ""
) {
    val isLoggedIn: Boolean
        get() = token.isNotBlank() && userId > 0
}
