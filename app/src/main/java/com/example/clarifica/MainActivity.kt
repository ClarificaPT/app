package com.example.clarifica

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.fragment.app.FragmentActivity
import androidx.navigation.compose.rememberNavController
import com.example.clarifica.navigation.AppNavHost
import com.example.clarifica.navigation.Screen
import com.example.clarifica.ui.AppLayout
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val startDestination = remember {
                val currentUser = FirebaseAuth.getInstance().currentUser
                if (currentUser != null) {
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
