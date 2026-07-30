package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CityWeather

@Composable
fun HeroHeader(
    weather: CityWeather,
    isFahrenheit: Boolean,
    modifier: Modifier = Modifier
) {
    val tempDisplay = if (isFahrenheit) {
        val f = (weather.currentTempC * 9 / 5) + 32
        "$f°"
    } else {
        "${weather.currentTempC}°"
    }

    val highDisplay = if (isFahrenheit) {
        val f = (weather.highTempC * 9 / 5) + 32
        "$f°"
    } else {
        "${weather.highTempC}°"
    }

    val lowDisplay = if (isFahrenheit) {
        val f = (weather.lowTempC * 9 / 5) + 32
        "$f°"
    } else {
        "${weather.lowTempC}°"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // City Name
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier
                    .size(22.dp)
                    .padding(end = 4.dp)
            )
            Text(
                text = weather.cityName,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Big Display Temperature
        Text(
            text = tempDisplay,
            style = MaterialTheme.typography.displayLarge,
            color = Color.White,
            fontWeight = FontWeight.Thin
        )

        // Weather Condition Text
        Text(
            text = weather.conditionText,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.9f)
        )

        Spacer(modifier = Modifier.height(4.dp))

        // High / Low Range
        Text(
            text = "H: $highDisplay   L: $lowDisplay",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White.copy(alpha = 0.85f)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Air Quality Pill Badge
        Box(
            modifier = Modifier
                .background(
                    color = Color.White.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Text(
                text = "IQA ${weather.aqiIndex} • ${weather.aqiStatus}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}
