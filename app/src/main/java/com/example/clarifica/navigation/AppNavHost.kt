package com.example.clarifica.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.runtime.CompositionLocalProvider
import com.example.clarifica.core.ui.components.LocalMedicationSharedScope
import com.example.clarifica.core.ui.components.LocalMedicationVisibilityScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.clarifica.features.achievements.ui.AchievementsScreen
import com.example.clarifica.features.achievements.ui.AchievementsViewModel
import com.example.clarifica.features.auth.ui.BiometricSetupScreen
import com.example.clarifica.features.auth.ui.CreatePinScreen
import com.example.clarifica.features.home.ui.HomeScreen
import com.example.clarifica.features.health.ui.HealthToolsScreen
import com.example.clarifica.features.questions.ui.QuestionsScreen
import com.example.clarifica.features.learn.ui.ArticleDetailScreen
import com.example.clarifica.features.learn.ui.LearnScreen
import com.example.clarifica.features.learn.ui.LearnCollectionScreen
import com.example.clarifica.features.learn.ui.LearnViewModel
import com.example.clarifica.features.learn.ui.TopicDetailScreen
import com.example.clarifica.features.medications.ui.MedicationDetailScreen
import com.example.clarifica.features.medications.ui.AddMedicationScreen
import com.example.clarifica.features.medications.ui.MedicationsScreen
import com.example.clarifica.features.medications.ui.MedicationsViewModel
import com.example.clarifica.features.medications.ui.MedicationDosesScreen
import com.example.clarifica.features.more.ui.MoreScreen
import com.example.clarifica.features.more.ui.ChangePinScreen
import com.example.clarifica.features.notifications.ui.NotificationsScreen
import com.example.clarifica.features.procedures.ui.ProcedureDetailScreen
import com.example.clarifica.features.procedures.ui.ProcedureChecklistScreen
import com.example.clarifica.features.procedures.ui.ProcedureChecklistsScreen
import com.example.clarifica.features.procedures.ui.CreateProcedureInstanceScreen
import com.example.clarifica.features.procedures.ui.ProceduresScreen
import com.example.clarifica.features.procedures.ui.ProceduresViewModel
import com.example.clarifica.features.onboarding.ui.OnboardingScreen

import com.example.clarifica.features.onboarding.ui.viewmodel.OnboardingViewModel
import com.example.clarifica.features.auth.ui.UnlockScreen

