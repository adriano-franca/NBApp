package com.example.nbapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.nbapp.data.NbaApiService
import com.example.nbapp.ui.Screen
import com.example.nbapp.ui.details.TeamDetailsScreen
import com.example.nbapp.ui.details.TeamDetailsViewModel
import com.example.nbapp.ui.details.TeamDetailsViewModelFactory
import com.example.nbapp.ui.home.HomeScreen
import com.example.nbapp.ui.home.HomeViewModel
import com.example.nbapp.ui.home.HomeViewModelFactory
import com.example.nbapp.ui.players.PlayersScreen
import com.example.nbapp.ui.theme.NBAppTheme
import com.example.nbapp.ui.players.PlayersScreen
import com.example.nbapp.ui.players.PlayersViewModel
import com.example.nbapp.ui.players.PlayersViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        val ApiKey = "b17fbf83-92a5-4777-985a-ec340fbb3cb3"

        setContent {
            NBAppTheme {

                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = Screen.Home.route
                ) {

                    composable(Screen.Home.route) {
                        val apiService = NbaApiService(ApiKey)
                        val viewModelFactory = HomeViewModelFactory(apiService)
                        val viewModel: HomeViewModel = viewModel(factory = viewModelFactory)

                        HomeScreen(
                            viewModel = viewModel,
                            navController = navController
                        )
                    }

                    composable(Screen.Players.route) {
                        val apiService = NbaApiService(ApiKey)
                        val viewModelFactory = PlayersViewModelFactory(apiService)
                        val viewModel: PlayersViewModel = viewModel(factory = viewModelFactory)

                        PlayersScreen(
                            navController = navController,
                            viewModel = viewModel
                        )
                    }

                    composable(
                        route = Screen.TeamDetails.route,
                        arguments = listOf(
                            navArgument("teamId") { type = NavType.IntType },
                            navArgument("teamName") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val teamId = backStackEntry.arguments?.getInt("teamId") ?: 0
                        val teamName = backStackEntry.arguments?.getString("teamName") ?: "Team"

                        val apiService = NbaApiService(ApiKey)
                        val viewModelFactory =
                            TeamDetailsViewModelFactory(apiService, teamId, teamName)
                        val viewModel: TeamDetailsViewModel = viewModel(factory = viewModelFactory)

                        TeamDetailsScreen(
                            navController = navController,
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    }
}