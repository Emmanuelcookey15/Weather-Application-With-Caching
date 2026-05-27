package com.example.weatherapplication.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.weatherapplication.data.repositories.IWeatherRepository
import com.example.weatherapplication.view.screens.WeatherDetailScreen
import com.example.weatherapplication.view.screens.WeatherListScreen
import com.example.weatherapplication.viewmodel.DetailsViewModel
import com.example.weatherapplication.viewmodel.MainViewModel

private object WeatherDestinations {
    const val listRoute = "weather-list"
    const val detailBaseRoute = "weather-detail"
    const val cityIdArgument = "cityId"

    fun detailRoute(cityId: String) = "$detailBaseRoute/$cityId"
}

@Composable
fun WeatherNavHost(
    repository: IWeatherRepository,
    initialCityId: String? = null,
) {
    val navController = rememberNavController()

    LaunchedEffect(initialCityId) {
        if (!initialCityId.isNullOrBlank()) {
            navController.navigate(WeatherDestinations.detailRoute(initialCityId))
        }
    }

    NavHost(
        navController = navController,
        startDestination = WeatherDestinations.listRoute,
    ) {
        composable(WeatherDestinations.listRoute) {
            val viewModel: MainViewModel = viewModel(
                factory = MainViewModel.factory(repository),
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            WeatherListScreen(
                uiState = uiState,
                onSearchQueryChanged = viewModel::onSearchQueryChanged,
                onFavoriteChanged = viewModel::onFavoriteChanged,
                onRefresh = viewModel::refreshWeather,
                onCitySelected = { cityId ->
                    navController.navigate(WeatherDestinations.detailRoute(cityId))
                },
            )
        }

        composable(
            route = "${WeatherDestinations.detailBaseRoute}/{${WeatherDestinations.cityIdArgument}}",
            arguments = listOf(
                navArgument(WeatherDestinations.cityIdArgument) {
                    type = NavType.StringType
                },
            ),
        ) { backStackEntry ->
            val cityId = backStackEntry.arguments?.getString(WeatherDestinations.cityIdArgument)
                .orEmpty()
            val viewModel: DetailsViewModel = viewModel(
                key = cityId,
                factory = DetailsViewModel.factory(repository, cityId),
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            WeatherDetailScreen(
                uiState = uiState,
                onBack = navController::popBackStack,
                onRefresh = viewModel::refreshWeather,
            )
        }
    }
}
