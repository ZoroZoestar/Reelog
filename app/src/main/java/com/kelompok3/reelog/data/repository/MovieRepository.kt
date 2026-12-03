package com.kelompok3.reelog.data.repository

import com.kelompok3.reelog.core.NetworkResult
import com.kelompok3.reelog.core.safeApiCall
import com.kelompok3.reelog.data.remote.MovieDto
import com.kelompok3.reelog.data.remote.TmdbApiService
import com.kelompok3.reelog.data.remote.TmdbPagedResponse
import com.kelompok3.reelog.domain.model.Movie
import com.kelompok3.reelog.domain.model.MovieDetail

class MovieRepository(
    private val tmdbApiService: TmdbApiService
) {
    suspend fun getTrendingMovies(page: Int = 1): NetworkResult<List<Movie>> =
        fetchMovieList { tmdbApiService.getTrendingMovies(page = page) }

    suspend fun getPopularMovies(page: Int = 1): NetworkResult<List<Movie>> =
        fetchMovieList { tmdbApiService.getPopularMovies(page = page) }

    suspend fun getNowPlayingMovies(page: Int = 1): NetworkResult<List<Movie>> =
        fetchMovieList { tmdbApiService.getNowPlayingMovies(page = page) }

    suspend fun getIndonesianMovies(page: Int = 1): NetworkResult<List<Movie>> =
        fetchMovieList { tmdbApiService.getIndonesianMovies(page = page) }

    suspend fun searchMovies(query: String, page: Int = 1): NetworkResult<List<Movie>> {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return NetworkResult.Success(emptyList())
        return fetchMovieList { tmdbApiService.searchMovies(query = trimmed, page = page) }
    }

    suspend fun getMovieDetail(movieId: Int): NetworkResult<MovieDetail> {
        return safeApiCall {
            val detailId = tmdbApiService.getMovieDetail(movieId = movieId, language = "id-ID")
            val resolvedDetail = if (detailId.overview.isNullOrBlank()) {
                val fallback = tmdbApiService.getMovieDetail(movieId = movieId, language = "en-US")
                detailId.copy(overview = fallback.overview)
            } else {
                detailId
            }
            resolvedDetail.toDomain()
        }
    }

    private suspend inline fun fetchMovieList(
        crossinline call: suspend () -> TmdbPagedResponse<MovieDto>
    ): NetworkResult<List<Movie>> {
        return safeApiCall { call().results.map { it.toDomain() } }
    }
}
