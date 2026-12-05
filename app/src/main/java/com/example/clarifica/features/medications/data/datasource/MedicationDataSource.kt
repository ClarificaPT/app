package com.example.clarifica.features.medications.data.datasource

import android.content.Context
import com.example.clarifica.features.medications.data.Medication
import dagger.hilt.android.qualifiers.ApplicationContext
import io.ktor.client.*
import javax.inject.Inject

interface MedicationDataSource {
    suspend fun getMedications(search: String?, tag: String?): List<Medication>
    suspend fun getMedicationByBarcode(barcode: String): Medication?
    suspend fun getMedicationBySlug(slug: String): Medication?
}

class MedicationDataSourceImpl @Inject constructor(
    private val httpClient: HttpClient,
    @param:ApplicationContext private val context: Context
) : MedicationDataSource {

    private val mockCatalog = listOf(
        Medication(
            slug = "ben-u-ron-paracetamol",
            name = "Ben-u-ron",
            activeSubstance = "Paracetamol",
            description = "Antipirético e analgésico de uso comum para alívio de dores ligeiras a moderadas e febre.",
            maxDailyDose = "4000mg para adultos (máx. 8 comprimidos de 500mg)",
            barcode = "5601145001234",
            tags = listOf("dor-e-febre", "analgesicos"),
            presentations = listOf("Comprimidos 500mg (20 un)", "Xarope Infantil 24mg/ml", "Supositórios 250mg"),
            dos = listOf("Tomar com um copo de água", "Respeitar o intervalo mínimo de 4 a 6 horas entre tomas", "Manter fora do alcance das crianças"),
            donts = listOf("Não exceder a dose máxima diária", "Não tomar em simultâneo com outros medicamentos contendo paracetamol", "Evitar o consumo excessivo de álcool durante o tratamento")
        ),
        Medication(
            slug = "brufen-ibuprofeno",
            name = "Brufen",
            activeSubstance = "Ibuprofeno",
            description = "Anti-inflamatório não esteroide (AINE) indicado para dores musculares, articulares, dentes e febre.",
            maxDailyDose = "1200mg a 2400mg para adultos, repartido por tomas",
            barcode = "5601145005678",
            tags = listOf("dor-e-febre", "anti-inflamatorios"),
            presentations = listOf("Comprimidos revestidos 400mg (20 un)", "Suspensão oral 20mg/ml"),
            dos = listOf("Tomar preferencialmente às refeições para proteger o estômago", "Usar a menor dose eficaz pelo menor tempo necessário"),
            donts = listOf("Não tomar se tiver úlcera gástrica ativa", "Evitar o uso prolongado sem supervisão médica", "Não recomendado em caso de insuficiência renal grave")
        ),
        Medication(
            slug = "clamoxyl-amoxicilina",
            name = "Clamoxyl",
            activeSubstance = "Amoxicilina",
            description = "Antibiótico do grupo das penicilinas indicado para infeções bacterianas respiratórias, ouvido e garganta.",
            maxDailyDose = "Conforme prescrição médica estrita (geralmente 750mg a 3g/dia)",
            barcode = "5601145009012",
            tags = listOf("antibioticos", "infeccoes"),
            presentations = listOf("Cápsulas 500mg (16 un)", "Suspensão oral 250mg/5ml"),
            dos = listOf("Completar todo o ciclo de antibiótico prescrito mesmo que os sintomas desapareçam", "Tomar a horas certas"),
            donts = listOf("Não interromper o tratamento por iniciativa própria", "Nunca reutilizar sobras de antibiótico de tratamentos anteriores")
        )
    )

    override suspend fun getMedications(search: String?, tag: String?): List<Medication> {
        return mockCatalog.filter { med ->
            val matchesSearch = search.isNullOrBlank() ||
                    med.name.contains(search, ignoreCase = true) ||
                    med.activeSubstance.contains(search, ignoreCase = true) ||
                    med.description.contains(search, ignoreCase = true)
            val matchesTag = tag.isNullOrBlank() || med.tags.contains(tag)
            matchesSearch && matchesTag
        }
    }

    override suspend fun getMedicationByBarcode(barcode: String): Medication? {
        return mockCatalog.find { it.barcode == barcode }
    }

    override suspend fun getMedicationBySlug(slug: String): Medication? {
        return mockCatalog.find { it.slug == slug }
    }
}
