package com.example.studyhub.ui.detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studyhub.data.model.Course
import com.example.studyhub.ui.theme.StudyHubBlue
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseDetailScreen(course: Course, auth: FirebaseAuth?, onBack: () -> Unit, onEnrolled: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Course Information") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            AsyncImage(
                model = course.imageUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(24.dp))

            Text(text = course.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = StudyHubBlue)
            Text(text = "Category: ${course.category} | Course ID: ${course.id}", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
            
            // Dynamic Student Count from ViewModel/Firebase
            Text(text = "${course.students} Students Enrolled", style = MaterialTheme.typography.labelSmall, color = StudyHubBlue, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(24.dp))

            Text(text = "Course Overview", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = course.overview, style = MaterialTheme.typography.bodyLarge, color = Color.DarkGray)

            Spacer(modifier = Modifier.height(24.dp))

            Text(text = "Description", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = course.description, style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray)

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onEnrolled,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StudyHubBlue),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Enroll Now", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
