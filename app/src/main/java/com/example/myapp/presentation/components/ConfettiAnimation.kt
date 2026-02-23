package com.example.myapp.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.myapp.ui.theme.ConfettiColors
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Konfeti parçacığı veri sınıfı.
 */
private data class ConfettiParticle(
    val x: Float,          // Başlangıç X oranı (0..1)
    val y: Float,          // Başlangıç Y oranı (0..1)
    val speedX: Float,     // Yatay hız
    val speedY: Float,     // Dikey hız (aşağı düşme)
    val rotation: Float,   // Başlangıç açısı
    val rotationSpeed: Float,
    val size: Float,       // Parçacık boyutu
    val color: Color,
    val shape: Int         // 0: dikdörtgen, 1: daire
)

/**
 * Konfeti animasyonu.
 * Ekranın üstünden parçacıklar saçılarak aşağı düşer.
 *
 * @param isActive Konfeti aktif mi?
 * @param onFinished Animasyon bittiğinde çağrılır
 * @param particleCount Parçacık sayısı
 * @param durationMs Animasyon süresi (ms)
 */
@Composable
fun ConfettiAnimation(
    isActive: Boolean,
    onFinished: () -> Unit = {},
    particleCount: Int = 80,
    durationMs: Int = 2500
) {
    if (!isActive) return

    val progress = remember { Animatable(0f) }

    val particles = remember {
        List(particleCount) {
            val angle = Random.nextFloat() * 360f
            val speed = Random.nextFloat() * 3f + 1.5f
            ConfettiParticle(
                x = Random.nextFloat() * 0.6f + 0.2f,
                y = Random.nextFloat() * 0.15f,
                speedX = cos(Math.toRadians(angle.toDouble())).toFloat() * speed * 0.7f,
                speedY = sin(Math.toRadians(angle.toDouble())).toFloat() * speed * 0.3f + 2f,
                rotation = Random.nextFloat() * 360f,
                rotationSpeed = Random.nextFloat() * 720f - 360f,
                size = Random.nextFloat() * 10f + 5f,
                color = ConfettiColors[Random.nextInt(ConfettiColors.size)],
                shape = Random.nextInt(2)
            )
        }
    }

    LaunchedEffect(isActive) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMs, easing = LinearEasing)
        )
        onFinished()
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val t = progress.value

        particles.forEach { p ->
            // Gravity efekti
            val gravity = 1.5f
            val px = (p.x * w) + (p.speedX * t * w * 0.25f)
            val py = (p.y * h) + (p.speedY * t * h * 0.35f) + (gravity * t * t * h * 0.15f)

            // Saydamlık: sona doğru kaybolur
            val alpha = if (t > 0.7f) 1f - ((t - 0.7f) / 0.3f) else 1f

            if (py < h && alpha > 0f) {
                val rotation = p.rotation + p.rotationSpeed * t

                rotate(rotation, pivot = Offset(px, py)) {
                    when (p.shape) {
                        0 -> drawRect(
                            color = p.color.copy(alpha = alpha.coerceIn(0f, 1f)),
                            topLeft = Offset(px - p.size / 2, py - p.size / 4),
                            size = Size(p.size, p.size / 2)
                        )
                        else -> drawCircle(
                            color = p.color.copy(alpha = alpha.coerceIn(0f, 1f)),
                            radius = p.size / 3,
                            center = Offset(px, py)
                        )
                    }
                }
            }
        }
    }
}
