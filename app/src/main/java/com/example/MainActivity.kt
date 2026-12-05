package com.example

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.CityManagementSheet
import com.example.ui.screens.RadarMapScreen
import com.example.ui.screens.WeatherMainScreen
import com.example.ui.theme.WeatherTheme
import com.example.ui.viewmodel.WeatherViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: WeatherViewModel by viewModels()

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.detectAndSetCurrentLocation()
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Request location permission on app start
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )

        setContent {
            WeatherTheme {
                val navController = rememberNavController()
                val updates = remember { Updates(this@MainActivity, "ios-weather", lifecycleScope) }
                LaunchedEffect(Unit) { updates.check() }

                val currentWeather by viewModel.currentWeather.collectAsStateWithLifecycle()
                val savedCities by viewModel.savedCities.collectAsStateWithLifecycle()
                val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
                val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
                val isFahrenheit by viewModel.isFahrenheit.collectAsStateWithLifecycle()
                val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

                var showCitySheet by remember { mutableStateOf(false) }
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

                NavHost(
                    navController = navController,
                    startDestination = "main",
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable("main") {
                        WeatherMainScreen(
                            weather = currentWeather,
                            savedCities = savedCities,
                            isFahrenheit = isFahrenheit,
                            isRefreshing = isRefreshing,
                            onRefresh = { viewModel.refreshCurrentWeather() },
                            onOpenCitySheet = { showCitySheet = true },
                            onOpenRadarMap = { navController.navigate("radar") },
                            onRefreshAi = { viewModel.refreshAiInsights() },
                            updates = updates
                        )

                        // Bottom Sheet Modal for Saved Cities and Search
                        if (showCitySheet) {
                            ModalBottomSheet(
                                onDismissRequest = { showCitySheet = false },
                                sheetState = sheetState,
                                containerColor = Color(0xFF0F172A)
                            ) {
                                CityManagementSheet(
                                    savedCities = savedCities,
                                    searchResults = searchResults,
                                    searchQuery = searchQuery,
                                    isFahrenheit = isFahrenheit,
                                    onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                                    onSelectCity = {
                                        viewModel.selectCity(it)
                                        showCitySheet = false
                                    },
                                    onAddSearchResult = {
                                        viewModel.addCityFromSearch(it)
                                        showCitySheet = false
                                    },
                                    onDeleteCity = { viewModel.deleteCity(it) },
                                    onToggleUnit = { viewModel.toggleTemperatureUnit() },
                                    onClose = { showCitySheet = false }
                                )
                            }
                        }
                    }

                    composable("radar") {
                        currentWeather?.let { weather ->
                            RadarMapScreen(
                                weather = weather,
                                onBack = { navController.popBackStack() },
                                updates = updates
                            )
                        }
                    }
                }
            }
        }
    }
}
