package com.lechef.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lechef.app.data.local.RecipeReview
import com.lechef.app.data.repository.ReviewRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ReviewViewModel(private val repository: ReviewRepository) : ViewModel() {

    val allReviews: StateFlow<List<RecipeReview>> = repository.getAllReviews()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allFolders: StateFlow<List<String>> = repository.getAllFolders()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun saveReview(review: RecipeReview) {
        viewModelScope.launch {
            repository.saveReview(review)
        }
    }

    fun deleteReview(review: RecipeReview) {
        viewModelScope.launch {
            repository.deleteReview(review)
        }
    }

    fun getReviewsByFolder(folderName: String): StateFlow<List<RecipeReview>> {
        return repository.getReviewsByFolder(folderName)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }
}