import androidx.fragment.app.FragmentActivity

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun AppNavHost(
    navController: NavHostController,
    innerPadding: PaddingValues,
    activity: FragmentActivity,
    startDestination: String = Screen.Onboarding.route
) {
    SharedTransitionLayout {
    CompositionLocalProvider(LocalMedicationSharedScope provides this) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { fadeIn(tween(190)) + scaleIn(initialScale = 0.995f, animationSpec = tween(190)) },
        exitTransition = { fadeOut(tween(140)) },
        popEnterTransition = { fadeIn(tween(180)) },
        popExitTransition = { fadeOut(tween(140)) }
    ) {
        composable(Screen.Onboarding.route) {
            val viewModel: OnboardingViewModel = hiltViewModel()

            // Observamos o estado de sucesso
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
                viewModel = viewModel,
                onNavigate = { route -> navController.navigate(route) }
            )
        }
        composable(Screen.CreatePin.route) { backStackEntry ->
            val uid = backStackEntry.arguments?.getString("uid") ?: ""
            CreatePinScreen(
                onPinCreated = { pin ->
                    navController.navigate(Screen.BiometricSetup.createRoute(uid, pin)) {
                        popUpTo(Screen.CreatePin.route) { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Screen.BiometricSetup.route) { backStackEntry ->
            val uid = backStackEntry.arguments?.getString("uid") ?: ""
            val pin = backStackEntry.arguments?.getString("pin") ?: ""
            val viewModel: OnboardingViewModel = hiltViewModel()
            BiometricSetupScreen(
                activity = activity,
                uid = uid,
                pin = pin,
                onSetupComplete = { useBiometrics ->
                    viewModel.savePinForUser(uid, pin)
                    viewModel.finalizeOnboarding(uid, useBiometrics)
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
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
                },
                onSignOut = {
                    navController.navigate(Screen.Onboarding.route) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(Screen.Home.route) {
            HomeScreen(
                innerPadding = innerPadding,
                onNavigate = { route ->
                    when {
                        route == Screen.AddMedication.route -> {
                            navController.navigate(Screen.Medications.route) { launchSingleTop = true }
                            navController.navigate(route)
                        }
                        route == Screen.MedicationDoses.route -> {
                            navController.navigate(Screen.Medications.route) { launchSingleTop = true }
                            navController.navigate(route)
                        }
                        route.startsWith("medication_detail/") -> {
                            navController.navigate(Screen.Medications.route) { launchSingleTop = true }
                            navController.navigate(route)
                        }
                        route.startsWith("procedure_checklist/") -> {
                            navController.navigate(Screen.Procedures.route) { launchSingleTop = true }
                            navController.navigate(route)
                        }
                        else -> navController.navigate(route) { launchSingleTop = true }
                    }
                }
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
        composable(
            route = Screen.LearnCollection.route,
            arguments = listOf(
                navArgument("collectionType") { type = NavType.StringType },
                navArgument("query") { type = NavType.StringType; defaultValue = "" }
            )
        ) { backStackEntry ->
            val collectionType = backStackEntry.arguments?.getString("collectionType") ?: "topics"
            val query = backStackEntry.arguments?.getString("query").orEmpty()
            val learnViewModel: LearnViewModel = hiltViewModel()
            LearnCollectionScreen(
                collectionType = collectionType,
                query = query,
                viewModel = learnViewModel,
                innerPadding = innerPadding,
                onBackClick = { navController.popBackStack() },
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
            val previousEntry = navController.previousBackStackEntry
            val learnViewModel: LearnViewModel = if (previousEntry != null) {
                hiltViewModel(previousEntry)
            } else {
                hiltViewModel()
            }
            ArticleDetailScreen(
                topicSlug = topicSlug,
                subtopicSlug = subtopicSlug,
                viewModel = learnViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Screen.Medications.route) {
            CompositionLocalProvider(LocalMedicationVisibilityScope provides this) {
            MedicationsScreen(
                innerPadding = innerPadding,
                onNavigate = { route -> navController.navigate(route) }
            )
            }
        }
        composable(Screen.MedicationDoses.route) { backStackEntry ->
            val medicationListEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Screen.Medications.route)
            }
            val viewModel: MedicationsViewModel = hiltViewModel(medicationListEntry)
            MedicationDosesScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Screen.AddMedication.route) { backStackEntry ->
            val medicationListEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Screen.Medications.route)
            }
            val viewModel: MedicationsViewModel = hiltViewModel(medicationListEntry)
            AddMedicationScreen(
                innerPadding = innerPadding,
                viewModel = viewModel,
                onNavigate = { route -> navController.navigate(route) },
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.Questions.route,
            arguments = listOf(navArgument("context") { type = NavType.StringType; defaultValue = "" })
        ) { entry ->
            QuestionsScreen(contextLabel = entry.arguments?.getString("context").orEmpty(),
                onBackClick = { navController.popBackStack() })
        }
        composable(Screen.HealthDiary.route) {
            HealthToolsScreen(initialSection = 2, onBackClick = { navController.popBackStack() })
        }
        composable(Screen.HealthStock.route) {
            HealthToolsScreen(initialSection = 4, onBackClick = { navController.popBackStack() })
        }
        composable(Screen.HealthTools.route) {
            HealthToolsScreen(onBackClick = { navController.popBackStack() })
        }
        composable(Screen.Notifications.route) {
            NotificationsScreen(onBackClick = { navController.popBackStack() })
        }
        composable(Screen.More.route) {
            MoreScreen(
                innerPadding = innerPadding,
                onBackClick = { navController.popBackStack() },
                onChangePin = { navController.navigate(Screen.ChangePin.route) },
                onSignOut = {
                    navController.navigate(Screen.Onboarding.route) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(Screen.ChangePin.route) {
            ChangePinScreen(
                onBackClick = { navController.popBackStack() },
                onPinUpdated = { navController.popBackStack() }
            )
        }
        composable(Screen.MedicationDetail.route) { backStackEntry ->
            val slug = backStackEntry.arguments?.getString("medicationSlug") ?: ""
            val medicationListEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Screen.Medications.route)
            }
            val viewModel: MedicationsViewModel = hiltViewModel(medicationListEntry)
            CompositionLocalProvider(LocalMedicationVisibilityScope provides this) {
            MedicationDetailScreen(
                medicationSlug = slug,
                viewModel = viewModel,
                onAskQuestion = { label -> navController.navigate(Screen.Questions.createRoute(label)) },
                onBackClick = { navController.popBackStack() }
            )
            }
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
            val proceduresEntry = remember(backStackEntry) { navController.getBackStackEntry(Screen.Procedures.route) }
            val proceduresViewModel: ProceduresViewModel = hiltViewModel(proceduresEntry)
            ProcedureDetailScreen(
                procedureSlug = slug,
                viewModel = proceduresViewModel,
                onAskQuestion = { label -> navController.navigate(Screen.Questions.createRoute(label)) },
                onBackClick = { navController.popBackStack() },
                onCreateInstance = { procedureSlug -> navController.navigate(Screen.ProcedureInstanceCreate.createRoute(procedureSlug)) }
            )
        }
        composable(Screen.ProcedureInstanceCreate.route) { backStackEntry ->
            val slug = backStackEntry.arguments?.getString("procedureSlug") ?: ""
            val proceduresEntry = remember(backStackEntry) { navController.getBackStackEntry(Screen.Procedures.route) }
            val proceduresViewModel: ProceduresViewModel = hiltViewModel(proceduresEntry)
            CreateProcedureInstanceScreen(
                procedureSlug = slug,
                viewModel = proceduresViewModel,
                onBackClick = { navController.popBackStack() },
                onCreated = { instanceId -> navController.navigate(Screen.ProcedureChecklist.createRoute(instanceId)) }
            )
        }
        composable(Screen.ProcedureChecklist.route) { backStackEntry ->
            val instanceId = backStackEntry.arguments?.getString("instanceId") ?: ""
            val proceduresEntry = remember(backStackEntry) { navController.getBackStackEntry(Screen.Procedures.route) }
            val proceduresViewModel: ProceduresViewModel = hiltViewModel(proceduresEntry)
            ProcedureChecklistScreen(
                instanceId = instanceId,
                viewModel = proceduresViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Screen.ProcedureChecklists.route) { backStackEntry ->
            val proceduresEntry = remember(backStackEntry) { navController.getBackStackEntry(Screen.Procedures.route) }
            val proceduresViewModel: ProceduresViewModel = hiltViewModel(proceduresEntry)
            ProcedureChecklistsScreen(
                viewModel = proceduresViewModel,
                onBackClick = { navController.popBackStack() },
                onOpenChecklist = { instanceId -> navController.navigate(Screen.ProcedureChecklist.createRoute(instanceId)) }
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
    }
}
