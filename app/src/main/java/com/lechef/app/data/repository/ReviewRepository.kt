package com.lechef.app.data.repository

import com.lechef.app.data.local.RecipeReview
import com.lechef.app.data.local.RecipeReviewDao
import kotlinx.coroutines.flow.Flow

class ReviewRepository(private val reviewDao: RecipeReviewDao) {

    suspend fun saveReview(review: RecipeReview) {
        reviewDao.insertReview(review)
    }

    fun getAllReviews(): Flow<List<RecipeReview>> {
        return reviewDao.getAllReviews()
    }

    fun getReviewsByFolder(folderName: String): Flow<List<RecipeReview>> {
        return reviewDao.getReviewsByFolder(folderName)
    }

    fun getAllFolders(): Flow<List<String>> {
        return reviewDao.getAllFolders()
    }

    suspend fun deleteReview(review: RecipeReview) {
        reviewDao.deleteReview(review)
    }
}
