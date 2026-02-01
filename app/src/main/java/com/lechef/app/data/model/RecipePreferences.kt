package com.lechef.app.data.model

data class RecipePreferences(
    val ingredients: String = "",
    val dietaryOptions: List<String> = emptyList(),
    val healthOptions: List<String> = emptyList(),
    val cuisines: List<String> = emptyList(),
    val tasteProfile: List<String> = emptyList(),
    val mealType: String? = null,
    val cookingTime: String? = null
)
