package com.lechef.app.data.model

data class Recipe(
    val id: String,
    val name: String,
    val description: String,
    val ingredients: List<String>,
    val instructions: List<String>,
    val prepTime: String,
    val servings: String,
    val cuisine: String?,
    val tasteProfile: String?
)
