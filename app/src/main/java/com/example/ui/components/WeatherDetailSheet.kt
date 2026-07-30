package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CityWeather
import com.example.data.model.HourlyItem
import java.text.SimpleDateFormat
import java.util.*

enum class DetailMetricType(
    val title: String,
    val icon: ImageVector
) {
    TEMPERATURE("Température", Icons.Outlined.Thermostat),
    FEELS_LIKE("Ressenti", Icons.Outlined.DeviceThermostat),
    PRECIPITATION("Précipitations", Icons.Outlined.WaterDrop),
    HUMIDITY("Humidité", Icons.Outlined.Water),
    UV_INDEX("Indice UV", Icons.Outlined.WbSunny),
    WIND("Vent", Icons.Outlined.Navigation),
    AIR_QUALITY("Qualité de l'air", Icons.Outlined.Air),
    PRESSURE("Pression", Icons.Outlined.Compress),
    VISIBILITY("Visibilité", Icons.Outlined.Visibility)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherDetailSheet(
    metricType: DetailMetricType,
    weather: CityWeather,
    isFahrenheit: Boolean,
    onDismiss: () -> Unit
) {
    var selectedDayIndex by remember { mutableStateOf(0) }
    var selectedHourIndex by remember { mutableStateOf(12) }

    // Modal sheet container styling with Apple Weather dark blur aesthetic
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1C1C1E),
        scrimColor = Color.Black.copy(alpha = 0.6f),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .width(36.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.3f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header Row: Metric Icon + Title + Close Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = metricType.icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = metricType.title,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    onClick = onDismiss,
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.15f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Fermer",
                        tint = Color.White,
                        modifier = Modifier.padding(8.dp).size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Weekday Selector Bar (S, D, L, M, M, J, V / Days of week)
            WeekdaySelectorBar(
                selectedDayIndex = selectedDayIndex,
                onDaySelected = { selectedDayIndex = it }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Date Subtitle Heading
            val dateFormat = SimpleDateFormat("EEEE d MMMM yyyy", Locale.FRENCH)
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, selectedDayIndex)
            val formattedDate = dateFormat.format(cal.time).replaceFirstChar { it.uppercase() }

            Text(
                text = formattedDate,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Current Interactive Point Readout
            val hourlyList = weather.hourlyForecast
            val currentHourItem = hourlyList.getOrNull(selectedHourIndex % hourlyList.size) ?: hourlyList.first()

            val displayValueStr = when (metricType) {
                DetailMetricType.TEMPERATURE -> if (isFahrenheit) "${(currentHourItem.tempC * 9 / 5) + 32}°" else "${currentHourItem.tempC}°"
                DetailMetricType.FEELS_LIKE -> if (isFahrenheit) "${((weather.feelsLikeC) * 9 / 5) + 32}°" else "${weather.feelsLikeC}°"
                DetailMetricType.PRECIPITATION -> "${weather.precipitation24hMm} mm"
                DetailMetricType.HUMIDITY -> "${weather.humidityPercent}%"
                DetailMetricType.UV_INDEX -> "${weather.uvIndex}"
                DetailMetricType.WIND -> "${weather.windSpeedKmh} km/h"
                DetailMetricType.AIR_QUALITY -> "${weather.aqiIndex} AQI"
                DetailMetricType.PRESSURE -> "${weather.pressureHpa} hPa"
                DetailMetricType.VISIBILITY -> "${weather.visibilityKm.toInt()} km"
            }

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = displayValueStr,
                    color = Color.White,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = currentHourItem.timeLabel,
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 16.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Interactive Curve Line / Bar Chart
            if (metricType == DetailMetricType.PRECIPITATION) {
                PrecipitationBarChart(
                    hourlyItems = hourlyList,
                    selectedIndex = selectedHourIndex,
                    onSelectIndex = { selectedHourIndex = it }
                )
            } else {
                InteractiveCurveChart(
                    hourlyItems = hourlyList,
                    selectedIndex = selectedHourIndex,
                    isFahrenheit = isFahrenheit,
                    metricType = metricType,
                    onSelectIndex = { selectedHourIndex = it }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Seasonal Average Comparison & Context Card (Moyennes de saison)
            SeasonalAverageCard(
                weather = weather,
                metricType = metricType,
                isFahrenheit = isFahrenheit
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Detailed Forecast Summary Text Box
            DailySummaryBox(
                weather = weather,
                metricType = metricType,
                isFahrenheit = isFahrenheit
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun WeekdaySelectorBar(
    selectedDayIndex: Int,
    onDaySelected: (Int) -> Unit
) {
    val calendar = Calendar.getInstance()
    val dayFormat = SimpleDateFormat("EE", Locale.FRENCH)
    val numFormat = SimpleDateFormat("d", Locale.FRENCH)

    val daysList = remember {
        (0..6).map { offset ->
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, offset)
            val letter = dayFormat.format(cal.time).take(1).uppercase()
            val dayNum = numFormat.format(cal.time)
            Triple(letter, dayNum, offset)
        }
    }

    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        itemsIndexed(daysList) { index, item ->
            val isSelected = selectedDayIndex == item.third

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onDaySelected(item.third) }
                    .padding(vertical = 6.dp, horizontal = 10.dp)
            ) {
                Text(
                    text = item.first,
                    color = if (isSelected) Color(0xFF64B5F6) else Color.White.copy(alpha = 0.5f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) Color(0xFF007AFF) else Color.Transparent
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.second,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
fun InteractiveCurveChart(
    hourlyItems: List<HourlyItem>,
    selectedIndex: Int,
    isFahrenheit: Boolean,
    metricType: DetailMetricType,
    onSelectIndex: (Int) -> Unit
) {
    val seasonalAvgTemp = 19

    IOSGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 20.dp)
        ) {
            val actualTemps = hourlyItems.map { it.tempC }
            val minTempVal = (actualTemps.minOrNull() ?: 10) - 3
            val maxTempVal = (actualTemps.maxOrNull() ?: 28) + 3
            val minScale = (minTempVal / 3) * 3
            val maxScale = ((maxTempVal / 3) + 1) * 3
            val range = (maxScale - minScale).coerceAtLeast(6)

            val selectedItem = hourlyItems.getOrNull(selectedIndex.coerceIn(0, hourlyItems.size - 1))
            val currentActualTemp = selectedItem?.tempC ?: 26

            // Top Header readout over curve (e.g. "Cours au-dessus de la moyenne" / "26°")
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (currentActualTemp >= seasonalAvgTemp) "Cours au-dessus..." else "Cours au-dessous...",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = if (isFahrenheit) "${(currentActualTemp * 9 / 5) + 32}°" else "$currentActualTemp°",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(modifier = Modifier.fillMaxSize()) {
                // Chart Canvas Area (takes 85% width)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    val index = ((offset.x / size.width) * (hourlyItems.size - 1))
                                        .toInt()
                                        .coerceIn(0, hourlyItems.size - 1)
                                    onSelectIndex(index)
                                }
                            }
                            .pointerInput(Unit) {
                                detectDragGestures { change, _ ->
                                    val index = ((change.position.x / size.width) * (hourlyItems.size - 1))
                                        .toInt()
                                        .coerceIn(0, hourlyItems.size - 1)
                                    onSelectIndex(index)
                                }
                            }
                    ) {
                        val width = size.width
                        val height = size.height
                        val stepX = width / (hourlyItems.size - 1).coerceAtLeast(1)

                        // 1. Compute Points for Actual Temperature Curve
                        val actualPoints = hourlyItems.mapIndexed { i, item ->
                            val normY = (item.tempC - minScale).toFloat() / range
                            val x = i * stepX
                            val y = height - (normY * (height - 50.dp.toPx()) + 25.dp.toPx())
                            Offset(x, y)
                        }

                        // 2. Compute Points for Seasonal Average Norm Band (Moyennes de saison)
                        val seasonalPoints = hourlyItems.mapIndexed { i, _ ->
                            // Natural diurnal variation curve for seasonal average
                            val normVal = seasonalAvgTemp - 2 + Math.sin((i - 6) * Math.PI / 12) * 3.5
                            val normY = (normVal - minScale).toFloat() / range
                            val x = i * stepX
                            val y = height - (normY.toFloat() * (height - 50.dp.toPx()) + 25.dp.toPx())
                            Offset(x, y)
                        }

                        // Draw Horizontal Dotted Gridlines across chart
                        val ySteps = 5
                        for (s in 0..ySteps) {
                            val yFrac = s.toFloat() / ySteps
                            val yPos = height - (yFrac * (height - 50.dp.toPx()) + 25.dp.toPx())
                            drawLine(
                                color = Color.White.copy(alpha = 0.08f),
                                start = Offset(0f, yPos),
                                end = Offset(width, yPos),
                                strokeWidth = 1f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                            )
                        }

                        // 3. Draw Seasonal Average Norm Band / Filled Shaded Surface
                        if (seasonalPoints.size > 1) {
                            val seasonalPath = Path().apply {
                                moveTo(seasonalPoints.first().x, seasonalPoints.first().y)
                                for (i in 0 until seasonalPoints.size - 1) {
                                    val p1 = seasonalPoints[i]
                                    val p2 = seasonalPoints[i + 1]
                                    val c1 = Offset(p1.x + (p2.x - p1.x) / 2, p1.y)
                                    val c2 = Offset(p1.x + (p2.x - p1.x) / 2, p2.y)
                                    cubicTo(c1.x, c1.y, c2.x, c2.y, p2.x, p2.y)
                                }
                            }

                            val seasonalFillPath = Path().apply {
                                addPath(seasonalPath)
                                lineTo(width, height)
                                lineTo(0f, height)
                                close()
                            }

                            // Shaded gradient matching iOS Weather seasonal norm band (yellow/olive to deep cyan)
                            drawPath(
                                path = seasonalFillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFFC5E1A5).copy(alpha = 0.45f), // Warm Olive Green
                                        Color(0xFF80CBC4).copy(alpha = 0.35f), // Cyan
                                        Color(0xFF004D40).copy(alpha = 0.25f)  // Deep Dark Teal
                                    )
                                )
                            )

                            // Soft outline for seasonal average line
                            drawPath(
                                path = seasonalPath,
                                color = Color(0xFFAED581).copy(alpha = 0.7f),
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }

                        // 4. Draw Main Actual Temperature Curve (Thick vibrant line: Orange to Cyan)
                        if (actualPoints.size > 1) {
                            val actualPath = Path().apply {
                                moveTo(actualPoints.first().x, actualPoints.first().y)
                                for (i in 0 until actualPoints.size - 1) {
                                    val p1 = actualPoints[i]
                                    val p2 = actualPoints[i + 1]
                                    val c1 = Offset(p1.x + (p2.x - p1.x) / 2, p1.y)
                                    val c2 = Offset(p1.x + (p2.x - p1.x) / 2, p2.y)
                                    cubicTo(c1.x, c1.y, c2.x, c2.y, p2.x, p2.y)
                                }
                            }

                            drawPath(
                                path = actualPath,
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF80DEEA), // Mint Cyan
                                        Color(0xFFD4E157), // Lime Yellow
                                        Color(0xFFFFB74D), // Warm Orange
                                        Color(0xFFFF7043)  // Vibrant Orange-Red
                                    )
                                ),
                                style = Stroke(width = 4.5.dp.toPx())
                            )

                            // 5. Selected Interactive Touch Indicator Dot
                            val safeIdx = selectedIndex.coerceIn(0, actualPoints.size - 1)
                            val activePt = actualPoints[safeIdx]

                            // Vertical glowing dashed line
                            drawLine(
                                color = Color.White.copy(alpha = 0.5f),
                                start = Offset(activePt.x, 0f),
                                end = Offset(activePt.x, height),
                                strokeWidth = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                            )

                            // Glowing Cursor Circle with Outer Ring
                            drawCircle(
                                color = Color(0xFFFFB74D),
                                center = activePt,
                                radius = 7.dp.toPx()
                            )
                            drawCircle(
                                color = Color.White,
                                center = activePt,
                                radius = 3.5.dp.toPx()
                            )
                        }
                    }
                }

                // Y-Axis Labels Column on Right Side (Matching 30°, 27°, 24°, 21°, 18°, 15°, 12°, 9°)
                val yStepCount = 5
                val stepVal = range / yStepCount
                val axisLabels = (0..yStepCount).map { s -> maxScale - (s * stepVal) }

                Column(
                    modifier = Modifier
                        .width(42.dp)
                        .fillMaxHeight()
                        .padding(vertical = 12.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    axisLabels.forEach { labelTemp ->
                        Text(
                            text = if (isFahrenheit) "${(labelTemp * 9 / 5) + 32}°" else "$labelTemp°",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // X-Axis Time Labels Footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(end = 45.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("00 h", "06 h", "12 h", "18 h").forEach { time ->
                    Text(
                        text = time,
                        color = Color.White.copy(alpha = 0.45f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun PrecipitationBarChart(
    hourlyItems: List<HourlyItem>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit
) {
    IOSGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                val index = ((offset.x / size.width) * (hourlyItems.size - 1))
                                    .toInt()
                                    .coerceIn(0, hourlyItems.size - 1)
                                onSelectIndex(index)
                            }
                        }
                ) {
                    val width = size.width
                    val height = size.height
                    val barWidth = (width / hourlyItems.size) * 0.6f

                    hourlyItems.forEachIndexed { i, item ->
                        val x = i * (width / hourlyItems.size) + (width / hourlyItems.size - barWidth) / 2
                        val pop = item.popPercent.toFloat() / 100f
                        val barHeight = (height - 30.dp.toPx()) * (if (pop == 0f) 0.05f else pop)
                        val y = height - barHeight - 20.dp.toPx()

                        val isSelected = i == selectedIndex

                        drawRoundRect(
                            color = if (isSelected) Color(0xFF007AFF) else Color(0xFF64B5F6).copy(alpha = 0.6f),
                            topLeft = Offset(x, y),
                            size = Size(barWidth, barHeight),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
                        )
                    }

                    // Vertical indicator
                    val safeIdx = selectedIndex.coerceIn(0, hourlyItems.size - 1)
                    val activeX = safeIdx * (width / hourlyItems.size) + (width / hourlyItems.size) / 2
                    drawLine(
                        color = Color.White.copy(alpha = 0.6f),
                        start = Offset(activeX, 0f),
                        end = Offset(activeX, height),
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                    )
                }
            }

            // Legend Footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendItem(color = Color(0xFF007AFF), label = "Pluie")
                LegendItem(color = Color(0xFF5AC8FA), label = "Neige fondue")
                LegendItem(color = Color(0xFFAF52DE), label = "Précipitations mixtes")
                LegendItem(color = Color.White, label = "Neige")
            }
        }
    }
}

