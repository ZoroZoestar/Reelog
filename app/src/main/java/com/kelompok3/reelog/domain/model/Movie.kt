package com.kelompok3.reelog.domain.model

data class Movie(
    val id: Int,
    val title: String,
    val overview: String,
    val posterPath: String?,
    val posterUrl: String?,
    val backdropUrl: String?,
    val releaseDate: String,
    val releaseYear: String,
    val rating: Double,
    val voteCount: Int,
    val genreIds: List<Int>,
    val genres: List<String>
) {
    val ratingOutOfFive: Float
        get() = ((rating / 2.0).coerceIn(0.0, 5.0)).toFloat()
}

data class MovieDetail(
    val id: Int,
    val title: String,
    val overview: String,
    val posterPath: String?,
    val posterUrl: String?,
    val backdropUrl: String?,
    val releaseDate: String,
    val releaseYear: String,
    val runtimeMinutes: Int,
    val formattedRuntime: String,
    val rating: Double,
    val voteCount: Int,
    val genres: List<String>,
    val ageRating: String,
    val tagline: String
) {
    val ratingOutOfFive: Float
        get() = ((rating / 2.0).coerceIn(0.0, 5.0)).toFloat()
}
