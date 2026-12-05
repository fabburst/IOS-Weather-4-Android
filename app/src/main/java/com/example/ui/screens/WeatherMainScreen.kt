package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.Updates
import com.example.data.db.SavedCityEntity
import com.example.data.model.CityWeather
import com.example.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherMainScreen(
    weather: CityWeather?,
    savedCities: List<SavedCityEntity>,
    isFahrenheit: Boolean,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onOpenCitySheet: () -> Unit,
    onOpenRadarMap: () -> Unit,
    onRefreshAi: () -> Unit,
    updates: Updates,
    modifier: Modifier = Modifier
) {
    var activeDetailMetric by remember { mutableStateOf<DetailMetricType?>(null) }

    if (weather == null) {
        Box(modifier = modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.End
            ) {
                UpdatesBurgerMenu(updates = updates)
            }
            CircularProgressIndicator(
                color = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        return
    }

    Box(modifier = modifier.fillMaxSize()) {
        // 1. Dynamic Ambient Sky Canvas Background
        SkyCanvas(condition = weather.condition)

        // 2. Main Scrollable Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top Bar Controls (villes, menu mises à jour, radar)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onOpenCitySheet,
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.35f)
                ) {
                    Icon(
                        imageVector = Icons.Default.FormatListBulleted,
                        contentDescription = "Liste des villes",
                        tint = Color.White,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Black.copy(alpha = 0.25f)
                ) {
                    Text(
                        text = weather.cityName,
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UpdatesBurgerMenu(updates = updates)

                    Surface(
                        onClick = onOpenRadarMap,
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.35f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Map,
                            contentDescription = "Carte Radar",
                            tint = Color.White,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            // Scrollable Stack of iOS Weather Cards
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Hero Temperature & City Header
                HeroHeader(
                    weather = weather,
                    isFahrenheit = isFahrenheit
                )

                // Pixel AI Smart Weather Summary Card
                GeminiAIWeatherCard(
                    weather = weather,
                    onRefreshAi = onRefreshAi
                )

                // Hourly Forecast Card
                HourlyForecastWidget(
                    hourlyItems = weather.hourlyForecast,
                    isFahrenheit = isFahrenheit
                )

                // 10-Day Forecast Card
                TenDayForecastWidget(
                    dailyItems = weather.dailyForecast,
                    currentTempC = weather.currentTempC,
                    isFahrenheit = isFahrenheit
                )

                // 2x2 Grid Weather Metrics
                MetricsGridWidgets(
                    weather = weather,
                    isFahrenheit = isFahrenheit,
                    onOpenRadarMap = onOpenRadarMap,
                    onOpenMetricDetail = { activeDetailMetric = it }
                )

                Spacer(modifier = Modifier.height(48.dp))
            }
        }

        // 3. Apple Weather Interactive Detail Metric Sheet Modal
        activeDetailMetric?.let { metric ->
            WeatherDetailSheet(
                metricType = metric,
                weather = weather,
                isFahrenheit = isFahrenheit,
                onDismiss = { activeDetailMetric = null }
            )
        }
    }
}
