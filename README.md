# PokéTrainer

Aplicación Android nativa (Kotlin + Jetpack Compose + Material 3) que consume la API REST de
Entrenadores Pokémon (Laravel + Sanctum).

**Stack:** Kotlin · Jetpack Compose · Material 3 · Navigation 3 · MVVM · ViewModel · Retrofit · UiState · StateFlow · DataStore · Coil

## Dónde cambiar la URL del servidor

La URL base se declara **una sola vez** en `app/build.gradle.kts` como `BuildConfig.BASE_URL`:

```kotlin
buildTypes {
    debug {
        buildConfigField("String", "BASE_URL", "\"https://pokeapi.uttics.com/api/\"")
        // Laravel local en el emulador:
        // buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:8000/api/\"")
    }
    release {
        buildConfigField("String", "BASE_URL", "\"https://pokeapi.uttics.com/api/\"")
    }
}
```

- La URL debe terminar en `/api/` (con la diagonal final).
- `data/remote/NetworkModule.kt` lee `BuildConfig.BASE_URL`; no se modifica.
- `res/xml/network_security_config.xml` solo permite HTTP para las IP locales de desarrollo (10.0.2.2, 192.168.X.X).

## Arquitectura

```
com.example.poketrainer
├── PokeTrainerApp.kt / MainActivity.kt
├── di/AppContainer.kt               // inyección manual
├── data/
│   ├── ApiResult.kt                 // Success / Error tipado
│   ├── local/TokenManager.kt        // DataStore (token + id del entrenador)
│   ├── remote/                      // Retrofit, AuthInterceptor, DTOs
│   └── repository/                  // Auth, Trainer, Pokemon (changes: SharedFlow)
└── ui/
    ├── UiState.kt, Formatters.kt
    ├── navigation/                  // Navigation 3: AppKeys, Navigator, TopLevelDestination, PokeTrainerNavigation
    ├── components/                  // PokemonCard, TypeChip, LevelBadge, TrainerCard, ConfirmDialog...
    ├── theme/                       // Color, Type, Shape, Theme (claro/oscuro, semilla #C62828)
    └── screens/                     // splash, auth, pokemon, trainers, profile
```

- Los JSON en snake_case se mapean con `FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES` de Gson (sin anotaciones).
- Un 401 en cualquier ruta protegida borra el token y `PokeTrainerNavigation` regresa a Login.
- Las pantallas reciben lambdas; solo `PokeTrainerNavigation` toca el back stack (a través del `Navigator`).

## Pantallas

Splash · Iniciar sesión · Registro · Mi equipo · Capturar Pokémon · Detalle de Pokémon · Editar Pokémon ·
Entrenadores · Detalle de entrenador · Mi perfil.

> Agrega aquí las capturas de las 10 pantallas.
