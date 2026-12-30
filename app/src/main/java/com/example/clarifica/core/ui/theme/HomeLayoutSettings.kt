package com.example.clarifica.core.ui.theme

import android.content.Context
import androidx.compose.runtime.*
import androidx.core.content.edit

enum class HomeSectionId(val label: String) {
    CALENDAR("Calendário"), SHORTCUTS("Acesso rápido"), HEALTH("A minha saúde"),
    DOSES("Próximas tomas"), PROCEDURES("Procedimentos"), LEARNING("Continuar a aprender"), ACHIEVEMENTS("Conquistas")
}

class HomeLayoutSettings private constructor(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("clarifica_home_layout", Context.MODE_PRIVATE)
    var order by mutableStateOf(readOrder())
        private set
    var hidden by mutableStateOf(prefs.getStringSet("hidden", emptySet()).orEmpty().toSet())
        private set

    private fun readOrder(): List<HomeSectionId> {
        val saved = prefs.getString("order", "").orEmpty().split(",").mapNotNull { name ->
            HomeSectionId.entries.firstOrNull { it.name == name }
        }
        return (saved + HomeSectionId.entries).distinct()
    }

    private fun persist() = prefs.edit {
        putString("order", order.joinToString(",") { it.name })
        putStringSet("hidden", hidden.toSet())
    }

    fun move(id: HomeSectionId, delta: Int) {
        val list = order.toMutableList()
        val index = list.indexOf(id)
        val target = index + delta
        if (index >= 0 && target in list.indices) {
            list.removeAt(index)
            list.add(target, id)
            order = list
            persist()
        }
    }

    fun setVisible(id: HomeSectionId, visible: Boolean) {
        hidden = if (visible) hidden - id.name else hidden + id.name
        persist()
    }

    fun reset() {
        order = HomeSectionId.entries.toList()
        hidden = emptySet()
        persist()
    }

    companion object {
        private var instance: HomeLayoutSettings? = null
        @Synchronized fun get(context: Context): HomeLayoutSettings =
            instance ?: HomeLayoutSettings(context).also { instance = it }
    }
}
