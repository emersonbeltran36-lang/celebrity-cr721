package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var size: Float,
    var color: Color,
    var alpha: Float,
    var rotation: Float,
    var vRot: Float,
    var isStar: Boolean,
    val maxLife: Float,
    var life: Float = maxLife
)

@Composable
fun ParticleCanvas(
    triggerId: Long,
    particleCount: Int = 70,
    modifier: Modifier = Modifier
) {
    val particles = remember { mutableStateListOf<Particle>() }

    LaunchedEffect(triggerId) {
        if (triggerId == 0L) return@LaunchedEffect

        val random = Random(triggerId)
        val colors = listOf(
            GoldPrimary, GoldLight, Color.White, CrimsonAccent, ElectricBlue, Color(0xFFFF9800)
        )

        val newParticles = List(particleCount) {
            val angle = random.nextDouble(0.0, 2.0 * Math.PI).toFloat()
            val speed = random.nextFloat() * 22f + 8f
            val life = random.nextFloat() * 1.2f + 0.8f

            Particle(
                x = 0f, // Center relative
                y = 0f,
                vx = cos(angle) * speed,
                vy = sin(angle) * speed - random.nextFloat() * 6f, // Initial upward burst
                size = random.nextFloat() * 16f + 8f,
                color = colors[random.nextInt(colors.size)],
                alpha = 1f,
                rotation = random.nextFloat() * 360f,
                vRot = random.nextFloat() * 12f - 6f,
                isStar = random.nextBoolean(),
                maxLife = life
            )
        }

        particles.clear()
        particles.addAll(newParticles)

        var lastTime = System.nanoTime()
        while (particles.isNotEmpty()) {
            withFrameNanos { frameNanoTime ->
                val dt = ((frameNanoTime - lastTime) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastTime = frameNanoTime

                val iterator = particles.iterator()
                while (iterator.hasNext()) {
                    val p = iterator.next()
                    p.life -= dt
                    if (p.life <= 0f) {
                        iterator.remove()
                    } else {
                        p.x += p.vx
                        p.y += p.vy
                        p.vy += 12f * dt // Gravity
                        p.rotation += p.vRot
                        p.alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
                    }
                }
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f

        particles.forEach { p ->
            val px = centerX + p.x
            val py = centerY + p.y

            if (p.isStar) {
                drawStar(
                    center = Offset(px, py),
                    size = p.size,
                    color = p.color.copy(alpha = p.alpha),
                    rotation = p.rotation
                )
            } else {
                rotate(degrees = p.rotation, pivot = Offset(px, py)) {
                    drawCircle(
                        color = p.color.copy(alpha = p.alpha),
                        radius = p.size / 2f,
                        center = Offset(px, py)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawStar(
    center: Offset,
    size: Float,
    color: Color,
    rotation: Float
) {
    val path = Path()
    val outerRadius = size
    val innerRadius = size / 2.2f

    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val angle = Math.toRadians((i * 36 + rotation).toDouble())
        val x = center.x + r * cos(angle).toFloat()
        val y = center.y + r * sin(angle).toFloat()

        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()

    drawPath(path = path, color = color)
}