@Composable
fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
    }
}

@Composable
fun SeasonalAverageCard(
    weather: CityWeather,
    metricType: DetailMetricType,
    isFahrenheit: Boolean
) {
    val currentTemp = weather.currentTempC
    val seasonalAvg = weather.seasonalAvgTempC
    val diff = currentTemp - seasonalAvg

    val statusTitle = when {
        diff > 0 -> "+${diff}°C au-dessus des moyennes de saison"
        diff < 0 -> "${diff}°C en dessous des moyennes de saison"
        else -> "Conforme aux moyennes de saison"
    }

    val badgeColor = when {
        diff > 0 -> Color(0xFFFF9500) // Warm Orange
        diff < 0 -> Color(0xFF5AC8FA) // Cool Blue
        else -> Color(0xFF34C759)     // Green
    }

    IOSGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(2.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "MOYENNES DE SAISON",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = badgeColor.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = if (diff > 0) "▲ Chaleur" else if (diff < 0) "▼ Fraîcheur" else "● Normal",
                        color = badgeColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = statusTitle,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "La température actuelle de ${if (isFahrenheit) "${(currentTemp * 9 / 5) + 32}°F" else "$currentTemp°C"} à ${weather.cityName} est supérieure à la moyenne historique de ce mois (${if (isFahrenheit) "${(seasonalAvg * 9 / 5) + 32}°F" else "$seasonalAvg°C"}).",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Visual Progress Comparison Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Moyenne : $seasonalAvg°", fontSize = 11.sp, color = Color.White.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color.White.copy(alpha = 0.15f))
                ) {
                    val fraction = ((currentTemp - 0f) / 40f).coerceIn(0.1f, 0.9f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF30B0C7), Color(0xFFFFCC00), Color(0xFFFF9500))
                                )
                            )
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Actuel : $currentTemp°", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun DailySummaryBox(
    weather: CityWeather,
    metricType: DetailMetricType,
    isFahrenheit: Boolean
) {
    val summaryText = when (metricType) {
        DetailMetricType.TEMPERATURE ->
            "${weather.currentTempC}° maintenant avec un ciel ${weather.conditionText.lowercase()}. Les températures évolueront entre ${weather.lowTempC}°C et ${weather.highTempC}°C aujourd'hui."
        DetailMetricType.FEELS_LIKE ->
            "Température ressentie de ${weather.feelsLikeC}°C. Le vent (${weather.windSpeedKmh} km/h) et l'humidité (${weather.humidityPercent}%) ajustent la sensation thermique globale."
        DetailMetricType.PRECIPITATION ->
            "${weather.precipitation24hMm} mm de précipitations au cours des 24 dernières heures. Aucun événement pluvieux majeur attendu pour la journée."
        DetailMetricType.HUMIDITY ->
            "Humidité de ${weather.humidityPercent}%. Le point de rosée est à ${weather.dewPointC}°C en ce moment."
        DetailMetricType.UV_INDEX ->
            "Indice UV de ${weather.uvIndex}. Protections solaires recommandées aux heures de pic d'ensoleillement (12h-16h)."
        DetailMetricType.WIND ->
            "Vent de direction ${weather.windDirectionText} soufflant à ${weather.windSpeedKmh} km/h avec des rafales possibles."
        DetailMetricType.AIR_QUALITY ->
            "Indice de qualité de l'air de ${weather.aqiIndex} (${weather.aqiStatus}). Risque très faible pour les activités extérieures."
        DetailMetricType.PRESSURE ->
            "Pression atmosphérique à ${weather.pressureHpa} hPa. Baromètre stable."
        DetailMetricType.VISIBILITY ->
            "Visibilité optimale de ${weather.visibilityKm.toInt()} km. Conditions dégagées."
    }

    IOSGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            Text(
                text = "RÉSUMÉ ET PRÉVISIONS",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = summaryText,
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }
    }
}
