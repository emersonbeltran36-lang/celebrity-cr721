package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ripple
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard

@Composable
fun SiuuuButton(
    onClick: () -> Unit,
    isCelebrating: Boolean,
    comboCount: Int,
    modifier: Modifier = Modifier
) {
    val scaleAnim = remember { Animatable(1f) }

    LaunchedEffect(isCelebrating) {
        if (isCelebrating) {
            scaleAnim.animateTo(0.88f, animationSpec = tween(60, easing = FastOutLinearInEasing))
            scaleAnim.animateTo(1.15f, animationSpec = spring(dampingRatio = 0.4f, stiffness = 400f))
            scaleAnim.animateTo(1.0f, animationSpec = spring(dampingRatio = 0.6f, stiffness = 300f))
        }
    }

    // Idle pulsating aura animation
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val auraAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auraAlpha"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(240.dp)
    ) {
        // Outer Glowing Aura Rings
        Box(
            modifier = Modifier
                .size(230.dp)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            GoldPrimary.copy(alpha = auraAlpha * 0.5f),
                            CrimsonAccent.copy(alpha = auraAlpha * 0.2f),
                            Color.Transparent
                        )
                    )
                )
        )

        Box(
            modifier = Modifier
                .size(200.dp)
                .clip(CircleShape)
                .border(
                    width = 3.dp,
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            GoldLight, GoldPrimary, CrimsonAccent, GoldLight
                        )
                    ),
                    shape = CircleShape
                )
        )

        // Main Tap Button Surface
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(185.dp)
                .scale(scaleAnim.value)
                .shadow(
                    elevation = 28.dp,
                    shape = CircleShape,
                    spotColor = GoldPrimary,
                    ambientColor = CrimsonAccent
                )
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianCard,
                            ObsidianBg
                        )
                    )
                )
                .border(
                    width = 4.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(GoldLight, GoldDark, GoldPrimary)
                    ),
                    shape = CircleShape
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true, color = GoldLight),
                    onClick = onClick
                )
                .testTag("siuuu_main_button")
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(12.dp)
            ) {
                // Image Illustration
                Image(
                    painter = painterResource(id = R.drawable.img_cr7_siuuu),
                    contentDescription = "Cristiano Ronaldo Siuuu Pose",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(92.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, GoldPrimary, CircleShape)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "SIUUU!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = GoldPrimary,
                    letterSpacing = 2.sp
                )

                if (comboCount > 1) {
                    Text(
                        text = "x$comboCount COMBO!",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CrimsonAccent
                    )
                }
            }
        }
    }
}
