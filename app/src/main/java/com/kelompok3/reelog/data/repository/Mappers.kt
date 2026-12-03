package com.kelompok3.reelog.data.repository

import com.kelompok3.reelog.core.NetworkModule
import com.kelompok3.reelog.data.local.WatchlistEntity
import com.kelompok3.reelog.data.remote.MovieDetailDto
import com.kelompok3.reelog.data.remote.MovieDto
import com.kelompok3.reelog.data.remote.ReviewDto
import com.kelompok3.reelog.data.remote.WatchlistDto
import com.kelompok3.reelog.domain.model.Movie
import com.kelompok3.reelog.domain.model.MovieDetail
import com.kelompok3.reelog.domain.model.Review
import com.kelompok3.reelog.domain.model.WatchlistItem
import com.kelompok3.reelog.domain.model.WatchlistStatus

private val tmdbGenreMap = mapOf(
    28 to "Aksi",
    12 to "Petualangan",
    16 to "Animasi",
    35 to "Komedi",
    80 to "Kriminal",
    99 to "Dokumenter",
    18 to "Drama",
    10751 to "Keluarga",
    14 to "Fantasi",
    36 to "Sejarah",
    27 to "Horor",
    10402 to "Musik",
    9648 to "Misteri",
    10749 to "Romansa",
    878 to "Fiksi Ilmiah",
    10770 to "Film TV",
    53 to "Thriller",
    10752 to "Perang",
    37 to "Western"
)

private fun extractYear(releaseDate: String?): String {
    return releaseDate?.take(4)?.takeIf { it.length == 4 }.orEmpty()
}

private fun formatRuntimeMinutes(runtime: Int?): String {
    if (runtime == null || runtime <= 0) return "-"
    val hours = runtime / 60
    val minutes = runtime % 60
    return when {
        hours > 0 && minutes > 0 -> "${hours}j ${minutes}m"
        hours > 0 -> "${hours}j"
        else -> "${minutes}m"
    }
}

fun MovieDto.toDomain(): Movie = Movie(
    id = id,
    title = title?.takeIf { it.isNotBlank() } ?: originalTitle.orEmpty(),
    overview = overview.orEmpty(),
    posterPath = posterPath,
    posterUrl = NetworkModule.buildTmdbImageUrl(posterPath),
    backdropUrl = NetworkModule.buildTmdbImageUrl(backdropPath, useBackdropSize = true),
    releaseDate = releaseDate.orEmpty(),
    releaseYear = extractYear(releaseDate),
    rating = voteAverage,
    voteCount = voteCount,
    genreIds = genreIds,
    genres = genreIds.mapNotNull { tmdbGenreMap[it] }
)

fun MovieDetailDto.toDomain(): MovieDetail {
    val minutes = runtime ?: 0
    return MovieDetail(
        id = id,
        title = title?.takeIf { it.isNotBlank() } ?: originalTitle.orEmpty(),
        overview = overview.orEmpty(),
        posterPath = posterPath,
        posterUrl = NetworkModule.buildTmdbImageUrl(posterPath),
        backdropUrl = NetworkModule.buildTmdbImageUrl(backdropPath, useBackdropSize = true),
        releaseDate = releaseDate.orEmpty(),
        releaseYear = extractYear(releaseDate),
        runtimeMinutes = minutes,
        formattedRuntime = formatRuntimeMinutes(minutes),
        rating = voteAverage,
        voteCount = voteCount,
        genres = genres.map { it.name },
        ageRating = if (adult) "17+" else "SU",
        tagline = tagline.orEmpty()
    )
}

fun ReviewDto.toDomain(): Review = Review(
    id = id,
    userId = userId,
    userName = userName?.takeIf { it.isNotBlank() } ?: "Pengguna",
    tmdbId = tmdbId,
    movieTitle = movieTitle.orEmpty(),
    posterPath = posterPath,
    posterUrl = NetworkModule.buildTmdbImageUrl(posterPath),
    movieYear = movieYear.orEmpty(),
    movieGenres = movieGenres.orEmpty(),
    movieRuntime = movieRuntime.orEmpty(),
    rating = rating.coerceIn(1, 5),
    reviewText = reviewText,
    watchedDate = watchedDate,
    containsSpoiler = containsSpoiler,
    createdAt = createdAt.orEmpty(),
    updatedAt = updatedAt.orEmpty()
)

fun WatchlistEntity.toDomain(): WatchlistItem = WatchlistItem(
    tmdbId = tmdbId,
    remoteId = remoteId,
    userId = userId,
    title = title,
    posterPath = posterPath,
    posterUrl = NetworkModule.buildTmdbImageUrl(posterPath),
    releaseYear = releaseYear,
    genres = genres,
    status = WatchlistStatus.fromValue(status),
    isSynced = isSynced,
    updatedAt = updatedAt
)

fun WatchlistDto.toEntity(isSynced: Boolean = true): WatchlistEntity = WatchlistEntity(
    userId = userId,
    tmdbId = tmdbId,
    remoteId = id,
    title = movieTitle.orEmpty(),
    posterPath = posterPath,
    releaseYear = releaseYear.orEmpty(),
    genres = genres.orEmpty(),
    status = WatchlistStatus.fromValue(status).apiValue,
    isSynced = isSynced,
    updatedAt = System.currentTimeMillis()
)

fun Movie.toWatchlistEntity(
    userId: Int,
    status: WatchlistStatus = WatchlistStatus.MAU_DITONTON
): WatchlistEntity = WatchlistEntity(
    userId = userId,
    tmdbId = id,
    remoteId = null,
    title = title,
    posterPath = posterPath,
    releaseYear = releaseYear,
    genres = genres.take(2).joinToString(", "),
    status = status.apiValue,
    isSynced = false,
    updatedAt = System.currentTimeMillis()
)

fun MovieDetail.toWatchlistEntity(
    userId: Int,
    status: WatchlistStatus = WatchlistStatus.MAU_DITONTON
): WatchlistEntity = WatchlistEntity(
    userId = userId,
    tmdbId = id,
    remoteId = null,
    title = title,
    posterPath = posterPath,
    releaseYear = releaseYear,
    genres = genres.take(2).joinToString(", "),
    status = status.apiValue,
    isSynced = false,
    updatedAt = System.currentTimeMillis()
)
