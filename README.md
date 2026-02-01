# Le Chef 🍳

Een moderne en visueel aantrekkelijke Android-app die AI-powered recepten genereert op basis van jouw voorkeuren. Gemaakt met Kotlin en Jetpack Compose.

## ✨ Features

- **AI-Receptengeneratie**: Gebruik OpenAI om 3 unieke, creatieve gerechten te genereren
- **Uitgebreide Voorkeuren**: 
  - Ingrediënten
  - Dieetopties (Vegetarisch, Veganistisch, Glutenvrij, etc.)
  - Gezondheidskeuzes (Laag calorieën, Hoog eiwit, etc.)
  - Wereldse keukens (Italiaans, Aziatisch, Mexicaans, etc.)
  - Smaakprofielen (Zoet, Zout, Zuur, Bitter, Umami, Pittig)
  - Maaltijdtype (Ontbijt, Lunch, Diner, Snack, Dessert)
  - Bereidingstijd
- **Gedetailleerde Receptweergave**:
  - Bereidingsinstructies stap voor stap
  - Uitgebreide boodschappenlijst
- **Review Systeem**:
  - Beoordeel gerechten met sterren (1-5)
  - Voeg persoonlijke notities toe
  - Organiseer in persoonlijke mappen
- **Mijn Reviews**: Bekijk al je opgeslagen recepten georganiseerd per map

## 🛠 Tech Stack

- **Kotlin**: Moderne programmeertaal voor Android
- **Jetpack Compose**: Declaratieve UI framework
- **Material Design 3**: Moderne en aantrekkelijke UI componenten
- **MVVM Architecture**: Clean architecture met ViewModels
- **Room Database**: Lokale opslag voor reviews
- **Retrofit**: HTTP client voor OpenAI API calls
- **Kotlin Coroutines**: Asynchrone programmering
- **Navigation Component**: Type-safe navigatie

## 📋 Vereisten

- Android Studio Hedgehog (2023.1.1) of nieuwer
- Android SDK 26 (Android 8.0) of hoger
- OpenAI API Key

## 🚀 Installatie

1. **Clone de repository**:
   ```bash
   cd "/Users/Marvin/Desktop/Le Chef"
   ```

2. **Open het project in Android Studio**

3. **Voeg je OpenAI API key toe**:
   
   Maak een `local.properties` bestand in de root van het project (als deze nog niet bestaat) en voeg toe:
   ```properties
   OPENAI_API_KEY=jouw-openai-api-key-hier
   ```
   
   Je kunt een API key krijgen van [OpenAI Platform](https://platform.openai.com/api-keys)

4. **Sync Gradle** door op "Sync Now" te klikken wanneer Android Studio daarom vraagt

5. **Run de app** op een emulator of fysiek Android-apparaat

## 📱 Gebruik

1. **Home Screen**: 
   - Vul je gewenste ingrediënten in
   - Selecteer dieetvoorkeuren, gezondheidskeuzes, keukens en smaakprofielen
   - Kies het maaltijdtype en bereidingstijd
   - Klik op "Generate Recipes"

2. **Receptenlijst**:
   - Bekijk 3 AI-gegenereerde recepten
   - Klik op een recept voor meer details

3. **Receptdetail**:
   - Bekijk de volledige boodschappenlijst
   - Lees stap-voor-stap bereidingsinstructies
   - Klik op de review-knop na het koken

4. **Review Toevoegen**:
   - Beoordeel het gerecht met sterren
   - Voeg optionele notities toe
   - Sla op in een persoonlijke map

5. **Mijn Reviews**:
   - Bekijk al je opgeslagen recepten
   - Filter op mappen
   - Zie ratings en notities

## 🎨 Design

De app gebruikt een warm en uitnodigend kleurenschema:
- **Primaire kleur**: Chef Orange (#FF6B35)
- **Secundaire kleur**: Chef Green (#4CAF50)
- **Achtergrond**: Chef Cream (#FFF8F0)

Het design is geoptimaliseerd voor gebruiksvriendelijkheid met:
- Grote, duidelijke knoppen
- Aantrekkelijke kaarten met schaduwen
- Soepele navigatie
- Intuïtieve iconen

## 📂 Projectstructuur

```
app/
├── src/main/
│   ├── java/com/lechef/app/
│   │   ├── data/
│   │   │   ├── local/         # Room database
│   │   │   ├── model/         # Data models
│   │   │   ├── remote/        # OpenAI API
│   │   │   └── repository/    # Repositories
│   │   ├── ui/
│   │   │   ├── navigation/    # Navigatie
│   │   │   ├── screens/       # Compose screens
│   │   │   ├── theme/         # App thema
│   │   │   └── viewmodel/     # ViewModels
│   │   ├── MainActivity.kt
│   │   └── LeChefApplication.kt
│   ├── res/                   # Resources
│   └── AndroidManifest.xml
```

## 🔧 Configuration

### OpenAI Settings

De app gebruikt GPT-3.5-turbo met de volgende instellingen:
- **Temperature**: 0.9 (voor maximale creativiteit)
- **Max Tokens**: 2500

Je kunt deze aanpassen in `RecipeRepository.kt`

### Database

Room database slaat lokaal op:
- Receptnaam en beschrijving
- Ingrediënten en instructies (als JSON)
- Rating (1-5 sterren)
- Persoonlijke notities
- Map naam
- Aanmaakdatum

## 🐛 Troubleshooting

**"Please add your OpenAI API key"**:
- Controleer of `local.properties` estate in de projectroot
- Zorg dat `OPENAI_API_KEY=jouw-key` correct is ingevuld
- Sync Gradle opnieuw

**Geen recepten gegenereerd**:
- Controleer je internetverbinding
- Verifieer dat je OpenAI API key geldig is en credits heeft
- Bekijk de Logcat voor foutmeldingen

**Build errors**:
- Zorg dat je Android Studio Hedgehog of nieuwer gebruikt
- Sync Gradle files
- Clean en rebuild project

## 📄 Licentie

Dit project is gemaakt voor persoonlijk gebruik.

## 🙏 Credits

- OpenAI voor de GPT-3.5 API
- Material Design 3 voor UI componenten
- Jetpack Compose voor het moderne UI framework

## 💡 Toekomstige Features

- [ ] Favorieten systeem
- [ ] Deel recepten met vrienden
- [ ] Voedingswaarden informatie
- [ ] Timer functie tijdens koken
- [ ] Foto's toevoegen aan reviews
- [ ] Offline modus met cached recepten
- [ ] Multi-language support

---

**Gemaakt met ❤️ en 🍳 voor liefhebbers van koken en technologie**
