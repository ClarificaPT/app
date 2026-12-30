package com.example.clarifica.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.clarifica.features.notifications.ui.NotificationInbox
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.clarifica.core.ui.components.BottomNavigationBar
import com.example.clarifica.core.ui.components.AppHeaderActions
import com.example.clarifica.core.ui.components.LocalAppHeaderActions
import com.example.clarifica.core.ui.theme.AppAppearanceTheme
import com.example.clarifica.core.ui.theme.BackgroundScreen
import com.example.clarifica.navigation.Screen
import com.example.clarifica.navigation.bottomNavScreens
import com.example.clarifica.features.medications.ui.MedicationReminderEvents
import com.example.clarifica.features.medications.ui.MedicationReminderDialog
import com.example.clarifica.features.medications.ui.DueMedicationReminder
import com.example.clarifica.features.medications.ui.MedicationsViewModel
import com.example.clarifica.features.medications.data.MedicationDoseStatus
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.clarifica.features.home.ui.QuickActionsSheet
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import android.util.Log



@Composable
fun AppLayout(
    navController: NavController,
    content: @Composable (PaddingValues) -> Unit
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val dueReminder by MedicationReminderEvents.dueReminder.collectAsState()
    val context = LocalContext.current
    val notifications by NotificationInbox.entries.collectAsState()
    LaunchedEffect(context) { NotificationInbox.load(context) }
    LaunchedEffect(dueReminder) {
        dueReminder?.let { Log.i("MedicationReminder", "In-app reminder overlay received slug=${it.slug} name=${it.name}") }
    }

    val isBottomBarVisible = bottomNavScreens.any { it.route == currentRoute }
    var quickActionsOpen by rememberSaveable { mutableStateOf(false) }
    val selectedTabIndex = bottomNavScreens.indexOfFirst { it.route == currentRoute }
        .coerceAtLeast(0)

    AppAppearanceTheme {
        CompositionLocalProvider(
            LocalAppHeaderActions provides AppHeaderActions(
                onNotifications = { navController.navigate(Screen.Notifications.route) { launchSingleTop = true } },
                onSettings = { navController.navigate(Screen.More.route) { launchSingleTop = true } },
                unreadCount = notifications.count { !it.read }
            )
        ) {
        Scaffold(
            bottomBar = {
                if (isBottomBarVisible) {
                    BottomNavigationBar(
                        selectedTab = selectedTabIndex,
                        quickActionsOpen = quickActionsOpen,
                        onQuickActions = { quickActionsOpen = true },
                        onTabSelected = { index ->
                            val targetScreen = bottomNavScreens.getOrNull(index) ?: return@BottomNavigationBar
                            val isAlreadySelected = currentRoute == targetScreen.route
                            val startDestination = navController.graph.findStartDestination()

                            if (!isAlreadySelected) {
                                if (targetScreen.route == startDestination.route) {
                                    navController.popBackStack(startDestination.id, inclusive = false)
                                } else {
                                    navController.navigate(targetScreen.route) {
                                        popUpTo(startDestination.id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        }
                    )
                }
            },
            containerColor = BackgroundScreen,
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                content(innerPadding)
            }
        }
        if (quickActionsOpen && isBottomBarVisible) {
            QuickActionsSheet(onDismiss = { quickActionsOpen = false }, onNavigate = { route ->
                if (route == Screen.AddMedication.route) {
                    if (currentRoute != Screen.Medications.route) {
                        navController.navigate(Screen.Medications.route) { launchSingleTop = true }
                    }
                    navController.navigate(route)
                } else {
                    navController.navigate(route) { launchSingleTop = true }
                }
            })
        }
        dueReminder?.let { reminder ->
            MedicationReminderActions(reminder)
        }
        }
    }
}


@Composable
private fun MedicationReminderActions(
    reminder: DueMedicationReminder,
    viewModel: MedicationsViewModel = hiltViewModel()
) {
    var saving by remember(reminder) { mutableStateOf(false) }
    var error by remember(reminder) { mutableStateOf<String?>(null) }

    fun saveStatus(status: String) {
        if (saving) return
        saving = true
        error = null
        viewModel.saveReminderDoseStatus(reminder, status) { saved ->
            saving = false
            if (saved) {
                MedicationReminderEvents.clear()
            } else {
                error = "Não foi possível guardar a toma. Verifique o plano e tente novamente."
            }
        }
    }

    MedicationReminderDialog(
        reminder = reminder,
        onTaken = { saveStatus(MedicationDoseStatus.TAKEN) },
        onNotTaken = { saveStatus(MedicationDoseStatus.SKIPPED) },
        onDismiss = { if (!saving) MedicationReminderEvents.clear() },
        isSaving = saving,
        errorMessage = error
    )
}
