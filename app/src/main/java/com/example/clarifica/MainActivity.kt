package com.example.clarifica

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.fragment.app.FragmentActivity
import androidx.navigation.compose.rememberNavController
import com.example.clarifica.core.data.auth.SessionManager
import com.example.clarifica.navigation.AppNavHost
import com.example.clarifica.navigation.Screen
import com.example.clarifica.ui.AppLayout
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val startDestination = remember {
                if (sessionManager.isAuthenticated()) {
                    Screen.Unlock.route
                } else {
                    Screen.Onboarding.route
                }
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
