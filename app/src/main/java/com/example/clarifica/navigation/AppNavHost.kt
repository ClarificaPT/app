package com.example.clarifica.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.clarifica.features.home.ui.HomeScreen
import com.example.clarifica.features.learn.ui.LearnScreen
import com.example.clarifica.features.medications.ui.MedicationsScreen
import com.example.clarifica.features.more.ui.MoreScreen
import com.example.clarifica.features.onboarding.ui.CreatePinScreen
import com.example.clarifica.features.onboarding.ui.OnboardingScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    innerPadding: PaddingValues
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Onboarding.route
    ) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onFinish = {
                    navController.navigate(Screen.CreatePin.route)
                }
            )
        }
        composable(Screen.CreatePin.route) {
            CreatePinScreen(
                onPinCreated = { _ ->
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) {
                            inclusive = true
                        }
                    }
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        composable(Screen.Home.route) {
            HomeScreen(
                innerPadding = innerPadding,
                onNavigate = { route -> navController.navigate(route) }
            )
        }
        composable(Screen.Learn.route) {
            LearnScreen(innerPadding = innerPadding)
        }
        composable(Screen.Medications.route) {
            MedicationsScreen(innerPadding = innerPadding)
        }
        composable(Screen.More.route) {
            MoreScreen(innerPadding = innerPadding)
        }
    }
}
