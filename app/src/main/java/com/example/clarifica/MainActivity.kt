package com.example.clarifica

import android.os.Bundle
import android.Manifest
import android.app.AlertDialog
import android.content.pm.PackageManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.example.clarifica.core.data.auth.AuthRepository
import androidx.navigation.compose.rememberNavController
import com.example.clarifica.core.data.auth.SessionManager
import com.example.clarifica.features.medications.data.MedicationRepository
import com.example.clarifica.features.medications.ui.MedicationReminderScheduler
import com.example.clarifica.navigation.AppNavHost
import com.example.clarifica.navigation.Screen
import com.example.clarifica.ui.AppLayout
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var sessionManager: SessionManager

    @Inject
    lateinit var authRepository: AuthRepository

    @Inject
    lateinit var medicationRepository: MedicationRepository

    private var exactAlarmDialogShowing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val notificationsGranted = Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        val exactAlarmsAllowed = Build.VERSION.SDK_INT < 31 || getSystemService(android.app.AlarmManager::class.java).canScheduleExactAlarms()
        Log.i("MedicationReminder", "MainActivity started sdk=${Build.VERSION.SDK_INT}, notificationsGranted=$notificationsGranted, exactAlarmsAllowed=$exactAlarmsAllowed")
        if (Build.VERSION.SDK_INT >= 33 && !notificationsGranted) {
            Log.i("MedicationReminder", "Requesting POST_NOTIFICATIONS permission")
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
        } else {
            maybeRequestExactAlarmAccess()
        }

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

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 101) {
            val granted = grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED
            Log.i("MedicationReminder", "POST_NOTIFICATIONS result granted=$granted")
            if (granted) maybeRequestExactAlarmAccess()
        }
    }

    override fun onResume() {
        super.onResume()
        synchronizeMedicationAlarms()
    }

    private fun maybeRequestExactAlarmAccess() {
        if (Build.VERSION.SDK_INT < 31 || !sessionManager.isAuthenticated()) return
        val alarmManager = getSystemService(android.app.AlarmManager::class.java)
        if (alarmManager.canScheduleExactAlarms() || exactAlarmDialogShowing) return

        exactAlarmDialogShowing = true
        AlertDialog.Builder(this)
            .setTitle("Ativar lembretes à hora marcada")
            .setMessage("Para avisar perto da hora de cada toma, permita à Clarifica usar Alarmes e lembretes nas definições do Android.")
            .setNegativeButton("Agora não") { dialog, _ ->
                exactAlarmDialogShowing = false
                dialog.dismiss()
                Log.i("MedicationReminder", "User postponed exact alarm access")
            }
            .setPositiveButton("Abrir definições") { dialog, _ ->
                exactAlarmDialogShowing = false
                dialog.dismiss()
                Log.i("MedicationReminder", "Opening exact alarm access settings")
                try {
                    startActivity(
                        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                            data = Uri.parse("package:$packageName")
                        }
                    )
                } catch (error: Exception) {
                    Log.e("MedicationReminder", "Unable to open exact alarm access settings", error)
                }
            }
            .setOnCancelListener { exactAlarmDialogShowing = false }
            .show()
    }

    private fun synchronizeMedicationAlarms() {
        val userId = authRepository.currentUserId ?: return
        lifecycleScope.launch {
            try {
                val medications = medicationRepository.observeSavedMedications(userId).first()
                Log.i(
                    "MedicationReminder",
                    "Activity resume: refreshing ${medications.size} alarm(s), exactAllowed=${Build.VERSION.SDK_INT < 31 || getSystemService(android.app.AlarmManager::class.java).canScheduleExactAlarms()}"
                )
                MedicationReminderScheduler(applicationContext).synchronize(medications)
            } catch (error: Exception) {
                Log.e("MedicationReminder", "Failed refreshing medication alarms on activity resume", error)
            }
        }
    }
}
