# Guion de demostración y sustentación de VitaRosé

Este guion organiza una demostración individual de aproximadamente 15 minutos. El texto de **Qué decir** funciona como guía oral: conviene practicar las ideas y expresarlas con naturalidad, sin memorizar cada frase.

## Preparación antes de grabar

- Usar un emulador o dispositivo con conexión estable y cámara disponible.
- Abrir VitaRosé una vez para comprobar que las APIs responden y las imágenes cargan.
- Dejar inicialmente el tema claro, la pestaña Comidas seleccionada y al menos un favorito disponible para contingencias.
- Tener abierto `docs/architecture.md` en una pestaña del editor o navegador.
- Preparar una receta y un cóctel fáciles de encontrar.
- Para demostrar el primer permiso de cámara, limpiar previamente el permiso desde los ajustes del sistema. No borrar los datos si se necesita conservar favoritos.
- Si se va a demostrar persistencia cerrando la app, ensayar antes cuánto tarda el emulador en abrirla nuevamente.
- No mostrar en pantalla el keystore, `keystore.properties`, contraseñas ni datos privados.

## Guion minuto a minuto

### 0:00–1:00 — Introducción

#### Qué mostrar en pantalla

1. Mostrar brevemente el nombre VitaRosé en Home.
2. Hacer un recorrido visual corto por el encabezado, buscador, pestañas y tarjetas.
3. Mantener visible la identidad Soft Pink Luxury.

#### Qué decir

> Hola, soy [tu nombre] y esta es VitaRosé, una aplicación Android académica para explorar recetas de comida y cócteles. Su objetivo es reunir contenido gastronómico real en una experiencia elegante y sencilla. Permite buscar, filtrar por categorías, consultar detalles, guardar favoritos, conservar preferencias y fotografiar una preparación. Está desarrollada en Kotlin con Jetpack Compose y Material 3. Para los datos remotos utiliza Retrofit con TheMealDB y TheCocktailDB; para persistencia usa Room y DataStore; y para las imágenes usa Coil. La identidad visual se llama Soft Pink Luxury y combina tonos rosados, superficies limpias, Sage como secundario y Gold únicamente como acento.

#### Concepto técnico que demuestra

- Objetivo funcional.
- Kotlin, Jetpack Compose y Material 3.
- Integración de datos remotos, persistencia y hardware.
- Design System Soft Pink Luxury.

### 1:00–2:30 — Home y navegación principal

#### Qué mostrar en pantalla

1. Recorrer las tarjetas de la pestaña **Comidas**.
2. Señalar imágenes, nombre, categoría, tipo y corazón.
3. Cambiar a **Cócteles** y regresar a **Comidas**.
4. Usar brevemente la navegación inferior: Inicio, Favoritos y Ajustes.
5. Volver a Inicio.

#### Qué decir

> Home es la pantalla principal y está construida completamente con Compose. La lista es dinámica y las tarjetas reutilizan un mismo componente visual. Las imágenes no tienen tamaños fijos provenientes de la API: Coil las recorta con una proporción coherente para evitar que las tarjetas se deformen. Las pestañas de Comidas y Cócteles conservan estados y categorías independientes, por lo que los resultados de una fuente no se mezclan con la otra. La navegación inferior contiene solo los destinos principales. Detail queda fuera de esa barra y se abre al seleccionar una receta. Todo el contenido principal que vemos aquí viene de APIs reales; no son datos mock.

#### Concepto técnico que demuestra

- Jetpack Compose y componentes reutilizables.
- Navigation Compose.
- Estado independiente por pestaña.
- Coil y `ContentScale.Crop`.

### 2:30–4:20 — Comidas reales con TheMealDB

#### Qué mostrar en pantalla

1. Seleccionar la pestaña **Comidas**.
2. Pulsar una categoría real, por ejemplo Seafood o Vegetarian.
3. Escribir el nombre de una comida y confirmar con la acción Buscar del teclado o el botón correspondiente.
4. Limpiar el texto y volver a una categoría inicial.
5. Si Loading aparece brevemente, señalarlo sin detener la demostración.

#### Qué decir

