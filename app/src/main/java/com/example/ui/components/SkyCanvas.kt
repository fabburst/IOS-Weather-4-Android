package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.data.model.WeatherConditionType
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SkyCanvas(
    condition: WeatherConditionType,
    modifier: Modifier = Modifier
) {
    // Infinite animation controller
    val infiniteTransition = rememberInfiniteTransition(label = "sky_anim")

    val sunRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(40000, easing = LinearEasing)
        ),
        label = "sun_rotation"
    )

    val rainOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing)
        ),
        label = "rain_offset"
    )

    val snowOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 800f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing)
        ),
        label = "snow_offset"
    )

    val cloudDrift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 300f,
        animationSpec = infiniteRepeatable(
            animation = tween(25000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cloud_drift"
    )

    val starTwinkle by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_twinkle"
    )

    val skyColors = condition.getSkyColors()

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // 1. Draw Sky Gradient Background
        drawRect(
            brush = Brush.verticalGradient(
                colors = skyColors,
                startY = 0f,
                endY = height
            )
        )

        // 2. Draw Condition-Specific Ambient Layers
        when (condition) {
            WeatherConditionType.CLEAR_DAY, WeatherConditionType.PARTLY_CLOUDY_DAY -> {
                // Sun Glow
                val sunCenter = Offset(width * 0.75f, height * 0.22f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFF275).copy(alpha = 0.8f),
                            Color(0xFFFFB347).copy(alpha = 0.3f),
                            Color.Transparent
                        ),
                        center = sunCenter,
                        radius = width * 0.45f
                    ),
                    center = sunCenter,
                    radius = width * 0.45f
                )

                // Sun Core
                drawCircle(
                    color = Color(0xFFFFF8D6),
                    center = sunCenter,
                    radius = width * 0.12f
                )

                // Rotating Sun Rays
                rotate(sunRotation, pivot = sunCenter) {
                    for (i in 0 until 12) {
                        val angle = Math.toRadians((i * 30).toDouble())
                        val rayStart = Offset(
                            (sunCenter.x + cos(angle) * width * 0.16f).toFloat(),
                            (sunCenter.y + sin(angle) * width * 0.16f).toFloat()
                        )
                        val rayEnd = Offset(
                            (sunCenter.x + cos(angle) * width * 0.28f).toFloat(),
                            (sunCenter.y + sin(angle) * width * 0.28f).toFloat()
                        )
                        drawLine(
                            color = Color(0xFFFFF7C2).copy(alpha = 0.4f),
                            start = rayStart,
                            end = rayEnd,
                            strokeWidth = 6f
                        )
                    }
                }

                if (condition == WeatherConditionType.PARTLY_CLOUDY_DAY) {
                    // Floating soft white cloud
                    drawCloud(
                        center = Offset(width * 0.3f + cloudDrift, height * 0.28f),
                        scale = 1.2f,
                        alpha = 0.35f
                    )
                }
            }

            WeatherConditionType.CLEAR_NIGHT, WeatherConditionType.PARTLY_CLOUDY_NIGHT -> {
                // Twinkling Stars
                val starPositions = listOf(
                    Offset(width * 0.15f, height * 0.12f),
                    Offset(width * 0.35f, height * 0.08f),
                    Offset(width * 0.60f, height * 0.18f),
                    Offset(width * 0.82f, height * 0.10f),
                    Offset(width * 0.22f, height * 0.28f),
                    Offset(width * 0.50f, height * 0.32f),
                    Offset(width * 0.88f, height * 0.25f),
                    Offset(width * 0.10f, height * 0.42f)
                )

                starPositions.forEachIndexed { idx, pos ->
                    val alpha = if (idx % 2 == 0) starTwinkle else (1.3f - starTwinkle)
                    drawCircle(
                        color = Color.White.copy(alpha = alpha.coerceIn(0.2f, 0.9f)),
                        center = pos,
                        radius = if (idx % 3 == 0) 4f else 2.5f
                    )
                }

                // Glowing Crescent Moon
                val moonCenter = Offset(width * 0.78f, height * 0.18f)
                drawCircle(
                    color = Color(0xFFFEFCD7),
                    center = moonCenter,
                    radius = width * 0.09f
                )
                // Moon shadow mask to create crescent
                drawCircle(
                    color = skyColors.first(),
                    center = Offset(moonCenter.x - width * 0.04f, moonCenter.y - height * 0.01f),
                    radius = width * 0.08f
                )
            }

            WeatherConditionType.LIGHT_RAIN, WeatherConditionType.HEAVY_RAIN, WeatherConditionType.THUNDERSTORM -> {
                // Falling rain streaks
                val dropCount = if (condition == WeatherConditionType.HEAVY_RAIN || condition == WeatherConditionType.THUNDERSTORM) 45 else 22
                for (i in 0 until dropCount) {
                    val x = (i * 47f) % width
                    val initialY = (i * 93f) % height
                    val currentY = (initialY + rainOffset) % height

                    drawLine(
                        color = Color(0xFFB0C4DE).copy(alpha = 0.5f),
                        start = Offset(x, currentY),
                        end = Offset(x - 8f, currentY + 35f),
                        strokeWidth = 3f
                    )
                }

                // Dark stormy cloud bank
                drawCloud(
                    center = Offset(width * 0.4f, height * 0.15f),
                    scale = 2.0f,
                    alpha = 0.4f,
                    tint = Color(0xFF1E293B)
                )

                if (condition == WeatherConditionType.THUNDERSTORM && (rainOffset % 300 < 20)) {
                    // Flash lightning
                    drawRect(color = Color.White.copy(alpha = 0.25f))
                }
            }

            WeatherConditionType.SNOW -> {
                // Floating Snowflakes
                for (i in 0 until 35) {
                    val x = (i * 37f + sin(snowOffset / 50 + i) * 20) % width
                    val initialY = (i * 71f) % height
                    val currentY = (initialY + snowOffset * (0.5f + (i % 3) * 0.2f)) % height

                    drawCircle(
                        color = Color.White.copy(alpha = 0.7f),
                        center = Offset(x, currentY),
                        radius = (i % 4 + 3).toFloat()
                    )
                }
            }

            WeatherConditionType.CLOUDY, WeatherConditionType.OVERCAST, WeatherConditionType.FOG, WeatherConditionType.WINDY -> {
                // Drifting Fog / Cloud layers
                drawCloud(
                    center = Offset(width * 0.2f + cloudDrift, height * 0.20f),
                    scale = 1.8f,
                    alpha = 0.3f
                )
                drawCloud(
                    center = Offset(width * 0.7f - cloudDrift * 0.5f, height * 0.32f),
                    scale = 1.5f,
                    alpha = 0.25f
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCloud(
    center: Offset,
    scale: Float,
    alpha: Float,
    tint: Color = Color.White
) {
    val r = 40f * scale
    drawCircle(color = tint.copy(alpha = alpha), center = center, radius = r)
    drawCircle(color = tint.copy(alpha = alpha), center = Offset(center.x - r * 0.8f, center.y + r * 0.2f), radius = r * 0.7f)
    drawCircle(color = tint.copy(alpha = alpha), center = Offset(center.x + r * 0.8f, center.y + r * 0.2f), radius = r * 0.75f)
    drawRect(
        color = tint.copy(alpha = alpha),
        topLeft = Offset(center.x - r * 1.2f, center.y),
        size = Size(r * 2.4f, r * 0.8f)
    )
}
