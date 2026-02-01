package com.lechef.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [RecipeReview::class, SavedRecipeEntity::class], 
    version = 2, 
    exportSchema = false
)
abstract class LeChefDatabase : RoomDatabase() {
    abstract fun recipeReviewDao(): RecipeReviewDao
    abstract fun savedRecipeDao(): SavedRecipeDao

    companion object {
        @Volatile
        private var INSTANCE: LeChefDatabase? = null

        fun getDatabase(context: Context): LeChefDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LeChefDatabase::class.java,
                    "lechef_database"
                )
                .fallbackToDestructiveMigration() // For development
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
