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
import retrofit2.HttpException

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

    // [CANTIKA] baru
    fun observePendingCount(userId: Int): Flow<Int> =
        watchlistDao.observePendingCount(userId)

    // [CANTIKA] baru
    suspend fun isInWatchlist(userId: Int, tmdbId: Int): Boolean =
        watchlistDao.getByTmdbId(userId, tmdbId)?.isDeleted == false

    /**
     * Pulls remote watchlist items and caches them into Room without throwing on network failures.
     */
    suspend fun syncWatchlist(userId: Int): NetworkResult<Unit> {
        // [CANTIKA] 1. Kirim dulu perubahan yang tertunda (dibuat saat offline)
        val pushResult = pushPending(userId)
        if (pushResult is NetworkResult.Error) return pushResult

        // 2. Ambil data terbaru dari server lalu simpan ke Room
        return when (val result = safeApiCall { reelogApiService.getWatchlist(userId) }) {
            is NetworkResult.Success -> {
                val localItems = watchlistDao.getAll(userId)
                val localById = localItems.associateBy { it.tmdbId }
                val pendingLocalIds = localItems
                    .filter { !it.isSynced }
                    .map { it.tmdbId }
                    .toSet()
                val remoteIds = result.data.map { it.tmdbId }.toSet()

                // [CANTIKA] Hapus cache yang sudah tidak ada di server
                localItems
                    .filter { it.isSynced && it.tmdbId !in remoteIds }
                    .forEach { watchlistDao.deleteByTmdbId(userId, it.tmdbId) }

                val remoteEntities = result.data
                    .map { dto ->
                        val entity = dto.toEntity(isSynced = true)
                        // [CANTIKA] Pakai waktu lokal supaya urutan grid tidak berubah tiap sinkron
                        localById[dto.tmdbId]?.let { entity.copy(updatedAt = it.updatedAt) } ?: entity
                    }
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

    // [CANTIKA] baru: mengembalikan film yang baru dihapus (tombol "Urungkan")
    suspend fun restore(item: WatchlistItem): NetworkResult<Unit> = addEntityAndSync(
        WatchlistEntity(
            userId = item.userId,
            tmdbId = item.tmdbId,
            title = item.title,
            posterPath = item.posterPath,
            releaseYear = item.releaseYear,
            genres = item.genres,
            status = item.status.apiValue
        )
    )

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

    // [CANTIKA] diubah: kalau gagal (offline), film ditandai isDeleted dulu supaya
    // tidak muncul lagi saat sinkron, lalu dihapus ke server pada sinkron berikutnya.
    suspend fun removeFromWatchlist(userId: Int, tmdbId: Int): NetworkResult<Unit> {
        val existing = watchlistDao.getByTmdbId(userId, tmdbId) ?: return NetworkResult.Success(Unit)

        if (existing.remoteId == null) {
            watchlistDao.deleteByTmdbId(userId, tmdbId)
            return NetworkResult.Success(Unit)
        }

        val deleted = existing.copy(
            isDeleted = true,
            isSynced = false,
            updatedAt = System.currentTimeMillis()
        )
        watchlistDao.upsert(deleted)
        return deleteRemote(deleted)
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

    // [CANTIKA] baru: kirim semua perubahan tertunda ke server
    private suspend fun pushPending(userId: Int): NetworkResult<Unit> {
        for (entity in watchlistDao.getPending(userId)) {
            val result = if (entity.isDeleted) deleteRemote(entity) else syncEntityToRemote(entity)
            if (result is NetworkResult.Error) return result
        }
        return NetworkResult.Success(Unit)
    }

    // [CANTIKA] baru: DELETE ke server, baru hapus permanen dari Room kalau berhasil
    private suspend fun deleteRemote(entity: WatchlistEntity): NetworkResult<Unit> {
        val remoteId = entity.remoteId
        if (remoteId == null) {
            watchlistDao.deleteByTmdbId(entity.userId, entity.tmdbId)
            return NetworkResult.Success(Unit)
        }

        val result = safeApiCall {
            val response = reelogApiService.deleteWatchlist(remoteId)
            if (!response.isSuccessful && response.code() != 404) {
                throw HttpException(response)
            }
            Unit
        }
        if (result is NetworkResult.Success) {
            watchlistDao.deleteByTmdbId(entity.userId, entity.tmdbId)
        }
        return result
    }
}
