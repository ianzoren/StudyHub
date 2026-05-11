package com.example.studyhub.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyhub.data.model.Course
import com.example.studyhub.data.repository.CourseRepository
import com.example.studyhub.data.repository.FirebaseCourseRepositoryImpl
import com.example.studyhub.data.sampleCourses
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CourseViewModel(
    private val repository: CourseRepository = FirebaseCourseRepositoryImpl()
) : ViewModel() {
    private val _courses = MutableStateFlow<List<Course>>(emptyList())
    val courses: StateFlow<List<Course>> = _courses.asStateFlow()

    init {
        refreshCourses()
    }

    fun refreshCourses() {
        viewModelScope.launch {
            val remoteCourses = repository.getAllCourses()
            if (remoteCourses.isNotEmpty()) {
                _courses.value = remoteCourses
            } else {
                // Fallback to sample data for initial demo
                _courses.value = sampleCourses
            }
        }
    }

    fun enrollInCourse(courseId: String) {
        val auth = FirebaseAuth.getInstance()
        val currentUser = auth.currentUser
        
        if (currentUser != null) {
            val db = FirebaseFirestore.getInstance()
            val course = _courses.value.find { it.id == courseId } ?: return

            val enrollment = hashMapOf(
                "userId" to currentUser.uid,
                "userEmail" to currentUser.email,
                "courseId" to course.id,
                "courseTitle" to course.title,
                "timestamp" to com.google.firebase.Timestamp.now()
            )

            viewModelScope.launch {
                try {
                    // 1. Add enrollment record
                    db.collection("enrollments").add(enrollment)
                    
                    // 2. Increment student count in Firestore
                    db.collection("courses").document(courseId)
                        .update("students", com.google.firebase.firestore.FieldValue.increment(1))
                    
                    // 3. Update local state for immediate UI feedback
                    _courses.update { currentList ->
                        currentList.map { 
                            if (it.id == courseId) it.copy(students = it.students + 1) else it 
                        }
                    }
                } catch (e: Exception) {
                    // Handle error
                }
            }
        }
    }
}
