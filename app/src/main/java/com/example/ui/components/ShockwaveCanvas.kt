package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary

@Composable
fun ShockwaveCanvas(
    triggerId: Long,
    modifier: Modifier = Modifier
) {
    val radiusAnim = remember { Animatable(0f) }
    val alphaAnim = remember { Animatable(0f) }

    LaunchedEffect(triggerId) {
        if (triggerId == 0L) return@LaunchedEffect

        radiusAnim.snapTo(0f)
        alphaAnim.snapTo(1f)

        radiusAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
        )
        alphaAnim.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 300)
        )
    }

    if (alphaAnim.value > 0f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val maxRadius = size.minDimension * 0.9f
            val currentRadius = radiusAnim.value * maxRadius
            val strokeWidth = (1f - radiusAnim.value) * 32.dp.toPx()

            val center = Offset(size.width / 2f, size.height / 2f)

            // Dynamic Gradient Ring
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GoldLight.copy(alpha = alphaAnim.value * 0.8f),
                        GoldPrimary.copy(alpha = alphaAnim.value * 0.5f),
                        CrimsonAccent.copy(alpha = 0f)
                    ),
                    center = center,
                    radius = currentRadius.coerceAtLeast(1f)
                ),
                radius = currentRadius,
                center = center,
                style = Stroke(width = strokeWidth.coerceAtLeast(2f))
            )

            // Inner Accent Ring
            drawCircle(
                color = Color.White.copy(alpha = alphaAnim.value * 0.9f),
                radius = currentRadius * 0.75f,
                center = center,
                style = Stroke(width = (strokeWidth * 0.4f).coerceAtLeast(1f))
            )
        }
    }
}
