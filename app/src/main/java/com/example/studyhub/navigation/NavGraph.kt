package com.example.studyhub.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.studyhub.ui.CourseViewModel
import com.example.studyhub.ui.auth.LoginScreen
import com.example.studyhub.ui.auth.SignUpScreen
import com.example.studyhub.ui.detail.CourseDetailScreen
import com.example.studyhub.ui.detail.LearningOutcomesScreen
import com.example.studyhub.ui.home.HomeScreen
import com.example.studyhub.ui.profile.ProfileScreen
import com.google.firebase.auth.FirebaseAuth

@Composable
fun StudyHubNavGraph(
    navController: NavHostController,
    auth: FirebaseAuth?,
    startDestination: String
) {
    var sessionEmail by remember { mutableStateOf(auth?.currentUser?.email ?: "") }
    val courseViewModel: CourseViewModel = viewModel()

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Login.route) {
            LoginScreen(
                auth = auth,
                onLoginSuccess = { email ->
                    sessionEmail = email
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToSignUp = { navController.navigate(Screen.SignUp.route) }
            )
        }
        composable(Screen.SignUp.route) {
            SignUpScreen(
                auth = auth,
                onSignUpSuccess = { email ->
                    auth?.signOut()
                    sessionEmail = email
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.SignUp.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.SignUp.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Home.route) {
            val displayEmail = sessionEmail.ifBlank { "DemoUser@studyhub.com" }
            val courses by courseViewModel.courses.collectAsState()
            
            HomeScreen(
                userEmail = displayEmail,
                courses = courses,
                onNavigateToProfile = { navController.navigate(Screen.Profile.route) },
                onViewCourse = { courseId -> navController.navigate(Screen.CourseDetail.createRoute(courseId)) }
            )
        }
        composable(Screen.Profile.route) {
            val displayEmail = sessionEmail.ifBlank { "DemoUser@studyhub.com" }
            ProfileScreen(
                userEmail = displayEmail,
                onLogout = {
                    auth?.signOut()
                    sessionEmail = ""
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.CourseDetail.route,
            arguments = listOf(navArgument("courseId") { type = NavType.StringType })
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getString("courseId") ?: ""
            val courses by courseViewModel.courses.collectAsState()
            val course = courses.find { it.id == courseId } ?: courses[0]

            CourseDetailScreen(
                course = course,
                auth = auth,
                onBack = { navController.popBackStack() },
                onEnrolled = {
                    courseViewModel.enrollInCourse(courseId)
                    navController.navigate(Screen.LearningOutcomes.createRoute(courseId))
                }
            )
        }
        composable(
            route = Screen.LearningOutcomes.route,
            arguments = listOf(navArgument("courseId") { type = NavType.StringType })
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getString("courseId") ?: ""
            val courses by courseViewModel.courses.collectAsState()
            val course = courses.find { it.id == courseId } ?: courses[0]
            
            LearningOutcomesScreen(course = course, onBack = { navController.popBackStack() })
        }
    }
}
