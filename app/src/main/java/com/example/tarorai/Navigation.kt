package com.example.tarorai

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.tarorai.viewmodel.TarotViewModel

@Composable
fun Navigation(viewModel: TarotViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {

        composable("splash") {
            SplashScreen(navController)
        }

        composable("login") {
            LoginScreen(navController)
        }

        composable("signup") {
            SignUpScreen(navController)
        }

        composable("home") {
            TarotHomeScreen(navController) // We will update HomeScreen if needed
        }
        
        composable("daily_guidance") {
            DailyGuidanceScreen(navController, viewModel)
        }

        composable("tarot_insight") {
            TarotInsightScreen(navController, viewModel)
        }

        composable("history") {
            HistoryScreen(navController, viewModel)
        }
    }
}
