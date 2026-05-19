# Elden Builds - Documentacion de la practica

## Funcionalidades implementadas

- Configuracion de usuario con DataStore Preferences: nombre de usuario y tema `Sistema`, `Claro` u `Oscuro`.
- Carga de armas desde la API publica `https://eldenring.fanapis.com/api/weapons`.
- Lista de elementos con busqueda, indicador de favorito y acceso al detalle.
- Detalle ampliado con nombre, descripcion, categoria, peso, ataque, estadisticas requeridas y puntuacion.
- Persistencia local con SQLite: favoritos en `favorite_builds` y comentarios en `comments`.
- Guardado de favoritos desde el icono de estrella. Si ya existe, se muestra un mensaje emergente.
- Lista de favoritos con borrado confirmado y actualizacion en vivo.
- Comentarios asociados al elemento favorito, mostrando el nombre del autor.

## Diagrama UML de clases

```mermaid
classDiagram
    class MainActivity {
        +onCreate(Bundle)
    }

    class Build {
        +Int id
        +String apiId
        +String name
        +String description
        +Int score
        +String mainWeapon
        +String mainStat
        +String category
        +Double weight
        +String attackPower
        +String imageUrl
        +Boolean isFavorite
        +MutableList~Comment~ comments
    }

    class Comment {
        +Int id
        +String userId
        +String content
        +Long timestamp
    }

    class BuildRepository {
        +loadApiBuilds() List~Build~
        +loadFavorites() List~Build~
        +saveFavorite(Build) Boolean
        +deleteFavorite(Build)
        +addComment(Build, String, String) Comment
    }

    class EldenApiClient {
        +fetchWeapons() List~Build~
    }

    class BuildDatabaseHelper {
        +getFavoriteIds() Set~String~
        +getFavoriteBuilds() List~Build~
        +saveFavorite(Build)
        +deleteFavorite(String)
        +getComments(String) List~Comment~
        +addComment(String, String, String) Comment
    }

    class UserPreferencesRepository {
        +settings Flow~UserSettings~
        +saveUserName(String)
        +saveThemeMode(ThemeMode)
    }

    class UserSettings {
        +String userName
        +ThemeMode themeMode
    }

    MainActivity --> BuildRepository
    MainActivity --> UserPreferencesRepository
    BuildRepository --> EldenApiClient
    BuildRepository --> BuildDatabaseHelper
    Build "1" --> "*" Comment
    UserPreferencesRepository --> UserSettings
```

## Casos de uso

```mermaid
flowchart LR
    Usuario["Usuario"]
    API["API Elden Ring"]
    LocalDB["SQLite local"]
    DataStore["DataStore"]

    Usuario --> CU1["Consultar lista de elementos"]
    Usuario --> CU2["Ver detalle de elemento"]
    Usuario --> CU3["Guardar elemento como favorito"]
    Usuario --> CU4["Ver favoritos"]
    Usuario --> CU5["Eliminar favorito"]
    Usuario --> CU6["Comentar favorito"]
    Usuario --> CU7["Editar perfil y tema"]

    CU1 --> API
    CU1 --> LocalDB
    CU3 --> LocalDB
    CU4 --> LocalDB
    CU5 --> LocalDB
    CU6 --> LocalDB
    CU7 --> DataStore
```

## Caso de uso detallado: guardar elemento de la API como favorito

1. El usuario pulsa el icono de estrella de un elemento mostrado en `ElemListScreen`.
2. La pantalla comprueba el estado `build.isFavorite`.
3. Si el elemento ya esta guardado, se muestra un `Toast` indicando que ya existe como favorito.
4. Si no esta guardado, se llama a `BuildRepository.saveFavorite(build)`.
5. `BuildRepository` ejecuta la operacion en `Dispatchers.IO`.
6. El repositorio consulta `BuildDatabaseHelper.getFavoriteIds()` para comprobar duplicados.
7. Si no existe, `BuildDatabaseHelper.saveFavorite(build)` inserta el registro en la tabla `favorite_builds`.
8. La pantalla recibe `true` como resultado, cambia `build.isFavorite = true` y Compose recompone el item.
9. El icono de la lista cambia de estrella vacia a estrella rellena.
10. Al volver a cargar la API, `BuildRepository.loadApiBuilds()` cruza los `api_id` de la API con SQLite para marcar automaticamente los favoritos ya guardados.

## Evidencias pendientes de captura

Para la entrega final deben adjuntarse desde Android Studio o el emulador:

- Pantalla de lista de builds cargadas desde la API.
- Pantalla de detalle de un elemento.
- Pantalla de favoritos.
- Pantalla de perfil con nombre y selector de tema.
- Inspector de base de datos mostrando `elden_builds.db`, `favorite_builds` y `comments`.
- Device Explorer mostrando el fichero de DataStore `user_settings.preferences_pb`.
- Captura de trafico de red hacia `eldenring.fanapis.com`.
- Video corto usando la app en un dispositivo movil o emulador.
