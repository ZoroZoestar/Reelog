package com.kelompok3.reelog.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.StarHalf
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kelompok3.reelog.ui.theme.GoldStar
import com.kelompok3.reelog.ui.theme.PeachDark
import com.kelompok3.reelog.ui.theme.ReelogTheme
import com.kelompok3.reelog.ui.theme.StarInactive

/**
 * Returns the Indonesian rating label shown on the Create/Edit Review screens.
 */
fun starRatingLabel(rating: Int): String = when (rating) {
    1 -> "1/5 - Kurang"
    2 -> "2/5 - Biasa aja"
    3 -> "3/5 - Lumayan"
    4 -> "4/5 - Bagus banget!"
    5 -> "5/5 - Wajib tonton!"
    else -> "Pilih rating bintang"
}

/**
 * Reusable 5-star rating component supporting both read-only fractional ratings
 * (full, half, and empty stars) and interactive integer rating selection.
 */
@Composable
fun StarRatingBar(
    rating: Float,
    modifier: Modifier = Modifier,
    maxStars: Int = 5,
    starSize: Dp = 24.dp,
    starSpacing: Dp = 4.dp,
    activeColor: Color = GoldStar,
    inactiveColor: Color = StarInactive,
    showRatingLabel: Boolean = false,
    onRatingChanged: ((Int) -> Unit)? = null
) {
    val clampedRating = rating.coerceIn(0f, maxStars.toFloat())
    val isInteractive = onRatingChanged != null

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start
    ) {
        Row(
            modifier = if (!isInteractive) {
                Modifier.semantics(mergeDescendants = true) {
                    contentDescription = "Rating $clampedRating dari $maxStars bintang"
                }
            } else {
                Modifier
            },
            horizontalArrangement = Arrangement.spacedBy(starSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (index in 1..maxStars) {
                val icon = when {
                    clampedRating >= index -> Icons.Rounded.Star
                    !isInteractive && clampedRating >= index - 0.5f -> Icons.AutoMirrored.Rounded.StarHalf
                    else -> Icons.Rounded.StarBorder
                }
                val tint = if (clampedRating >= index - 0.5f && (clampedRating >= index || !isInteractive)) {
                    activeColor
                } else {
                    inactiveColor
                }

                val starModifier = if (isInteractive) {
                    Modifier
                        .size(starSize)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Button,
                            onClickLabel = "Beri $index bintang"
                        ) {
                            onRatingChanged.invoke(index)
                        }
                } else {
                    Modifier.size(starSize)
                }

                Icon(
                    imageVector = icon,
                    contentDescription = if (isInteractive) "$index bintang" else null,
                    tint = tint,
                    modifier = starModifier
                )
            }
        }

        if (showRatingLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = starRatingLabel(clampedRating.toInt()),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (clampedRating >= 1f) PeachDark else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StarRatingBarReadOnlyPreview() {
    ReelogTheme {
        StarRatingBar(
            rating = 4.3f,
            starSize = 20.dp,
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun StarRatingBarInteractivePreview() {
    ReelogTheme {
        StarRatingBar(
            rating = 4f,
            starSize = 36.dp,
            starSpacing = 8.dp,
            showRatingLabel = true,
            onRatingChanged = {},
            modifier = Modifier.padding(12.dp)
        )
    }
}
