package com.example.clarifica.features.medications.ui

internal data class MedicationLabelFields(
    val name: String?,
    val form: String?,
    val strength: String?,
    val unit: String?
)

internal data class MedicationLabelOcrLine(val text: String, val height: Int)

internal object MedicationLabelOcrParser {
    private val strengthPattern = Regex("(?i)(\\d+(?:[.,]\\d+)?)\\s*(mg|mcg|µg|μg|ug|g|ml|ui|iu|%)")
    private val formWords = Regex("(?i)\\b(comprimidos?|cápsulas?|capsules?|tablets?|solução|xarope|gotas|uso oral|via oral)\\b")
    private val packagingNoise = Regex(
        "(?i)\\b(lote|validade|expira|fabricante|laboratório|laboratorio|farmacêutica|farmaceutica|" +
            "composição|composicao|conservar|conservação|conservacao|posologia|indicações|indicacoes|" +
            "contraindicações|contraindicacoes|precauções|precaucoes|uso oral|via oral|medicamento|" +
            "registo|registro|folheto|titular|embalagem|receita|informação|informacao|dosagem|" +
            "substância|substancia|ativa|comprimido|comprimidos|cápsula|capsula|crianças|criancas|" +
            "bula|laboratory|expiry|batch|warning)\\b"
    )
    private val datePattern = Regex(".*\\b\\d{2,}[/.-]\\d{2,}\\b.*")

    fun parse(
        text: String,
        recognizedLines: List<MedicationLabelOcrLine> = text.lines().map { MedicationLabelOcrLine(it, 0) }
    ): MedicationLabelFields {
        val strengthMatch = strengthPattern.find(text)
        val unit = strengthMatch?.groupValues?.getOrNull(2)?.lowercase()?.let { rawUnit ->
            when (rawUnit) {
                "µg", "μg", "ug" -> "mcg"
                "ui", "iu" -> "UI"
                "ml" -> "ml"
                "%" -> "%"
                else -> rawUnit
            }
        }

        val largestLineHeight = recognizedLines.maxOfOrNull { it.height.coerceAtLeast(0) } ?: 0
        val candidates = recognizedLines.mapNotNull { recognizedLine ->
            val candidate = strengthPattern.replace(recognizedLine.text, " ")
                .replace(formWords, " ")
                .replace(Regex("[|•·]+"), " ")
                .replace(Regex("\\s+"), " ")
                .trim(' ', '-', '–', ':', '.', ',', '®', '™')
            val letters = candidate.count(Char::isLetter)
            val words = candidate.split(Regex("\\s+")).filter(String::isNotBlank)
            val isPlausible = candidate.length in 4..40 && letters >= 4 && words.size in 1..3 &&
                candidate.none(Char::isDigit) &&
                !packagingNoise.containsMatchIn(candidate) &&
                !datePattern.matches(candidate)

            if (!isPlausible) {
                null
            } else {
                val visualEmphasis = if (largestLineHeight > 0) {
                    recognizedLine.height.coerceAtLeast(0) * 100 / largestLineHeight
                } else {
                    0
                }
                val shortNameBonus = if (words.size <= 2) 24 else 0
                val reasonableLengthBonus = if (candidate.length in 5..24) 16 else 0
                MedicationLabelNameCandidate(
                    text = candidate,
                    score = visualEmphasis * 3 + shortNameBonus + reasonableLengthBonus + letters
                )
            }
        }.sortedByDescending { it.score }

        val bestCandidate = candidates.firstOrNull()
        val name = bestCandidate?.takeIf { best ->
            val secondBest = candidates.getOrNull(1)
            // Ambiguous OCR should leave the name blank instead of guessing.
            secondBest == null || best.score - secondBest.score >= 8
        }?.text

        val normalized = text.lowercase()
        val form = when {
            Regex("\\b(cápsula|cápsulas|capsule|capsules)\\b").containsMatchIn(normalized) -> "Cápsula"
            Regex("\\b(comprimido|comprimidos|tablet|tablets)\\b").containsMatchIn(normalized) -> "Comprimido"
            Regex("\\b(gotas|colírio|colirio)\\b").containsMatchIn(normalized) -> "Gotas"
            Regex("\\b(creme|cream)\\b").containsMatchIn(normalized) -> "Creme"
            Regex("\\b(pomada|ointment|gel)\\b").containsMatchIn(normalized) -> "Tópico"
            Regex("\\b(inalador|inhaler|spray)\\b").containsMatchIn(normalized) -> "Inalador"
            Regex("\\b(injeção|injecao|injetável|injectable|ampola)\\b").containsMatchIn(normalized) -> "Injeção"
            Regex("\\b(líquido|liquido|solução|solucao|xarope|suspensão|suspensao|oral solution)\\b").containsMatchIn(normalized) -> "Líquido"
            Regex("\\b(tópico|topico)\\b").containsMatchIn(normalized) -> "Tópico"
            else -> null
        }

        return MedicationLabelFields(
            name = name,
            form = form,
            strength = strengthMatch?.groupValues?.getOrNull(1)?.replace(',', '.'),
            unit = unit
        )
    }

    private data class MedicationLabelNameCandidate(val text: String, val score: Int)
}
