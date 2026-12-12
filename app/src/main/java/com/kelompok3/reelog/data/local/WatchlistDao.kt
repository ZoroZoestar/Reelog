package com.kelompok3.reelog.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchlistDao {

    // [CANTIKA] + "AND isDeleted = 0" supaya film yang sudah dihapus tidak tampil
    @Query("SELECT * FROM watchlist WHERE userId = :userId AND isDeleted = 0 ORDER BY updatedAt DESC")
    fun observeAll(userId: Int): Flow<List<WatchlistEntity>>

    @Query("SELECT * FROM watchlist WHERE userId = :userId")
    suspend fun getAll(userId: Int): List<WatchlistEntity>

    // [CANTIKA] + "AND isDeleted = 0"
    @Query("SELECT * FROM watchlist WHERE userId = :userId AND status = :status AND isDeleted = 0 ORDER BY updatedAt DESC")
    fun observeByStatus(userId: Int, status: String): Flow<List<WatchlistEntity>>

    // [CANTIKA] + "AND isDeleted = 0"
    @Query("SELECT EXISTS(SELECT 1 FROM watchlist WHERE userId = :userId AND tmdbId = :tmdbId AND isDeleted = 0)")
    fun observeIsInWatchlist(userId: Int, tmdbId: Int): Flow<Boolean>

    @Query("SELECT * FROM watchlist WHERE userId = :userId AND tmdbId = :tmdbId LIMIT 1")
    suspend fun getByTmdbId(userId: Int, tmdbId: Int): WatchlistEntity?

    // [CANTIKA] baru: perubahan yang belum terkirim ke server
    @Query("SELECT * FROM watchlist WHERE userId = :userId AND isSynced = 0")
    suspend fun getPending(userId: Int): List<WatchlistEntity>

    // [CANTIKA] baru: jumlah perubahan yang belum terkirim (untuk info di layar)
    @Query("SELECT COUNT(*) FROM watchlist WHERE userId = :userId AND isSynced = 0")
    fun observePendingCount(userId: Int): Flow<Int>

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
