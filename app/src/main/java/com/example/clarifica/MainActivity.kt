package com.example.clarifica

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.clarifica.navigation.AppNavHost
import com.example.clarifica.ui.AppLayout

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()

            AppLayout(navController = navController) { innerPadding ->
                AppNavHost(
                    navController = navController,
                    innerPadding = innerPadding
                )
            }
        }
    }
}
