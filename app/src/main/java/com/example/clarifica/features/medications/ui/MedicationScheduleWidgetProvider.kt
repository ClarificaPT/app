package com.example.clarifica.features.medications.ui

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.clarifica.MainActivity
import com.example.clarifica.R
import com.example.clarifica.features.procedures.data.ProcedureChecklistInstance
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MedicationScheduleWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { updateWidget(context, manager, it) }
    }

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, widgetId: Int, newOptions: android.os.Bundle) {
        updateWidget(context, manager, widgetId)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val editor = context.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE).edit()
        appWidgetIds.forEach { editor.remove(it.toString()) }
        editor.apply()
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_SELECT_DAY) {
            super.onReceive(context, intent)
            return
        }
        val widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        val manager = AppWidgetManager.getInstance(context)
        if (widgetId !in manager.getAppWidgetIds(ComponentName(context, javaClass))) return
        val selected = intent.getLongExtra(EXTRA_DAY, 0L)
        if (selected <= 0L) return
        context.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE).edit().putLong(widgetId.toString(), startOfDay(selected)).apply()
        updateWidget(context, manager, widgetId)
    }

    companion object {
        private const val ACTION_SELECT_DAY = "com.example.clarifica.WIDGET_SELECT_DAY"
        private const val EXTRA_DAY = "calendar_day"
        private const val WIDGET_PREFS = "medication_calendar_widget"
        private const val PROCEDURE_DATES = "procedure_dates"
        private val locale = Locale.forLanguageTag("pt-PT")
        private val dayIds = intArrayOf(R.id.calendar_day_0, R.id.calendar_day_1, R.id.calendar_day_2, R.id.calendar_day_3, R.id.calendar_day_4, R.id.calendar_day_5, R.id.calendar_day_6)
        private val weekdayIds = intArrayOf(R.id.calendar_weekday_0, R.id.calendar_weekday_1, R.id.calendar_weekday_2, R.id.calendar_weekday_3, R.id.calendar_weekday_4, R.id.calendar_weekday_5, R.id.calendar_weekday_6)
        private val numberIds = intArrayOf(R.id.calendar_number_0, R.id.calendar_number_1, R.id.calendar_number_2, R.id.calendar_number_3, R.id.calendar_number_4, R.id.calendar_number_5, R.id.calendar_number_6)
        private val dotIds = intArrayOf(R.id.calendar_dot_0, R.id.calendar_dot_1, R.id.calendar_dot_2, R.id.calendar_dot_3, R.id.calendar_dot_4, R.id.calendar_dot_5, R.id.calendar_dot_6)

        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            manager.getAppWidgetIds(ComponentName(context, MedicationScheduleWidgetProvider::class.java)).forEach { updateWidget(context, manager, it) }
        }

        fun syncProcedures(context: Context, procedures: List<ProcedureChecklistInstance>) {
            val dates = JSONArray().apply {
                procedures.asSequence().map { it.procedureDateMillis }.filter { it > 0L }.forEach { put(it) }
            }
            context.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE).edit().putString(PROCEDURE_DATES, dates.toString()).apply()
            refresh(context)
        }

        private fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val today = startOfDay(System.currentTimeMillis())
            val preferences = context.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
            val selected = startOfDay(preferences.getLong(widgetId.toString(), today))
            val weekStart = shiftDay(selected, -((calendarAt(selected).get(Calendar.DAY_OF_WEEK) + 5) % 7))
            val schedules = readSchedules(context)
            val procedureDates = readProcedureDates(preferences.getString(PROCEDURE_DATES, null))
            val views = RemoteViews(context.packageName, R.layout.widget_medication_schedule)
            views.setTextViewText(R.id.calendar_month, format("MMMM yyyy", selected).replaceFirstChar { it.uppercase(locale) })

            dayIds.forEachIndexed { index, dayViewId ->
                val day = shiftDay(weekStart, index)
                val isSelected = day == selected
                val doseCount = dosesOnDay(schedules, day).size
                val procedureCount = procedureDates.count { startOfDay(it) == day }
                val weekdayViewId = weekdayIds[index]
                val numberViewId = numberIds[index]
                val dotViewId = dotIds[index]
                views.setTextViewText(weekdayViewId, format("EEE", day).first().uppercaseChar().toString())
                views.setTextViewText(numberViewId, format("d", day))
                views.setTextColor(weekdayViewId, if (isSelected) 0xFFFFFFFF.toInt() else 0xFF52645D.toInt())
                views.setTextColor(numberViewId, if (isSelected) 0xFFFFFFFF.toInt() else 0xFF12332A.toInt())
                views.setInt(dayViewId, "setBackgroundResource", if (isSelected) R.drawable.widget_calendar_day_selected else android.R.color.transparent)
                val hasEvents = doseCount > 0 || procedureCount > 0
                views.setViewVisibility(dotViewId, if (hasEvents) android.view.View.VISIBLE else android.view.View.INVISIBLE)
                views.setInt(dotViewId, "setBackgroundResource", if (isSelected) R.drawable.widget_calendar_dot_selected else R.drawable.widget_calendar_dot)
                views.setContentDescription(dayViewId, "${format("EEEE, d 'de' MMMM", day)}. $doseCount tomas e $procedureCount procedimentos${if (isSelected) ". Dia selecionado" else ""}")
                views.setOnClickPendingIntent(dayViewId, selectDayIntent(context, widgetId, index, day))
            }
            views.setOnClickPendingIntent(R.id.calendar_previous, selectDayIntent(context, widgetId, 7, shiftDay(selected, -7)))
            views.setOnClickPendingIntent(R.id.calendar_next, selectDayIntent(context, widgetId, 8, shiftDay(selected, 7)))

            val doses = dosesOnDay(schedules, selected)
            val procedures = procedureDates.count { startOfDay(it) == selected }
            val dateLabel = if (selected == today) "Hoje" else format("d 'de' MMMM", selected).replaceFirstChar { it.uppercase(locale) }
            views.setTextViewText(R.id.calendar_summary, dateLabel)
            views.setTextViewText(R.id.calendar_details, "${doses.size} ${if (doses.size == 1) "toma" else "tomas"} · $procedures ${if (procedures == 1) "procedimento" else "procedimentos"}")
            val openApp = PendingIntent.getActivity(context, widgetId, Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_root, openApp)
            manager.updateAppWidget(widgetId, views)
        }

        private fun selectDayIntent(context: Context, widgetId: Int, position: Int, day: Long): PendingIntent {
            val intent = Intent(context, MedicationScheduleWidgetProvider::class.java).apply {
                action = ACTION_SELECT_DAY
                data = android.net.Uri.parse("clarifica-widget://calendar/$widgetId/$position")
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                putExtra(EXTRA_DAY, day)
            }
            return PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }
    }
}

