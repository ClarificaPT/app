package com.example.clarifica.features.notifications.ui

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class InboxNotification(
    val id: String,
    val title: String,
    val body: String,
    val timestamp: Long,
    val read: Boolean = false
)

object NotificationInbox {
    private const val PREFS = "clarifica_notification_inbox"
    private const val KEY = "entries"
    private val _entries = MutableStateFlow<List<InboxNotification>>(emptyList())
    val entries = _entries.asStateFlow()

    fun load(context: Context) {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]") ?: "[]"
        _entries.value = runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                array.optJSONObject(index)?.let {
                    InboxNotification(it.optString("id"), it.optString("title"), it.optString("body"), it.optLong("time"), it.optBoolean("read"))
                }
            }
        }.getOrDefault(emptyList())
    }

    fun add(context: Context, notification: InboxNotification) {
        load(context)
        persist(context, (listOf(notification) + _entries.value.filterNot { it.id == notification.id }).take(100))
    }

    fun markAllRead(context: Context) {
        persist(context, _entries.value.map { it.copy(read = true) })
    }

    private fun persist(context: Context, entries: List<InboxNotification>) {
        val array = JSONArray()
        entries.forEach {
            array.put(JSONObject().put("id", it.id).put("title", it.title).put("body", it.body)
                .put("time", it.timestamp).put("read", it.read))
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, array.toString()).apply()
        _entries.value = entries
    }
}
