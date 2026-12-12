package com.kelompok3.reelog.ui.screens.watchlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kelompok3.reelog.core.NetworkResult
import com.kelompok3.reelog.core.SessionManager
import com.kelompok3.reelog.data.repository.WatchlistRepository
import com.kelompok3.reelog.domain.model.Movie
import com.kelompok3.reelog.domain.model.MovieDetail
import com.kelompok3.reelog.domain.model.WatchlistItem
import com.kelompok3.reelog.domain.model.WatchlistStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Semua data yang ditampilkan layar Watchlist. */
data class WatchlistUiState(
    val tabAktif: WatchlistStatus = WatchlistStatus.MAU_DITONTON,
    val mauDitonton: List<WatchlistItem> = emptyList(),
    val sudahDitonton: List<WatchlistItem> = emptyList(),
    val sedangMemuat: Boolean = true,
    val sedangSinkron: Boolean = false,
    val belumSinkron: Int = 0
) {
    /** Daftar film sesuai tab yang sedang dipilih. */
    val daftarTampil: List<WatchlistItem>
        get() = if (tabAktif == WatchlistStatus.MAU_DITONTON) mauDitonton else sudahDitonton
}

/** Aksi yang bisa dibatalkan lewat tombol "Urungkan" di Snackbar. */
sealed interface AksiUrungkan {
    data class BatalTandai(val tmdbId: Int) : AksiUrungkan
    data class Kembalikan(val film: WatchlistItem) : AksiUrungkan
}

