package com.example.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.Cr7StatsCard
import com.example.ui.components.ParticleCanvas
import com.example.ui.components.ShockwaveCanvas
import com.example.ui.components.SiuuuButton
import com.example.ui.components.SiuuuTextOverlay
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianBg
import kotlin.random.Random

@Composable
fun SiuuuScreen(
    viewModel: SiuuuViewModel
) {
    val state by viewModel.uiState.collectAsState()

    // Screen Shake Offset
    val shakeX = remember { Animatable(0f) }
    val shakeY = remember { Animatable(0f) }

    // Strobe Flash Overlay Alpha
    val flashAlpha = remember { Animatable(0f) }

    LaunchedEffect(state.triggerId) {
        if (state.triggerId == 0L) return@LaunchedEffect

        if (state.flashEnabled) {
            flashAlpha.snapTo(0.7f)
            flashAlpha.animateTo(0f, animationSpec = tween(350))
        }

        // Trigger stadium camera shake
        val random = Random(state.triggerId)
        repeat(5) {
            val offsetMax = (12f * (1f + state.currentCombo * 0.1f)).coerceAtMost(32f)
            shakeX.animateTo(random.nextFloat() * offsetMax - offsetMax / 2, tween(30))
            shakeY.animateTo(random.nextFloat() * offsetMax - offsetMax / 2, tween(30))
        }
        shakeX.animateTo(0f, tween(50))
        shakeY.animateTo(0f, tween(50))
    }

    val topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .offset { IntOffset(shakeX.value.toInt(), shakeY.value.toInt()) }
            .background(ObsidianBg)
    ) {
        // Stadium Background Image with Scrim Gradient
        Image(
            painter = painterResource(id = R.drawable.img_stadium_bg),
            contentDescription = "Stadium Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianBg.copy(alpha = 0.75f),
                            Color.Black.copy(alpha = 0.35f),
                            ObsidianBg.copy(alpha = 0.85f)
                        )
                    )
                )
        )

        // Dynamic Shockwave Canvas Layer
        ShockwaveCanvas(triggerId = state.triggerId)

        // Particles Fireworks Layer
        ParticleCanvas(triggerId = state.triggerId)

        // Centered Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topPadding + 16.dp, bottom = bottomPadding + 20.dp)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Title
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.SportsSoccer,
                    contentDescription = "CR7 Siuuu",
                    tint = GoldPrimary,
                    modifier = Modifier.size(32.dp)
                )

                Text(
                    text = "CR7 SIUUU!",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = GoldLight,
                    letterSpacing = 2.sp,
                    modifier = Modifier.padding(start = 10.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Main Interactive Celebration Button
            SiuuuButton(
                onClick = { viewModel.onSiuuuPressed() },
                isCelebrating = state.isCelebrating,
                comboCount = state.currentCombo,
                modifier = Modifier.padding(vertical = 16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "¡PULSA PARA CELEBRAR!",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = GoldPrimary,
                letterSpacing = 2.sp
            )

            Cr7StatsCard(
                goals = state.goals,
                assists = state.assists,
                trophies = state.trophies,
                networkSource = state.statsNetworkSource,
                isLoading = state.isStatsLoading,
                onRefresh = { viewModel.refreshStatsFromNetwork() },
                modifier = Modifier.padding(top = 24.dp)
            )

            Spacer(modifier = Modifier.weight(1f))
        }

        // Strobe Flash Overlay Effect
        if (flashAlpha.value > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(flashAlpha.value)
                    .background(Color.White)
            )
        }

        // Central Pop-up Text Banner
        SiuuuTextOverlay(
            triggerId = state.triggerId,
            comboCount = state.currentCombo,
            soundModeName = state.soundMode.title,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}