> Para comidas se utiliza TheMealDB. La acción comienza en HomeScreen, pero la pantalla no llama directamente a Internet. Home comunica el evento a HomeViewModel; el ViewModel usa MealRepository; el Repository llama al servicio Retrofit y Retrofit consulta TheMealDB. La búsqueda usa `search.php`, las categorías `filter.php` y el detalle `lookup.php`.
>
> La respuesta JSON se convierte primero en un DTO. Un DTO representa la forma en que llegan los datos externos y puede contener campos propios de la API. Después, un mapper limpia ingredientes vacíos y transforma ese DTO en `RecipeUiModel`, que es el modelo común utilizado por la presentación. Así Compose no depende de la estructura de TheMealDB. Las llamadas son funciones `suspend` ejecutadas desde `viewModelScope`, por lo que no bloquean el hilo principal. HomeViewModel publica el resultado mediante StateFlow y Compose reacciona al nuevo estado.

#### Concepto técnico que demuestra

- Flujo `HomeScreen → HomeViewModel → MealRepository → Retrofit → TheMealDB`.
- DTO y mapper.
- `RecipeUiModel`.
- Corrutinas, funciones `suspend`, `viewModelScope` y StateFlow.

### 4:20–6:10 — Cócteles reales y estados de UI

#### Qué mostrar en pantalla

1. Cambiar a **Cócteles**.
2. Seleccionar una categoría de cócteles.
3. Buscar un cóctel real y confirmar la búsqueda.
4. Limpiar la búsqueda para recuperar contenido inicial.
5. Explicar el estado vacío con una búsqueda imposible, por ejemplo un texto aleatorio largo.
6. Si se desea demostrar Error, desactivar Internet, cambiar categoría o pulsar reintentar y volver a activarlo inmediatamente después.

#### Qué decir

> Los cócteles siguen el mismo principio, pero mantienen su propio CocktailRepository y CocktailApiService porque TheCocktailDB es una fuente distinta. Ambos servicios comparten Retrofit como tecnología y terminan produciendo `RecipeUiModel`, lo que permite reutilizar las mismas tarjetas y gran parte de la presentación sin mezclar los DTOs de cada API.
>
> HomeViewModel representa cada consulta con tres estados explícitos. Loading indica que la operación está en progreso; Success entrega la lista, que también puede estar vacía; y Error contiene un mensaje amigable. La aplicación nunca muestra excepciones o códigos HTTP al usuario. Sin conexión aparece un mensaje comprensible y se puede reintentar. Además, la búsqueda solo se ejecuta al confirmar, no se hace una petición por cada letra. Si se inicia otra consulta del mismo tipo, el ViewModel cancela el trabajo anterior para reducir el riesgo de que una respuesta antigua reemplace a la más reciente.

#### Concepto técnico que demuestra

- TheCocktailDB y separación de servicios.
- Loading, Success, Error y estado vacío.
- Manejo amigable de errores.
- Búsqueda confirmada y cancelación de solicitudes anteriores.

### 6:10–7:50 — Detail, navegación robusta y Coil

#### Qué mostrar en pantalla

1. Abrir una comida desde Home.
2. Mostrar la imagen grande, categoría, ingredientes e instrucciones.
3. Regresar y abrir un cóctel.
4. Señalar el botón de favorito y el botón de cámara, sin usar aún la cámara.
5. Usar el botón de regreso.

#### Qué decir

> Detail carga el elemento seleccionado mediante una ruta que incluye `RecipeType` y `recipeId`. El tipo indica explícitamente si el origen es comida o cóctel; no se intenta adivinar a partir del número del ID. Esto es importante porque ambas APIs pueden utilizar identificadores numéricos similares. Según el tipo, HomeViewModel consulta MealRepository o CocktailRepository y vuelve a exponer Loading, Success o Error para el detalle.
>
> La imagen se carga desde la URL presente en RecipeUiModel mediante Coil. Mientras carga se muestra un placeholder coherente con el tema y, si falla, un fallback visual. Coil es apropiado porque se integra con Compose y resuelve carga, decodificación y caché propia sin implementar descargas manuales. Debajo se presentan ingredientes e instrucciones ya normalizados por el mapper.

