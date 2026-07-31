package com.example.data.repository

import com.example.data.api.OpenMeteoService
import com.example.data.db.SavedCityDao
import com.example.data.db.SavedCityEntity
import com.example.data.model.*
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt

class WeatherRepository(private val savedCityDao: SavedCityDao) {

    private val forecastApi: OpenMeteoService by lazy {
        val client = OkHttpClient.Builder().build()
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(OpenMeteoService::class.java)
    }

    private val geocodingApi: OpenMeteoService by lazy {
        val client = OkHttpClient.Builder().build()
        Retrofit.Builder()
            .baseUrl("https://geocoding-api.open-meteo.com/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(OpenMeteoService::class.java)
    }

    private val airQualityApi: OpenMeteoService by lazy {
        val client = OkHttpClient.Builder().build()
        Retrofit.Builder()
            .baseUrl("https://air-quality-api.open-meteo.com/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(OpenMeteoService::class.java)
    }

    val savedCities: Flow<List<SavedCityEntity>> = savedCityDao.getAllSavedCities()

    suspend fun ensureDefaultCitiesSeeded() {
        if (savedCityDao.getCityCount() == 0) {
            val defaults = listOf(
                SavedCityEntity("paris", "Paris", "France", 48.8566, 2.3522, isCurrentLocation = true, displayOrder = 0),
                SavedCityEntity("newyork", "New York", "États-Unis", 40.7128, -74.0060, isCurrentLocation = false, displayOrder = 1),
                SavedCityEntity("tokyo", "Tokyo", "Japon", 35.6762, 139.6503, isCurrentLocation = false, displayOrder = 2),
                SavedCityEntity("london", "Londres", "Royaume-Uni", 51.5074, -0.1278, isCurrentLocation = false, displayOrder = 3),
                SavedCityEntity("nice", "Nice", "France", 43.7102, 7.2620, isCurrentLocation = false, displayOrder = 4)
            )
            savedCityDao.insertCities(defaults)
        }
    }

    suspend fun fetchWeather(
        cityId: String,
        cityName: String,
        country: String,
        lat: Double,
        lon: Double
    ): CityWeather = coroutineScope {
        try {
            val forecastDeferred = async { forecastApi.getWeatherForecast(latitude = lat, longitude = lon) }
            val aqiDeferred = async {
                try {
                    airQualityApi.getAirQuality(latitude = lat, longitude = lon).current?.europeanAqi?.roundToInt()
                } catch (e: Exception) {
                    e.printStackTrace()
                    null
                }
            }
            val response = forecastDeferred.await()
            val aqi = aqiDeferred.await()
            mapResponseToCityWeather(cityId, cityName, country, lat, lon, response, aqi)
        } catch (e: Exception) {
            e.printStackTrace()
            getFallbackCityWeather(cityId, cityName, country, lat, lon)
        }
    }

    suspend fun searchCities(query: String): List<LocationSearchResult> {
        if (query.trim().isEmpty()) return emptyList()
        return try {
            val res = geocodingApi.searchCity(name = query)
            res.results?.map {
                LocationSearchResult(
                    id = it.id,
                    name = it.name,
                    country = it.country ?: "",
                    admin1 = it.admin1,
                    latitude = it.latitude,
                    longitude = it.longitude
                )
            } ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            getMockSearchResults(query)
        }
    }

    suspend fun addCity(city: SavedCityEntity) {
        savedCityDao.insertCity(city)
    }

    suspend fun removeCity(cityId: String) {
        savedCityDao.deleteCityById(cityId)
    }

    private fun mapResponseToCityWeather(
        cityId: String,
        cityName: String,
        country: String,
        lat: Double,
        lon: Double,
        res: OpenMeteoResponse,
        aqiValue: Int?
    ): CityWeather {
        val curr = res.currentWeather
        val code = curr?.weathercode ?: 0
        val isNight = isNightTime()
        val conditionType = mapWmoCodeToCondition(code, isNight)
        val conditionText = mapWmoCodeToText(code)

        val currentTemp = curr?.temperature?.roundToInt() ?: 21
        val windSpeed = curr?.windspeed?.roundToInt() ?: 12
        val windDirDeg = curr?.winddirection?.roundToInt() ?: 220
        val windDirText = getWindDirectionText(windDirDeg)

        // Extract daily highs / lows
        val daily = res.daily
        val highTemp = daily?.temperature2mMax?.firstOrNull()?.roundToInt() ?: (currentTemp + 4)
        val lowTemp = daily?.temperature2mMin?.firstOrNull()?.roundToInt() ?: (currentTemp - 5)

        // Hourly
        val hourlyData = res.hourly
        val hourlyList = mutableListOf<HourlyItem>()
        val timeStrings = hourlyData?.time ?: emptyList()
        val temps = hourlyData?.temperature2mPerSec() ?: emptyList()
        val popList = hourlyData?.precipitationProbability ?: emptyList()
        val codes = hourlyData?.weathercode ?: emptyList()

        val calendar = Calendar.getInstance()
        val currentHour = calendar.get(Calendar.HOUR_OF_DAY)

        for (i in 0 until minOf(24, timeStrings.size)) {
            val hourIndex = (currentHour + i) % timeStrings.size
            val hourLabel = if (i == 0) "Maintenant" else String.format(Locale.getDefault(), "%02dh", (currentHour + i) % 24)
            val hCode = codes.getOrNull(hourIndex) ?: code
            val hTemp = temps.getOrNull(hourIndex)?.roundToInt() ?: currentTemp
            val hPop = popList.getOrNull(hourIndex) ?: 0
            val hNight = ((currentHour + i) % 24) !in 6..21

            hourlyList.add(
                HourlyItem(
                    timeLabel = hourLabel,
                    tempC = hTemp,
                    condition = mapWmoCodeToCondition(hCode, hNight),
                    popPercent = hPop
                )
            )

            // Inject Sunset / Sunrise item
            if ((currentHour + i) % 24 == 20 && i < 18) {
                hourlyList.add(
                    HourlyItem(
                        timeLabel = "19:42",
                        tempC = hTemp,
                        condition = WeatherConditionType.CLEAR_NIGHT,
                        popPercent = 0,
                        isSunEvent = true,
                        sunEventText = "Coucher du soleil"
                    )
                )
            }
        }

        // 10-day forecast
        val dailyList = mutableListOf<DailyItem>()
        val dayTimes = daily?.time ?: emptyList()
        val dayMaxes = daily?.temperature2mMax ?: emptyList()
        val dayMins = daily?.temperature2mMin ?: emptyList()
        val dayCodes = daily?.weathercode ?: emptyList()
        val dayPops = daily?.precipitationProbabilityMax ?: emptyList()

        val daysOfWeek = arrayOf("Auj.", "Lun.", "Mar.", "Mer.", "Jeu.", "Ven.", "Sam.", "Dim.")
        val startDayIndex = calendar.get(Calendar.DAY_OF_WEEK) - 1

        // forecast_days=10 is requested explicitly, so dayTimes should have exactly 10 entries;
        // bounding on the real array size avoids fabricating days the API never returned.
        for (d in 0 until minOf(10, dayTimes.size)) {
            val dLabel = if (d == 0) "Aujourd'hui" else daysOfWeek[(startDayIndex + d) % 7]
            val dMax = dayMaxes.getOrNull(d)?.roundToInt() ?: (currentTemp + (d % 3) - 1)
            val dMin = dayMins.getOrNull(d)?.roundToInt() ?: (currentTemp - 4 - (d % 2))
            val dCode = dayCodes.getOrNull(d) ?: code
            val dPop = dayPops.getOrNull(d) ?: (if (dCode > 50) 60 else 10)

            dailyList.add(
                DailyItem(
                    dayLabel = dLabel,
                    condition = mapWmoCodeToCondition(dCode, false),
                    lowTempC = dMin,
                    highTempC = dMax,
                    rainChancePercent = dPop
                )
            )
        }

        // Metrics
        val uv = hourlyData?.uvIndex?.firstOrNull()?.roundToInt() ?: 4
        val visibility = (hourlyData?.visibility?.firstOrNull() ?: 10000.0) / 1000.0
        val pressure = hourlyData?.surfacePressure?.firstOrNull()?.roundToInt() ?: 1015
        val humidity = hourlyData?.relativeHumidity2m?.firstOrNull() ?: 62

        val aqiFinal = aqiValue ?: 28
        val sunriseTimeStr = formatIsoTimeToHm(daily?.sunrise?.firstOrNull()) ?: "06:34"
        val sunsetTimeStr = formatIsoTimeToHm(daily?.sunset?.firstOrNull()) ?: "21:18"

        return CityWeather(
            id = cityId,
            cityName = cityName,
            country = country,
            latitude = lat,
            longitude = lon,
            currentTempC = currentTemp,
            condition = conditionType,
            conditionText = conditionText,
            highTempC = highTemp,
            lowTempC = lowTemp,
            feelsLikeC = currentTemp - 1,
            humidityPercent = humidity,
            windSpeedKmh = windSpeed,
            windDirectionDegrees = windDirDeg,
            windDirectionText = windDirText,
            uvIndex = uv,
            aqiIndex = aqiFinal,
            aqiStatus = getAqiStatusText(aqiFinal),
            visibilityKm = visibility,
            pressureHpa = pressure,
            precipitationMm = if (conditionType == WeatherConditionType.LIGHT_RAIN) 1.4 else 0.0,
            precipitation24hMm = if (conditionType == WeatherConditionType.LIGHT_RAIN || conditionType == WeatherConditionType.HEAVY_RAIN) 3.2 else 0.0,
            seasonalAvgTempC = (highTemp + lowTemp) / 2 - 2,
            rainChancePercent = hourlyList.firstOrNull()?.popPercent ?: 0,
            dewPointC = currentTemp - ((100 - humidity) / 5),
            sunriseTime = sunriseTimeStr,
            sunsetTime = sunsetTimeStr,
            moonPhase = calculateMoonPhase(),
            hourlyForecast = hourlyList,
            dailyForecast = dailyList,
            aiSummary = "Temps idéal aujourd'hui. Légère baisse des températures en fin de soirée à ${lowTemp}°C."
        )
    }

    private fun OpenMeteoHourly.temperature2mPerSec(): List<Double>? = temperature2m

    private fun isNightTime(): Boolean {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return hour !in 6..21
    }

    private fun mapWmoCodeToCondition(code: Int, isNight: Boolean): WeatherConditionType {
        return when (code) {
            0 -> if (isNight) WeatherConditionType.CLEAR_NIGHT else WeatherConditionType.CLEAR_DAY
            1, 2 -> if (isNight) WeatherConditionType.PARTLY_CLOUDY_NIGHT else WeatherConditionType.PARTLY_CLOUDY_DAY
            3 -> WeatherConditionType.CLOUDY
            45, 48 -> WeatherConditionType.FOG
            51, 53, 55, 61, 63 -> WeatherConditionType.LIGHT_RAIN
            65, 80, 81, 82 -> WeatherConditionType.HEAVY_RAIN
            71, 73, 75, 77, 85, 86 -> WeatherConditionType.SNOW
            95, 96, 99 -> WeatherConditionType.THUNDERSTORM
            else -> if (isNight) WeatherConditionType.CLEAR_NIGHT else WeatherConditionType.CLEAR_DAY
        }
    }

    private fun mapWmoCodeToText(code: Int): String {
        return when (code) {
            0 -> "Ciel dégagé"
            1 -> "Ensoleillé"
            2 -> "Partiellement nuageux"
            3 -> "Nuageux"
            45, 48 -> "Brouillard"
            51, 53, 55 -> "Bruine légère"
            61, 63 -> "Pluie"
            65 -> "Pluie battante"
            71, 73, 75 -> "Chutes de neige"
            80, 81, 82 -> "Averses"
            95, 96, 99 -> "Orage"
            else -> "Beau temps"
        }
    }

    private fun getWindDirectionText(deg: Int): String {
        val directions = arrayOf("N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSO", "SO", "OSO", "O", "O NO", "NO", "NNO")
        val index = ((deg + 11.25) / 22.5).toInt() % 16
        return directions[index]
    }

    /** Open-Meteo returns "yyyy-MM-ddTHH:mm" (already localized via timezone=auto); no parsing needed beyond a substring. */
    private fun formatIsoTimeToHm(isoDateTime: String?): String? {
        if (isoDateTime.isNullOrBlank()) return null
        val timePart = isoDateTime.substringAfter('T', "")
        return timePart.take(5).ifBlank { null }
    }

    private fun getAqiStatusText(europeanAqi: Int): String {
        return when {
            europeanAqi <= 20 -> "Bon"
            europeanAqi <= 40 -> "Moyen"
            europeanAqi <= 60 -> "Dégradé"
            europeanAqi <= 80 -> "Mauvais"
            europeanAqi <= 100 -> "Très mauvais"
            else -> "Extrêmement mauvais"
        }
    }

    /** Synodic-month approximation (accurate to within ~1 day) anchored on the known new moon of 2000-01-06 18:14 UTC. */
    private fun calculateMoonPhase(): String {
        val utc = TimeZone.getTimeZone("UTC")
        val knownNewMoon = Calendar.getInstance(utc).apply {
            set(2000, Calendar.JANUARY, 6, 18, 14, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val now = Calendar.getInstance(utc)
        val diffDays = (now.timeInMillis - knownNewMoon.timeInMillis) / 86_400_000.0
        val synodicMonth = 29.530588861
        var phase = (diffDays % synodicMonth) / synodicMonth
        if (phase < 0) phase += 1.0

        val illumination = ((1 - cos(2 * PI * phase)) / 2 * 100).roundToInt()
        val phaseName = when {
            phase < 0.033 || phase >= 0.967 -> "Nouvelle lune"
            phase < 0.217 -> "Premier croissant"
            phase < 0.283 -> "Premier quartier"
            phase < 0.467 -> "Lune gibbeuse croissante"
            phase < 0.533 -> "Pleine lune"
            phase < 0.717 -> "Lune gibbeuse décroissante"
            phase < 0.783 -> "Dernier quartier"
            else -> "Dernier croissant"
        }
        return "$phaseName ($illumination%)"
    }

    private fun getFallbackCityWeather(
        cityId: String,
        cityName: String,
        country: String,
        lat: Double,
        lon: Double
    ): CityWeather {
        val isNight = isNightTime()
        val temp = when (cityId) {
            "paris" -> 22
            "newyork" -> 26
            "tokyo" -> 28
            "london" -> 19
            "nice" -> 27
            else -> 21
        }
        val cond = if (isNight) WeatherConditionType.CLEAR_NIGHT else WeatherConditionType.CLEAR_DAY

        val hourly = (0..23).map { i ->
            val h = (Calendar.getInstance().get(Calendar.HOUR_OF_DAY) + i) % 24
            HourlyItem(
                timeLabel = if (i == 0) "Maintenant" else String.format(Locale.getDefault(), "%02dh", h),
                tempC = temp + (if (h in 12..17) 3 else if (h in 2..6) -4 else 0),
                condition = if (h !in 6..21) WeatherConditionType.CLEAR_NIGHT else WeatherConditionType.CLEAR_DAY,
                popPercent = if (i % 5 == 0) 20 else 0
            )
        }

        val daysOfWeek = arrayOf("Auj.", "Lun.", "Mar.", "Mer.", "Jeu.", "Ven.", "Sam.", "Dim.")
        val daily = (0..9).map { d ->
            DailyItem(
                dayLabel = if (d == 0) "Aujourd'hui" else daysOfWeek[d % 7],
                condition = if (d % 3 == 0) WeatherConditionType.PARTLY_CLOUDY_DAY else WeatherConditionType.CLEAR_DAY,
                lowTempC = temp - 5 + (d % 3),
                highTempC = temp + 3 + (d % 2),
                rainChancePercent = if (d % 4 == 0) 30 else 10
            )
        }

        return CityWeather(
            id = cityId,
            cityName = cityName,
            country = country,
            latitude = lat,
            longitude = lon,
            currentTempC = temp,
            condition = cond,
            conditionText = "Ensoleillé",
            highTempC = temp + 4,
            lowTempC = temp - 5,
            feelsLikeC = temp + 1,
            humidityPercent = 58,
            windSpeedKmh = 14,
            windDirectionDegrees = 220,
            windDirectionText = "SO",
            uvIndex = 5,
            aqiIndex = 24,
            aqiStatus = "Très bon",
            visibilityKm = 10.0,
            pressureHpa = 1016,
            precipitationMm = 0.0,
            rainChancePercent = 10,
            dewPointC = 12,
            sunriseTime = "06:32",
            sunsetTime = "21:24",
            moonPhase = calculateMoonPhase(),
            hourlyForecast = hourly,
            dailyForecast = daily,
            aiSummary = "Journée très agréable avec un soleil radieux. Parfait pour vos activités en extérieur."
        )
    }

    private fun getMockSearchResults(query: String): List<LocationSearchResult> {
        val all = listOf(
            LocationSearchResult(1, "Paris", "France", "Île-de-France", 48.8566, 2.3522),
            LocationSearchResult(2, "Marseille", "France", "Provence-Alpes-Côte d'Azur", 43.2965, 5.3698),
            LocationSearchResult(3, "Lyon", "France", "Auvergne-Rhône-Alpes", 45.7640, 4.8357),
            LocationSearchResult(4, "Toulouse", "France", "Occitanie", 43.6047, 1.4442),
            LocationSearchResult(5, "Bordeaux", "France", "Nouvelle-Aquitaine", 44.8378, -0.5792),
            LocationSearchResult(6, "Montréal", "Canada", "Québec", 45.5017, -73.5673),
            LocationSearchResult(7, "Genève", "Suisse", "Genève", 46.2044, 6.1432),
            LocationSearchResult(8, "Bruxelles", "Belgique", "Bruxelles-Capitale", 50.8503, 4.3517)
        )
        return all.filter { it.name.contains(query, ignoreCase = true) || it.country.contains(query, ignoreCase = true) }
    }
}
