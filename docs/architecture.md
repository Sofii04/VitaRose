# Arquitectura de VitaRosé

VitaRosé utiliza MVVM y Repository Pattern para separar la presentación, el manejo de estado y el acceso a datos. El siguiente diagrama resume la arquitectura implementada y sus tres flujos principales: contenido remoto, favoritos y preferencias.

```mermaid
flowchart TD
    subgraph UI[Jetpack Compose UI]
        Home[HomeScreen]
        Detail[DetailScreen]
        Favorites[FavoritesScreen]
        Settings[SettingsScreen]
        Theme[VitaRoseTheme]
        Coil[Coil<br/>presentación de imageUrl]
    end

    subgraph VM[ViewModels]
        HomeVM[HomeViewModel]
        FavoritesVM[FavoritesViewModel]
        SettingsVM[SettingsViewModel]
    end

    subgraph REP[Repositories]
        MealRepo[MealRepository]
        CocktailRepo[CocktailRepository]
        FavoritesRepo[FavoritesRepository]
        PreferencesRepo[PreferencesRepository]
    end

    subgraph DS[Data Sources]
        Retrofit[Retrofit]
        MealDB[TheMealDB]
        CocktailDB[TheCocktailDB]
        DAO[FavoriteRecipeDao]
        Room[(Room)]
        DataStore[(DataStore)]
    end

    Home --> HomeVM
    Detail --> HomeVM
    HomeVM -->|RecipeUiModel| MealRepo
    HomeVM -->|RecipeUiModel| CocktailRepo
    MealRepo --> Retrofit
    CocktailRepo --> Retrofit
    Retrofit --> MealDB
    Retrofit --> CocktailDB

    Home --> FavoritesVM
    Detail --> FavoritesVM
    Favorites --> FavoritesVM
    FavoritesVM --> FavoritesRepo
    FavoritesRepo --> DAO
    DAO --> Room

    Settings --> SettingsVM
    SettingsVM --> PreferencesRepo
    PreferencesRepo --> DataStore
    SettingsVM -. darkMode .-> Theme

    Home -. imageUrl .-> Coil
    Detail -. imageUrl .-> Coil
    Favorites -. imageUrl persistida .-> Coil

    Detail --> ActivityResults[Activity Result APIs]
    ActivityResults --> Permission[Permiso CAMERA]
    Permission --> SystemCamera[Cámara del sistema]
```

## Responsabilidad de cada capa

### UI

`HomeScreen`, `DetailScreen`, `FavoritesScreen` y `SettingsScreen` muestran el estado y comunican las acciones del usuario. No acceden directamente a Retrofit, Room ni DataStore. Coil pertenece a presentación: recibe la URL disponible en `RecipeUiModel` y se encarga de mostrar la imagen, pero no actúa como fuente principal de recetas.

La cámara es una integración local de `DetailScreen`. Se maneja mediante Activity Result APIs y el permiso `CAMERA`, por lo que no necesita Repository en la implementación actual.

### ViewModels

`HomeViewModel` administra comidas, cócteles y sus detalles; `FavoritesViewModel` expone y filtra favoritos; `SettingsViewModel` administra las preferencias. Los ViewModels convierten eventos de UI en operaciones y exponen el resultado mediante `StateFlow`.

La UI no accede directamente a datos porque eso mezclaría presentación con detalles de infraestructura. Mantener estas responsabilidades separadas facilita las pruebas, evita acoplamiento y conserva el estado fuera de las recomposiciones de Compose.

### Repositories

`MealRepository`, `CocktailRepository`, `FavoritesRepository` y `PreferencesRepository` proporcionan una interfaz clara entre los ViewModels y las fuentes de datos. Esta capa desacopla la lógica de presentación de Retrofit, los DAO de Room y DataStore, y entrega modelos utilizables por la aplicación, como `RecipeUiModel`.

### Data Sources

- **Retrofit** ejecuta las consultas HTTP tipadas hacia TheMealDB y TheCocktailDB y transforma el JSON con Gson mediante DTOs.
- **FavoriteRecipeDao y Room** almacenan recetas favoritas como datos estructurados y persistentes.
- **DataStore** almacena preferencias pequeñas: modo oscuro, sección inicial y última sección utilizada.

Room y DataStore cumplen responsabilidades diferentes: Room administra una colección consultable de entidades, mientras DataStore conserva pares clave-valor de configuración del usuario.

## Reactividad

Room y DataStore exponen datos mediante `Flow`. Los ViewModels los convierten o presentan como `StateFlow`, y Compose observa esos estados para actualizar la pantalla automáticamente. Así, guardar un favorito o cambiar el modo oscuro se refleja en la interfaz sin recargas manuales.

Las solicitudes remotas se ejecutan con corrutinas y se representan mediante estados `Loading`, `Success` y `Error`, evitando bloquear el hilo principal y permitiendo mostrar información clara durante cada etapa.
