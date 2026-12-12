package com.kelompok3.reelog.ui.screens.watchlist

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kelompok3.reelog.domain.model.WatchlistItem
import com.kelompok3.reelog.domain.model.WatchlistStatus
import com.kelompok3.reelog.ui.components.ReelogBottomBar
import com.kelompok3.reelog.ui.components.ReelogBottomTab
import com.kelompok3.reelog.ui.screens.explore.MoviePosterImage
import com.kelompok3.reelog.ui.theme.CardWhite
import com.kelompok3.reelog.ui.theme.Charcoal
import com.kelompok3.reelog.ui.theme.Peach
import com.kelompok3.reelog.ui.theme.PeachDark
import com.kelompok3.reelog.ui.theme.PeachLight
import com.kelompok3.reelog.ui.theme.ReelogTheme
import com.kelompok3.reelog.ui.theme.SuccessContainerLight
import com.kelompok3.reelog.ui.theme.SuccessGreen
import com.kelompok3.reelog.ui.theme.TextSecondary
import com.kelompok3.reelog.ui.theme.TextTertiary
import com.kelompok3.reelog.ui.theme.WarmCream
import com.kelompok3.reelog.ui.theme.WarmOutline
import kotlinx.coroutines.launch

// Warna tab terpilih, diambil dari mockup Screen 05 di poster proposal
private val PeachTab = Color(0xFFF9C4AE)

// Perbandingan lebar : tinggi poster di mockup (140 : 180)
private const val RASIO_POSTER = 0.78f

/**
 * Screen 05 — Watchlist (F4).
 * Tampilan mengikuti mockup proposal: judul + subjudul, tab "Mau Ditonton (n)" /
 * "Sudah Ditonton (n)", grid poster 2 kolom, tombol X di pojok poster,
 * dan tombol "Tandai ditonton" di bawah judul film.
 */
