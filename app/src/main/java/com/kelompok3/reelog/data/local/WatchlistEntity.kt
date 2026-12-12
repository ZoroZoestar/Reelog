package com.kelompok3.reelog.data.local

import androidx.room.Entity

@Entity(
    tableName = "watchlist",
    primaryKeys = ["userId", "tmdbId"]
)
data class WatchlistEntity(
    val userId: Int,
    val tmdbId: Int,
    val remoteId: Int? = null,
    val title: String,
    val posterPath: String? = null,
    val releaseYear: String = "",
    val genres: String = "",
    val status: String = STATUS_MAU_DITONTON,
    val isSynced: Boolean = false,
    // [CANTIKA] true = sudah dihapus user tapi server belum tahu (dihapus saat offline).
    // Disembunyikan dari layar, lalu dihapus permanen setelah server berhasil menghapus.
    val isDeleted: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val STATUS_MAU_DITONTON = "mau_ditonton"
        const val STATUS_SUDAH_DITONTON = "sudah_ditonton"
    }
}
