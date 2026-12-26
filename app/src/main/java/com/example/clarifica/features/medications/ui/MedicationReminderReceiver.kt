package com.example.clarifica.features.medications.ui

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.clarifica.R
import com.example.clarifica.MainActivity
import com.example.clarifica.features.notifications.ui.InboxNotification
import com.example.clarifica.features.notifications.ui.NotificationInbox
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class DueMedicationReminder(
    val slug: String,
    val name: String,
    val dose: String,
    val scheduledAtMillis: Long = 0L
)

object MedicationReminderEvents {
    private val _dueReminder = MutableStateFlow<DueMedicationReminder?>(null)
    val dueReminder = _dueReminder.asStateFlow()
    fun post(reminder: DueMedicationReminder) { _dueReminder.value = reminder }
    fun clear() { _dueReminder.value = null }
}

class MedicationReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Log.i(TAG, "Alarm broadcast received action=${intent.action}, extras=${intent.extras}")
        val slug = intent.getStringExtra(MedicationReminderScheduler.EXTRA_SLUG) ?: run {
            Log.e(TAG, "Alarm received without a medication slug")
            return
        }
        val name = intent.getStringExtra(MedicationReminderScheduler.EXTRA_NAME).orEmpty()
        val dose = intent.getStringExtra(MedicationReminderScheduler.EXTRA_DOSE).orEmpty()
        Log.i(TAG, "Showing reminder slug=$slug name=$name dose=$dose notificationsEnabled=${androidx.core.app.NotificationManagerCompat.from(context).areNotificationsEnabled()}")
        val scheduledAt = intent.getLongExtra(MedicationReminderScheduler.EXTRA_SCHEDULED_AT, 0L)
        MedicationReminderEvents.post(DueMedicationReminder(slug, name, dose, scheduledAt))
        NotificationInbox.add(context, InboxNotification(
            id = java.util.UUID.randomUUID().toString(),
            title = "Lembrete de medicação",
            body = "Consulte o seu plano de tomas.",
            timestamp = if (scheduledAt > 0) scheduledAt else System.currentTimeMillis()
        ))
        val manager = context.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(NotificationChannel(CHANNEL_ID, "Lembretes de medicação", NotificationManager.IMPORTANCE_HIGH))
        }
        val openAppIntent = PendingIntent.getActivity(
            context,
            slug.hashCode(),
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        manager.notify(slug.hashCode(), NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Hora de tomar $name")
            .setContentText(dose)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(openAppIntent)
            .setAutoCancel(true)
            .build())
        Log.i(TAG, "Notification posted id=${slug.hashCode()} channel=$CHANNEL_ID")
        MedicationReminderScheduler(context).scheduleNextFromSaved(slug)
        MedicationScheduleWidgetProvider.refresh(context)
    }

    companion object {
        private const val TAG = "MedicationReminder"
        private const val CHANNEL_ID = "medication_doses"
    }
}