#### Concepto técnico que demuestra

- Navegación `detail/{type}/{id}`.
- Selección explícita de fuente según `RecipeType`.
- Detail Loading, Success y Error.
- Coil, placeholder y fallback.

### 7:50–9:45 — Favoritos persistentes con Room

#### Qué mostrar en pantalla

1. Marcar la receta abierta como favorita.
2. Regresar a Home y observar el corazón actualizado.
3. Abrir **Favoritos** desde la navegación inferior.
4. Probar los filtros Todos, Comidas y Cócteles.
5. Abrir el detalle desde Favoritos.
6. Si el tiempo lo permite, cerrar y reabrir la app para demostrar persistencia.
7. Volver a Favoritos y eliminar un elemento.

#### Qué decir

> Los favoritos se almacenan localmente con Room. El flujo es Compose, FavoritesViewModel, FavoritesRepository, FavoriteRecipeDao y finalmente Room. La Entity representa la fila persistida e incluye nombre, categoría, tipo, URL de imagen, ingredientes e instrucciones. El DAO define consultas e inserciones sin exponer SQL a la interfaz, mientras que el Repository centraliza las operaciones de agregar, consultar o eliminar.
>
> El DAO expone la lista como Flow. Cuando Room cambia, Flow emite una nueva lista; FavoritesViewModel la convierte en StateFlow y Compose se recompone automáticamente. Por eso el corazón y FavoritesScreen cambian sin una recarga manual. El favorito sobrevive al reinicio porque está en una base de datos, no en un `remember` de Compose.
>
> Una comida y un cóctel podrían compartir el mismo ID remoto. Para evitar una colisión, la identidad almacenada combina `RecipeType` con el ID. Room es adecuado aquí porque los favoritos son datos estructurados, persistentes y consultables por tipo.

#### Concepto técnico que demuestra

- Entity, DAO, Repository y Room.
- Persistencia local.
- Flow y StateFlow.
- Identidad compuesta `RecipeType + id`.
- Filtrado de favoritos en el ViewModel.

### 9:45–11:10 — Preferencias con DataStore

#### Qué mostrar en pantalla

1. Abrir **Ajustes**.
2. Activar el modo oscuro y recorrer brevemente la pantalla.
3. Cambiar la sección inicial entre Comidas, Cócteles o Ambos.
4. Activar o desactivar **Recordar última sección**.
5. Volver a Home para enseñar el efecto.
6. Si el tiempo lo permite, reiniciar la app y comprobar que el tema persiste.

#### Qué decir

> SettingsScreen tampoco escribe directamente en almacenamiento. Envía acciones a SettingsViewModel, este utiliza PreferencesRepository y el Repository delega en DataStore. Se guardan cuatro valores: `darkMode`, `defaultSection`, `rememberLastSection` y `lastSection`.
>
> DataStore es más adecuado que Room para estas preferencias porque son valores pequeños de configuración tipo clave-valor. Room, en cambio, se utiliza para una colección estructurada de favoritos. DataStore expone Flow; SettingsViewModel lo convierte en StateFlow y MainActivity observa `darkMode` para aplicar VitaRoseTheme. Por eso el cambio visual es inmediato y también persiste al reiniciar. Si recordar última sección está activo, se restaura la última pestaña; si está desactivado, se usa la sección predeterminada. La opción Ambos comienza de forma documentada en Comidas y permite alternar normalmente.

#### Concepto técnico que demuestra

- `SettingsScreen → SettingsViewModel → PreferencesRepository → DataStore`.
- Diferencia entre Room y DataStore.
- Preferencias reactivas y persistentes.
- Aplicación real de tema claro y oscuro.

### 11:10–12:20 — Cámara y permisos en tiempo de ejecución

#### Qué mostrar en pantalla

1. Abrir Detail.
2. Pulsar **Fotografiar mi preparación**.
3. Conceder el permiso `CAMERA` cuando aparezca.
4. Tomar o simular la foto en la cámara del sistema.
5. Confirmar y mostrar la sección **Mi preparación**.
6. Explicar verbalmente el rechazo; si se ensayó, mostrar el mensaje o acceso a configuración.

