package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CelebrationBadges
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.TextMuted

@Composable
fun StatsCard(
    totalSiuuus: Int,
    highestCombo: Int,
    modifier: Modifier = Modifier
) {
    val currentTitle = CelebrationBadges.getTitleForCount(totalSiuuus)
    val nextTitle = CelebrationBadges.ALL_TITLES.firstOrNull { it.minSiuuus > totalSiuuus }

    val progress = if (nextTitle != null) {
        val currentLevelMin = currentTitle.minSiuuus
        val targetMin = nextTitle.minSiuuus
        ((totalSiuuus - currentLevelMin).toFloat() / (targetMin - currentLevelMin).toFloat()).coerceIn(0f, 1f)
    } else 1.0f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(ObsidianCard)
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Column {
            // Header Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Title Badge
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = currentTitle.iconName,
                        fontSize = 28.sp,
                        modifier = Modifier.padding(end = 8.dp)
                    )

                    Column {
                        Text(
                            text = currentTitle.title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldPrimary
                        )
                        Text(
                            text = currentTitle.description,
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                }

                // Counter Pillar
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$totalSiuuus",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        color = GoldLight
                    )
                    Text(
                        text = "SIUUUs totales",
                        fontSize = 10.sp,
                        color = TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Progress Bar to next title
            if (nextTitle != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Siguiente nivel: ${nextTitle.title}",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                    Text(
                        text = "$totalSiuuus / ${nextTitle.minSiuuus}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = GoldPrimary,
                    trackColor = Color(0xFF334155)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Extra metrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "🔥 Mayor racha combo: x$highestCombo",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = CrimsonAccent
                )

                Text(
                    text = "⚡ Respuesta instantánea",
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }
        }
    }
}
