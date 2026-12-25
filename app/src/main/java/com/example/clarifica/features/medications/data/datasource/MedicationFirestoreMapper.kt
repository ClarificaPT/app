package com.example.clarifica.features.medications.data.datasource

import com.example.clarifica.features.medications.data.Medication
import com.google.firebase.firestore.DocumentSnapshot

internal fun DocumentSnapshot.toMedication(tagNames: Map<String, String> = emptyMap()): Medication? {
    val data = data ?: return null
    /*
    val isPublished = when (val value = data["isPublished"]) {
        is Boolean -> value
        is String -> value.trim().equals("true", ignoreCase = true)
        else -> false
    }
    if (!isPublished) return null
    */


    val patientInformation = data["patientInformation"] as? Map<*, *> ?: emptyMap<Any, Any>()
    val source = data["source"] as? Map<*, *> ?: emptyMap<Any, Any>()
    val ingredientEntries = when (val value = data["activeIngredients"]) {
        is List<*> -> value.mapNotNull { it as? Map<*, *> }
        is Map<*, *> -> listOf(value)
        else -> emptyList()
    }
    val activeSubstance = ingredientEntries
        .mapNotNull { it.stringValue("name", "activeIngredient", "ingredient") }
        .ifEmpty { listOfNotNull(data.stringValue("activeIngredient", "activeSubstance")) }
        .joinToString(", ")
    val strength = ingredientEntries
        .mapNotNull { entry ->
            val value = entry["strengthValue"]?.toString()?.takeIf(String::isNotBlank)
            val unit = entry.stringValue("strengthUnit", "unit")
            listOfNotNull(value, unit).joinToString(" ").takeIf(String::isNotBlank)
        }
        .joinToString(" + ")
        .ifBlank { data.stringValue("strength").orEmpty() }
    val form = data.stringValue("pharmaceuticalForm", "form").orEmpty()
    val route = data.stringValue("route", "administrationRoute").orEmpty()
    val tagIds = data.stringList("tagIds")
    val tags = tagIds.map { tagNames[it] ?: it }

    val presentations = data.stringList("presentations").ifEmpty {
        val presentation = data["presentation"]
        when (presentation) {
            is String -> listOf(presentation)
            is Map<*, *> -> listOfNotNull(
                presentation.stringValue("name", "description", "packageDescription")
                    ?: listOfNotNull(form, strength).joinToString(" ").takeIf(String::isNotBlank)
            )
            else -> listOfNotNull(listOfNotNull(form, strength).joinToString(" ").takeIf(String::isNotBlank))
        }
    }
    val barcodes = data.stringList("barcodes") + listOfNotNull(data.stringValue("barcode")) +
        ((data["presentations"] as? List<*>).orEmpty().mapNotNull { (it as? Map<*, *>)?.stringValue("barcode", "ean") }) +
        listOfNotNull((data["presentation"] as? Map<*, *>)?.stringValue("barcode", "ean"))

    val howToTake = patientInformation.stringValue("howToTake", "methodOfAdministration")
    val warnings = patientInformation.stringList("warnings", "precautions")
    val interactions = patientInformation.stringList("interactions")

    return Medication(
        slug = data.stringValue("slug") ?: id,
        name = data.stringValue("brandName", "name") ?: "Medicamento",
        activeSubstance = activeSubstance.ifBlank { "Princípio ativo não indicado" },
        description = data.stringValue("summary", "description").orEmpty(),
        maxDailyDose = data.stringValue("generalPosologyInfo", "maxDailyDoseInfo", "posologyInfo").orEmpty(),
        barcode = barcodes.firstOrNull().orEmpty(),
        tags = tags,
        presentations = presentations,
        dos = listOfNotNull(howToTake?.takeIf(String::isNotBlank)),
        donts = warnings,
        strength = strength,
        pharmaceuticalForm = form,
        route = route,
        requiresRx = data["requiresRx"] as? Boolean ?: false,
        foodAndDrink = patientInformation.stringValue("foodAndDrink").orEmpty(),
        missedDose = patientInformation.stringValue("missedDose").orEmpty(),
        interactions = interactions,
        therapeuticClass = data.stringValue("therapeuticClass").orEmpty(),
        tagIds = tagIds,
        barcodes = barcodes.distinct(),
        leafletUrl = source.stringValue("leafletUrl").orEmpty(),
        smpcUrl = source.stringValue("smpcUrl").orEmpty()
    )
}

private fun Map<*, *>.stringValue(vararg keys: String): String? =
    keys.firstNotNullOfOrNull { key -> (this[key] as? String)?.takeIf(String::isNotBlank) }

private fun Map<*, *>.stringList(vararg keys: String): List<String> =
    keys.firstNotNullOfOrNull { key ->
        when (val value = this[key]) {
            is List<*> -> value.mapNotNull { item ->
                when (item) {
                    is String -> item.takeIf(String::isNotBlank)
                    is Map<*, *> -> item.stringValue("name", "text", "label", "value")
                    else -> null
                }
            }
            is String -> listOf(value).takeIf { value.isNotBlank() }
            else -> null
        }
    }.orEmpty()