#### Qué decir

> La cámara se solicita únicamente cuando el usuario pulsa el botón; la app no pide permiso al iniciar. Detail utiliza Activity Result APIs con dos contratos: uno solicita el permiso y otro, `TakePicturePreview`, abre la cámara estándar y devuelve una miniatura. Si el permiso se rechaza se muestra una explicación; si el sistema ya no recomienda volver a solicitarlo, se ofrece abrir la configuración de la aplicación. También se controla la cancelación o la ausencia de una actividad de cámara para evitar un cierre inesperado.
>
> No se utilizó CameraX porque el requisito es una captura sencilla y no una vista previa personalizada o procesamiento en tiempo real. Activity Result APIs ofrecen menos complejidad y respetan el ciclo de vida. La foto permanece local, no se sube a Internet y, en esta versión, no persiste cuando se cierra el proceso.

#### Concepto técnico que demuestra

- Permisos en tiempo de ejecución.
- Activity Result APIs.
- `TakePicturePreview`.
- Manejo de concedido, rechazado, rechazo permanente, cancelación y error.

### 12:20–13:50 — Arquitectura y diseño

#### Qué mostrar en pantalla

1. Mostrar el Mermaid de `docs/architecture.md`.
2. Recorrer visualmente las cuatro capas de arriba hacia abajo.
3. Señalar los tres caminos: remoto, favoritos y preferencias.
4. Regresar unos segundos a la app en modo oscuro y luego claro, si no consume demasiado tiempo.

#### Qué decir

> Esta es la arquitectura real de VitaRosé. La UI en Compose muestra estado y comunica eventos. Los ViewModels administran estado de presentación y corrutinas. Los Repositories desacoplan esa lógica de las fuentes concretas. Finalmente, Retrofit accede a las APIs, Room guarda favoritos y DataStore conserva preferencias.
>
> La separación evita que una pantalla conozca HTTP, SQL o claves de DataStore. Por ejemplo, si cambiara TheMealDB, la mayor parte del ajuste quedaría en su servicio, DTO, mapper y Repository, sin convertir HomeScreen en una clase dependiente de la API. Flow y StateFlow conectan estas capas de forma reactiva.
>
> A nivel visual se usa Material 3 y componentes reutilizables para tarjetas, chips, búsqueda e imágenes. Soft Pink Luxury mantiene colores y formas consistentes en claro y oscuro. La estructura tipográfica está preparada para Playfair Display y Poppins, pero actualmente utiliza los aliases seguros Serif y SansSerif del sistema; no afirmo que los archivos reales de esas fuentes estén incorporados.

#### Concepto técnico que demuestra

- MVVM y Repository Pattern.
- Bajo acoplamiento y responsabilidades claras.
- Retrofit, Room y DataStore como fuentes diferentes.
- Material 3, design system y reutilización.

### 13:50–15:00 — Cierre técnico y entrega

#### Qué mostrar en pantalla

1. Volver a Home y hacer un recorrido final rápido por Inicio, Favoritos y Ajustes.
2. Mostrar, sin revelar datos privados, que el proyecto tiene README y documentación de arquitectura.
3. Si corresponde a la entrega, mostrar únicamente los nombres del APK y AAB generados.
4. Terminar con Home visible.

#### Qué decir

> En resumen, VitaRosé cumple el flujo completo de una aplicación Android moderna: consume dos APIs reales, transforma DTOs en un modelo común, representa carga, éxito y error, guarda favoritos con Room, persiste preferencias con DataStore, carga imágenes con Coil y utiliza cámara con permisos en tiempo de ejecución. La arquitectura mantiene UI, ViewModel, Repository y fuentes de datos separadas, y las operaciones asíncronas se ejecutan con corrutinas y StateFlow.
>
> El proyecto genera un APK firmado para instalación directa y un AAB firmado para distribución mediante Play Store. También cuenta con README académico y diagrama de arquitectura. Como límites conscientes, la fotografía de preparación es una miniatura temporal y las fuentes Playfair Display y Poppins están preparadas mediante aliases, no integradas como archivos locales. Con esto se cubren datos remotos, persistencia, hardware, diseño, arquitectura y despliegue. Gracias.

