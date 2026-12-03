package com.kelompok3.reelog.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ReelogApiService {

    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): AuthResponse

    @POST("api/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): AuthResponse

    @POST("api/reviews")
    suspend fun createReview(
        @Body request: ReviewRequest
    ): ReviewDto

    @GET("api/reviews")
    suspend fun getUserReviews(
        @Query("user_id") userId: Int
    ): List<ReviewDto>

    @GET("api/reviews/movie/{tmdb_id}")
    suspend fun getMovieReviews(
        @Path("tmdb_id") tmdbId: Int
    ): List<ReviewDto>

    @PUT("api/reviews/{id}")
    suspend fun updateReview(
        @Path("id") reviewId: Int,
        @Body request: ReviewUpdateRequest
    ): ReviewDto

    @DELETE("api/reviews/{id}")
    suspend fun deleteReview(
        @Path("id") reviewId: Int
    ): Response<Unit>

    @GET("api/watchlist")
    suspend fun getWatchlist(
        @Query("user_id") userId: Int
    ): List<WatchlistDto>

    @POST("api/watchlist")
    suspend fun addWatchlist(
        @Body request: WatchlistRequest
    ): WatchlistDto

    @PATCH("api/watchlist/{id}")
    suspend fun updateWatchlistStatus(
        @Path("id") watchlistId: Int,
        @Body request: WatchlistStatusRequest
    ): WatchlistDto

    @DELETE("api/watchlist/{id}")
    suspend fun deleteWatchlist(
        @Path("id") watchlistId: Int
    ): Response<Unit>
}
