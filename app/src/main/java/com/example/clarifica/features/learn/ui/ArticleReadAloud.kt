package com.example.clarifica.features.learn.ui

import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

internal fun ArticleStep.speechText(): String {
    val section = section
    return buildList {
        add(title)
        contentModule?.let { add(it.heading); add(it.body) }
        alerts?.let { addAll(it) }
        checklist?.let { addAll(it) }
        section?.let {
            it.textModule?.let { text -> add(text.markdown) }
            it.alertModule?.let { alert -> add(alert.title); add(alert.message) }
            it.mediaModule?.let { media -> add(media.caption) }
            it.items.forEach { item -> add(item.title); add(item.text); add(item.description) }
            it.quiz?.let { quiz ->
                add(quiz.question)
                addAll(quiz.options)
                quiz.questions.forEach { question ->
                    add(question.question)
                    question.options.forEach { option -> add(option.text) }
                }
            }
        }
    }.filter { it.isNotBlank() }.distinct().joinToString(". ")
        .replace(Regex("[#*_>`]"), " ").trim()
}

@Composable
internal fun ReadAloudButton(text: String, label: String = "Ouvir esta secção", compact: Boolean = false) {
    val context = LocalContext.current.applicationContext
    var initResult by remember { mutableStateOf<Int?>(null) }
    var available by remember { mutableStateOf(false) }
    var speaking by remember { mutableStateOf(false) }
    val engine = remember(context) {
        TextToSpeech(context) { status -> initResult = status }
    }
    DisposableEffect(engine) {
        onDispose { engine.stop(); engine.shutdown() }
    }
    LaunchedEffect(engine, initResult) {
        if (initResult == TextToSpeech.SUCCESS) {
            val result = engine.setLanguage(Locale.forLanguageTag("pt-PT"))
            available = result >= TextToSpeech.LANG_AVAILABLE
        }
    }
    LaunchedEffect(text) { engine.stop(); speaking = false }
    DisposableEffect(engine, available) {
        if (available) {
            val main = Handler(Looper.getMainLooper())
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(id: String?) = Unit
                override fun onDone(id: String?) { if (id?.startsWith("last-") == true) main.post { speaking = false } }
                @Deprecated("Deprecated in Android")
                override fun onError(id: String?) { main.post { speaking = false } }
            })
        }
        onDispose { engine.stop() }
    }
    ColumnForSpeech(
        available = available,
        speaking = speaking,
        initialized = initResult != null,
        label = label,
        compact = compact,
        onClick = {
            if (speaking) { engine.stop(); speaking = false }
            else {
                val chunks = text.chunked(2800)
                speaking = chunks.isNotEmpty()
                chunks.forEachIndexed { index, chunk ->
                    val id = if (index == chunks.lastIndex) "last-$index" else "part-$index"
                    if (engine.speak(chunk, if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD, null, id) == TextToSpeech.ERROR) speaking = false
                }
            }
        }
    )
}

@Composable
private fun ColumnForSpeech(available: Boolean, speaking: Boolean, initialized: Boolean, label: String, compact: Boolean, onClick: () -> Unit) {
    if (compact) {
        TextButton(onClick = onClick, enabled = available) {
            Icon(if (speaking) Icons.Outlined.Stop else Icons.Outlined.VolumeUp, contentDescription = null)
            Text(if (speaking) "Parar" else label)
        }
        return
    }
    androidx.compose.foundation.layout.Column {
        OutlinedButton(onClick = onClick, enabled = available, modifier = Modifier.fillMaxWidth()) {
            Icon(if (speaking) Icons.Outlined.Stop else Icons.Outlined.VolumeUp, null)
            Text(if (speaking) "  Parar leitura" else "  $label")
        }
        if (initialized && !available) Text("Voz em português indisponível neste dispositivo.", style = MaterialTheme.typography.bodySmall)
    }
}
