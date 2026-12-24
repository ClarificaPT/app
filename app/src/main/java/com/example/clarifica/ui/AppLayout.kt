package com.example.clarifica.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.clarifica.core.ui.components.BottomNavigationBar
import com.example.clarifica.core.ui.theme.ClarificaTheme
import com.example.clarifica.navigation.Screen
import com.example.clarifica.navigation.bottomNavScreens
import com.example.clarifica.features.medications.ui.MedicationReminderEvents
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import android.util.Log
import androidx.compose.ui.text.font.FontWeight



@Composable
fun AppLayout(
    navController: NavController,
    content: @Composable (PaddingValues) -> Unit
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route
    val dueReminder by MedicationReminderEvents.dueReminder.collectAsState()
    LaunchedEffect(dueReminder) {
        dueReminder?.let { Log.i("MedicationReminder", "In-app reminder overlay received slug=${it.slug} name=${it.name}") }
    }

    val isBottomBarVisible = currentRoute != Screen.Onboarding.route && 
                             currentRoute != Screen.Unlock.route &&
                             currentRoute != Screen.AddMedication.route &&
                             currentRoute != Screen.MedicationDoses.route &&
                             currentRoute?.startsWith("create_pin") != true &&
                             currentRoute?.startsWith("biometric_setup") != true &&
                             currentRoute?.startsWith("topic_detail") != true &&
                             currentRoute?.startsWith("article_detail") != true

    val selectedTabIndex = bottomNavScreens.indexOfFirst { screen ->
        currentDestination?.hierarchy?.any { it.route == screen.route } == true
    }.let { if (it >= 0) it else 0 }

    ClarificaTheme {
        Scaffold(
            bottomBar = {
                if (isBottomBarVisible) {
                    BottomNavigationBar(
                        selectedTab = selectedTabIndex,
                        onTabSelected = { index ->
                            val targetScreen = bottomNavScreens.getOrNull(index) ?: return@BottomNavigationBar
                            val isAlreadySelected = currentDestination?.hierarchy?.any { it.route == targetScreen.route } == true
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
            containerColor = Color(0xFFF6F8F9),
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                content(innerPadding)
            }
        }
        dueReminder?.let { reminder ->
            AlertDialog(
                onDismissRequest = {
                    Log.i("MedicationReminder", "In-app reminder dismissed slug=${reminder.slug}")
                    MedicationReminderEvents.clear()
                },
                title = { Text("Hora da medicação") },
                text = { Text("${reminder.name}\n${reminder.dose}") },
                confirmButton = {
                    TextButton(onClick = {
                        Log.i("MedicationReminder", "In-app reminder marked taken slug=${reminder.slug}")
                        MedicationReminderEvents.clear()
                    }) {
                        Text("Registar toma", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        Log.i("MedicationReminder", "In-app reminder snoozed/dismissed slug=${reminder.slug}")
                        MedicationReminderEvents.clear()
                    }) { Text("Mais tarde") }
                }
            )
        }
    }
}
