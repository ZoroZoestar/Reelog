package com.kelompok3.reelog.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kelompok3.reelog.ui.theme.CardWhite
import com.kelompok3.reelog.ui.theme.Charcoal
import com.kelompok3.reelog.ui.theme.Peach
import com.kelompok3.reelog.ui.theme.PeachDark
import com.kelompok3.reelog.ui.theme.PeachLight
import com.kelompok3.reelog.ui.theme.ReelogTheme
import com.kelompok3.reelog.ui.theme.WarmOutline

/**
 * Tombol "+ Watchlist" untuk halaman Detail Film (Screen 04), sesuai mockup proposal.
 * Dipakai oleh Rayhan (F2). Contoh di MovieDetailScreen:
 *
 *   val adaDiWatchlist by watchlistViewModel.cekDiWatchlist(film.id)
 *       .collectAsStateWithLifecycle(initialValue = false)
 *   TombolWatchlist(
 *       sudahDisimpan = adaDiWatchlist,
 *       onClick = { scope.launch { snackbar.showSnackbar(watchlistViewModel.tambahAtauHapus(film)) } }
 *   )
 */
@Composable
fun TombolWatchlist(
    sudahDisimpan: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (sudahDisimpan) Peach else WarmOutline),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (sudahDisimpan) PeachLight else CardWhite,
            contentColor = if (sudahDisimpan) PeachDark else Charcoal
        ),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        Icon(
            imageVector = if (sudahDisimpan) Icons.Rounded.Check else Icons.Rounded.Add,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = if (sudahDisimpan) "Di Watchlist" else "Watchlist",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewTombolWatchlist() {
    ReelogTheme {
        Row(modifier = Modifier.padding(16.dp)) {
            TombolWatchlist(sudahDisimpan = false, onClick = {})
            Spacer(modifier = Modifier.width(12.dp))
            TombolWatchlist(sudahDisimpan = true, onClick = {})
        }
    }
}
