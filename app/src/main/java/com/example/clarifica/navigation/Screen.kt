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
}

val bottomNavScreens = listOf(
    Screen.Home,
    Screen.Learn,
    Screen.Medications,
    Screen.More
)
