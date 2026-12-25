package com.example.clarifica.features.medications.ui

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.clarifica.features.medications.data.Medication
import com.example.clarifica.features.medications.data.MedicationDaySchedule
import com.example.clarifica.features.medications.data.MedicationDoseSchedule
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

/** Schedules the next dose locally and keeps enough schedule data to restore it after delivery or reboot. */
class MedicationReminderScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    fun synchronize(medications: List<Medication>) {
        Log.i(TAG, "Synchronizing reminders for ${medications.size} saved medication(s)")
        val activeSlugs = medications.map { it.slug }.toSet()
        val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        preferences.all.keys.filterNot { it in activeSlugs }.forEach { slug ->
            Log.i(TAG, "Canceling reminder for removed medication slug=$slug")
            cancel(slug)
            preferences.edit().remove(slug).apply()
        }
        medications.forEach { medication ->
            val pending = Intent(context, MedicationReminderReceiver::class.java).apply { action = ACTION_REMINDER }
            val alarm = PendingIntent.getBroadcast(context, medication.slug.hashCode(), pending, PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
            Log.d(TAG, if (alarm == null) "No existing alarm for slug=${medication.slug}; scheduling next dose" else "Refreshing existing alarm for slug=${medication.slug}")
            scheduleNext(medication)
        }
        MedicationScheduleWidgetProvider.refresh(context)
    }