#### Concepto técnico que demuestra

- Síntesis de requisitos cumplidos.
- Diferencia entre APK y AAB.
- Transparencia sobre límites de la implementación.
- Preparación técnica para entrega.

## Explicaciones rápidas para la sustentación

### DTO, Entity y RecipeUiModel

```text
DTO             → representa la respuesta de una API
Entity          → representa una fila persistida por Room
RecipeUiModel   → representa lo que necesita la capa de presentación
```

No se usa un DTO directamente en Compose porque la UI quedaría acoplada a nombres y estructuras de una API externa. Los mappers eliminan valores vacíos y convierten las fuentes distintas en un modelo de presentación común.

### Flow y StateFlow

`Flow` representa una secuencia asíncrona que puede emitir nuevos valores. `StateFlow` conserva además un valor actual y es apropiado para representar estado observable de UI.

```text
Room o DataStore cambia
        ↓
Flow emite un nuevo valor
        ↓
ViewModel expone StateFlow
        ↓
Compose observa y se recompone
```

### Corrutinas

Las funciones `suspend` permiten realizar trabajo asíncrono sin bloquear el hilo principal. `viewModelScope.launch` inicia esas operaciones dentro del ciclo de vida del ViewModel; cuando el ViewModel desaparece, su trabajo se cancela. Esto evita `GlobalScope` y reduce fugas o resultados entregados a una pantalla que ya no existe.

### Room frente a DataStore

| Tecnología | Responsabilidad | Uso en VitaRosé |
|---|---|---|
| Room | Datos estructurados, colecciones y consultas | Favoritos de comidas y cócteles |
| DataStore | Preferencias pequeñas clave-valor | Tema, sección inicial y última sección |

### Decisiones técnicas en una frase

- **Jetpack Compose:** permite construir UI declarativa y reactiva con componentes reutilizables.
- **MVVM:** separa presentación y estado para reducir responsabilidades en las pantallas.
- **Repository:** oculta cómo y desde dónde se obtienen o guardan los datos.
- **StateFlow:** ofrece un estado actual observable que Compose puede representar.
- **Retrofit:** define endpoints HTTP tipados y trabaja naturalmente con corrutinas.
- **Room:** aporta persistencia estructurada, DAO y validación de consultas.
- **DataStore:** maneja preferencias pequeñas de forma asíncrona y reactiva.
- **Coil:** carga URLs eficientemente y se integra con Compose.
- **Activity Result APIs:** gestionan permisos y resultados externos respetando el ciclo de vida.

## Preguntas posibles de sustentación

1. **¿Qué es MVVM?**  
   Es un patrón que separa Model, View y ViewModel. En VitaRosé, Compose representa la View, los ViewModels administran el estado y los repositorios/modelos forman el acceso a datos.

2. **¿Qué responsabilidad tiene un Repository?**  
   Centraliza el acceso a una fuente de datos y evita que el ViewModel conozca detalles de Retrofit, DAO o DataStore.

3. **¿Por qué no llamar Retrofit desde Compose?**  
   Porque mezclaría red con presentación, dificultaría pruebas y podría repetir llamadas durante recomposiciones.

4. **¿Qué diferencia hay entre Flow y StateFlow?**  
   Flow emite una secuencia asíncrona; StateFlow representa estado y siempre dispone de un valor actual.

5. **¿Cómo funciona Room?**  
   Define entidades, una base de datos y DAO. Room genera la implementación, valida consultas y convierte cambios en emisiones de Flow.

6. **¿Qué hace un DAO?**  
   Declara las operaciones de acceso a la base de datos, como consultar, insertar, actualizar o eliminar favoritos.

7. **¿Qué ocurre si no hay Internet?**  
   El Repository traduce el fallo y el ViewModel publica Error. La UI muestra un mensaje amigable y permite reintentar; los favoritos ya guardados siguen disponibles en Room.

