package com.malikstudios.best.display.flash.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.malikstudios.best.display.flash.app.ui.screen.AboutScreen
import com.malikstudios.best.display.flash.app.ui.screen.GuideScreen
import com.malikstudios.best.display.flash.app.ui.screen.MainScreen
import com.malikstudios.best.display.flash.app.ui.screen.SettingsScreen
import com.malikstudios.best.display.flash.app.ui.viewmodel.FlashViewModel

sealed class Screen(val route: String) {
    object Main : Screen("main")
    object About : Screen("about")
    object Guide : Screen("guide")
    object Settings : Screen("settings")
}

@Composable
fun NavGraph(
    navController: NavHostController,
    viewModel: FlashViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Main.route
    ) {
        composable(Screen.Main.route) {
            MainScreen(
                viewModel = viewModel,
                onNavigateToAbout = { navController.navigate(Screen.About.route) },
                onNavigateToGuide = { navController.navigate(Screen.Guide.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
            )
        }
        composable(Screen.About.route) {
            AboutScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Guide.route) {
            GuideScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Settings.route) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}
