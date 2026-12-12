package com.kelompok3.reelog.data.remote

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class RegisterRequest(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class AuthUserDto(
    @SerializedName("id") val id: Int = -1,
    @SerializedName("name") val name: String = "",
    @SerializedName("email") val email: String = ""
)

data class AuthResponse(
    @SerializedName("token") val token: String = "",
    @SerializedName("user") val user: AuthUserDto? = null,
    @SerializedName("user_id") val userId: Int? = null,
    @SerializedName("user_name") val userName: String? = null,
    @SerializedName("message") val message: String? = null
) {
    val resolvedUserId: Int
        get() = user?.id?.takeIf { it > 0 } ?: userId ?: -1

    val resolvedUserName: String
        get() = user?.name?.takeIf { it.isNotBlank() } ?: userName.orEmpty()
}

data class ReviewRequest(
    @SerializedName("user_id") val userId: Int,
    @SerializedName("tmdb_id") val tmdbId: Int,
    @SerializedName("movie_title") val movieTitle: String,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("movie_year") val movieYear: String,
    @SerializedName("movie_genres") val movieGenres: String,
    @SerializedName("movie_runtime") val movieRuntime: String,
    @SerializedName("rating") val rating: Int,
    @SerializedName("review_text") val reviewText: String,
    @SerializedName("watched_date") val watchedDate: String,
    @SerializedName("contains_spoiler") val containsSpoiler: Boolean
)

data class ReviewUpdateRequest(
    @SerializedName("rating") val rating: Int,
    @SerializedName("review_text") val reviewText: String,
    @SerializedName("watched_date") val watchedDate: String,
    @SerializedName("contains_spoiler") val containsSpoiler: Boolean
)

data class ReviewDto(
    @SerializedName("id") val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("user_name") val userName: String? = null,
    @SerializedName("tmdb_id") val tmdbId: Int,
    @SerializedName("movie_title") val movieTitle: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("movie_year") val movieYear: String? = null,
    @SerializedName("movie_genres") val movieGenres: String? = null,
    @SerializedName("movie_runtime") val movieRuntime: String? = null,
    @SerializedName("rating") val rating: Int,
    @SerializedName("review_text") val reviewText: String = "",
    @SerializedName("watched_date") val watchedDate: String = "",
    @SerializedName("contains_spoiler") val containsSpoiler: Boolean = false,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class WatchlistRequest(
    @SerializedName("user_id") val userId: Int,
    @SerializedName("tmdb_id") val tmdbId: Int,
    @SerializedName("title") val movieTitle: String, // [CANTIKA] backend pakai "title"
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("release_year") val releaseYear: String,
    @SerializedName("genres") val genres: String,
    @SerializedName("status") val status: String
)

data class WatchlistStatusRequest(
    @SerializedName("status") val status: String
)

data class WatchlistDto(
    @SerializedName("id") val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("tmdb_id") val tmdbId: Int,
    @SerializedName("title") val movieTitle: String? = null, // [CANTIKA] backend pakai "title"
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("release_year") val releaseYear: String? = null,
    @SerializedName("genres") val genres: String? = null,
    @SerializedName("status") val status: String = "mau_ditonton",
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)
