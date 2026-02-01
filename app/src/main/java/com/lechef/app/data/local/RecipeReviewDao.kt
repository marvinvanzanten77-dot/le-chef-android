package com.lechef.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Delete
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeReviewDao {
    @Insert
    suspend fun insertReview(review: RecipeReview)
    
    @Query("SELECT * FROM recipe_reviews ORDER BY createdAt DESC")
    fun getAllReviews(): Flow<List<RecipeReview>>
    
    @Query("SELECT * FROM recipe_reviews WHERE folder = :folderName ORDER BY createdAt DESC")
    fun getReviewsByFolder(folderName: String): Flow<List<RecipeReview>>
    
    @Query("SELECT DISTINCT folder FROM recipe_reviews ORDER BY folder ASC")
    fun getAllFolders(): Flow<List<String>>
    
    @Delete
    suspend fun deleteReview(review: RecipeReview)
}

@Dao
interface SavedRecipeDao {
    @Insert
    suspend fun insertSavedRecipe(recipe: SavedRecipeEntity)
    
    @Query("SELECT * FROM saved_recipes ORDER BY savedAt DESC")
    fun getAllSavedRecipes(): Flow<List<SavedRecipeEntity>>
    
    @Query("SELECT * FROM saved_recipes WHERE folder = :folderName ORDER BY savedAt DESC")
    fun getSavedRecipesByFolder(folderName: String): Flow<List<SavedRecipeEntity>>
    
    @Query("SELECT DISTINCT folder FROM saved_recipes ORDER BY folder ASC")
    fun getAllSavedFolders(): Flow<List<String>>
    
    @Delete
    suspend fun deleteSavedRecipe(recipe: SavedRecipeEntity)
    
    @Query("SELECT EXISTS(SELECT 1 FROM saved_recipes WHERE recipeName = :recipeName LIMIT 1)")
    suspend fun isRecipeSaved(recipeName: String): Boolean
}