@Composable
fun WatchlistScreen(
    viewModel: WatchlistViewModel,
    keJelajah: () -> Unit,
    pilihTabBawah: (ReelogBottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    // Tampilkan pesan dari ViewModel sebagai Snackbar (+ tombol "Urungkan")
    LaunchedEffect(viewModel) {
        viewModel.pesan.collect { pesan ->
            snackbar.currentSnackbarData?.dismiss()
            launch {
                val aksi = pesan.urungkan
                val hasil = snackbar.showSnackbar(
                    message = pesan.teks,
                    actionLabel = if (aksi != null) "Urungkan" else null,
                    duration = SnackbarDuration.Short
                )
                if (hasil == SnackbarResult.ActionPerformed && aksi != null) {
                    viewModel.urungkan(aksi)
                }
            }
        }
    }

    IsiWatchlist(
        state = state,
        snackbar = snackbar,
        pilihTab = viewModel::pilihTab,
        sinkron = viewModel::sinkron,
        tandaiDitonton = viewModel::tandaiDitonton,
        batalTandai = viewModel::batalTandai,
        hapus = viewModel::hapus,
        keJelajah = keJelajah,
        pilihTabBawah = pilihTabBawah,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun IsiWatchlist(
    state: WatchlistUiState,
    snackbar: SnackbarHostState,
    pilihTab: (WatchlistStatus) -> Unit,
    sinkron: () -> Unit,
    tandaiDitonton: (WatchlistItem) -> Unit,
    batalTandai: (WatchlistItem) -> Unit,
    hapus: (WatchlistItem) -> Unit,
    keJelajah: () -> Unit,
    pilihTabBawah: (ReelogBottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    // Posisi scroll disimpan per tab. rememberLazyGridState memakai rememberSaveable,
    // jadi posisi scroll tidak hilang saat layar diputar.
    val scrollMau = rememberLazyGridState()
    val scrollSudah = rememberLazyGridState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = WarmCream,
        snackbarHost = { SnackbarHost(hostState = snackbar) },
        bottomBar = {
            ReelogBottomBar(
                currentRoute = ReelogBottomTab.WATCHLIST.route,
                onTabSelected = pilihTabBawah
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            HeaderWatchlist(
                belumSinkron = state.belumSinkron,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 6.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            TabStatus(
                tabAktif = state.tabAktif,
                jumlahMau = state.mauDitonton.size,
                jumlahSudah = state.sudahDitonton.size,
                pilihTab = pilihTab,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            PullToRefreshBox(
                isRefreshing = state.sedangSinkron,
                onRefresh = sinkron,
                modifier = Modifier.fillMaxSize()
            ) {
                when {
                    state.sedangMemuat -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = PeachDark)
                        }
                    }

                    state.daftarTampil.isEmpty() -> {
                        TampilanKosong(
                            tabAktif = state.tabAktif,
                            keJelajah = keJelajah
                        )
                    }

                    else -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            state = if (state.tabAktif == WatchlistStatus.MAU_DITONTON) scrollMau else scrollSudah,
                            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(
                                items = state.daftarTampil,
                                key = { it.tmdbId }
                            ) { film ->
                                KartuFilm(
                                    film = film,
                                    tandaiDitonton = { tandaiDitonton(film) },
                                    batalTandai = { batalTandai(film) },
                                    hapus = { hapus(film) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Judul "Watchlist" + subjudul, sesuai mockup. */
@Composable
private fun HeaderWatchlist(
    belumSinkron: Int,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Watchlist",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Charcoal
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "Film yang mau kamu tonton nanti",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        // Hanya muncul kalau ada perubahan yang belum terkirim (misalnya saat offline)
        if (belumSinkron > 0) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CloudOff,
                    contentDescription = null,
                    tint = TextTertiary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "$belumSinkron perubahan belum tersinkron",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary
                )
            }
        }
    }
}

/** Tab "Mau Ditonton (n)" | "Sudah Ditonton (n)" dalam kotak putih. */
@Composable
private fun TabStatus(
    tabAktif: WatchlistStatus,
    jumlahMau: Int,
    jumlahSudah: Int,
    pilihTab: (WatchlistStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, WarmOutline)
    ) {
        Row(modifier = Modifier.padding(4.dp)) {
            WatchlistStatus.entries.forEach { status ->
                val terpilih = status == tabAktif
                val jumlah = if (status == WatchlistStatus.MAU_DITONTON) jumlahMau else jumlahSudah
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (terpilih) PeachTab else Color.Transparent)
                        .clickable(role = Role.Tab) { pilihTab(status) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${status.label} ($jumlah)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (terpilih) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (terpilih) Charcoal else TextSecondary
                    )
                }
            }
        }
    }
}

/** Satu kartu di grid: poster + tombol X, judul, tahun · genre, tombol status. */
@Composable
private fun KartuFilm(
    film: WatchlistItem,
    tandaiDitonton: () -> Unit,
    batalTandai: () -> Unit,
    hapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Contoh hasil: "2025 · Sci-fi" (genre pertama saja, seperti di mockup)
    val genreUtama = film.genres.split(",").first().trim()
    val info = listOf(film.releaseYear, genreUtama)
        .filter { it.isNotBlank() }
        .joinToString(" · ")
        .ifBlank { "-" }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(RASIO_POSTER)
                .clip(RoundedCornerShape(12.dp))
        ) {
            // Poster dari TMDB (memakai komponen yang sama dengan halaman Jelajah)
            MoviePosterImage(
                imageUrl = film.posterUrl,
                title = film.title,
                modifier = Modifier.fillMaxSize()
            )
            // Tombol X (hapus) di pojok kanan atas poster
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Charcoal.copy(alpha = 0.55f))
                    .clickable(onClickLabel = "Hapus dari Watchlist", onClick = hapus),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Hapus ${film.title}",
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = film.title.ifBlank { "Tanpa Judul" },
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = Charcoal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = info,
            style = MaterialTheme.typography.labelSmall,
            color = TextTertiary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (film.status == WatchlistStatus.MAU_DITONTON) {
            TombolStatus(
                teks = "Tandai ditonton",
                warnaLatar = Color.Transparent,
                warnaGaris = WarmOutline,
                warnaTeks = Charcoal,
                ikonPenuh = false,
                onClick = tandaiDitonton
            )
        } else {
            TombolStatus(
                teks = "Sudah ditonton",
                warnaLatar = SuccessContainerLight,
                warnaGaris = SuccessGreen.copy(alpha = 0.3f),
                warnaTeks = SuccessGreen,
                ikonPenuh = true,
                onClick = batalTandai
            )
        }
    }
}

/** Tombol kecil berbentuk pil dengan ikon centang hijau. */
@Composable
private fun TombolStatus(
    teks: String,
    warnaLatar: Color,
    warnaGaris: Color,
    warnaTeks: Color,
    ikonPenuh: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = warnaLatar,
        border = BorderStroke(1.dp, warnaGaris)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = if (ikonPenuh) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = SuccessGreen,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = teks,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = warnaTeks
            )
        }
    }
}

