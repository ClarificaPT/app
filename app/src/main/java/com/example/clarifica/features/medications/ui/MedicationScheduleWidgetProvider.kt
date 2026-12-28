package com.example.clarifica.features.medications.ui

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.res.Configuration
import androidx.core.content.ContextCompat
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import android.os.SystemClock
import android.os.Bundle
import com.example.clarifica.MainActivity
import com.example.clarifica.R
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MedicationScheduleWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { updateWidget(context, manager, it) }
    }

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, widgetId: Int, newOptions: Bundle) {
        updateWidget(context, manager, widgetId, newOptions)
    }

    companion object {
        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, MedicationScheduleWidgetProvider::class.java)
            manager.getAppWidgetIds(component).forEach { updateWidget(context, manager, it) }
        }

        private fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int, options: Bundle = manager.getAppWidgetOptions(widgetId)) {
            val width = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250)
            val height = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110)
            val compact = width in 1..219
            val layout = if (compact) R.layout.widget_medication_schedule_compact else R.layout.widget_medication_schedule
            val doses = findNextDayDoses(context)
            val next = doses.firstOrNull()
            val dark = widgetUsesDarkTheme(context)
            val views = RemoteViews(context.packageName, layout).apply {
                setInt(R.id.widget_root, "setBackgroundResource", if (dark) R.drawable.widget_medication_background_dark else R.drawable.widget_medication_background_light)
                setTextColor(R.id.widget_title, widgetColor(context, dark, WidgetTone.ACCENT))
                setTextColor(R.id.widget_empty, widgetColor(context, dark, WidgetTone.TEXT))
                setViewVisibility(R.id.widget_content, if (next == null) android.view.View.GONE else android.view.View.VISIBLE)
                setViewVisibility(R.id.widget_empty, if (next == null) android.view.View.VISIBLE else android.view.View.GONE)
                if (next != null) {
                    setTextColor(R.id.widget_item_time, widgetColor(context, dark, WidgetTone.ACCENT))
                    setTextColor(R.id.widget_item_medication, widgetColor(context, dark, WidgetTone.TEXT))
                    setTextColor(R.id.widget_item_dose, widgetColor(context, dark, WidgetTone.SECONDARY))
                    setTextColor(R.id.widget_countdown, widgetColor(context, dark, WidgetTone.SECONDARY))
                    setTextViewText(R.id.widget_item_time, next.time)
                    setTextViewText(R.id.widget_item_medication, next.name)
                    setTextViewText(R.id.widget_item_dose, next.dose)
                    val remaining = (next.triggerAtMillis - System.currentTimeMillis()).coerceAtLeast(0L)
                    setChronometerCountDown(R.id.widget_countdown, true)
                    setChronometer(R.id.widget_countdown, SystemClock.elapsedRealtime() + remaining, "Faltam %s", remaining > 0)
                }
                val showMore = !compact && height >= 190 && doses.size > 1
                setViewVisibility(R.id.widget_more, if (showMore) android.view.View.VISIBLE else android.view.View.GONE)
                if (showMore) {
                    setTextColor(R.id.widget_more, widgetColor(context, dark, WidgetTone.SECONDARY))
                    setTextViewText(R.id.widget_more, doses.drop(1).take(2).joinToString("  ·  ") { "${it.time}  ${it.name}" })
                }
                val openApp = PendingIntent.getActivity(
                    context, widgetId,
                    Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.widget_root, openApp)
            }
            manager.updateAppWidget(widgetId, views)
        }
    }
}

private data class WidgetDose(
    val name: String,
    val time: String,
    val dose: String,
    val triggerAtMillis: Long
)

/** Returns upcoming doses on the nearest calendar day that still has a scheduled dose. */
private fun findNextDayDoses(context: Context): List<WidgetDose> {
    val now = System.currentTimeMillis()
    val today = Calendar.getInstance().apply { timeInMillis = now }
    val preferences = context.getSharedPreferences(MedicationReminderScheduler.PREFERENCES, Context.MODE_PRIVATE)
    val cachedSchedules = preferences.all.mapNotNull { (_, raw) ->
        val json = (raw as? String)?.let { runCatching { JSONObject(it) }.getOrNull() } ?: return@mapNotNull null
        val name = json.optString("displayName").ifBlank { json.optString("name", "Medicamento") }
        val schedules = json.optJSONArray("scheduleDays") ?: return@mapNotNull null
        name to schedules
    }

    for (offset in 0..7) {
        val date = (today.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, offset)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val isoDay = ((date.get(Calendar.DAY_OF_WEEK) + 5) % 7) + 1
        val dosesForDay = cachedSchedules.flatMap { (name, schedules) ->
            buildList {
                for (dayIndex in 0 until schedules.length()) {
                    val day = schedules.optJSONObject(dayIndex) ?: continue
                    val dayOfWeek = day.optInt("dayOfWeek", 0)
                    if (dayOfWeek != 0 && dayOfWeek != isoDay) continue
                    val doses = day.optJSONArray("doses") ?: continue
                    for (doseIndex in 0 until doses.length()) {
                        val dose = doses.optJSONObject(doseIndex) ?: continue
                        val time = dose.optString("time")
                        val parts = time.split(":")
                        if (parts.size != 2) continue
                        val hour = parts[0].toIntOrNull() ?: continue
                        val minute = parts[1].toIntOrNull() ?: continue
                        val trigger = (date.clone() as Calendar).apply {
                            set(Calendar.HOUR_OF_DAY, hour)
                            set(Calendar.MINUTE, minute)
                        }.timeInMillis
                        if (trigger <= now) continue
                        add(
                            WidgetDose(
                                name = name,
                                time = time,
                                dose = "${dose.optString("amount", "1")} ${dose.optString("unit", "dose")} · ${widgetDayLabel(offset, date.timeInMillis)}",
                                triggerAtMillis = trigger
                            )
                        )
                    }
                }
            }
        }.sortedWith(compareBy<WidgetDose> { it.triggerAtMillis }.thenBy { it.name })
        if (dosesForDay.isNotEmpty()) return dosesForDay
    }
    return emptyList()
}

private fun widgetDayLabel(offset: Int, dayMillis: Long): String = when (offset) {
    0 -> "Hoje"
    1 -> "Amanhã"
    else -> SimpleDateFormat("EEEE", Locale("pt", "PT")).format(Date(dayMillis))
        .replaceFirstChar { it.uppercase(Locale("pt", "PT")) }
}

private enum class WidgetTone { TEXT, SECONDARY, ACCENT }

private fun widgetUsesDarkTheme(context: Context): Boolean {
    val systemDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
    return context.getSharedPreferences("clarifica_settings", Context.MODE_PRIVATE)
        .getBoolean("is_dark_theme", systemDark)
}

private fun widgetColor(context: Context, dark: Boolean, tone: WidgetTone): Int {
    val resource = when (tone) {
        WidgetTone.TEXT -> if (dark) R.color.widget_dark_text else R.color.widget_light_text
        WidgetTone.SECONDARY -> if (dark) R.color.widget_dark_secondary else R.color.widget_light_secondary
        WidgetTone.ACCENT -> if (dark) R.color.widget_dark_accent else R.color.widget_light_accent
    }
    return ContextCompat.getColor(context, resource)
}