/** Pesan untuk Snackbar. */
data class PesanWatchlist(
    val teks: String,
    val urungkan: AksiUrungkan? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class WatchlistViewModel(
    private val repository: WatchlistRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    // ID user yang sedang login (null kalau belum terbaca dari DataStore)
    private val idUser: StateFlow<Int?> = sessionManager.sessionFlow
        .map { sesi -> sesi.userId.takeIf { it > 0 } }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val tabAktif = MutableStateFlow(WatchlistStatus.MAU_DITONTON)
    private val sedangSinkron = MutableStateFlow(false)

    // Data dari Room. null = belum selesai dibaca (tampilkan loading)
    private val daftarFilm: Flow<List<WatchlistItem>?> = idUser.flatMapLatest { id ->
        if (id == null) flowOf(null) else repository.observeWatchlist(id)
    }

    private val jumlahBelumSinkron: Flow<Int> = idUser.flatMapLatest { id ->
        if (id == null) flowOf(0) else repository.observePendingCount(id)
    }

    val uiState: StateFlow<WatchlistUiState> = combine(
        daftarFilm,
        jumlahBelumSinkron,
        tabAktif,
        sedangSinkron
    ) { film, belumSinkron, tab, sinkron ->
        WatchlistUiState(
            tabAktif = tab,
            mauDitonton = film.orEmpty().filter { it.status == WatchlistStatus.MAU_DITONTON },
            sudahDitonton = film.orEmpty().filter { it.status == WatchlistStatus.SUDAH_DITONTON },
            sedangMemuat = film == null,
            sedangSinkron = sinkron,
            belumSinkron = belumSinkron
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WatchlistUiState()
    )

    private val _pesan = Channel<PesanWatchlist>(Channel.BUFFERED)
    val pesan: Flow<PesanWatchlist> = _pesan.receiveAsFlow()

    init {
        // Begitu user diketahui, ambil data terbaru dari server.
        // Kalau offline, layar tetap menampilkan data yang tersimpan di Room.
        viewModelScope.launch(Dispatchers.IO) {
            idUser.filterNotNull().collect { id ->
                repository.syncWatchlist(id)
            }
        }
    }

    fun pilihTab(tab: WatchlistStatus) {
        tabAktif.value = tab
    }

    /** Tarik layar ke bawah: kirim perubahan tertunda + ambil data terbaru. */
    fun sinkron() {
        viewModelScope.launch(Dispatchers.IO) {
            val id = ambilIdUser() ?: return@launch
            sedangSinkron.value = true
            val hasil = repository.syncWatchlist(id)
            sedangSinkron.value = false
            if (hasil is NetworkResult.Error) {
                _pesan.send(PesanWatchlist("Gagal terhubung ke server. Menampilkan data di perangkat."))
            }
        }
    }

    fun tandaiDitonton(film: WatchlistItem) {
        ubahStatus(
            film = film,
            status = WatchlistStatus.SUDAH_DITONTON,
            teks = "\"${film.title}\" ditandai sudah ditonton",
            urungkan = AksiUrungkan.BatalTandai(film.tmdbId)
        )
    }

    fun batalTandai(film: WatchlistItem) {
        ubahStatus(
            film = film,
            status = WatchlistStatus.MAU_DITONTON,
            teks = "\"${film.title}\" dipindah ke Mau Ditonton",
            urungkan = null
        )
    }

    fun hapus(film: WatchlistItem) {
        viewModelScope.launch(Dispatchers.IO) {
            val id = ambilIdUser() ?: return@launch
            val hasil = repository.removeFromWatchlist(id, film.tmdbId)
            _pesan.send(
                PesanWatchlist(
                    teks = pesanSinkron("\"${film.title}\" dihapus dari Watchlist", hasil),
                    urungkan = AksiUrungkan.Kembalikan(film)
                )
            )
        }
    }

    fun urungkan(aksi: AksiUrungkan) {
        viewModelScope.launch(Dispatchers.IO) {
            val id = ambilIdUser() ?: return@launch
            when (aksi) {
                is AksiUrungkan.BatalTandai ->
                    repository.updateWatchlistStatus(id, aksi.tmdbId, WatchlistStatus.MAU_DITONTON)
                is AksiUrungkan.Kembalikan ->
                    repository.restore(aksi.film)
            }
        }
    }

    // ----- Dipakai halaman lain (Detail Film F2 / Jelajah) -----

    /** true kalau film sudah ada di Watchlist. Untuk tombol "+ Watchlist" di Detail. */
    fun cekDiWatchlist(tmdbId: Int): Flow<Boolean> = idUser.flatMapLatest { id ->
        if (id == null) flowOf(false) else repository.observeIsInWatchlist(id, tmdbId)
    }

    /** Tombol di Detail: tambah kalau belum ada, hapus kalau sudah ada. Hasilnya teks untuk Snackbar. */
    suspend fun tambahAtauHapus(film: MovieDetail): String = withContext(Dispatchers.IO) {
        val id = ambilIdUser() ?: return@withContext SESI_HILANG
        if (repository.isInWatchlist(id, film.id)) {
            pesanSinkron("Dihapus dari Watchlist", repository.removeFromWatchlist(id, film.id))
        } else {
            pesanSinkron("Ditambahkan ke Watchlist", repository.addToWatchlist(id, film))
        }
    }

    /** Tambah film dari daftar Jelajah. Hasilnya teks untuk Toast. */
    suspend fun tambahFilm(film: Movie): String = withContext(Dispatchers.IO) {
        val id = ambilIdUser() ?: return@withContext SESI_HILANG
        if (repository.isInWatchlist(id, film.id)) {
            "\"${film.title}\" sudah ada di Watchlist"
        } else {
            pesanSinkron("\"${film.title}\" ditambahkan ke Watchlist", repository.addToWatchlist(id, film))
        }
    }

    private fun ubahStatus(
        film: WatchlistItem,
        status: WatchlistStatus,
        teks: String,
        urungkan: AksiUrungkan?
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val id = ambilIdUser() ?: return@launch
            val hasil = repository.updateWatchlistStatus(id, film.tmdbId, status)
            _pesan.send(PesanWatchlist(pesanSinkron(teks, hasil), urungkan))
        }
    }

    private suspend fun ambilIdUser(): Int? = idUser.value ?: sessionManager.getUserId()

    // Kalau gagal kirim ke server, beri tahu bahwa data tetap tersimpan di HP
    private fun pesanSinkron(teks: String, hasil: NetworkResult<Unit>): String =
        if (hasil is NetworkResult.Error) "$teks (offline, disinkronkan nanti)" else teks

    companion object {
        private const val SESI_HILANG = "Sesi tidak ditemukan. Silakan masuk kembali."

        fun factory(
            repository: WatchlistRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(WatchlistViewModel::class.java)) {
                    return WatchlistViewModel(repository, sessionManager) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }
}
