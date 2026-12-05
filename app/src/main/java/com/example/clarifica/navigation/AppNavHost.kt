package com.example.clarifica.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.clarifica.core.ui.data.preferences.UserPreferencesManager
import com.example.clarifica.core.ui.data.security.PinManager
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.clarifica.features.achievements.ui.AchievementsScreen
import com.example.clarifica.features.achievements.ui.AchievementsViewModel
import com.example.clarifica.features.home.ui.HomeScreen
import com.example.clarifica.features.learn.ui.ArticleDetailScreen
import com.example.clarifica.features.learn.ui.LearnScreen
import com.example.clarifica.features.learn.ui.LearnViewModel
import com.example.clarifica.features.learn.ui.TopicDetailScreen
import com.example.clarifica.features.medications.ui.MedicationDetailScreen
import com.example.clarifica.features.medications.ui.MedicationsScreen
import com.example.clarifica.features.medications.ui.MedicationsViewModel
import com.example.clarifica.features.more.ui.MoreScreen
import com.example.clarifica.features.procedures.ui.ProcedureDetailScreen
import com.example.clarifica.features.procedures.ui.ProceduresScreen
import com.example.clarifica.features.procedures.ui.ProceduresViewModel
import com.example.clarifica.features.onboarding.ui.OnboardingScreen

import com.example.clarifica.features.onboarding.ui.viewmodel.OnboardingViewModel
import com.example.clarifica.features.auth.ui.UnlockScreen

import androidx.fragment.app.FragmentActivity

@Composable
fun AppNavHost(
    navController: NavHostController,
    innerPadding: PaddingValues,
    activity: FragmentActivity,
    startDestination: String = Screen.Onboarding.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Onboarding.route) {
            val context = LocalContext.current
            val pinManager = remember { PinManager(context) }
            val userPreferencesManager = remember { UserPreferencesManager(context) }

            val viewModel: OnboardingViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return OnboardingViewModel(pinManager, userPreferencesManager) as T
                    }
                }
            )

            // Observamos o estado de sucesso (se as coisas já foram gravadas)
            val isCompleted by viewModel.onboardingCompletedSuccess.collectAsState()

            LaunchedEffect(isCompleted) {
                if (isCompleted) {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            }

            OnboardingScreen(
                activity = activity,
                onFinish = { gender, age, finalPin, useBiometrics ->
                    viewModel.completeOnboarding(gender, age, finalPin, useBiometrics)
                }
            )
        }
        composable(Screen.Unlock.route) {
            UnlockScreen(
                activity = activity,
                onUnlockSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Unlock.route) { inclusive = true }
                    }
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
            val learnViewModel: LearnViewModel = hiltViewModel()
            LearnScreen(
                innerPadding = innerPadding,
                viewModel = learnViewModel,
                onNavigate = { route -> navController.navigate(route) }
            )
        }
        composable(Screen.TopicDetail.route) { backStackEntry ->
            val topicSlug = backStackEntry.arguments?.getString("topicSlug") ?: ""
            val learnViewModel: LearnViewModel = hiltViewModel()
            TopicDetailScreen(
                topicSlug = topicSlug,
                viewModel = learnViewModel,
                onBackClick = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) }
            )
        }
        composable(Screen.ArticleDetail.route) { backStackEntry ->
            val topicSlug = backStackEntry.arguments?.getString("topicSlug") ?: ""
            val subtopicSlug = backStackEntry.arguments?.getString("subtopicSlug") ?: ""
            val learnViewModel: LearnViewModel = hiltViewModel()
            ArticleDetailScreen(
                topicSlug = topicSlug,
                subtopicSlug = subtopicSlug,
                viewModel = learnViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Screen.Medications.route) {
            MedicationsScreen(
                innerPadding = innerPadding,
                onNavigate = { route -> navController.navigate(route) }
            )
        }
        composable(Screen.More.route) {
            MoreScreen(innerPadding = innerPadding)
        }
        composable(Screen.MedicationDetail.route) { backStackEntry ->
            val slug = backStackEntry.arguments?.getString("medicationSlug") ?: ""
            val viewModel: MedicationsViewModel = hiltViewModel()
            MedicationDetailScreen(
                medicationSlug = slug,
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Screen.Procedures.route) {
            val proceduresViewModel: ProceduresViewModel = hiltViewModel()
            ProceduresScreen(
                innerPadding = innerPadding,
                viewModel = proceduresViewModel,
                onNavigate = { route -> navController.navigate(route) }
            )
        }
        composable(Screen.ProcedureDetail.route) { backStackEntry ->
            val slug = backStackEntry.arguments?.getString("procedureSlug") ?: ""
            val proceduresViewModel: ProceduresViewModel = hiltViewModel()
            ProcedureDetailScreen(
                procedureSlug = slug,
                viewModel = proceduresViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Screen.Achievements.route) {
            val achievementsViewModel: AchievementsViewModel = hiltViewModel()
            AchievementsScreen(
                innerPadding = innerPadding,
                viewModel = achievementsViewModel
            )
        }
    }
}
