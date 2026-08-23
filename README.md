# VitaRosé

VitaRosé es una aplicación Android académica para explorar recetas de comida y cócteles. Combina datos reales de servicios públicos con una identidad visual **Soft Pink Luxury**, pensada para ofrecer una experiencia elegante, delicada, moderna y fácil de explicar durante una sustentación.

La aplicación permite explorar comidas y cócteles, buscar por nombre, filtrar por categorías, consultar ingredientes e instrucciones, guardar favoritos, persistir preferencias, utilizar modo oscuro y fotografiar una preparación desde su pantalla de detalle.

## Funcionalidades

- Recetas de comida reales obtenidas desde TheMealDB.
- Cócteles reales obtenidos desde TheCocktailDB.
- Búsqueda por nombre al confirmar la consulta.
- Filtros por categorías independientes para comidas y cócteles.
- Pantalla de detalle con imagen, categoría, ingredientes e instrucciones.
- Favoritos persistentes para ambos tipos de contenido.
- Filtros de favoritos: Todos, Comidas y Cócteles.
- Preferencias persistentes de apariencia y sección inicial.
- Modo claro y oscuro.
- Captura local de una fotografía mediante el botón **Fotografiar mi preparación**.
- Solicitud y manejo del permiso de cámara en tiempo de ejecución.
- Estados de carga, éxito, lista vacía y error con opción de reintento.

## Tecnologías

- **Kotlin:** lenguaje principal del proyecto.
- **Jetpack Compose:** construcción declarativa de la interfaz.
- **Material 3:** componentes, colores, tipografía y formas del sistema visual.
- **Navigation Compose:** navegación entre Home, Detail, Favorites y Settings.
- **MVVM:** separación entre interfaz, estado y lógica de presentación.
- **Repository Pattern:** mediación entre los ViewModels y las fuentes de datos.
- **Kotlin Coroutines:** ejecución de operaciones asíncronas sin bloquear el hilo principal.
- **StateFlow / Flow:** exposición y observación reactiva de estados y datos persistentes.
- **Retrofit:** consumo de las APIs REST.
- **Gson:** conversión de respuestas JSON a DTOs de Kotlin.
- **Room:** persistencia local de favoritos.
- **DataStore Preferences:** almacenamiento de preferencias de usuario.
- **Coil:** carga de imágenes remotas en Compose con estados de carga y error.
- **Activity Result APIs:** permisos y captura de fotografía mediante contratos modernos de Android.

## APIs externas

### TheMealDB

Proporciona comidas, categorías, imágenes, ingredientes e instrucciones. VitaRosé utiliza los endpoints públicos:

```text
search.php?s=    búsqueda por nombre
filter.php?c=    filtrado por categoría
lookup.php?i=    detalle por identificador
```

Base URL:

```text
https://www.themealdb.com/api/json/v1/1/
```

### TheCocktailDB

Proporciona cócteles, categorías, imágenes, ingredientes, medidas e instrucciones. Se utilizan los mismos tipos de operaciones:

```text
search.php?s=    búsqueda por nombre
filter.php?c=    filtrado por categoría
lookup.php?i=    detalle por identificador
```

Base URL:

```text
https://www.thecocktaildb.com/api/json/v1/1/
```

Ambas integraciones emplean endpoints públicos y no requieren una API key.

## Arquitectura

VitaRosé aplica MVVM y Repository Pattern:

[Consultar el diagrama completo de arquitectura](docs/architecture.md).

```text
Compose UI
    ↓
ViewModel
    ↓
Repository
    ↓
Data Sources
    ├── Retrofit  → datos remotos
    ├── Room      → favoritos
    └── DataStore → preferencias
```

Las pantallas reciben estado y envían eventos. Los ViewModels administran el estado de presentación mediante `StateFlow` y ejecutan operaciones asíncronas con `viewModelScope`. Los repositorios centralizan el acceso a datos y transforman las respuestas en modelos apropiados para la interfaz.

Un ViewModel no accede directamente a Retrofit, los DAO de Room ni DataStore. Esta separación reduce el acoplamiento, facilita las pruebas y permite explicar con claridad la responsabilidad de cada capa.

### Decisiones principales

- **MVVM** mantiene la UI separada de la lógica de presentación y conserva el estado ante recomposiciones.
- **Repository Pattern** oculta los detalles de Retrofit, Room y DataStore a los ViewModels.
- **Retrofit** ofrece una definición clara y tipada de los endpoints HTTP.
- **Room** proporciona una base de datos local validada en compilación y consultas reactivas mediante `Flow`.
- **DataStore** reemplaza preferencias basadas en acceso síncrono por una solución segura y reactiva.
- **Coil** carga y administra imágenes remotas sin implementar descargas o caché manual.
- **Activity Result APIs** manejan permisos y resultados de cámara respetando el ciclo de vida de Android.

## Estructura principal

```text
app/src/main/java/com/example/vitarose/
├── data/
│   ├── local/        Entity, DAO y base de datos Room
│   ├── mapper/       Conversión entre DTOs, entidades y modelos de UI
│   ├── preferences/  DataStore y modelo de preferencias
│   ├── remote/       Retrofit, servicios y DTOs de las APIs
│   └── repository/   Acceso coordinado a las fuentes de datos
├── ui/
│   ├── components/   Componentes reutilizables e imágenes remotas
│   ├── detail/       Detalle y captura de preparación
│   ├── favorites/    Favoritos persistentes
│   ├── home/         Exploración, búsqueda y categorías
│   ├── model/        Modelo común para comidas y cócteles
│   ├── navigation/   Rutas y navegación principal
│   ├── settings/     Preferencias de usuario
│   └── theme/        Colores, tipografía, formas y temas
└── MainActivity.kt   Composición raíz y creación manual de dependencias
```

