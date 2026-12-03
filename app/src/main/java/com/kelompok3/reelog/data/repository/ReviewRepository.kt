package com.kelompok3.reelog.data.repository

import com.kelompok3.reelog.core.NetworkResult
import com.kelompok3.reelog.core.SessionManager
import com.kelompok3.reelog.core.safeApiCall
import com.kelompok3.reelog.data.remote.ReelogApiService
import com.kelompok3.reelog.data.remote.ReviewRequest
import com.kelompok3.reelog.data.remote.ReviewUpdateRequest
import com.kelompok3.reelog.domain.model.Review

class ReviewRepository(
    private val reelogApiService: ReelogApiService,
    private val sessionManager: SessionManager
) {
    suspend fun getMovieReviews(tmdbId: Int): NetworkResult<List<Review>> {
        return safeApiCall {
            reelogApiService.getMovieReviews(tmdbId).map { it.toDomain() }
        }
    }

    suspend fun getMyReviews(): NetworkResult<List<Review>> {
        val userId = sessionManager.getUserId()
            ?: return NetworkResult.Error("Sesi pengguna tidak ditemukan. Silakan masuk kembali.")
        return safeApiCall {
            reelogApiService.getUserReviews(userId).map { it.toDomain() }
        }
    }

    suspend fun createReview(
        tmdbId: Int,
        movieTitle: String,
        posterPath: String?,
        movieYear: String,
        movieGenres: String,
        movieRuntime: String,
        rating: Int,
        reviewText: String,
        watchedDate: String,
        containsSpoiler: Boolean
    ): NetworkResult<Review> {
        val userId = sessionManager.getUserId()
            ?: return NetworkResult.Error("Sesi pengguna tidak ditemukan. Silakan masuk kembali.")
        return safeApiCall {
            reelogApiService.createReview(
                ReviewRequest(
                    userId = userId,
                    tmdbId = tmdbId,
                    movieTitle = movieTitle,
                    posterPath = posterPath,
                    movieYear = movieYear,
                    movieGenres = movieGenres,
                    movieRuntime = movieRuntime,
                    rating = rating,
                    reviewText = reviewText.trim(),
                    watchedDate = watchedDate,
                    containsSpoiler = containsSpoiler
                )
            ).toDomain()
        }
    }

    suspend fun updateReview(
        reviewId: Int,
        rating: Int,
        reviewText: String,
        watchedDate: String,
        containsSpoiler: Boolean
    ): NetworkResult<Review> {
        return safeApiCall {
            reelogApiService.updateReview(
                reviewId = reviewId,
                request = ReviewUpdateRequest(
                    rating = rating,
                    reviewText = reviewText.trim(),
                    watchedDate = watchedDate,
                    containsSpoiler = containsSpoiler
                )
            ).toDomain()
        }
    }

    suspend fun deleteReview(reviewId: Int): NetworkResult<Unit> {
        return safeApiCall {
            val response = reelogApiService.deleteReview(reviewId)
            if (!response.isSuccessful) {
                throw retrofit2.HttpException(response)
            }
        }
    }
}
