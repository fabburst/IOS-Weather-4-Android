package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.Updates
import com.example.data.model.CityWeather
import com.example.ui.components.UpdatesBurgerMenu

enum class RadarLayer { PRECIPITATION, TEMPERATURE, WIND }

@Composable
fun RadarMapScreen(
    weather: CityWeather,
    onBack: () -> Unit,
    updates: Updates,
    modifier: Modifier = Modifier
) {
    var selectedLayer by remember { mutableStateOf(RadarLayer.PRECIPITATION) }
    var isPlaying by remember { mutableStateOf(true) }

    // Animated time frame slider (0 to 1)
    val infiniteTransition = rememberInfiniteTransition(label = "radar_time")
    val timeFrame by if (isPlaying) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(4000, easing = LinearEasing)
            ),
            label = "radar_anim"
        )
    } else {
        remember { mutableStateOf(0.5f) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
    ) {
        // Map Canvas Drawing
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, size.height / 2)
            val maxR = size.width * 0.8f

            // Map grid lines
            for (i in 1..4) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    center = center,
                    radius = maxR * (i / 4f),
                    style = Stroke(width = 2f)
                )
            }

            // Simulated Radar Cloud Swirl Layer based on selectedLayer
            val waveRadius = maxR * (0.2f + (timeFrame * 0.7f))
            val layerColor = when (selectedLayer) {
                RadarLayer.PRECIPITATION -> Color(0xFF007AFF).copy(alpha = 0.45f)
                RadarLayer.TEMPERATURE -> Color(0xFFFF9500).copy(alpha = 0.45f)
                RadarLayer.WIND -> Color(0xFF34C759).copy(alpha = 0.45f)
            }

            drawCircle(
                color = layerColor,
                center = Offset(center.x + (timeFrame * 60f) - 30f, center.y - 20f),
                radius = waveRadius
            )

            // City Marker
            drawCircle(color = Color.White, center = center, radius = 8f)
            drawCircle(color = Color(0xFF007AFF), center = center, radius = 16f, style = Stroke(width = 3f))
        }

        // Top Navigation Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp, start = 16.dp, end = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.6f),
                modifier = Modifier.clickable { onBack() }
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Retour",
                    tint = Color.White,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.Black.copy(alpha = 0.6f)
            ) {
                Text(
                    text = "Carte Radar • ${weather.cityName}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            UpdatesBurgerMenu(updates = updates)
        }

        // Layer Selector Switcher Pill
        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 100.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color.Black.copy(alpha = 0.65f)
        ) {
            Row(
                modifier = Modifier.padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                RadarLayerChip("Pluie", selectedLayer == RadarLayer.PRECIPITATION) {
                    selectedLayer = RadarLayer.PRECIPITATION
                }
                RadarLayerChip("Température", selectedLayer == RadarLayer.TEMPERATURE) {
                    selectedLayer = RadarLayer.TEMPERATURE
                }
                RadarLayerChip("Vent", selectedLayer == RadarLayer.WIND) {
                    selectedLayer = RadarLayer.WIND
                }
            }
        }

        // Bottom Controls Bar
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color.Black.copy(alpha = 0.75f)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                IconButton(onClick = { isPlaying = !isPlaying }) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                // Time progress bar
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Prévision Radar Direct (2 Heures)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { timeFrame },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = Color(0xFF007AFF),
                        trackColor = Color.White.copy(alpha = 0.2f)
                    )
                }
            }
        }
    }
}

@Composable
private fun RadarLayerChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) Color(0xFF007AFF) else Color.Transparent,
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}
