package com.example.clarifica.navigation

sealed class Screen(
    val route: String,
    val title: String
) {
    data object Onboarding : Screen(route = "onboarding", title = "Onboarding")
    data object CreatePin : Screen(route = "create_pin/{uid}", title = "Criar PIN") {
        fun createRoute(uid: String) = "create_pin/$uid"
    }
    data object BiometricSetup : Screen(route = "biometric_setup/{uid}/{pin}", title = "Configurar Biometria") {
        fun createRoute(uid: String, pin: String) = "biometric_setup/$uid/$pin"
    }
    data object Home : Screen(route = "home", title = "Início")
    data object Unlock : Screen(route = "unlock", title = "Desbloquear")
    data object Learn : Screen(route = "learn", title = "Aprender")
    data object LearnCollection : Screen(route = "learn_collection/{collectionType}?query={query}", title = "Conteúdos") {
        fun createRoute(collectionType: String, query: String = "") =
            "learn_collection/$collectionType?query=${android.net.Uri.encode(query)}"
    }
    data object Medications : Screen(route = "medications", title = "Medicamentos")
    data object MedicationDoses : Screen(route = "medication_doses", title = "Tomas")
    data object AddMedication : Screen(route = "add_medication", title = "Adicionar medicação")
    data object More : Screen(route = "more", title = "Definições")
    data object ChangePin : Screen(route = "change_pin", title = "Alterar PIN")
    data object HealthStock : Screen(route = "health_stock", title = "Stock de medicação")
    data object HealthDiary : Screen(route = "health_diary", title = "Diário")
    data object Questions : Screen(route = "consultation_questions?context={context}", title = "Perguntas para a consulta") {
        fun createRoute(context: String = "") = "consultation_questions?context=${android.net.Uri.encode(context)}"
    }
    data object HealthTools : Screen(route = "health_tools", title = "A minha saúde")
    data object Notifications : Screen(route = "notifications", title = "Notificações")

    data object CourseDetail : Screen(route = "course_detail/{courseId}", title = "Detalhes do Curso") {
        fun createRoute(courseId: String) = "course_detail/$courseId"
    }

    data object MedicationDetail : Screen(route = "medication_detail/{medicationSlug}", title = "Detalhe do Medicamento") {
        fun createRoute(medicationSlug: String) = "medication_detail/$medicationSlug"
    }

    data object TopicDetail : Screen(route = "topic_detail/{topicSlug}", title = "Detalhe do Tópico") {
        fun createRoute(topicSlug: String) = "topic_detail/$topicSlug"
    }

    data object ArticleDetail : Screen(route = "article_detail/{topicSlug}/{subtopicSlug}", title = "Artigo Clínico") {
        fun createRoute(topicSlug: String, subtopicSlug: String) = "article_detail/$topicSlug/$subtopicSlug"
    }

    data object Procedures : Screen(route = "procedures", title = "Exames e Procedimentos")

    data object ProcedureDetail : Screen(route = "procedure_detail/{procedureSlug}", title = "Detalhe do Procedimento") {
        fun createRoute(slug: String) = "procedure_detail/$slug"
    }

    data object ProcedureInstanceCreate : Screen(route = "procedure_instance_create/{procedureSlug}", title = "Adicionar procedimento") {
        fun createRoute(slug: String) = "procedure_instance_create/$slug"
    }

    data object ProcedureChecklist : Screen(route = "procedure_checklist/{instanceId}", title = "Checklist do Procedimento") {
        fun createRoute(instanceId: String) = "procedure_checklist/$instanceId"
    }

    data object ProcedureChecklists : Screen(route = "procedure_checklists", title = "As minhas checklists")

    data object Achievements : Screen(route = "achievements", title = "Conquistas")
}

val bottomNavScreens = listOf(
    Screen.Home,
    Screen.Learn,
    Screen.Medications,
    Screen.Procedures
)
