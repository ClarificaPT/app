package com.example.clarifica.navigation

sealed class Screen(
    val route: String,
    val title: String
) {
    data object Onboarding : Screen(route = "onboarding", title = "Onboarding")
    data object CreatePin : Screen(route = "create_pin", title = "Criar PIN")
    data object Home : Screen(route = "home", title = "Início")
    data object Learn : Screen(route = "learn", title = "Aprender")
    data object Medications : Screen(route = "medications", title = "Medicamentos")
    data object More : Screen(route = "more", title = "Mais")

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

    data object Achievements : Screen(route = "achievements", title = "Conquistas")
}

val bottomNavScreens = listOf(
    Screen.Home,
    Screen.Learn,
    Screen.Medications,
    Screen.More
)
