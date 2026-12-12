package com.kelompok3.reelog.core

import android.content.Context
import com.kelompok3.reelog.data.local.ReelogDatabase
import com.kelompok3.reelog.data.remote.ReelogApiService
import com.kelompok3.reelog.data.remote.TmdbApiService
import com.kelompok3.reelog.data.repository.AuthRepository
import com.kelompok3.reelog.data.repository.MovieRepository
import com.kelompok3.reelog.data.repository.WatchlistRepository

/**
 * Simple manual dependency container for Reelog.
 */
class ReelogAppContainer(context: Context) {

    private val appContext = context.applicationContext

    val sessionManager: SessionManager by lazy {
        SessionManager(appContext)
    }

    val database: ReelogDatabase by lazy {
        ReelogDatabase.getInstance(appContext)
    }

    val tmdbApiService: TmdbApiService by lazy {
        NetworkModule.createTmdbApiService()
    }

    val reelogApiService: ReelogApiService by lazy {
        NetworkModule.createReelogApiService(sessionManager)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(
            reelogApiService = reelogApiService,
            sessionManager = sessionManager
        )
    }

    val movieRepository: MovieRepository by lazy {
        MovieRepository(
            tmdbApiService = tmdbApiService
        )
    }

    // [CANTIKA] Repository Watchlist (Room + Retrofit)
    val watchlistRepository: WatchlistRepository by lazy {
        WatchlistRepository(
            watchlistDao = database.watchlistDao(),
            reelogApiService = reelogApiService
        )
    }
}
