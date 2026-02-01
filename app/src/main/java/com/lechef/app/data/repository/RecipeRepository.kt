package com.lechef.app.data.repository

import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.lechef.app.data.model.Recipe
import com.lechef.app.data.model.RecipePreferences
import com.lechef.app.data.remote.Message
import com.lechef.app.data.remote.OpenAIRequest
import com.lechef.app.data.remote.OpenAIService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class RecipeRepository(private val openAIService: OpenAIService) {

    suspend fun generateRecipes(preferences: RecipePreferences): Result<List<Recipe>> {
        return withContext(Dispatchers.IO) {
            try {
                val prompt = buildPrompt(preferences)
                val request = OpenAIRequest(
                    model = "gpt-3.5-turbo",
                    messages = listOf(
                        Message(
                            role = "system",
                            content = "Je bent een creatieve chef-kok AI die unieke, innovatieve recepten genereert op basis van gebruikersvoorkeuren. Antwoord ALTIJD in het NEDERLANDS met geldige JSON met precies 3 recepten. Alle receptnamen, beschrijvingen, ingrediënten en bereidingsstappen moeten in het Nederlands zijn."
                        ),
                        Message(
                            role = "user",
                            content = prompt
                        )
                    ),
                    temperature = 0.9,
                    maxTokens = 2500
                )

                val response = openAIService.generateRecipes(request)
                val content = response.choices.firstOrNull()?.message?.content
                    ?: return@withContext Result.failure(Exception("Geen antwoord van AI ontvangen"))

                val recipes = parseRecipes(content)
                if (recipes.isEmpty()) {
                    return@withContext Result.failure(Exception("Kon geen recepten genereren. Probeer het opnieuw."))
                }
                Result.success(recipes)
            } catch (e: java.net.UnknownHostException) {
                Result.failure(Exception("Geen internetverbinding. Controleer je netwerk."))
            } catch (e: java.net.SocketTimeoutException) {
                Result.failure(Exception("Verzoek duurde te lang. Probeer het opnieuw."))
            } catch (e: retrofit2.HttpException) {
                val errorMsg = when (e.code()) {
                    401 -> "Ongeldige API sleutel"
                    429 -> "Te veel verzoeken. Wacht even."
                    else -> "Server fout: ${e.code()}"
                }
                Result.failure(Exception(errorMsg))
            } catch (e: Exception) {
                Result.failure(Exception("Fout: ${e.message ?: "Onbekende fout"}"))
            }
        }
    }

    private fun buildPrompt(preferences: RecipePreferences): String {
        return buildString {
            appendLine("Genereer 3 UNIEKE en CREATIEVE recepten op basis van deze voorkeuren:")
            appendLine()
            
            if (preferences.ingredients.isNotBlank()) {
                appendLine("Te gebruiken ingrediënten: ${preferences.ingredients}")
            }
            
            if (preferences.dietaryOptions.isNotEmpty()) {
                appendLine("Dieetwensen: ${preferences.dietaryOptions.joinToString(", ")}")
            }
            
            if (preferences.healthOptions.isNotEmpty()) {
                appendLine("Gezondheidsfocus: ${preferences.healthOptions.joinToString(", ")}")
            }
            
            if (preferences.cuisines.isNotEmpty()) {
                appendLine("Keuken invloeden: ${preferences.cuisines.joinToString(", ")}")
            }
            
            if (preferences.tasteProfile.isNotEmpty()) {
                appendLine("Smaakvoorkeuren: ${preferences.tasteProfile.joinToString(", ")}")
            }
            
            preferences.mealType?.let {
                appendLine("Type maaltijd: $it")
            }
            
            preferences.cookingTime?.let {
                appendLine("Kooktijd: $it")
            }
            
            appendLine()
            appendLine("BELANGRIJK: Wees creatief en innovatief! Stel niet alleen bekende gerechten voor. Verzin nieuwe combinaties en technieken.")
            appendLine()
            appendLine("Antwoord met ALLEEN geldige JSON in dit exacte formaat (alles in het Nederlands):")
            appendLine("""
                {
                  "recipes": [
                    {
                      "name": "Creatieve Receptnaam",
                      "description": "Korte verleidelijke beschrijving",
                      "ingredients": ["ingrediënt 1", "ingrediënt 2", "..."],
                      "instructions": ["stap 1", "stap 2", "..."],
                      "prepTime": "XX minuten",
                      "servings": "X personen",
                      "cuisine": "keukentype",
                      "tasteProfile": "dominante smaak"
                    }
                  ]
                }
            """.trimIndent())
        }
    }

    private fun parseRecipes(jsonContent: String): List<Recipe> {
        return try {
            // Clean the response - remove markdown code blocks if present
            val cleanJson = jsonContent
                .replace("```json", "")
                .replace("```", "")
                .trim()
            
            val gson = Gson()
            val response = gson.fromJson(cleanJson, RecipeResponse::class.java)
            
            if (response?.recipes == null) {
                return emptyList()
            }
            
            response.recipes.mapNotNull { recipeDto ->
                try {
                    Recipe(
                        id = UUID.randomUUID().toString(),
                        name = recipeDto.name ?: "Naamloos recept",
                        description = recipeDto.description ?: "",
                        ingredients = recipeDto.ingredients ?: emptyList(),
                        instructions = recipeDto.instructions ?: emptyList(),
                        prepTime = recipeDto.prepTime ?: "Onbekend",
                        servings = recipeDto.servings ?: "Onbekend",
                        cuisine = recipeDto.cuisine,
                        tasteProfile = recipeDto.tasteProfile
                    )
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: JsonSyntaxException) {
            // Fallback: try to extract recipes manually if JSON parsing fails
            emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    private data class RecipeResponse(
        val recipes: List<RecipeDto>
    )

    private data class RecipeDto(
        val name: String?,
        val description: String?,
        val ingredients: List<String>?,
        val instructions: List<String>?,
        val prepTime: String?,
        val servings: String?,
        val cuisine: String?,
        val tasteProfile: String?
    )
}
