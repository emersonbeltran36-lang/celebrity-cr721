package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianBg

@Composable
fun SiuuuTextOverlay(
    triggerId: Long,
    comboCount: Int,
    soundModeName: String,
    modifier: Modifier = Modifier
) {
    val scaleAnim = remember { Animatable(0f) }
    val alphaAnim = remember { Animatable(0f) }
    val rotationAnim = remember { Animatable(-8f) }

    LaunchedEffect(triggerId) {
        if (triggerId == 0L) return@LaunchedEffect

        scaleAnim.snapTo(0.2f)
        alphaAnim.snapTo(1f)
        rotationAnim.snapTo(-10f)

        // Elastic pop in
        scaleAnim.animateTo(
            targetValue = 1.15f,
            animationSpec = spring(dampingRatio = 0.45f, stiffness = 500f)
        )
        scaleAnim.animateTo(
            targetValue = 1.0f,
            animationSpec = spring(dampingRatio = 0.6f)
        )
        rotationAnim.animateTo(
            targetValue = 0f,
            animationSpec = tween(300, easing = FastOutSlowInEasing)
        )

        // Hold and fade out
        kotlinx.coroutines.delay(800)
        alphaAnim.animateTo(0f, animationSpec = tween(400))
    }

    if (alphaAnim.value > 0f) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .graphicsLayer {
                    scaleX = scaleAnim.value
                    scaleY = scaleAnim.value
                    alpha = alphaAnim.value
                    rotationZ = rotationAnim.value
                }
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            CrimsonAccent.copy(alpha = 0.85f),
                            ObsidianBg.copy(alpha = 0.95f),
                            GoldPrimary.copy(alpha = 0.85f)
                        )
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
                .border(
                    width = 2.dp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(GoldLight, CrimsonAccent, GoldLight)
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(horizontal = 28.dp, vertical = 16.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "¡SIIIIIIUUUUUU!",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.SansSerif,
                    color = GoldLight,
                    textAlign = TextAlign.Center,
                    letterSpacing = 2.sp
                )

                if (comboCount > 1) {
                    Text(
                        text = "⚡ ¡Racha x$comboCount!",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
