package com.example.studyhub.data.repository

import android.util.Log
import com.example.studyhub.data.model.Course
import com.example.studyhub.data.sampleCourses
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

interface CourseRepository {
    suspend fun getAllCourses(): List<Course>
    suspend fun getCourseById(id: String): Course?
}

class LocalCourseRepositoryImpl : CourseRepository {
    override suspend fun getAllCourses(): List<Course> = sampleCourses
    
    override suspend fun getCourseById(id: String): Course? {
        return sampleCourses.find { it.id == id }
    }
}

class FirebaseCourseRepositoryImpl : CourseRepository {
    private val db: FirebaseFirestore? by lazy {
        try {
            FirebaseFirestore.getInstance()
        } catch (e: Throwable) {
            Log.e("FirebaseRepository", "Firestore initialization failed: ${e.message}")
            null
        }
    }

    override suspend fun getAllCourses(): List<Course> {
        val firestore = db ?: return emptyList()
        return try {
            val snapshot = firestore.collection("courses").get().await()
            val courses = snapshot.toObjects(Course::class.java)
            if (courses.isEmpty()) sampleCourses else courses
        } catch (e: Exception) {
            Log.e("FirebaseRepository", "Error fetching courses: ${e.message}")
            sampleCourses
        }
    }

    override suspend fun getCourseById(id: String): Course? {
        val firestore = db ?: return sampleCourses.find { it.id == id }
        return try {
            val doc = firestore.collection("courses").document(id).get().await()
            doc.toObject(Course::class.java) ?: sampleCourses.find { it.id == id }
        } catch (e: Exception) {
            sampleCourses.find { it.id == id }
        }
    }
}