    fun scheduleNext(medication: Medication, afterMillis: Long = System.currentTimeMillis()) {
        persistMedication(medication)
        Log.i(TAG, "Calculating next dose slug=${medication.slug}, everyDay=${medication.scheduleEveryDay}, days=${medication.scheduleDays}")
        val next = nextDoseTime(medication, afterMillis) ?: run {
            Log.w(TAG, "No valid future dose found for slug=${medication.slug}")
            cancel(medication.slug)
            return
        }
        val intent = Intent(context, MedicationReminderReceiver::class.java).apply {
            action = ACTION_REMINDER
            putExtra(EXTRA_SLUG, medication.slug)
            putExtra(EXTRA_NAME, medication.displayName.ifBlank { medication.name })
            putExtra(EXTRA_DOSE, next.second)
        }
        val pending = PendingIntent.getBroadcast(context, medication.slug.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val exactAllowed = android.os.Build.VERSION.SDK_INT < 31 || alarmManager.canScheduleExactAlarms()
        try {
            if (exactAllowed) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.first, pending)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.first, pending)
            }
        } catch (error: Exception) {
            Log.e(TAG, "Failed to schedule alarm slug=${medication.slug}, exact=$exactAllowed", error)
            return
        }
        Log.i(TAG, "Alarm scheduled slug=${medication.slug}, triggerAt=${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US).format(java.util.Date(next.first))}, delayMs=${next.first - System.currentTimeMillis()}, exact=$exactAllowed, notificationsEnabled=${androidx.core.app.NotificationManagerCompat.from(context).areNotificationsEnabled()}")
    }

    fun scheduleNextFromSaved(slug: String, afterMillis: Long = System.currentTimeMillis()) {
        val medication = readMedication(slug)
        if (medication == null) {
            Log.e(TAG, "Cannot schedule next dose: no saved local schedule for slug=$slug")
            return
        }
        scheduleNext(medication, afterMillis)
    }

    fun rescheduleAllFromSaved() {
        val saved = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .all
            .keys
            .mapNotNull { slug -> readMedication(slug) }
        Log.i(TAG, "Restoring ${saved.size} medication alarm(s) after system time/boot/access change")
        saved.forEach { scheduleNext(it) }
    }

    fun cancel(slug: String) {
        val intent = Intent(context, MedicationReminderReceiver::class.java).apply { action = ACTION_REMINDER }
        val pending = PendingIntent.getBroadcast(context, slug.hashCode(), intent, PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
        if (pending == null) Log.d(TAG, "No existing alarm to cancel slug=$slug") else {
            alarmManager.cancel(pending)
            pending.cancel()
            Log.i(TAG, "Canceled alarm slug=$slug")
        }
    }

    fun remove(slug: String) {
        cancel(slug)
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .edit()
            .remove(slug)
            .apply()
        Log.i(TAG, "Removed cached alarm schedule slug=$slug")
    }

    private fun nextDoseTime(medication: Medication, after: Long): Pair<Long, String>? {
        val schedules = medication.scheduleDays.flatMap { day ->
            day.doses.map { dose -> (day.dayOfWeek to dose) }
        }
        if (schedules.isEmpty()) return null
        var best: Pair<Long, String>? = null
        for (dayOffset in 0..7) {
            val date = Calendar.getInstance().apply { timeInMillis = after; add(Calendar.DAY_OF_YEAR, dayOffset); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }
            val isoDay = ((date.get(Calendar.DAY_OF_WEEK) + 5) % 7) + 1
            for ((day, dose) in schedules) {
                if (day != 0 && day != isoDay) continue
                val parts = dose.time.split(":")
                if (parts.size != 2) continue
                val hour = parts[0].toIntOrNull() ?: continue
                val minute = parts[1].toIntOrNull() ?: continue
                val time = (date.clone() as Calendar).apply { set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute) }.timeInMillis
                if (time <= after) continue
                val label = "${dose.amount} ${dose.unit}"
                if (best == null || time < best.first) best = time to label
            }
        }
        return best
    }

    private fun persistMedication(medication: Medication) {
        val days = JSONArray().apply {
            medication.scheduleDays.forEach { day ->
                put(JSONObject().apply {
                    put("dayOfWeek", day.dayOfWeek)
                    put("doses", JSONArray().apply {
                        day.doses.forEach { dose ->
                            put(JSONObject().apply {
                                put("time", dose.time)
                                put("amount", dose.amount)
                                put("unit", dose.unit)
                            })
                        }
                    })
                })
            }
        }
        val data = JSONObject().apply {
            put("name", medication.name)
            put("displayName", medication.displayName)
            put("scheduleEveryDay", medication.scheduleEveryDay)
            put("scheduleDays", days)
        }
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .edit()
            .putString(medication.slug, data.toString())
            .apply()
    }

    private fun readMedication(slug: String): Medication? {
        val json = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getString(slug, null)
            ?: return null
        return try {
            val data = JSONObject(json)
            val scheduleDays = data.getJSONArray("scheduleDays").let { days ->
                buildList {
                    for (dayIndex in 0 until days.length()) {
                        val day = days.getJSONObject(dayIndex)
                        val dosesJson = day.getJSONArray("doses")
                        val doses = buildList {
                            for (doseIndex in 0 until dosesJson.length()) {
                                val dose = dosesJson.getJSONObject(doseIndex)
                                add(
                                    MedicationDoseSchedule(
                                        time = dose.optString("time", "08:00"),
                                        amount = dose.optString("amount", "1"),
                                        unit = dose.optString("unit", "unidade")
                                    )
                                )
                            }
                        }
                        if (doses.isNotEmpty()) add(MedicationDaySchedule(day.optInt("dayOfWeek", 0), doses))
                    }
                }
            }
            Medication(
                slug = slug,
                name = data.optString("name", "Medicamento"),
                activeSubstance = "",
                description = "",
                maxDailyDose = "",
                barcode = "",
                tags = emptyList(),
                presentations = emptyList(),
                dos = emptyList(),
                donts = emptyList(),
                scheduleEveryDay = data.optBoolean("scheduleEveryDay", true),
                scheduleDays = scheduleDays,
                displayName = data.optString("displayName", "")
            )
        } catch (error: Exception) {
            Log.e(TAG, "Invalid locally cached schedule for slug=$slug", error)
            null
        }
    }

    companion object {
        private const val TAG = "MedicationReminder"
        const val ACTION_REMINDER = "com.example.clarifica.MEDICATION_REMINDER"
        const val EXTRA_SLUG = "medication_slug"
        const val EXTRA_NAME = "medication_name"
        const val EXTRA_DOSE = "medication_dose"
        const val PREFERENCES = "medication_reminders"
    }
}