La creación manual de dependencias mantiene el proyecto académico sencillo y evita incorporar un framework de inyección innecesario.

## Estados reactivos

Las consultas remotas representan sus resultados con estados explícitos:

- **Loading:** la solicitud está en progreso.
- **Success:** existen datos disponibles para presentar.
- **Error:** ocurrió un problema y se muestra un mensaje comprensible con opción de reintento.

También se contempla el estado vacío cuando una búsqueda no devuelve resultados. Los ViewModels exponen estos valores mediante `StateFlow`; Compose los observa y recompone únicamente la parte necesaria cuando cambia el estado.

## Persistencia

### Room

Room almacena los favoritos de comidas y cócteles. La Entity conserva el contenido necesario para mostrarlos sin volver a consultar las APIs, incluida la URL de imagen. El DAO expone la lista mediante `Flow`, por lo que agregar o eliminar un favorito actualiza la interfaz automáticamente.

La identidad persistida combina el tipo y el identificador remoto, evitando colisiones si una comida y un cóctel comparten el mismo número de ID.

### DataStore

DataStore guarda estas preferencias:

- `darkMode`: activa el tema oscuro.
- `defaultSection`: define la sección inicial (`MEALS`, `COCKTAILS` o `BOTH`).
- `rememberLastSection`: indica si debe restaurarse la última pestaña utilizada.
- `lastSection`: conserva esa última selección.

Las preferencias se exponen como `Flow`, permitiendo que el tema y las pantallas reaccionen a los cambios y que los valores sobrevivan al reinicio de la aplicación.

## Cámara y permisos

El botón **Fotografiar mi preparación**, disponible en Detail, solicita el permiso `CAMERA` únicamente cuando el usuario decide usarlo. La aplicación diferencia entre permiso concedido, rechazo con posibilidad de volver a solicitarlo y rechazo permanente con acceso a la configuración de la aplicación.

La captura utiliza `ActivityResultContracts.TakePicturePreview`, recibe una miniatura y la presenta en la sección **Mi preparación**. La imagen permanece local, no se sube a ningún servidor y no se conserva después de cerrar el proceso de la aplicación.

## Diseño Soft Pink Luxury

La identidad visual utiliza tonos rosados como base, superficies limpias y ampliamente redondeadas, Sage como color secundario y Gold únicamente como acento. El modo oscuro conserva la identidad rosada mediante colores definidos en los esquemas de Material 3, evitando fondos claros hardcodeados.

La estructura tipográfica está preparada con los nombres **Playfair Display** para marca y títulos, y **Poppins** para textos y elementos funcionales. Actualmente el proyecto usa los aliases seguros `FontFamily.Serif` y `FontFamily.SansSerif`; los archivos reales de estas fuentes todavía no están integrados.

## Instalación y ejecución

Requisitos recomendados:

- Android Studio compatible con la configuración Gradle del proyecto.
- JDK compatible con Android Gradle Plugin, preferiblemente el incluido con Android Studio.
- Android SDK instalado.
- Emulador o dispositivo con Android 7.0 (API 24) o superior.

Pasos:

```bash
git clone <URL_DEL_REPOSITORIO>
cd VitaRose
```

1. Abrir la carpeta del proyecto en Android Studio.
2. Esperar la sincronización de Gradle.
3. Seleccionar un emulador o dispositivo físico.
4. Ejecutar la configuración `app`.

También puede comprobarse la compilación desde Windows:

```powershell
.\gradlew.bat build
```

La aplicación necesita conexión a Internet para consultar recetas e imágenes. La cámara es opcional y su permiso se solicita únicamente al utilizar esa función.

## APK y AAB

- **APK:** paquete instalable directamente en un emulador o dispositivo Android. Es apropiado para pruebas y distribución directa controlada.
- **AAB:** Android App Bundle destinado a Play Store. La tienda genera APK optimizados para la configuración de cada dispositivo.

La firma release se configura mediante un keystore y propiedades locales ignoradas por Git. El repositorio no debe contener keystores, contraseñas ni archivos privados de firma.

## Capturas de pantalla

Las capturas todavía no forman parte del repositorio. Agregar posteriormente imágenes de:

- [ ] Home — Comidas
- [ ] Home — Cócteles
- [ ] Detail
- [ ] Favoritos
- [ ] Ajustes
- [ ] Cámara / Mi preparación

## Seguridad y privacidad

- Las APIs utilizadas son públicas y no requieren claves privadas.
- Las fotografías no se cargan ni se comparten con servicios externos.
- Los secretos de firma permanecen fuera del control de versiones.
- No se utilizan Firebase, autenticación ni un backend propio.

## Contexto académico

VitaRosé demuestra la construcción de una aplicación Android moderna de extremo a extremo: interfaz declarativa con Compose, navegación, consumo de servicios REST, mapeo de DTOs, persistencia local, preferencias reactivas, manejo de estados, carga de imágenes y acceso controlado al hardware. Su arquitectura prioriza que el proyecto compile, funcione, conserve responsabilidades claras y pueda explicarse fácilmente durante una sustentación.
