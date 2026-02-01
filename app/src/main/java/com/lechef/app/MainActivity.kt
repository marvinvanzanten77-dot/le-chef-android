package com.lechef.app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.lechef.app.data.local.LeChefDatabase
import com.lechef.app.data.remote.RetrofitClient
import com.lechef.app.data.repository.RecipeRepository
import com.lechef.app.data.repository.ReviewRepository
import com.lechef.app.ui.navigation.Screen
import com.lechef.app.ui.screens.*
import com.lechef.app.ui.theme.LeChefTheme
import com.lechef.app.ui.viewmodel.RecipeUiState
import com.lechef.app.ui.viewmodel.RecipeViewModel
import com.lechef.app.ui.viewmodel.ReviewViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LeChefTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    LeChefApp()
                }
            }
        }
    }
}

@Composable
fun LeChefApp() {
    val context = LocalContext.current
    val navController = rememberNavController()
    
    // Initialize repositories
    val database = remember { LeChefDatabase.getDatabase(context) }
    val reviewRepository = remember { ReviewRepository(database.recipeReviewDao()) }
    val savedRecipeRepository = remember { com.lechef.app.data.repository.SavedRecipeRepository(database.savedRecipeDao()) }
    
    val apiKey = try {
        BuildConfig.OPENAI_API_KEY
    } catch (e: Exception) {
        ""
    }
    val openAIService = remember(apiKey) { 
        try {
            RetrofitClient.createOpenAIService(apiKey)
        } catch (e: Exception) {
            RetrofitClient.createOpenAIService("")
        }
    }
    val recipeRepository = remember(openAIService) { RecipeRepository(openAIService) }
    
    // ViewModels
    val recipeViewModel = remember { 
        RecipeViewModel(recipeRepository)
    }
    val reviewViewModel = remember { 
        ReviewViewModel(reviewRepository)
    }
    
    // Collect states
    val uiState by recipeViewModel.uiState.collectAsState()
    val preferences by recipeViewModel.preferences.collectAsState()
    val allReviews by reviewViewModel.allReviews.collectAsState()
    val allFolders by reviewViewModel.allFolders.collectAsState()
    
    // Store recipes in state for navigation
    var currentRecipes by remember { mutableStateOf<List<com.lechef.app.data.model.Recipe>>(emptyList()) }
    var selectedRecipe by remember { mutableStateOf<com.lechef.app.data.model.Recipe?>(null) }
    
    // Update recipes when state changes
    LaunchedEffect(uiState) {
        try {
            when (val state = uiState) {
                is RecipeUiState.Success -> {
                    currentRecipes = state.recipes
                    navController.navigate(Screen.RecipeList.route)
                }
                is RecipeUiState.Error -> {
                    Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                }
                else -> {}
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Fout: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
    
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                preferences = preferences,
                isLoading = uiState is RecipeUiState.Loading,
                onIngredientsChange = recipeViewModel::updateIngredients,
                onDietaryOptionToggle = recipeViewModel::toggleDietaryOption,
                onHealthOptionToggle = recipeViewModel::toggleHealthOption,
                onCuisineToggle = recipeViewModel::toggleCuisine,
                onTasteToggle = recipeViewModel::toggleTasteProfile,
                onMealTypeChange = recipeViewModel::setMealType,
                onCookingTimeChange = recipeViewModel::setCookingTime,
                onGenerateClick = {
                    try {
                        if (apiKey.isBlank()) {
                            Toast.makeText(
                                context,
                                "Geen API sleutel gevonden. Voeg je OpenAI API key toe aan local.properties",
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            recipeViewModel.generateRecipes()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(
                            context,
                            "Fout bij genereren: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                },
                onNavigateToReviews = {
                    navController.navigate(Screen.MyReviews.route)
                },
                onNavigateToSavedRecipes = {
                    navController.navigate(Screen.SavedRecipes.route)
                }
            )
        }
        
        composable(Screen.RecipeList.route) {
            RecipeListScreen(
                recipes = currentRecipes,
                isLoading = uiState is RecipeUiState.Loading,
                onRecipeClick = { recipe ->
                    selectedRecipe = recipe
                    navController.navigate(Screen.RecipeDetail.createRoute(recipe.id))
                },
                onBackClick = {
                    recipeViewModel.resetState()
                    navController.popBackStack()
                }
            )
        }
        
        composable(
            route = Screen.RecipeDetail.route,
            arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
        ) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getString("recipeId")
            val recipe = currentRecipes.find { it.id == recipeId } ?: selectedRecipe
            
            if (recipe != null) {
                var isSaved by remember { mutableStateOf(false) }
                
                LaunchedEffect(recipe.name) {
                    isSaved = savedRecipeRepository.isRecipeSaved(recipe.name)
                }
                
                RecipeDetailScreen(
                    recipe = recipe,
                    isSaved = isSaved,
                    onBackClick = { navController.popBackStack() },
                    onAddReviewClick = {
                        navController.navigate(Screen.Review.createRoute(recipe.id))
                    },
                    onSaveForLaterClick = {
                        CoroutineScope(Dispatchers.IO).launch {
                            if (isSaved) {
                                // Could implement unsave here
                                withContext(Dispatchers.Main) {
                                    Toast.makeText(context, "Al opgeslagen!", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                savedRecipeRepository.saveRecipe(recipe)
                                withContext(Dispatchers.Main) {
                                    isSaved = true
                                    Toast.makeText(context, "Bewaard voor later!", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    }
                )
            }
        }
        
        composable(
            route = Screen.Review.route,
            arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
        ) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getString("recipeId")
            val recipe = currentRecipes.find { it.id == recipeId } ?: selectedRecipe
            
            if (recipe != null) {
                ReviewScreen(
                    recipe = recipe,
                    onBackClick = { navController.popBackStack() },
                    onSaveReview = { review ->
                        reviewViewModel.saveReview(review)
                        Toast.makeText(context, "Review saved!", Toast.LENGTH_SHORT).show()
                        navController.popBackStack(Screen.Home.route, inclusive = false)
                    }
                )
            }
        }
        
        composable(Screen.MyReviews.route) {
            MyReviewsScreen(
                reviews = allReviews,
                folders = allFolders,
                onBackClick = { navController.popBackStack() },
                onReviewClick = { review ->
                    // Can show review details if needed
                }
            )
        }
        
        composable(Screen.SavedRecipes.route) {
            val savedRecipes by savedRecipeRepository.getAllSavedRecipes().collectAsState(initial = emptyList())
            
            SavedRecipesScreen(
                savedRecipes = savedRecipes,
                onBackClick = { navController.popBackStack() },
                onRecipeClick = { recipe ->
                    navController.navigate(Screen.SavedRecipeDetail.createRoute(recipe.id.toString()))
                }
            )
        }
        
        composable(
            route = Screen.SavedRecipeDetail.route,
            arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
        ) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getString("recipeId")?.toLongOrNull()
            val savedRecipes by savedRecipeRepository.getAllSavedRecipes().collectAsState(initial = emptyList())
            val recipe = savedRecipes.find { it.id == recipeId }
            
            if (recipe != null) {
                SavedRecipeDetailScreen(
                    recipe = recipe,
                    onBackClick = { navController.popBackStack() },
                    onDeleteClick = {
                        CoroutineScope(Dispatchers.IO).launch {
                            savedRecipeRepository.deleteSavedRecipe(recipe)
                            withContext(Dispatchers.Main) {
                                Toast.makeText(context, "Recept verwijderd", Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            }
                        }
                    }
                )
            }
        }
    }
}
