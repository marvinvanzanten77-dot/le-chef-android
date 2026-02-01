package com.lechef.app.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object RecipeList : Screen("recipe_list")
    object RecipeDetail : Screen("recipe_detail/{recipeId}") {
        fun createRoute(recipeId: String) = "recipe_detail/$recipeId"
    }
    object Review : Screen("review/{recipeId}") {
        fun createRoute(recipeId: String) = "review/$recipeId"
    }
    object MyReviews : Screen("my_reviews")
    object SavedRecipes : Screen("saved_recipes")
    object SavedRecipeDetail : Screen("saved_recipe_detail/{recipeId}") {
        fun createRoute(recipeId: String) = "saved_recipe_detail/$recipeId"
    }
}
