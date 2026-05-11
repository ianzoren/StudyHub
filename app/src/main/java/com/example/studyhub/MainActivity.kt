package com.example.studyhub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.example.studyhub.navigation.Screen
import com.example.studyhub.navigation.StudyHubNavGraph
import com.example.studyhub.ui.theme.StudyHubTheme
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize Firebase
        try {
            FirebaseApp.initializeApp(this)
        } catch (_: Exception) {
        }
        
        enableEdgeToEdge()
        setContent {
            StudyHubTheme {
                StudyHubApp()
            }
        }
    }
}

@Composable
fun StudyHubApp() {
    val navController = rememberNavController()
    val auth = try {
        FirebaseAuth.getInstance()
    } catch (_: Exception) {
        null
    }

    val startDestination = if (auth?.currentUser != null) {
        Screen.Home.route
    } else {
        Screen.Login.route
    }

    StudyHubNavGraph(
        navController = navController,
        auth = auth,
        startDestination = startDestination
    )
}
