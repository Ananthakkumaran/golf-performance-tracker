package com.rapsodo.golftracker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rapsodo.golftracker.ui.detail.PlayerDetailScreen
import com.rapsodo.golftracker.ui.players.PlayerListScreen
import com.rapsodo.golftracker.ui.stats.StatsScreen

sealed class Screen(val route: String) {
    object PlayerList : Screen("player_list")
    object PlayerDetail : Screen("player_detail/{playerId}/{rank}") {
        fun createRoute(playerId: String, rank: Int) = "player_detail/$playerId/$rank"
    }

    object Stats : Screen("stats/{playerId}") {
        fun createRoute(playerId: String) = "stats/$playerId"
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.PlayerList.route
    ) {
        composable(Screen.PlayerList.route) {
            PlayerListScreen(
                onPlayerClick = { playerId, rank ->
                    navController.navigate(
                        Screen.PlayerDetail.createRoute(playerId, rank)
                    )
                }
            )
        }

        composable(
            route = Screen.PlayerDetail.route,
            arguments = listOf(
                navArgument("playerId") { type = NavType.StringType },
                navArgument("rank") { type = NavType.IntType } // ← add rank
            )
        ) {
            PlayerDetailScreen(
                onBackClick = { navController.popBackStack() },
                onStatsClick = { playerId ->
                    navController.navigate(Screen.Stats.createRoute(playerId))
                }
            )
        }

        composable(
            route = Screen.Stats.route,
            arguments = listOf(navArgument("playerId") { type = NavType.StringType })
        ) {
            StatsScreen(onBackClick = { navController.popBackStack() })
        }
    }
}