/** Tampilan saat daftar kosong. */
@Composable
private fun TampilanKosong(
    tabAktif: WatchlistStatus,
    keJelajah: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tabMau = tabAktif == WatchlistStatus.MAU_DITONTON

    // verticalScroll supaya "tarik untuk refresh" tetap bisa walau daftar kosong
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(PeachLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (tabMau) Icons.Outlined.BookmarkBorder else Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = PeachDark,
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = if (tabMau) "Watchlist-mu masih kosong" else "Belum ada film yang ditonton",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Charcoal,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (tabMau) {
                "Simpan film lewat tombol + Watchlist di halaman detail film."
            } else {
                "Ketuk \"Tandai ditonton\" setelah kamu selesai menonton."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        if (tabMau) {
            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = keJelajah,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Peach,
                    contentColor = Charcoal
                )
            ) {
                Text(text = "Jelajahi film", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Preview (bisa dilihat di Android Studio tanpa backend / API key)
// ---------------------------------------------------------------------------

private fun contohFilm(id: Int, judul: String, tahun: String, genre: String, status: WatchlistStatus) =
    WatchlistItem(
        tmdbId = id,
        remoteId = id,
        userId = 1,
        title = judul,
        posterPath = null,
        posterUrl = null,
        releaseYear = tahun,
        genres = genre,
        status = status,
        isSynced = true,
        updatedAt = 0L
    )

private val contohMau = listOf(
    contohFilm(1, "Orbit Terakhir", "2025", "Sci-fi", WatchlistStatus.MAU_DITONTON),
    contohFilm(2, "Rahasia Lantai 9", "2024", "Misteri", WatchlistStatus.MAU_DITONTON),
    contohFilm(3, "Ombak Selatan", "2024", "Drama", WatchlistStatus.MAU_DITONTON),
    contohFilm(4, "Sinyal dari Bulan", "2023", "Sci-fi", WatchlistStatus.MAU_DITONTON),
    contohFilm(5, "Kopi & Senja", "2023", "Komedi", WatchlistStatus.MAU_DITONTON),
    contohFilm(6, "Bayang Kosan 13", "2024", "Horor", WatchlistStatus.MAU_DITONTON)
)

private val contohSudah = listOf(
    contohFilm(7, "Senja di Ujung Kota", "2024", "Drama", WatchlistStatus.SUDAH_DITONTON),
    contohFilm(8, "Jalan Pulang", "2023", "Keluarga", WatchlistStatus.SUDAH_DITONTON),
    contohFilm(9, "Kota Kertas", "2022", "Romansa", WatchlistStatus.SUDAH_DITONTON)
)

@Composable
private fun PreviewWatchlist(state: WatchlistUiState) {
    ReelogTheme {
        IsiWatchlist(
            state = state,
            snackbar = remember { SnackbarHostState() },
            pilihTab = {},
            sinkron = {},
            tandaiDitonton = {},
            batalTandai = {},
            hapus = {},
            keJelajah = {},
            pilihTabBawah = {}
        )
    }
}

@Preview(name = "Mau Ditonton", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewMauDitonton() {
    PreviewWatchlist(
        WatchlistUiState(
            tabAktif = WatchlistStatus.MAU_DITONTON,
            mauDitonton = contohMau,
            sudahDitonton = contohSudah,
            sedangMemuat = false
        )
    )
}

@Preview(name = "Sudah Ditonton", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewSudahDitonton() {
    PreviewWatchlist(
        WatchlistUiState(
            tabAktif = WatchlistStatus.SUDAH_DITONTON,
            mauDitonton = contohMau,
            sudahDitonton = contohSudah,
            sedangMemuat = false
        )
    )
}

@Preview(name = "Kosong", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewKosong() {
    PreviewWatchlist(WatchlistUiState(sedangMemuat = false))
}
