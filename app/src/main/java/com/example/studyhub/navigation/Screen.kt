package com.example.studyhub.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object SignUp : Screen("sign_up")
    data object Home : Screen("home")
    data object Profile : Screen("profile")
    data object CourseDetail : Screen("course_detail/{courseId}") {
        fun createRoute(courseId: String) = "course_detail/$courseId"
    }
    data object LearningOutcomes : Screen("learning_outcomes/{courseId}") {
        fun createRoute(courseId: String) = "learning_outcomes/$courseId"
    }
}
