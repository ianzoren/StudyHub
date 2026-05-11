package com.example.studyhub.data.model

data class Module(val title: String = "", val content: String = "")

data class Course(
    val id: String = "",
    val title: String = "",
    val imageUrl: String = "",
    val description: String = "",
    val oldPrice: String = "",
    val newPrice: String = "",
    val rating: Float = 0f,
    val students: Int = 0,
    val category: String = "",
    val overview: String = "",
    val learningOutcomes: List<String> = emptyList(),
    val modules: List<Module> = emptyList()
)

data class Category(val name: String = "")
