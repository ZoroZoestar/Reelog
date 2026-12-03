package com.kelompok3.reelog.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApiService {

    @GET("trending/movie/week")
    suspend fun getTrendingMovies(
        @Query("language") language: String = "id-ID",
        @Query("page") page: Int = 1
    ): TmdbPagedResponse<MovieDto>

    @GET("movie/popular")
    suspend fun getPopularMovies(
        @Query("language") language: String = "id-ID",
        @Query("page") page: Int = 1
    ): TmdbPagedResponse<MovieDto>

    @GET("movie/now_playing")
    suspend fun getNowPlayingMovies(
        @Query("language") language: String = "id-ID",
        @Query("page") page: Int = 1
    ): TmdbPagedResponse<MovieDto>

    @GET("discover/movie")
    suspend fun getIndonesianMovies(
        @Query("with_origin_country") originCountry: String = "ID",
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("language") language: String = "id-ID",
        @Query("page") page: Int = 1
    ): TmdbPagedResponse<MovieDto>

    @GET("search/movie")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("language") language: String = "id-ID",
        @Query("page") page: Int = 1
    ): TmdbPagedResponse<MovieDto>

    @GET("movie/{movie_id}")
    suspend fun getMovieDetail(
        @Path("movie_id") movieId: Int,
        @Query("language") language: String = "id-ID"
    ): MovieDetailDto
}
