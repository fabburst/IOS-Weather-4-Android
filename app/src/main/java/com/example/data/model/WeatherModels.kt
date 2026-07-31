package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Standardized domain weather condition type
 */
enum class WeatherConditionType(
    val displayName: String,
    val isNight: Boolean = false
) {
    CLEAR_DAY("Ensoleillé"),
    CLEAR_NIGHT("Nuit claire", isNight = true),
    PARTLY_CLOUDY_DAY("Éclaircies"),
    PARTLY_CLOUDY_NIGHT("Partiellement nuageux", isNight = true),
    CLOUDY("Nuageux"),
    OVERCAST("Couvert"),
    LIGHT_RAIN("Pluie légère"),
    HEAVY_RAIN("Pluie forte"),
    THUNDERSTORM("Orage"),
    SNOW("Neige"),
    FOG("Brouillard"),
    WINDY("Venteux");

    fun getSkyColors(): List<Color> {
        return when (this) {
            CLEAR_DAY -> listOf(Color(0xFF2980B9), Color(0xFF6DD5FA), Color(0xFFFFFFFF))
            CLEAR_NIGHT -> listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364))
            PARTLY_CLOUDY_DAY -> listOf(Color(0xFF3A6073), Color(0xFF16222A), Color(0xFF4B79A1))
            PARTLY_CLOUDY_NIGHT -> listOf(Color(0xFF141E30), Color(0xFF243B55))
            CLOUDY, OVERCAST -> listOf(Color(0xFF4B6CB7), Color(0xFF182848))
            LIGHT_RAIN, HEAVY_RAIN -> listOf(Color(0xFF232526), Color(0xFF414345), Color(0xFF1F1C2C))
            THUNDERSTORM -> listOf(Color(0xFF0F0C20), Color(0xFF2B1055), Color(0xFF7597DE))
            SNOW -> listOf(Color(0xFF83A4D4), Color(0xFFB6FBFF))
            FOG -> listOf(Color(0xFF606C88), Color(0xFF3F4C6B))
            WINDY -> listOf(Color(0xFF2193B0), Color(0xFF6DD5ED))
        }
    }
}

/**
 * Weather details for domain display
 */
data class CityWeather(
    val id: String,
    val cityName: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val currentTempC: Int,
    val condition: WeatherConditionType,
    val conditionText: String,
    val highTempC: Int,
    val lowTempC: Int,
    val feelsLikeC: Int,
    val humidityPercent: Int,
    val windSpeedKmh: Int,
    val windDirectionDegrees: Int,
    val windDirectionText: String,
    val uvIndex: Int,
    val aqiIndex: Int,
    val aqiStatus: String,
    val visibilityKm: Double,
    val pressureHpa: Int,
    val precipitationMm: Double,
    val precipitation24hMm: Double = 0.0,
    val seasonalAvgTempC: Int = 19,
    val rainChancePercent: Int,
    val dewPointC: Int,
    val sunriseTime: String,
    val sunsetTime: String,
    val moonPhase: String, // e.g. "Premier croissant 42%"
    val hourlyForecast: List<HourlyItem>,
    val dailyForecast: List<DailyItem>,
    val aiSummary: String = ""
)

data class HourlyItem(
    val timeLabel: String,
    val tempC: Int,
    val condition: WeatherConditionType,
    val popPercent: Int,
    val isSunEvent: Boolean = false,
    val sunEventText: String = ""
)

data class DailyItem(
    val dayLabel: String,
    val condition: WeatherConditionType,
    val lowTempC: Int,
    val highTempC: Int,
    val rainChancePercent: Int
)

data class LocationSearchResult(
    val id: Long,
    val name: String,
    val country: String,
    val admin1: String?,
    val latitude: Double,
    val longitude: Double
)

// --- Open-Meteo API DTOs ---

@JsonClass(generateAdapter = true)
data class OpenMeteoResponse(
    @Json(name = "latitude") val latitude: Double?,
    @Json(name = "longitude") val longitude: Double?,
    @Json(name = "current_weather") val currentWeather: OpenMeteoCurrentWeather?,
    @Json(name = "hourly") val hourly: OpenMeteoHourly?,
    @Json(name = "daily") val daily: OpenMeteoDaily?
)

@JsonClass(generateAdapter = true)
data class OpenMeteoCurrentWeather(
    @Json(name = "temperature") val temperature: Double?,
    @Json(name = "windspeed") val windspeed: Double?,
    @Json(name = "winddirection") val winddirection: Double?,
    @Json(name = "weathercode") val weathercode: Int?,
    @Json(name = "time") val time: String?
)

@JsonClass(generateAdapter = true)
data class OpenMeteoHourly(
    @Json(name = "time") val time: List<String>?,
    @Json(name = "temperature_2m") val temperature2m: List<Double>?,
    @Json(name = "relative_humidity_2m") val relativeHumidity2m: List<Int>?,
    @Json(name = "precipitation_probability") val precipitationProbability: List<Int>?,
    @Json(name = "weathercode") val weathercode: List<Int>?,
    @Json(name = "surface_pressure") val surfacePressure: List<Double>?,
    @Json(name = "visibility") val visibility: List<Double>?,
    @Json(name = "uv_index") val uvIndex: List<Double>?
)

@JsonClass(generateAdapter = true)
data class OpenMeteoDaily(
    @Json(name = "time") val time: List<String>?,
    @Json(name = "weathercode") val weathercode: List<Int>?,
    @Json(name = "temperature_2m_max") val temperature2mMax: List<Double>?,
    @Json(name = "temperature_2m_min") val temperature2mMin: List<Double>?,
    @Json(name = "sunrise") val sunrise: List<String>?,
    @Json(name = "sunset") val sunset: List<String>?,
    @Json(name = "precipitation_probability_max") val precipitationProbabilityMax: List<Int>?
)

@JsonClass(generateAdapter = true)
data class GeocodingResponse(
    @Json(name = "results") val results: List<GeocodingResult>?
)

@JsonClass(generateAdapter = true)
data class AirQualityResponse(
    @Json(name = "current") val current: AirQualityCurrent?
)

@JsonClass(generateAdapter = true)
data class AirQualityCurrent(
    @Json(name = "european_aqi") val europeanAqi: Double?
)

@JsonClass(generateAdapter = true)
data class GeocodingResult(
    @Json(name = "id") val id: Long,
    @Json(name = "name") val name: String,
    @Json(name = "latitude") val latitude: Double,
    @Json(name = "longitude") val longitude: Double,
    @Json(name = "country") val country: String?,
    @Json(name = "admin1") val admin1: String?
)
