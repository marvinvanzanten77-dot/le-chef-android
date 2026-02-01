package com.lechef.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lechef.app.R
import com.lechef.app.data.model.RecipePreferences
import com.lechef.app.ui.theme.ChefOrange

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    preferences: RecipePreferences,
    isLoading: Boolean = false,
    onIngredientsChange: (String) -> Unit,
    onDietaryOptionToggle: (String) -> Unit,
    onHealthOptionToggle: (String) -> Unit,
    onCuisineToggle: (String) -> Unit,
    onTasteToggle: (String) -> Unit,
    onMealTypeChange: (String?) -> Unit,
    onCookingTimeChange: (String?) -> Unit,
    onGenerateClick: () -> Unit,
    onNavigateToReviews: () -> Unit,
    onNavigateToSavedRecipes: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Le Chef",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    ) 
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = onNavigateToSavedRecipes) {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = "Opgeslagen Recepten",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = onNavigateToReviews) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "Mijn Reviews",
                            tint = Color.White
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.home_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = ChefOrange
                )
            }

            // Ingredients Input
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.ShoppingCart,
                                contentDescription = null,
                                tint = ChefOrange,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.ingredients_label),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = preferences.ingredients,
                            onValueChange = onIngredientsChange,
                            placeholder = { Text(stringResource(R.string.ingredients_hint)) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            minLines = 2
                        )
                    }
                }
            }

            // Dietary Preferences
            item {
                OptionSection(
                    title = stringResource(R.string.dietary_preferences),
                    icon = Icons.Default.Favorite,
                    options = listOf(
                        stringResource(R.string.vegetarian),
                        stringResource(R.string.vegan),
                        stringResource(R.string.gluten_free),
                        stringResource(R.string.dairy_free),
                        stringResource(R.string.keto),
                        stringResource(R.string.paleo)
                    ),
                    selectedOptions = preferences.dietaryOptions,
                    onToggle = onDietaryOptionToggle
                )
            }

            // Health Options
            item {
                OptionSection(
                    title = stringResource(R.string.health_options),
                    icon = Icons.Default.FavoriteBorder,
                    options = listOf(
                        stringResource(R.string.low_calorie),
                        stringResource(R.string.high_protein),
                        stringResource(R.string.low_carb),
                        stringResource(R.string.high_fiber)
                    ),
                    selectedOptions = preferences.healthOptions,
                    onToggle = onHealthOptionToggle
                )
            }

            // World Cuisines
            item {
                OptionSection(
                    title = stringResource(R.string.world_cuisines),
                    icon = Icons.Default.Place,
                    options = listOf(
                        stringResource(R.string.italian),
                        stringResource(R.string.asian),
                        stringResource(R.string.mexican),
                        stringResource(R.string.mediterranean),
                        stringResource(R.string.french),
                        stringResource(R.string.indian),
                        stringResource(R.string.japanese),
                        stringResource(R.string.middle_eastern)
                    ),
                    selectedOptions = preferences.cuisines,
                    onToggle = onCuisineToggle
                )
            }

            // Taste Profile
            item {
                OptionSection(
                    title = stringResource(R.string.taste_profile),
                    icon = Icons.Default.Restaurant,
                    options = listOf(
                        stringResource(R.string.sweet),
                        stringResource(R.string.salty),
                        stringResource(R.string.sour),
                        stringResource(R.string.bitter),
                        stringResource(R.string.umami),
                        stringResource(R.string.spicy)
                    ),
                    selectedOptions = preferences.tasteProfile,
                    onToggle = onTasteToggle
                )
            }

            // Meal Type
            item {
                SingleChoiceSection(
                    title = stringResource(R.string.meal_type),
                    icon = Icons.Default.DateRange,
                    options = listOf(
                        stringResource(R.string.breakfast),
                        stringResource(R.string.lunch),
                        stringResource(R.string.dinner),
                        stringResource(R.string.snack),
                        stringResource(R.string.dessert)
                    ),
                    selectedOption = preferences.mealType,
                    onSelect = onMealTypeChange
                )
            }

            // Cooking Time
            item {
                SingleChoiceSection(
                    title = stringResource(R.string.cooking_time),
                    icon = Icons.Default.DateRange,
                    options = listOf(
                        stringResource(R.string.quick_15_min),
                        stringResource(R.string.medium_30_min),
                        stringResource(R.string.long_60_min)
                    ),
                    selectedOption = preferences.cookingTime,
                    onSelect = onCookingTimeChange
                )
            }

            // Generate Button
            item {
                Button(
                    onClick = onGenerateClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White,
                            strokeWidth = 3.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Recepten genereren...",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.generate_recipes),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

@Composable
fun OptionSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    options: List<String>,
    selectedOptions: List<String>,
    onToggle: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = ChefOrange,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                options.forEach { option ->
                    val isSelected = selectedOptions.contains(option)
                    FilterChip(
                        selected = isSelected,
                        onClick = { onToggle(option) },
                        label = { Text(option) },
                        enabled = true,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChefOrange,
                            selectedLabelColor = Color.White
                        ),
                        border = if (isSelected) null else FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = ChefOrange.copy(alpha = 0.5f)
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun SingleChoiceSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    options: List<String>,
    selectedOption: String?,
    onSelect: (String?) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = ChefOrange,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                options.forEach { option ->
                    val isSelected = selectedOption == option
                    FilterChip(
                        selected = isSelected,
                        onClick = { 
                            onSelect(if (isSelected) null else option)
                        },
                        label = { Text(option) },
                        enabled = true,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChefOrange,
                            selectedLabelColor = Color.White
                        ),
                        border = if (isSelected) null else FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = ChefOrange.copy(alpha = 0.5f)
                        )
                    )
                }
            }
        }
    }
}
