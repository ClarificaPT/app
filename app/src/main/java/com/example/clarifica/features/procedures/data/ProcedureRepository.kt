package com.example.clarifica.features.procedures.data

import com.example.clarifica.core.result.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

interface ProcedureRepository {
    suspend fun getProcedures(category: String? = null, tag: String? = null): Resource<List<Procedure>>
    suspend fun getProcedureBySlug(slug: String): Resource<Procedure?>
}

class ProcedureRepositoryImpl @Inject constructor() : ProcedureRepository {

    private val mockProcedures = listOf(
        Procedure(
            slug = "colonoscopia-total",
            title = "Colonoscopia Total",
            category = "ENDOSCOPY",
            summary = "Exame endoscópico para visualização do intestino grosso e reto com preparação rigorosa.",
            description = "A colonoscopia permite diagnosticar lesões, pólipos e inflamações intestinais com alta precisão.",
            preparationTimeline = listOf(
                PrepStep("5 Dias Antes", "Dieta pobre em fibras", "Evite cereais integrais, legumes com pele, frutos com grainha e sementes."),
                PrepStep("Véspera do Exame", "Dieta líquida clara e Início da Laxante", "Beba caldos coados, chás e água. Tome a solução de limpeza intestinal conforme indicação médica."),
                PrepStep("Dia do Exame", "Jejum absoluto e Acompanhante", "Mantenha jejum total nas 4 horas anteriores. É obrigatório fazer-se acompanhar por um adulto responsável após a sedação."),
                PrepStep("Recuperação", "Regresso gradual à dieta", "Pode retomar a alimentação normal leve após 2 horas da alta, se tolerado.")
            ),
            pros = listOf("Diagnóstico precoce de pólipos e cancro colorretal", "Permite remoção indolor de lesões (polipectomia)", "Elevada segurança com sedação monitorizada"),
            risks = listOf("Desconforto abdominal ligeiro e gases após o exame", "Risco muito baixo de hemorragia ou perfuração intestinal (< 0.1%)"),
            tags = listOf("gastroenterologia", "endoscopia", "prevencao")
        ),
        Procedure(
            slug = "ressonancia-magnetica-cerebral",
            title = "Ressonância Magnética Cerebral",
            category = "IMAGING_EXAM",
            summary = "Exame imagiológico de alta resolução sem radiação ionizante para estudo detalhado do cérebro.",
            description = "Utiliza campo magnético forte e ondas de rádio para gerar imagens transversais do tecido cerebral.",
            preparationTimeline = listOf(
                PrepStep("3 Dias Antes", "Verificação de Metais", "Informe o técnico sobre pacemakers, próteses metálicas, clips cirúrgicos ou claustrofobia."),
                PrepStep("Véspera do Exame", "Retirar objetos metálicos", "Certifique-se de não trazer brincos, colares, relógios ou cartões com banda magnética."),
                PrepStep("Dia do Exame", "Colocação de auscultadores", "O exame emite ruídos intensos; serão fornecidos protetores auriculares. Mantenha-se imóvel durante a captura.")
            ),
            pros = listOf("Ausência total de radiação ionizante", "Excelente definição de estruturas cerebrais e vasos", "Não invasivo e indolor"),
            risks = listOf("Sensação de claustrofobia no interior do equipamento", "Reação alérgica rara ao contraste à base de gadolínio"),
            tags = listOf("neurologia", "imagiologia", "exames")
        ),
        Procedure(
            slug = "analises-sangue-perfil-lipidico",
            title = "Análises ao Sangue: Perfil Lipídico e Glicemia",
            category = "LAB_TEST",
            summary = "Colheita de sangue venoso para avaliação de colesterol total, triglicéridos e glicose em jejum.",
            description = "Exame analítico fundamental para rastreio cardiovascular e metabólico na medicina preventiva.",
            preparationTimeline = listOf(
                PrepStep("Na Véspera", "Jejum de 8 a 12 horas", "Evite refeições ricas em gorduras na noite anterior ao exame."),
                PrepStep("Dia da Colheita", "Manter jejum hídrico leve", "Pode beber pequenos goles de água simples se necessário. Evite esforço físico intenso antes da colheita.")
            ),
            pros = listOf("Rápido, seguro e minimamente invasivo", "Essencial para prevenção de risco cardiovascular", "Resultados disponíveis em 24 a 48 horas"),
            risks = listOf("Pequena dor momentânea na picada", "Ligeiro hematoma no local da punção que desaparece em poucos dias"),
            tags = listOf("patologia-clinica", "analises", "cardiologia")
        )
    )

    override suspend fun getProcedures(category: String?, tag: String?): Resource<List<Procedure>> = withContext(Dispatchers.IO) {
        try {
            val filtered = mockProcedures.filter { proc ->
                val matchesCategory = category.isNullOrBlank() || proc.category.equals(category, ignoreCase = true)
                val matchesTag = tag.isNullOrBlank() || proc.tags.contains(tag)
                matchesCategory && matchesTag
            }
            Resource.Success(filtered)
        } catch (e: Exception) {
            Resource.Error("Erro ao carregar procedimentos.", e)
        }
    }

    override suspend fun getProcedureBySlug(slug: String): Resource<Procedure?> = withContext(Dispatchers.IO) {
        try {
            val procedure = mockProcedures.find { it.slug == slug }
            Resource.Success(procedure)
        } catch (e: Exception) {
            Resource.Error("Erro ao obter procedimento.", e)
        }
    }
}
