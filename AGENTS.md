# Guía permanente de desarrollo de VitaRosé

## Tecnologías oficiales

VitaRosé es una aplicación Android académica de recetas de comida y cócteles. El proyecto utiliza Kotlin, Jetpack Compose, Material 3, Navigation Compose, MVVM, Repository Pattern, Kotlin Coroutines, StateFlow/Flow, Room, DataStore, Retrofit, cámara y permisos en tiempo de ejecución.

No se deben incorporar tecnologías adicionales si no son necesarias para el alcance solicitado.

## Arquitectura

Todo desarrollo debe respetar este flujo de dependencias:

```text
UI
↓
ViewModel
↓
Repository
↓
Data Sources
├── Retrofit
├── Room
└── DataStore
```

- La UI muestra estado y comunica acciones al ViewModel.
- El ViewModel nunca accede directamente a Retrofit ni a los DAO de Room.
- El Repository centraliza y abstrae el acceso a las fuentes de datos.
- Las fuentes de datos encapsulan los detalles de Retrofit, Room y DataStore.
- StateFlow/Flow es el mecanismo preferido para exponer y observar estados reactivos.
- Las operaciones asíncronas deben usar Kotlin Coroutines y respetar el ciclo de vida correspondiente.

## Orden de prioridades

1. Que compile.
2. Que funcione.
3. Que respete la arquitectura.
4. Que sea fácil de explicar en una sustentación.
5. Que mantenga una interfaz visual coherente.

## Reglas generales

- No agregar tecnologías innecesarias.
- No agregar Firebase, autenticación ni un backend propio sin autorización expresa.
- No cambiar dependencias o SDKs sin una necesidad comprobada.
- No realizar refactors masivos fuera del alcance solicitado.
- Mantener nombres claros y coherentes con la responsabilidad de cada elemento.
- Evitar código duplicado y extraer reutilización cuando aporte claridad.
- Mantener Material 3 y el design system de VitaRosé en toda la interfaz.
- Ejecutar el build después de cambios importantes.
- Al terminar cada tarea, informar todos los archivos creados y modificados.
- Proponer un mensaje de commit al finalizar cada fase.

## Comentarios educativos

El código debe ser fácil de explicar durante una sustentación. Agregar comentarios útiles principalmente para documentar:

- la responsabilidad de clases importantes;
- decisiones de arquitectura;
- StateFlow y manejo de estados;
- corrutinas;
- Repository Pattern;
- Retrofit;
- Room;
- DataStore;
- navegación;
- permisos en tiempo de ejecución.

Preferir KDoc para clases y elementos arquitectónicos importantes. Los comentarios deben explicar el propósito o la razón de una decisión, no repetir de forma obvia lo que hace cada línea. Evitar saturar el código con comentarios triviales.

Ejemplo:

```kotlin
/**
 * Repository que centraliza el acceso a las diferentes fuentes de datos.
 *
 * Permite que los ViewModels no conozcan directamente detalles de
 * implementación como Retrofit o Room.
 */
```
