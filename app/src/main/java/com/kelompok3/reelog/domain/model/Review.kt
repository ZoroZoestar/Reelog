package com.kelompok3.reelog.domain.model

data class Review(
    val id: Int,
    val userId: Int,
    val userName: String,
    val tmdbId: Int,
    val movieTitle: String,
    val posterPath: String?,
    val posterUrl: String?,
    val movieYear: String,
    val movieGenres: String,
    val movieRuntime: String,
    val rating: Int,
    val reviewText: String,
    val watchedDate: String,
    val containsSpoiler: Boolean,
    val createdAt: String,
    val updatedAt: String
)
