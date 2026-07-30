package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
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
import com.example.data.model.DailyItem
import com.example.ui.theme.TempGaugeCold
import com.example.ui.theme.TempGaugeHot
import com.example.ui.theme.TempGaugeMid
import com.example.ui.theme.WeatherCardTitle

@Composable
fun TenDayForecastWidget(
    dailyItems: List<DailyItem>,
    currentTempC: Int,
    isFahrenheit: Boolean,
    modifier: Modifier = Modifier
) {
    if (dailyItems.isEmpty()) return

    // Find overall min and max for range bar scaling
    val minTempAll = dailyItems.minOf { it.lowTempC }
    val maxTempAll = dailyItems.maxOf { it.highTempC }
    val tempSpan = maxOf(1, maxTempAll - minTempAll)

    IOSGlassCard(modifier = modifier) {
        Column {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarMonth,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "PRÉVISIONS SUR 10 JOURS",
                    style = WeatherCardTitle,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }

            dailyItems.forEachIndexed { index, item ->
                DailyRowItem(
                    item = item,
                    minTempAll = minTempAll,
                    maxTempAll = maxTempAll,
                    tempSpan = tempSpan,
                    currentTempC = currentTempC,
                    isToday = index == 0,
                    isFahrenheit = isFahrenheit
                )

                if (index < dailyItems.size - 1) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .padding(vertical = 6.dp)
                            .background(Color.White.copy(alpha = 0.1f))
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyRowItem(
    item: DailyItem,
    minTempAll: Int,
    maxTempAll: Int,
    tempSpan: Int,
    currentTempC: Int,
    isToday: Boolean,
    isFahrenheit: Boolean
) {
    val lowDisplay = if (isFahrenheit) "${(item.lowTempC * 9 / 5) + 32}°" else "${item.lowTempC}°"
    val highDisplay = if (isFahrenheit) "${(item.highTempC * 9 / 5) + 32}°" else "${item.highTempC}°"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Day Label
        Text(
            text = item.dayLabel,
            fontSize = 16.sp,
            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
            color = Color.White,
            modifier = Modifier.width(90.dp)
        )

        // Weather Icon
        Box(
            modifier = Modifier.width(42.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = getWeatherIcon(item.condition),
                contentDescription = null,
                tint = getWeatherIconColor(item.condition),
                modifier = Modifier.size(22.dp)
            )
        }

        // Rain Pop % if applicable
        if (item.rainChancePercent >= 20) {
            Text(
                text = "${item.rainChancePercent}%",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF64B5F6),
                modifier = Modifier.width(36.dp)
            )
        } else {
            Spacer(modifier = Modifier.width(36.dp))
        }

        // Low Temp
        Text(
            text = lowDisplay,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.width(36.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))

        // Temperature Bar Range
        val startFraction = ((item.lowTempC - minTempAll).toFloat() / tempSpan).coerceIn(0f, 0.9f)
        val endFraction = ((item.highTempC - minTempAll).toFloat() / tempSpan).coerceIn(startFraction + 0.1f, 1.0f)

        Box(
            modifier = Modifier
                .weight(1f)
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color.White.copy(alpha = 0.15f)),
            contentAlignment = Alignment.CenterStart
        ) {
            // Gradient range bar
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction = endFraction)
                    .padding(start = (startFraction * 100).dp) // approximate visual offset
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(TempGaugeCold, TempGaugeMid, TempGaugeHot)
                        )
                    )
            )

            // Current temperature dot for Today
            if (isToday) {
                val currentFraction = ((currentTempC - minTempAll).toFloat() / tempSpan).coerceIn(0.05f, 0.95f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = currentFraction)
                        .wrapContentWidth(Alignment.End)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // High Temp
        Text(
            text = highDisplay,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            modifier = Modifier.width(36.dp)
        )
    }
}