8. **¿Cómo se manejan los permisos?**  
   Se solicitan con Activity Result APIs solo al pulsar la acción. Se manejan permiso concedido, rechazo, rechazo permanente y acceso a configuración.

9. **¿Por qué se usa DataStore?**  
   Porque las preferencias son valores pequeños y DataStore permite leerlos y actualizarlos de manera asíncrona y reactiva.

10. **¿Qué diferencia hay entre APK y AAB?**  
    El APK se instala directamente; el AAB es un paquete de publicación que Play Store transforma en APK optimizados.

11. **¿Qué pasa si TheMealDB falla?**  
    La excepción no llega a Compose. Se transforma en un estado Error con un texto comprensible y una acción de reintento.

12. **¿Por qué se usa RecipeType en navegación?**  
    Permite seleccionar explícitamente MealRepository o CocktailRepository y evita inferir el origen a partir del ID.

13. **¿Por qué podrían colisionar los IDs de comidas y cócteles?**  
    Son sistemas independientes y ambos pueden asignar el mismo número. VitaRosé combina tipo e ID para la identidad persistida.

14. **¿Cómo se mantiene un favorito después de reiniciar?**  
    Se almacena como `FavoriteRecipeEntity` en Room, dentro de una base de datos local persistente.

15. **¿Qué ocurre cuando cambia el modo oscuro?**  
    DataStore emite la nueva preferencia, SettingsViewModel actualiza su StateFlow y la composición raíz aplica el esquema correspondiente en VitaRoseTheme.

16. **¿Cómo funciona Coil?**  
    Recibe la URL incluida en RecipeUiModel, carga y decodifica la imagen y presenta estados de carga o error dentro de Compose.

17. **¿Qué es un DTO?**  
    Es un objeto que representa el formato de transferencia recibido desde una API, antes de mapearlo al modelo utilizado por la app.

18. **¿Qué es una Entity?**  
    Es una clase que representa la estructura de una tabla de Room y sus columnas persistentes.

19. **¿Para qué sirve viewModelScope?**  
    Ejecuta corrutinas ligadas al ciclo de vida del ViewModel y las cancela cuando este se destruye.

20. **¿Por qué se utilizan corrutinas?**  
    Para ejecutar red y almacenamiento de forma asíncrona sin bloquear el hilo principal ni congelar la interfaz.

21. **¿Por qué no se usa el DTO directamente en Compose?**  
    Para desacoplar la UI de cada API y permitir que comidas y cócteles compartan RecipeUiModel.

22. **¿Cómo se actualiza el corazón de favorito?**  
    Room emite la nueva lista por Flow, FavoritesViewModel actualiza StateFlow y Compose vuelve a representar el estado correspondiente.

23. **¿Por qué Room y DataStore no son intercambiables aquí?**  
    Room resuelve una colección estructurada y consultable; DataStore resuelve pocas preferencias clave-valor.

24. **¿Cuándo se realiza una búsqueda?**  
    Al confirmar mediante la acción Search o el botón, no en cada carácter escrito.

25. **¿Cómo se evita mezclar comidas y cócteles?**  
    Home mantiene estados, consultas y categorías separados, y cada pestaña usa su Repository correspondiente.

26. **¿Qué significa Loading, Success y Error?**  
    Son estados mutuamente claros de una operación: en progreso, completada con datos o fallida con mensaje controlado.

27. **¿Por qué no se utilizó CameraX?**  
    La necesidad era una captura simple. TakePicturePreview reduce complejidad y usa la cámara estándar del sistema.

28. **¿La fotografía se envía a alguna API?**  
    No. Permanece local y temporal; no se sube ni se persiste después de cerrar el proceso.

29. **¿Qué aporta Navigation Compose?**  
    Define destinos y argumentos de navegación de manera coherente con una interfaz Compose.

30. **¿Las fuentes Playfair Display y Poppins están instaladas?**  
    La estructura tipográfica está preparada, pero actualmente usa aliases Serif y SansSerif seguros del sistema; no hay archivos locales de esas fuentes.

## Preguntas difíciles

