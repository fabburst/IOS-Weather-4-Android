package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.HourlyItem
import com.example.data.model.WeatherConditionType
import com.example.ui.theme.WeatherCardTitle

@Composable
fun HourlyForecastWidget(
    hourlyItems: List<HourlyItem>,
    isFahrenheit: Boolean,
    modifier: Modifier = Modifier
) {
    IOSGlassCard(modifier = modifier) {
        Column {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "PRÉVISIONS HEURE PAR HEURE",
                    style = WeatherCardTitle,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }

            // Horizontal Hourly List
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                hourlyItems.forEach { item ->
                    if (item.isSunEvent) {
                        SunEventColumn(item)
                    } else {
                        HourlyItemColumn(item, isFahrenheit)
                    }
                }
            }
        }
    }
}

@Composable
private fun HourlyItemColumn(
    item: HourlyItem,
    isFahrenheit: Boolean
) {
    val tempDisplay = if (isFahrenheit) {
        val f = (item.tempC * 9 / 5) + 32
        "$f°"
    } else {
        "${item.tempC}°"
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Time Label
        Text(
            text = item.timeLabel,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )

        // Icon
        Icon(
            imageVector = getWeatherIcon(item.condition),
            contentDescription = null,
            tint = getWeatherIconColor(item.condition),
            modifier = Modifier.size(26.dp)
        )

        // Rain Pop % if > 0
        if (item.popPercent > 0) {
            Text(
                text = "${item.popPercent}%",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF64B5F6)
            )
        } else {
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Temp
        Text(
            text = tempDisplay,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
    }
}

@Composable
private fun SunEventColumn(item: HourlyItem) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = item.timeLabel,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )

        Icon(
            imageVector = Icons.Default.WbTwilight,
            contentDescription = null,
            tint = Color(0xFFFFB74D),
            modifier = Modifier.size(26.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = item.sunEventText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.8f)
        )
    }
}

fun getWeatherIcon(condition: WeatherConditionType): ImageVector {
    return when (condition) {
        WeatherConditionType.CLEAR_DAY -> Icons.Default.WbSunny
        WeatherConditionType.CLEAR_NIGHT -> Icons.Default.NightsStay
        WeatherConditionType.PARTLY_CLOUDY_DAY -> Icons.Default.WbCloudy
        WeatherConditionType.PARTLY_CLOUDY_NIGHT -> Icons.Default.NightsStay
        WeatherConditionType.CLOUDY, WeatherConditionType.OVERCAST -> Icons.Default.Cloud
        WeatherConditionType.LIGHT_RAIN -> Icons.Default.Grain
        WeatherConditionType.HEAVY_RAIN -> Icons.Default.WaterDrop
        WeatherConditionType.THUNDERSTORM -> Icons.Default.Thunderstorm
        WeatherConditionType.SNOW -> Icons.Default.AcUnit
        WeatherConditionType.FOG -> Icons.Default.Cloud
        WeatherConditionType.WINDY -> Icons.Default.Air
    }
}

fun getWeatherIconColor(condition: WeatherConditionType): Color {
    return when (condition) {
        WeatherConditionType.CLEAR_DAY -> Color(0xFFFFD54F)
        WeatherConditionType.CLEAR_NIGHT, WeatherConditionType.PARTLY_CLOUDY_NIGHT -> Color(0xFFFFF59D)
        WeatherConditionType.PARTLY_CLOUDY_DAY -> Color(0xFFFFE082)
        WeatherConditionType.CLOUDY, WeatherConditionType.OVERCAST -> Color(0xFFE0E0E0)
        WeatherConditionType.LIGHT_RAIN, WeatherConditionType.HEAVY_RAIN -> Color(0xFF64B5F6)
        WeatherConditionType.THUNDERSTORM -> Color(0xFFBA68C8)
        WeatherConditionType.SNOW -> Color(0xFFE0F7FA)
        WeatherConditionType.FOG -> Color(0xFFB0BEC5)
        WeatherConditionType.WINDY -> Color(0xFF81D4FA)
    }
}
