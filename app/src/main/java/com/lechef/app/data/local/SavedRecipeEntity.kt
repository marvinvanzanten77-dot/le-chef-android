package com.lechef.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_recipes")
data class SavedRecipeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val recipeName: String,
    val recipeDescription: String,
    val ingredients: String, // JSON string
    val instructions: String, // JSON string
    val prepTime: String,
    val servings: String,
    val cuisine: String,
    val tasteProfile: String,
    val savedAt: Long = System.currentTimeMillis(),
    val folder: String = "Te Proberen" // Default folder
)
