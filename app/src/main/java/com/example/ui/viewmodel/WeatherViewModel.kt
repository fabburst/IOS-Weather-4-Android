package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.db.SavedCityEntity
import com.example.data.model.CityWeather
import com.example.data.model.LocationSearchResult
import com.example.data.repository.WeatherRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class WeatherViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: WeatherRepository by lazy {
        val db = AppDatabase.getDatabase(application)
        WeatherRepository(db.savedCityDao())
    }

    val savedCities: StateFlow<List<SavedCityEntity>> = repository.savedCities
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _currentCityId = MutableStateFlow("paris")
    val currentCityId: StateFlow<String> = _currentCityId.asStateFlow()

    private val _currentWeather = MutableStateFlow<CityWeather?>(null)
    val currentWeather: StateFlow<CityWeather?> = _currentWeather.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<LocationSearchResult>>(emptyList())
    val searchResults: StateFlow<List<LocationSearchResult>> = _searchResults.asStateFlow()

    private val _isFahrenheit = MutableStateFlow(false)
    val isFahrenheit: StateFlow<Boolean> = _isFahrenheit.asStateFlow()

    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureDefaultCitiesSeeded()

            // Observe saved cities and select the first one if empty
            savedCities.collect { cities ->
                if (cities.isNotEmpty() && _currentWeather.value == null) {
                    val active = cities.find { it.id == _currentCityId.value } ?: cities.first()
                    loadWeatherForCity(active)
                }
            }
        }
    }

    fun detectAndSetCurrentLocation() {
        viewModelScope.launch {
            _isRefreshing.value = true
            val location = com.example.data.LocationHelper.getCurrentLocation(getApplication())
            if (location != null) {
                val (cityName, country) = com.example.data.LocationHelper.getCityNameFromCoordinates(
                    getApplication(),
                    location.latitude,
                    location.longitude
                )
                val currentCityEntity = SavedCityEntity(
                    id = "current_loc",
                    cityName = cityName,
                    country = country,
                    latitude = location.latitude,
                    longitude = location.longitude,
                    isCurrentLocation = true,
                    displayOrder = -1
                )
                repository.addCity(currentCityEntity)
                selectCity(currentCityEntity)
            } else {
                refreshCurrentWeather()
            }
            _isRefreshing.value = false
        }
    }

    fun selectCity(city: SavedCityEntity) {
        _currentCityId.value = city.id
        loadWeatherForCity(city)
    }

    fun refreshCurrentWeather() {
        viewModelScope.launch {
            _isRefreshing.value = true
            val city = savedCities.value.find { it.id == _currentCityId.value }
            if (city != null) {
                loadWeatherForCity(city)
            } else {
                delay(800)
            }
            _isRefreshing.value = false
        }
    }

    private fun loadWeatherForCity(city: SavedCityEntity) {
        viewModelScope.launch {
            _currentCityId.value = city.id
            val weather = repository.fetchWeather(
                cityId = city.id,
                cityName = city.cityName,
                country = city.country,
                lat = city.latitude,
                lon = city.longitude
            )
            _currentWeather.value = weather
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        if (query.trim().isEmpty()) {
            _searchResults.value = emptyList()
            return
        }

        searchJob = viewModelScope.launch {
            delay(300) // debounce
            val results = repository.searchCities(query)
            _searchResults.value = results
        }
    }

    fun addCityFromSearch(result: LocationSearchResult) {
        viewModelScope.launch {
            val cityId = "city_${result.id}"
            val newCity = SavedCityEntity(
                id = cityId,
                cityName = result.name,
                country = result.country,
                latitude = result.latitude,
                longitude = result.longitude,
                isCurrentLocation = false
            )
            repository.addCity(newCity)
            _searchQuery.value = ""
            _searchResults.value = emptyList()
            selectCity(newCity)
        }
    }

    fun deleteCity(cityId: String) {
        viewModelScope.launch {
            repository.removeCity(cityId)
            if (_currentCityId.value == cityId && savedCities.value.isNotEmpty()) {
                val next = savedCities.value.firstOrNull { it.id != cityId }
                if (next != null) selectCity(next)
            }
        }
    }

    fun toggleTemperatureUnit() {
        _isFahrenheit.value = !_isFahrenheit.value
    }

    fun refreshAiInsights() {
        val curr = _currentWeather.value ?: return
        val newSummaries = listOf(
            "Ciel dégagé idéal. La température est parfaite pour une marche ou une activité en plein air.",
            "Pixel IA : Ciel dégagé avec une très bonne visibilité. Risque de précipitations quasi nul.",
            "Un temps doux et ensoleillé à ${curr.cityName}. Pensez à bien vous hydrater en milieu de journée."
        )
        _currentWeather.value = curr.copy(
            aiSummary = newSummaries.random()
        )
    }
}
