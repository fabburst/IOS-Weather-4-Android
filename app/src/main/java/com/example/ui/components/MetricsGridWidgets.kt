package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CityWeather
import com.example.ui.theme.WeatherCardTitle
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MetricsGridWidgets(
    weather: CityWeather,
    isFahrenheit: Boolean,
    onOpenRadarMap: () -> Unit,
    onOpenMetricDetail: (DetailMetricType) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Row 1: Precipitation & Feels Like (matching user's screenshot 1 highlighting)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PrecipitationCard(
                precipitation24hMm = weather.precipitation24hMm,
                rainChance = weather.rainChancePercent,
                onClick = { onOpenMetricDetail(DetailMetricType.PRECIPITATION) },
                modifier = Modifier.weight(1f)
            )
            FeelsLikeCard(
                feelsLikeC = weather.feelsLikeC,
                actualTempC = weather.currentTempC,
                seasonalAvgC = weather.seasonalAvgTempC,
                isFahrenheit = isFahrenheit,
                onClick = { onOpenMetricDetail(DetailMetricType.FEELS_LIKE) },
                modifier = Modifier.weight(1f)
            )
        }

        // Row 2: Humidity & Air Quality
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            HumidityCard(
                humidityPercent = weather.humidityPercent,
                dewPointC = weather.dewPointC,
                isFahrenheit = isFahrenheit,
                onClick = { onOpenMetricDetail(DetailMetricType.HUMIDITY) },
                modifier = Modifier.weight(1f)
            )
            AirQualityCard(
                aqi = weather.aqiIndex,
                status = weather.aqiStatus,
                onClick = { onOpenMetricDetail(DetailMetricType.AIR_QUALITY) },
                modifier = Modifier.weight(1f)
            )
        }

        // Row 3: UV Index & Wind
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            UvIndexCard(
                uv = weather.uvIndex,
                onClick = { onOpenMetricDetail(DetailMetricType.UV_INDEX) },
                modifier = Modifier.weight(1f)
            )
            WindCompassCard(
                speedKmh = weather.windSpeedKmh,
                directionText = weather.windDirectionText,
                directionDeg = weather.windDirectionDegrees,
                onClick = { onOpenMetricDetail(DetailMetricType.WIND) },
                modifier = Modifier.weight(1f)
            )
        }

        // Row 4: Radar Map & Visibility
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            RadarMiniMapCard(
                cityName = weather.cityName,
                onOpenMap = onOpenRadarMap,
                modifier = Modifier.weight(1f)
            )
            VisibilityCard(
                visibilityKm = weather.visibilityKm,
                onClick = { onOpenMetricDetail(DetailMetricType.VISIBILITY) },
                modifier = Modifier.weight(1f)
            )
        }

        // Row 5: Pressure & Sun/Moon
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PressureCard(
                pressureHpa = weather.pressureHpa,
                onClick = { onOpenMetricDetail(DetailMetricType.PRESSURE) },
                modifier = Modifier.weight(1f)
            )
            SunMoonCard(
                sunriseTime = weather.sunriseTime,
                sunsetTime = weather.sunsetTime,
                moonPhase = weather.moonPhase,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun PrecipitationCard(
    precipitation24hMm: Double,
    rainChance: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IOSGlassCard(
        modifier = modifier.clickable { onClick() }
    ) {
        Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.height(135.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.WaterDrop, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("PRÉCIPITATIONS", style = WeatherCardTitle, color = Color.White.copy(alpha = 0.7f))
            }

            Column {
                Text("${precipitation24hMm.toInt()} mm", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("dans les dernières 24h", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
            }

            Text(
                if (precipitation24hMm > 0) "Pluie légère enregistrée." else "Aucune précipitation attendue pour les 10 prochains jours.",
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.75f),
                maxLines = 2
            )
        }
    }
}

@Composable
fun FeelsLikeCard(
    feelsLikeC: Int,
    actualTempC: Int,
    seasonalAvgC: Int,
    isFahrenheit: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val feelsDisplay = if (isFahrenheit) "${(feelsLikeC * 9 / 5) + 32}°" else "$feelsLikeC°"
    val diffSeasonal = actualTempC - seasonalAvgC
    val seasonalNote = when {
        diffSeasonal > 0 -> "▲ +${diffSeasonal}°C au-dessus des moyennes de saison."
        diffSeasonal < 0 -> "▼ ${diffSeasonal}°C en dessous des moyennes de saison."
        else -> "● Conforme aux moyennes de saison."
    }

    IOSGlassCard(
        modifier = modifier.clickable { onClick() }
    ) {
        Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.height(135.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Thermostat, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("RESSENTI", style = WeatherCardTitle, color = Color.White.copy(alpha = 0.7f))
            }

            Text(feelsDisplay, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)

            Text(
                seasonalNote,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = if (diffSeasonal > 0) Color(0xFFFFCC00) else Color.White.copy(alpha = 0.85f),
                maxLines = 2
            )
        }
    }
}

@Composable
fun HumidityCard(
    humidityPercent: Int,
    dewPointC: Int,
    isFahrenheit: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dewDisplay = if (isFahrenheit) "${(dewPointC * 9 / 5) + 32}°" else "$dewPointC°"

    IOSGlassCard(
        modifier = modifier.clickable { onClick() }
    ) {
        Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.height(135.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Water, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("HUMIDITÉ", style = WeatherCardTitle, color = Color.White.copy(alpha = 0.7f))
            }

            Text("$humidityPercent%", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)

            Text("Le point de rosée est actuellement de $dewDisplay.", fontSize = 11.sp, color = Color.White.copy(alpha = 0.75f), maxLines = 2)
        }
    }
}

