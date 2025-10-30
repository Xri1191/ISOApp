package com.isoapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.isoapp.presentation.ui.DrawingScreen
import com.isoapp.presentation.ui.HomeScreen
import com.isoapp.presentation.ui.PartLibraryScreen
import com.isoapp.presentation.ui.Viewer3DScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController, startDestination = "home") {
        composable("home") { HomeScreen(navController) }
        composable("library") { PartLibraryScreen(navController) }
        composable(
            "drawing/{drawingId}",
            arguments = listOf(navArgument("drawingId") { type = NavType.StringType })
        ) { entry ->
            DrawingScreen(navController, entry.arguments?.getString("drawingId") ?: "")
        }
        composable(
            "viewer/{drawingId}",
            arguments = listOf(navArgument("drawingId") { type = NavType.StringType })
        ) { entry ->
            Viewer3DScreen(navController, entry.arguments?.getString("drawingId") ?: "")
        }
    }
}
