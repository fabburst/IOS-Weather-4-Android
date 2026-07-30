package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CityWeather
import com.example.ui.theme.WeatherCardTitle

@Composable
fun GeminiAIWeatherCard(
    weather: CityWeather,
    onRefreshAi: () -> Unit,
    modifier: Modifier = Modifier
) {
    IOSGlassCard(
        modifier = modifier,
        borderColor = Color(0x66A855F7), // subtle purple AI glow border
        backgroundColor = Color(0x282E1065)
    ) {
        Column {
            // Header with AI Sparkles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFFC084FC),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "RÉSUMÉ IA PIXEL 10 PRO",
                        style = WeatherCardTitle,
                        color = Color(0xFFE9D5FF)
                    )
                }

                IconButton(
                    onClick = onRefreshAi,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Régénérer",
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // AI Explanation Text
            Text(
                text = weather.aiSummary.ifEmpty {
                    "Journée clémente à ${weather.cityName}. La température maximale atteindra ${weather.highTempC}°C sans risque de précipitations majeures."
                },
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Smart Activity & Outfit Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AiTagBadge(
                    label = if (weather.currentTempC > 20) "👕 T-shirt léger" else "🧥 Veste conseillée",
                    modifier = Modifier.weight(1f)
                )
                AiTagBadge(
                    label = if (weather.rainChancePercent > 40) "☔ Parapluie requis" else "🏃 Idéal sport extérieur",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun AiTagBadge(label: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(
                color = Color.White.copy(alpha = 0.15f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
    }
}