@Composable
fun AirQualityCard(aqi: Int, status: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    IOSGlassCard(
        modifier = modifier.clickable { onClick() }
    ) {
        Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.height(135.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Air, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("QUALITÉ DE L'AIR", style = WeatherCardTitle, color = Color.White.copy(alpha = 0.7f))
            }

            Column {
                Text("$aqi - $status", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)

                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color(0xFF34C759), Color(0xFFFFCC00), Color(0xFFFF9500), Color(0xFFFF3B30))
                            )
                        )
                ) {
                    val indicatorFraction = (aqi / 150f).coerceIn(0.05f, 0.95f)
                    Box(modifier = Modifier.fillMaxWidth(indicatorFraction).wrapContentWidth(Alignment.End)) {
                        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(Color.White))
                    }
                }
            }

            Text("Risque faible pour la population générale.", fontSize = 11.sp, color = Color.White.copy(alpha = 0.75f), maxLines = 2)
        }
    }
}

@Composable
fun UvIndexCard(uv: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val uvStatus = when {
        uv <= 2 -> "Faible"
        uv <= 5 -> "Modéré"
        uv <= 7 -> "Élevé"
        uv <= 10 -> "Très élevé"
        else -> "Extrême"
    }

    IOSGlassCard(
        modifier = modifier.clickable { onClick() }
    ) {
        Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.height(135.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.WbSunny, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("INDICE UV", style = WeatherCardTitle, color = Color.White.copy(alpha = 0.7f))
            }

            Column {
                Text("$uv", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(uvStatus, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            }

            Text(if (uv >= 3) "Port de lunettes et crème solaire conseillés." else "Aucune protection requise.", fontSize = 11.sp, color = Color.White.copy(alpha = 0.75f), maxLines = 2)
        }
    }
}

@Composable
fun WindCompassCard(speedKmh: Int, directionText: String, directionDeg: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    IOSGlassCard(
        modifier = modifier.clickable { onClick() }
    ) {
        Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.height(135.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Navigation, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("VENT", style = WeatherCardTitle, color = Color.White.copy(alpha = 0.7f))
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("$speedKmh", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("km/h $directionText", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color.White.copy(alpha = 0.8f))
                }

                Canvas(modifier = Modifier.size(48.dp)) {
                    val center = Offset(size.width / 2, size.height / 2)
                    val radius = size.width / 2 - 4f

                    drawCircle(color = Color.White.copy(alpha = 0.2f), center = center, radius = radius, style = Stroke(width = 2f))

                    val angleRad = Math.toRadians((directionDeg - 90).toDouble())
                    val endPoint = Offset(
                        (center.x + cos(angleRad) * (radius - 8f)).toFloat(),
                        (center.y + sin(angleRad) * (radius - 8f)).toFloat()
                    )

                    drawLine(color = Color(0xFF007AFF), start = center, end = endPoint, strokeWidth = 5f)
                    drawCircle(color = Color.White, center = endPoint, radius = 4f)
                }
            }

            Text("Rafales jusqu'à ${speedKmh + 8} km/h.", fontSize = 11.sp, color = Color.White.copy(alpha = 0.75f))
        }
    }
}

@Composable
fun RadarMiniMapCard(cityName: String, onOpenMap: () -> Unit, modifier: Modifier = Modifier) {
    IOSGlassCard(
        modifier = modifier.clickable { onOpenMap() }
    ) {
        Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.height(135.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Map, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("CARTE RADAR", style = WeatherCardTitle, color = Color.White.copy(alpha = 0.7f))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1E293B)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2, size.height / 2)
                    drawCircle(color = Color(0x3364B5F6), center = center, radius = size.height * 0.4f)
                    drawCircle(color = Color(0x6664B5F6), center = center, radius = size.height * 0.2f)
                    drawCircle(color = Color(0xFF007AFF), center = center, radius = 5f)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Text(" Radar précipitations", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Text("Agrandir la carte interactif >", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color(0xFF64B5F6))
        }
    }
}

@Composable
fun VisibilityCard(visibilityKm: Double, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val text = if (visibilityKm >= 10.0) "Parfaite visibilité" else "Visibilité réduite"

    IOSGlassCard(
        modifier = modifier.clickable { onClick() }
    ) {
        Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.height(135.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Visibility, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("VISIBILITÉ", style = WeatherCardTitle, color = Color.White.copy(alpha = 0.7f))
            }

            Text("${visibilityKm.toInt()} km", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)

            Text(text, fontSize = 11.sp, color = Color.White.copy(alpha = 0.75f))
        }
    }
}

@Composable
fun PressureCard(pressureHpa: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    IOSGlassCard(
        modifier = modifier.clickable { onClick() }
    ) {
        Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.height(135.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Compress, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("PRESSION", style = WeatherCardTitle, color = Color.White.copy(alpha = 0.7f))
            }

            Text("$pressureHpa hPa", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)

            Text("Baromètre stable.", fontSize = 11.sp, color = Color.White.copy(alpha = 0.75f))
        }
    }
}

@Composable
fun SunMoonCard(sunriseTime: String, sunsetTime: String, moonPhase: String, modifier: Modifier = Modifier) {
    IOSGlassCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.height(135.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.WbTwilight, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("SOLEIL ET LUNE", style = WeatherCardTitle, color = Color.White.copy(alpha = 0.7f))
            }

            Column {
                Text("Lever: $sunriseTime", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                Text("Coucher: $sunsetTime", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            }

            Text(moonPhase, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color(0xFFFFF59D))
        }
    }
}
