package com.lechef.app.data.repository

import com.google.gson.Gson
import com.lechef.app.data.local.SavedRecipeDao
import com.lechef.app.data.local.SavedRecipeEntity
import com.lechef.app.data.model.Recipe
import kotlinx.coroutines.flow.Flow

class SavedRecipeRepository(private val dao: SavedRecipeDao) {
    
    private val gson = Gson()
    
    fun getAllSavedRecipes(): Flow<List<SavedRecipeEntity>> = dao.getAllSavedRecipes()
    
    fun getSavedRecipesByFolder(folderName: String): Flow<List<SavedRecipeEntity>> = 
        dao.getSavedRecipesByFolder(folderName)
    
    fun getAllFolders(): Flow<List<String>> = dao.getAllSavedFolders()
    
    suspend fun saveRecipe(recipe: Recipe, folder: String = "Te Proberen") {
        val entity = SavedRecipeEntity(
            recipeName = recipe.name,
            recipeDescription = recipe.description,
            ingredients = gson.toJson(recipe.ingredients),
            instructions = gson.toJson(recipe.instructions),
            prepTime = recipe.prepTime ?: "Onbekend",
            servings = recipe.servings ?: "Onbekend",
            cuisine = recipe.cuisine ?: "",
            tasteProfile = recipe.tasteProfile ?: "",
            folder = folder
        )
        dao.insertSavedRecipe(entity)
    }
    
    suspend fun deleteSavedRecipe(recipe: SavedRecipeEntity) {
        dao.deleteSavedRecipe(recipe)
    }
    
    suspend fun isRecipeSaved(recipeName: String): Boolean {
        return dao.isRecipeSaved(recipeName)
    }
}
