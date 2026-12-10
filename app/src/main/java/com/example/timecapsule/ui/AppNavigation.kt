package com.example.timecapsule.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "main") {
        composable("main") {
            MainScreen(
                onCreate = { navController.navigate("create") },
                onHistory = { navController.navigate("history") },
                onOpenLetter = { id -> navController.navigate("letter/$id") }
            )
        }
        composable("create") {
            CreateLetterScreen(onBack = { navController.popBackStack() })
        }
        composable("history") {
            HistoryScreen(
                onBack = { navController.popBackStack() },
                onOpenLetter = { id -> navController.navigate("letter/$id") }
            )
        }
        composable(
            route = "letter/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) {
            LetterScreen(onBack = { navController.popBackStack() })
        }
    }
}