private fun readSchedules(context: Context): List<JSONObject> = context.getSharedPreferences(MedicationReminderScheduler.PREFERENCES, Context.MODE_PRIVATE)
    .all.values.mapNotNull { raw -> (raw as? String)?.let { runCatching { JSONObject(it) }.getOrNull() } }

private fun readProcedureDates(raw: String?): List<Long> = runCatching {
    val values = JSONArray(raw ?: "[]")
    (0 until values.length()).mapNotNull { values.optLong(it).takeIf { time -> time > 0L } }
}.getOrDefault(emptyList())

private fun dosesOnDay(schedules: List<JSONObject>, day: Long): List<Pair<String, String>> {
    val weekday = ((calendarAt(day).get(Calendar.DAY_OF_WEEK) + 5) % 7) + 1
    return schedules.flatMap { medication ->
        val name = medication.optString("displayName").ifBlank { medication.optString("name", "Medicamento") }
        val entries = medication.optJSONArray("scheduleDays") ?: return@flatMap emptyList()
        buildList {
            for (dayIndex in 0 until entries.length()) {
                val dayEntry = entries.optJSONObject(dayIndex) ?: continue
                val requiredWeekday = if (medication.optBoolean("scheduleEveryDay", true)) 0 else weekday
                if (dayEntry.optInt("dayOfWeek", 0) != requiredWeekday) continue
                val doses = dayEntry.optJSONArray("doses") ?: continue
                for (doseIndex in 0 until doses.length()) {
                    val dose = doses.optJSONObject(doseIndex) ?: continue
                    val time = dose.optString("time")
                    if (time.isNotBlank()) add(time to name)
                }
            }
        }
    }.sortedWith(compareBy<Pair<String, String>> { it.first }.thenBy { it.second })
}

private fun calendarAt(time: Long): Calendar = Calendar.getInstance().apply { timeInMillis = time }
private fun startOfDay(time: Long): Long = calendarAt(time).apply {
    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
}.timeInMillis
private fun shiftDay(time: Long, days: Int): Long = calendarAt(time).apply { add(Calendar.DAY_OF_YEAR, days) }.timeInMillis
private fun format(pattern: String, time: Long): String = SimpleDateFormat(pattern, Locale.forLanguageTag("pt-PT")).format(Date(time))
