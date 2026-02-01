package com.lechef.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lechef.app.data.model.Recipe
import com.lechef.app.data.model.RecipePreferences
import com.lechef.app.data.repository.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class RecipeUiState {
    object Idle : RecipeUiState()
    object Loading : RecipeUiState()
    data class Success(val recipes: List<Recipe>) : RecipeUiState()
    data class Error(val message: String) : RecipeUiState()
}

class RecipeViewModel(private val repository: RecipeRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<RecipeUiState>(RecipeUiState.Idle)
    val uiState: StateFlow<RecipeUiState> = _uiState.asStateFlow()

    private val _preferences = MutableStateFlow(RecipePreferences())
    val preferences: StateFlow<RecipePreferences> = _preferences.asStateFlow()

    fun updateIngredients(ingredients: String) {
        _preferences.value = _preferences.value.copy(ingredients = ingredients)
    }

    fun toggleDietaryOption(option: String) {
        val current = _preferences.value.dietaryOptions.toMutableList()
        if (current.contains(option)) {
            current.remove(option)
        } else {
            current.add(option)
        }
        _preferences.value = _preferences.value.copy(dietaryOptions = current)
    }

    fun toggleHealthOption(option: String) {
        val current = _preferences.value.healthOptions.toMutableList()
        if (current.contains(option)) {
            current.remove(option)
        } else {
            current.add(option)
        }
        _preferences.value = _preferences.value.copy(healthOptions = current)
    }

    fun toggleCuisine(cuisine: String) {
        val current = _preferences.value.cuisines.toMutableList()
        if (current.contains(cuisine)) {
            current.remove(cuisine)
        } else {
            current.add(cuisine)
        }
        _preferences.value = _preferences.value.copy(cuisines = current)
    }

    fun toggleTasteProfile(taste: String) {
        val current = _preferences.value.tasteProfile.toMutableList()
        if (current.contains(taste)) {
            current.remove(taste)
        } else {
            current.add(taste)
        }
        _preferences.value = _preferences.value.copy(tasteProfile = current)
    }

    fun setMealType(mealType: String?) {
        _preferences.value = _preferences.value.copy(mealType = mealType)
    }

    fun setCookingTime(time: String?) {
        _preferences.value = _preferences.value.copy(cookingTime = time)
    }

    fun generateRecipes() {
        viewModelScope.launch {
            try {
                _uiState.value = RecipeUiState.Loading
                val result = repository.generateRecipes(_preferences.value)
                _uiState.value = if (result.isSuccess) {
                    val recipes = result.getOrNull() ?: emptyList()
                    if (recipes.isEmpty()) {
                        RecipeUiState.Error("Geen recepten gegenereerd")
                    } else {
                        RecipeUiState.Success(recipes)
                    }
                } else {
                    RecipeUiState.Error(result.exceptionOrNull()?.message ?: "Onbekende fout")
                }
            } catch (e: Exception) {
                _uiState.value = RecipeUiState.Error("Fout bij genereren: ${e.message}")
            }
        }
    }

    fun resetState() {
        _uiState.value = RecipeUiState.Idle
    }
}