1. **¿Qué cambiarías para hacer la aplicación más escalable?**  
   Separaría interfaces e implementaciones de repositorios, añadiría casos de uso cuando aparezca lógica de negocio significativa, modularizaría por funciones y aumentaría la cobertura de pruebas. No lo hice ahora porque el alcance académico no justificaba esa complejidad.

2. **¿Cómo implementarías inyección de dependencias?**  
   Podría incorporar Hilt para proveer Retrofit, Room, DataStore y repositorios con alcance de aplicación. VitaRosé usa creación manual porque hay pocas dependencias y es más fácil de explicar.

3. **¿Cómo manejarías caché offline de recetas?**  
   Añadiría entidades separadas para contenido remoto, marcas de actualización y una estrategia Repository que combine Room y Retrofit. Actualmente Room almacena solo favoritos.

4. **¿Cómo probarías los repositories?**  
   Inyectaría servicios o data sources falsos y comprobaría mapeos, resultados vacíos y traducción de excepciones. Para Room usaría una base en memoria en pruebas instrumentadas.

5. **¿Cómo manejarías migraciones de Room?**  
   Aumentaría la versión solo al cambiar el esquema y definiría una `Migration` con el SQL necesario, validando que los datos existentes se conserven. La versión actual es 1 y no necesita migraciones.

6. **¿Por qué no se utilizó Clean Architecture completa?**  
   La aplicación no tiene suficiente lógica de negocio para justificar casos de uso y módulos adicionales. MVVM con Repository mantiene la separación requerida con menos sobrearquitectura.

7. **¿Qué limitaciones tiene TakePicturePreview?**  
   Devuelve una miniatura, no una fotografía de resolución completa, y el estado actual no persiste tras cerrar el proceso. Para alta resolución usaría `TakePicture` con una URI segura.

8. **¿Qué pasa si cambia la estructura JSON de una API?**  
   Podrían fallar o quedar vacíos campos del DTO. La separación DTO–mapper limita el cambio a la capa remota y permite adaptar valores nulos sin modificar Compose.

9. **¿Cómo se evitan race conditions en búsquedas?**  
   HomeViewModel conserva el Job activo por fuente y cancela la solicitud anterior cuando inicia otra. Para búsquedas en cada carácter también podría usarse `debounce` y `flatMapLatest`, pero no es necesario porque se busca al confirmar.

10. **¿Qué mejorarías antes de una publicación comercial?**  
    Añadiría pruebas de ViewModels y repositories, monitoreo de errores respetando privacidad, accesibilidad avanzada, caché offline, fotografías persistentes de alta resolución, políticas de privacidad, fuentes reales y una revisión formal de firma y Play App Signing.

11. **¿Por qué FavoritesRepository usa una transacción al alternar favoritos?**  
    Porque consultar si existe y luego insertar o eliminar forman una sola operación lógica. La transacción evita dejar el cambio a medias ante concurrencia o interrupciones.

12. **¿Por qué el AAB no se instala directamente?**  
    Porque contiene módulos y recursos para múltiples configuraciones. Play Store o bundletool generan a partir de él los APK adecuados para cada dispositivo.

## Lista de control durante la grabación

- [ ] La presentación dura entre 14 y 16 minutos.
- [ ] Se ven comidas y cócteles reales.
- [ ] Se demuestra al menos una búsqueda y una categoría por fuente.
- [ ] Se mencionan Loading, Success y Error aunque Loading sea breve.
- [ ] Se abre Detail usando una comida o un cóctel.
- [ ] Se agrega, consulta y elimina al menos un favorito.
- [ ] Se explica la persistencia de Room.
- [ ] Se modifica una preferencia y se observa su efecto.
- [ ] Se demuestra la cámara o se explica el plan alternativo si el emulador no dispone de ella.
- [ ] Se muestra el diagrama de arquitectura.
- [ ] Se diferencia DTO, Entity y RecipeUiModel.
- [ ] Se diferencia Room de DataStore.
- [ ] Se explican Flow, StateFlow y corrutinas.
- [ ] No se muestran contraseñas, keystore ni archivos de secretos.
- [ ] Se mencionan honestamente las limitaciones de fotografía y tipografía.
