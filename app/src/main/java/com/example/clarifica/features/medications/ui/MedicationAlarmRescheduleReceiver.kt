package com.example.clarifica.features.medications.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/** Restores device-local medication alarms after reboot, clock changes, app updates, or exact-access grant. */
class MedicationAlarmRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Log.i(TAG, "Received system schedule event action=${intent.action}")
        MedicationReminderScheduler(context.applicationContext).rescheduleAllFromSaved()
    }

    companion object {
        private const val TAG = "MedicationReminder"
    }
}
