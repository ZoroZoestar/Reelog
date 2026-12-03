package com.kelompok3.reelog.domain.model

enum class WatchlistStatus(
    val apiValue: String,
    val label: String
) {
    MAU_DITONTON(apiValue = "mau_ditonton", label = "Mau Ditonton"),
    SUDAH_DITONTON(apiValue = "sudah_ditonton", label = "Sudah Ditonton");

    companion object {
        fun fromValue(value: String?): WatchlistStatus {
            return entries.firstOrNull {
                it.apiValue.equals(value, ignoreCase = true)
            } ?: MAU_DITONTON
        }
    }
}

data class WatchlistItem(
    val tmdbId: Int,
    val remoteId: Int?,
    val userId: Int,
    val title: String,
    val posterPath: String?,
    val posterUrl: String?,
    val releaseYear: String,
    val genres: String,
    val status: WatchlistStatus,
    val isSynced: Boolean,
    val updatedAt: Long
)
