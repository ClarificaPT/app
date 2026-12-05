package com.example.clarifica

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.fragment.app.FragmentActivity
import androidx.navigation.compose.rememberNavController
import com.example.clarifica.core.ui.data.preferences.UserPreferencesManager
import com.example.clarifica.navigation.AppNavHost
import com.example.clarifica.navigation.Screen
import com.example.clarifica.ui.AppLayout
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val userPreferencesManager = UserPreferencesManager(this)

        setContent {
            val isOnboardingCompleted by userPreferencesManager.isOnboardingCompleted.collectAsState(initial = null)
            
            // Wait until the preference is loaded
            if (isOnboardingCompleted == null) {
                return@setContent
            }
            
            val startDestination = if (isOnboardingCompleted == true) {
                Screen.Unlock.route
            } else {
                Screen.Onboarding.route
            }

            val navController = rememberNavController()

            AppLayout(
                navController = navController
            ) { innerPadding ->
                AppNavHost(
                    navController = navController,
                    innerPadding = innerPadding,
                    activity = this,
                    startDestination = startDestination
                )
            }
        }
    }
}
