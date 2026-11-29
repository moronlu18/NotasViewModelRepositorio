# NotasViewModelRepositorio

> **Proyecto base de los apuntes de DEINT.**
> Es el ejemplo que se sigue en el curso
> [DEINT Jetpack Compose](https://moronlu18.com/wordpress/courses/deint-jetpack-compose/)
> (moronlu18.com), tema **4. Interfaces dinámicas: estado y datos**, sobre todo en la lección
> [ViewModel y Repositorio](https://moronlu18.com/wordpress/courses/deint-jetpack-compose/18091).
> Descárgalo, ábrelo en Android Studio y ve comparando cada apartado de los apuntes con el código.

App de notas hecha con **Jetpack Compose + MVVM + Navigation Compose**,
organizada siguiendo la **arquitectura limpia** (domain / infrastructure / ui) y
**sin Hilt**: las dependencias se crean a mano en `AppContainer`.

Las notas pueden salir de tres sitios distintos, sin tocar ni los ViewModels ni las pantallas:

- **Memoria** (`InMemoryRepository`)
- **Base de datos Room** del móvil (`NoteRepositoryRoom`)
- **API REST publicada en Render** (`NoteRepositoryRemote`, con Retrofit). El código
  de la API está en este mismo repositorio, en la carpeta `api-render/`.

## Así funciona

![Listar, ver el detalle y borrar una nota](docs/img/01_listar_detalle_borrar.png)

![Añadir una nota con validación](docs/img/02_anadir_nota.png)

## Qué se practica en cada lección del tema 4

| Lección de los apuntes | Dónde verlo en este proyecto |
|---|---|
| Navegación en Jetpack Compose / Implementar la navegación | `ui/navigation/AppNavHost.kt`, `Routes.kt` |
| Navegación con parámetros y gestión de la pila | Ruta `detail/{id}`, `navArgument`, `popBackStack()` |
| Arquitectura de Software | Capas `domain` / `infrastructure` / `ui`; `domain` es Kotlin puro |
| Tipos de Lógica | Lógica de negocio en `NoteValidator` y repositorios; lógica de UI en los ViewModels |
| **ViewModel y Repositorio** | `XxxViewModel` + `XxxUiState` (`copy`), interfaz `NoteRepository` y sus tres implementaciones, `BaseResult`, `NoteException` |
| Ciclo de vida ViewModel. SavedStateHandle | Cada pantalla pide su ViewModel con `viewModel(factory = …)` dentro de su ruta: sobrevive al girar y se destruye al salir |
| Corrutinas | `viewModelScope.launch`, funciones `suspend`, `delay()` en `InMemoryRepository`, `CancellationException` |
| Inyección de dependencias | Inyección manual con `AppContainer` (paso previo a Hilt) |

## Qué hace la app

- **Listar** todas las notas. Mientras carga muestra un indicador de progreso y,
  si no hay notas, la pantalla `NoDataScreen` (animación Lottie).
- **Detalle** de una nota al pulsarla: solo se visualiza, no se puede modificar.
- **Borrar** una nota con una **pulsación larga** sobre ella: antes se pide
  confirmación con un cuadro de diálogo (`AlertDialog`).
- **Añadir** una nota con el botón FAB `+`. No se permite un ID vacío, no numérico
  o repetido, ni un título vacío o repetido (sin distinguir mayúsculas).

## Elegir de dónde salen las notas

En `di/AppContainer.kt` cambia esta constante. Por defecto está en `MEMORY`, que es la que
se explica en los apuntes:

```kotlin
private val DATA_SOURCE = DataSource.MEMORY   // MEMORY | DATABASE | REMOTE
```

| Valor      | Repositorio            | Dónde se guardan las notas                             |
|------------|------------------------|--------------------------------------------------------|
| `MEMORY`   | `InMemoryRepository`   | En una lista; se pierden al cerrar la app. Cada operación espera 2 s (`delay`) para que se vea "Cargando" |
| `DATABASE` | `NoteRepositoryRoom`   | En `notes.db` (Room); se conservan al cerrar la app    |
| `REMOTE`   | `NoteRepositoryRemote` | En la API de Render; se pierden si Render se reinicia  |

## Estructura de packages

```
com.example.notas
├── NotasApplication.kt     ← se crea antes que la Activity; da el Context a AppContainer (Room lo necesita)
├── MainActivity.kt         ← solo muestra el NavHost
├── di/AppContainer.kt      ← "inyección de dependencias a mano": crea el repositorio y las factorías de los ViewModels
│
├── domain                  ← Kotlin puro: no sabe nada de Android, Room ni Retrofit
│   ├── model/Note.kt
│   ├── repository/NoteRepository.kt   ← interfaz que implementan los tres repositorios
│   ├── result/BaseResult.kt           ← Success(data) | Error(exception)
│   ├── error/NoteException.kt         ← NotFound, Duplicate, Network, Unknown
│   ├── error/NoteError.kt             ← errores de validación del formulario
│   └── validator/NoteValidator.kt     ← valida el ID y el título
│
├── infrastructure          ← de dónde vienen los datos
│   ├── memory/repository/InMemoryRepository.kt
│   ├── local/                         ← Room
│   │   ├── entity/NoteEntity.kt       (tabla "notes")
│   │   ├── dao/NoteDao.kt             (consultas)
│   │   ├── NoteDatabase.kt            (la base de datos)
│   │   ├── mapper/NoteEntityMapper.kt (NoteEntity <-> Note)
│   │   └── repository/NoteRepositoryRoom.kt
│   └── remote/                        ← Retrofit
│       ├── data/NoteDto.kt            (forma del JSON)
│       ├── mapper/NoteDtoMapper.kt    (NoteDto <-> Note)
│       ├── service/NoteApiService.kt  (endpoints)
│       ├── service/RetrofitClient.kt  (BASE_URL y timeouts)
│       └── repository/NoteRepositoryRemote.kt
│
└── ui
    ├── base/
    │   ├── composables/ (NoteForm, BackTopBar)
    │   ├── screen/      (LoadingScreen, NoDataScreen)
    │   ├── state/ProgressState.kt     ← IsLoading | None
    │   └── mapper/ErrorMapper.kt      ← NoteError / NoteException -> texto de strings.xml
    ├── navigation/
    │   ├── Routes.kt                  ("list", "add", "detail/{id}")
    │   └── AppNavHost.kt              (NavHost)
    └── notes/
        ├── list/   (ListNoteScreen + DeleteNoteDialog, ListNoteViewModel, ListNoteUiState, ListNoteActions)
        ├── add/    (AddNoteScreen, AddNoteViewModel, AddNoteUiState, AddNoteEvents, AddNoteActions)
        └── detail/ (DetailNoteScreen, DetailNoteViewModel, DetailNoteUiState, DetailNoteActions)
```

## Cómo está hecha cada pantalla

- **ViewModel**: expone un único `uiState` (una `data class`) que solo él puede cambiar
  (`private set`), y lo actualiza con `copy(...)`.
- **Repositorios**: devuelven siempre un `BaseResult`. El ViewModel lo recoge con un `when`:
  `Success` → muestra los datos; `Error` → guarda la `NoteException` en el estado.
- **Screen** (stateful): recibe el ViewModel y crea `uiState`, `uiEvents` y `uiActions`.
  - `uiEvents`: lo que escribe el usuario (por ejemplo, `onIdChange`, `onTitleChange`).
  - `uiActions`: lo que hace el usuario (por ejemplo, `onSaveClick`, `onBack`, `onNoteClick`,
    `onNoteLongClick`, `onConfirmDelete`).
- **Content** (stateless): solo recibe `uiState`, `uiEvents` y `uiActions` y dibuja.
  Por eso se puede ver en las `@Preview`.

## Flujo de navegación

- **Listar** → pulsar una nota → `navigate("detail/3")` → **Detalle** recibe `id = 3`.
- **Listar** → botón FAB `+` → `navigate("add")` → **Añadir**.
- **Listar** → pulsación larga → diálogo → **Borrar** → la lista se vuelve a cargar (no se navega).
- Guardar o flecha atrás → `popBackStack()` → vuelve a **Listar**, que recarga las notas.

> **Para comprobar en clase:** escribe algo en Añadir y gira el emulador. No se pierde, porque cada
> pantalla obtiene su ViewModel con `viewModel(factory = AppContainer.xxxFactory)`: Android lo crea
> una vez, lo guarda en la entrada de navegación y devuelve el mismo después de girar.

## API en Render (carpeta `api-render`)

API Node/Express que guarda las notas en memoria (empieza con 3 notas de ejemplo).
Está publicada en **https://notas-api-deint.onrender.com/**.

| Método | Ruta          | Descripción                                                         |
|--------|---------------|---------------------------------------------------------------------|
| GET    | `/notes`      | todas las notas                                                     |
| GET    | `/notes/:id`  | una nota (404 si no existe)                                         |
| POST   | `/notes`      | crea una nota `{ "id": 7, "title": "...", "content": "..." }`       |
| PUT    | `/notes/:id`  | modifica una nota                                                   |
| DELETE | `/notes/:id`  | borra una nota                                                      |

En el POST el `id` es opcional: si llega se respeta y, si no, lo asigna el servidor.
Devuelve **409** si el `id` o el título (sin distinguir mayúsculas) ya existen.
La app usa GET, POST y DELETE; PUT queda para ampliar el ejercicio.

Probar en local:

```bash
cd api-render && npm install && npm start   # http://localhost:3000/notes
```

Desplegar en Render:

1. Sube este proyecto a GitHub.
2. En https://dashboard.render.com → **New → Blueprint** → elige el repositorio.
   Render lee `render.yaml` y crea el Web Service gratuito `notas-api-deint`.
   (Alternativa: **New → Web Service**, *Root Directory* `api-render`,
   *Build* `npm install`, *Start* `npm start`.)
3. Copia la URL que te da Render (terminada en `/`) en `RetrofitClient.BASE_URL`.

> El plan gratuito duerme el servicio tras 15 min sin uso: la primera petición
> puede tardar ~50 s (por eso los timeouts de OkHttp son de 60 s). Como los datos
> están en memoria, al reiniciarse vuelven las notas de ejemplo.

## Cómo abrir la app

1. Abre Android Studio → **Open** → selecciona esta carpeta.
2. Espera a que sincronice Gradle y ejecuta la app (▶) en un emulador o
   dispositivo con Android 7.0 (API 24) o superior.
