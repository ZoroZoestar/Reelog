package com.kelompok3.reelog.data.repository

import com.kelompok3.reelog.core.NetworkResult
import com.kelompok3.reelog.core.safeApiCall
import com.kelompok3.reelog.data.local.WatchlistDao
import com.kelompok3.reelog.data.local.WatchlistEntity
import com.kelompok3.reelog.data.remote.ReelogApiService
import com.kelompok3.reelog.data.remote.WatchlistRequest
import com.kelompok3.reelog.data.remote.WatchlistStatusRequest
import com.kelompok3.reelog.domain.model.Movie
import com.kelompok3.reelog.domain.model.MovieDetail
import com.kelompok3.reelog.domain.model.WatchlistItem
import com.kelompok3.reelog.domain.model.WatchlistStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WatchlistRepository(
    private val watchlistDao: WatchlistDao,
    private val reelogApiService: ReelogApiService
) {
    /**
     * Single source of truth for the Watchlist UI.
     */
    fun observeWatchlist(userId: Int): Flow<List<WatchlistItem>> =
        watchlistDao.observeAll(userId).map { entities ->
            entities.map { it.toDomain() }
        }

    fun observeWatchlistByStatus(
        userId: Int,
        status: WatchlistStatus
    ): Flow<List<WatchlistItem>> =
        watchlistDao.observeByStatus(userId, status.apiValue).map { entities ->
            entities.map { it.toDomain() }
        }

    fun observeIsInWatchlist(userId: Int, tmdbId: Int): Flow<Boolean> =
        watchlistDao.observeIsInWatchlist(userId, tmdbId)

    /**
     * Pulls remote watchlist items and caches them into Room without throwing on network failures.
     */
    suspend fun syncWatchlist(userId: Int): NetworkResult<Unit> {
        return when (val result = safeApiCall { reelogApiService.getWatchlist(userId) }) {
            is NetworkResult.Success -> {
                val pendingLocalIds = watchlistDao.getAll(userId)
                    .filter { !it.isSynced }
                    .map { it.tmdbId }
                    .toSet()
                val remoteEntities = result.data
                    .map { it.toEntity(isSynced = true) }
                    .filterNot { it.tmdbId in pendingLocalIds }
                if (remoteEntities.isNotEmpty()) {
                    watchlistDao.upsertAll(remoteEntities)
                }
                NetworkResult.Success(Unit)
            }
            is NetworkResult.Error -> result
        }
    }

    suspend fun addToWatchlist(
        userId: Int,
        movie: Movie,
        status: WatchlistStatus = WatchlistStatus.MAU_DITONTON
    ): NetworkResult<Unit> = addEntityAndSync(movie.toWatchlistEntity(userId, status))

    suspend fun addToWatchlist(
        userId: Int,
        movieDetail: MovieDetail,
        status: WatchlistStatus = WatchlistStatus.MAU_DITONTON
    ): NetworkResult<Unit> = addEntityAndSync(movieDetail.toWatchlistEntity(userId, status))

    suspend fun updateWatchlistStatus(
        userId: Int,
        tmdbId: Int,
        status: WatchlistStatus
    ): NetworkResult<Unit> {
        val now = System.currentTimeMillis()
        watchlistDao.updateStatus(
            userId = userId,
            tmdbId = tmdbId,
            status = status.apiValue,
            isSynced = false,
            updatedAt = now
        )

        val current = watchlistDao.getByTmdbId(userId, tmdbId) ?: return NetworkResult.Success(Unit)
        val remoteId = current.remoteId ?: return syncEntityToRemote(current)

        return when (
            val result = safeApiCall {
                reelogApiService.updateWatchlistStatus(
                    watchlistId = remoteId,
                    request = WatchlistStatusRequest(status = status.apiValue)
                )
            }
        ) {
            is NetworkResult.Success -> {
                watchlistDao.upsert(current.copy(isSynced = true, updatedAt = System.currentTimeMillis()))
                NetworkResult.Success(Unit)
            }
            is NetworkResult.Error -> result
        }
    }

    suspend fun removeFromWatchlist(userId: Int, tmdbId: Int): NetworkResult<Unit> {
        val existing = watchlistDao.getByTmdbId(userId, tmdbId)
        watchlistDao.deleteByTmdbId(userId, tmdbId)

        val remoteId = existing?.remoteId ?: return NetworkResult.Success(Unit)
        return safeApiCall {
            val response = reelogApiService.deleteWatchlist(remoteId)
            if (!response.isSuccessful) {
                throw retrofit2.HttpException(response)
            }
        }
    }

    private suspend fun addEntityAndSync(entity: WatchlistEntity): NetworkResult<Unit> {
        watchlistDao.upsert(entity.copy(isSynced = false))
        return syncEntityToRemote(entity)
    }

    private suspend fun syncEntityToRemote(entity: WatchlistEntity): NetworkResult<Unit> {
        return when (
            val result = safeApiCall {
                reelogApiService.addWatchlist(
                    WatchlistRequest(
                        userId = entity.userId,
                        tmdbId = entity.tmdbId,
                        movieTitle = entity.title,
                        posterPath = entity.posterPath,
                        releaseYear = entity.releaseYear,
                        genres = entity.genres,
                        status = entity.status
                    )
                )
            }
        ) {
            is NetworkResult.Success -> {
                watchlistDao.upsert(
                    entity.copy(
                        remoteId = result.data.id,
                        isSynced = true,
                        updatedAt = System.currentTimeMillis()
                    )
                )
                NetworkResult.Success(Unit)
            }
            is NetworkResult.Error -> result
        }
    }
}
