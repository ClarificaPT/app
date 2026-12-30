package com.example.clarifica.features.health.ui

import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.example.clarifica.features.medications.data.Medication
import com.example.clarifica.features.medications.data.MedicationDoseLog
import com.example.clarifica.features.medications.data.MedicationDoseStatus
import java.io.OutputStream

/** Writes only recorded doses from the selected period. The caller owns the stream. */
internal fun writeHealthReport(
    output: OutputStream,
    logs: List<MedicationDoseLog>,
    medications: List<Medication>,
    start: Long,
    end: Long
) {
    val document = PdfDocument()
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val names = medications.associate { it.slug to it.displayName.ifBlank { it.name } }
    val lines = logs.sortedWith(compareBy<MedicationDoseLog> { it.dateKey }.thenBy { it.doseTime }).map { log ->
        val status = when (log.status) {
            MedicationDoseStatus.TAKEN -> "Tomada"
            MedicationDoseStatus.SKIPPED -> "Não tomada"
            else -> "Outro registo"
        }
        "${log.dateKey}  ${log.doseTime}  •  ${names[log.medicationSlug] ?: log.medicationSlug}  •  $status"
    }.ifEmpty { listOf("Sem registos no período.") }
    paint.textSize = 12f
    val wrappedLines = lines.flatMap { line ->
        buildList {
            var remaining = line
            while (remaining.isNotEmpty()) {
                val count = paint.breakText(remaining, true, 515f, null).coerceAtLeast(1)
                add(remaining.take(count).trimEnd())
                remaining = remaining.drop(count).trimStart()
            }
        }
    }
    try {
        wrappedLines.chunked(28).forEachIndexed { index, pageLines ->
            val page = document.startPage(PdfDocument.PageInfo.Builder(595, 842, index + 1).create())
            val canvas = page.canvas
            paint.color = Color.rgb(0, 91, 61)
            paint.textSize = 21f
            paint.isFakeBoldText = true
            canvas.drawText("Clarifica · Histórico de tomas", 36f, 48f, paint)
            paint.color = Color.DKGRAY
            paint.textSize = 12f
            paint.isFakeBoldText = false
            canvas.drawText("Período: ${healthFormat(start, "dd/MM/yyyy")} a ${healthFormat(end, "dd/MM/yyyy")}", 36f, 72f, paint)
            pageLines.forEachIndexed { row, line ->
                paint.textSize = 12f
                canvas.drawText(line, 36f, 108f + row * 24f, paint)
            }
            canvas.drawText("Página ${index + 1}", 36f, 815f, paint)
            document.finishPage(page)
        }
        document.writeTo(output)
    } finally { document.close() }
}
