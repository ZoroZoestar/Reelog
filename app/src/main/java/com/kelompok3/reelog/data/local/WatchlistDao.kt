package com.kelompok3.reelog.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchlistDao {

    @Query("SELECT * FROM watchlist WHERE userId = :userId ORDER BY updatedAt DESC")
    fun observeAll(userId: Int): Flow<List<WatchlistEntity>>

    @Query("SELECT * FROM watchlist WHERE userId = :userId")
    suspend fun getAll(userId: Int): List<WatchlistEntity>

    @Query("SELECT * FROM watchlist WHERE userId = :userId AND status = :status ORDER BY updatedAt DESC")
    fun observeByStatus(userId: Int, status: String): Flow<List<WatchlistEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM watchlist WHERE userId = :userId AND tmdbId = :tmdbId)")
    fun observeIsInWatchlist(userId: Int, tmdbId: Int): Flow<Boolean>

    @Query("SELECT * FROM watchlist WHERE userId = :userId AND tmdbId = :tmdbId LIMIT 1")
    suspend fun getByTmdbId(userId: Int, tmdbId: Int): WatchlistEntity?

    @Upsert
    suspend fun upsert(item: WatchlistEntity)

    @Upsert
    suspend fun upsertAll(items: List<WatchlistEntity>)

    @Query(
        "UPDATE watchlist SET status = :status, isSynced = :isSynced, updatedAt = :updatedAt " +
            "WHERE userId = :userId AND tmdbId = :tmdbId"
    )
    suspend fun updateStatus(
        userId: Int,
        tmdbId: Int,
        status: String,
        isSynced: Boolean = false,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query("DELETE FROM watchlist WHERE userId = :userId AND tmdbId = :tmdbId")
    suspend fun deleteByTmdbId(userId: Int, tmdbId: Int)

    @Query("DELETE FROM watchlist WHERE userId = :userId")
    suspend fun clearByUser(userId: Int)
}
