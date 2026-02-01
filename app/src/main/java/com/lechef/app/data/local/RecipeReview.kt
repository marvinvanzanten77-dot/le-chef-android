package com.lechef.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recipe_reviews")
data class RecipeReview(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val recipeName: String,
    val recipeDescription: String,
    val ingredients: String, // JSON string
    val instructions: String, // JSON string
    val rating: Float,
    val notes: String,
    val folder: String,
    val createdAt: Long = System.currentTimeMillis()
)
