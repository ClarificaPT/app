package com.example.clarifica.features.medications.ui

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import android.widget.RemoteViewsService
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

    companion object {
        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, MedicationScheduleWidgetProvider::class.java)
            manager.getAppWidgetIds(component).forEach { updateWidget(context, manager, it) }
        }

        private fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_medication_schedule).apply {
                val serviceIntent = Intent(context, MedicationScheduleWidgetService::class.java).apply {
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                    data = android.net.Uri.parse(toUri(Intent.URI_INTENT_SCHEME))
                }
                setRemoteAdapter(R.id.widget_stack, serviceIntent)
                setEmptyView(R.id.widget_stack, R.id.widget_empty)
                val openApp = PendingIntent.getActivity(
                    context,
                    widgetId,
                    Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setPendingIntentTemplate(R.id.widget_stack, openApp)
            }
            manager.updateAppWidget(widgetId, views)
            manager.notifyAppWidgetViewDataChanged(widgetId, R.id.widget_stack)
        }
    }
}

class MedicationScheduleWidgetService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory = MedicationDoseWidgetFactory(applicationContext)
}

private class MedicationDoseWidgetFactory(private val context: Context) : RemoteViewsService.RemoteViewsFactory {
    private var doses: List<WidgetDose> = emptyList()

    override fun onCreate() = Unit
    override fun onDataSetChanged() { doses = findNextDayDoses(context) }
    override fun onDestroy() { doses = emptyList() }
    override fun getCount(): Int = doses.size
    override fun getViewTypeCount(): Int = 1
    override fun getItemId(position: Int): Long = position.toLong()
    override fun hasStableIds(): Boolean = true
    override fun getLoadingView(): RemoteViews? = null

    override fun getViewAt(position: Int): RemoteViews? {
        val selected = doses.getOrNull(position) ?: return null
        return RemoteViews(context.packageName, R.layout.widget_medication_dose_item).apply {
            setTextViewText(R.id.widget_item_time, selected.time)
            setTextViewText(R.id.widget_item_medication, selected.name)
            setTextViewText(R.id.widget_item_dose, selected.dose)
            removeAllViews(R.id.widget_dots)
            doses.indices.forEach { index ->
                val dot = RemoteViews(context.packageName, R.layout.widget_page_dot).apply {
                    setImageViewResource(
                        R.id.widget_page_dot,
                        if (index == position) R.drawable.widget_dot_active else R.drawable.widget_dot_inactive
                    )
                }
                addView(R.id.widget_dots, dot)
            }
            setOnClickFillInIntent(R.id.widget_dose_item, Intent())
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
