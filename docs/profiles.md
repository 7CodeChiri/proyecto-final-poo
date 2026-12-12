# Gestión de perfiles

La pantalla de perfiles permite crear un alias, seleccionar un perfil para jugar, cambiar su alias, eliminarlo y consultar el historial de partidas. `ProfilesPanel` presenta la interfaz y delega las operaciones de datos en `ProfileStore`.

## Diagrama de clases

```mermaid
classDiagram
    direction TB

    class ProfilesPanel {
        -ProfileStore store
        -JComboBox~Profile~ profiles
        -DefaultTableModel history
        +refresh(current)
        -alias(rename)
        -refreshHistory()
        -selected() Profile
    }

    class GameWindow {
        -ProfilesPanel profiles
        -Profile activeProfile
        -ProfileStore store
        +open()
        -showOverlay()
    }

    class ProfileStore {
        -Connection connection
        +create(alias)
        +profiles() List~Profile~
        +rename(id, alias)
        +delete(id)
        +save(id, level, enemies, seconds)
        +history(id) List~Score~
        +close()
    }

    class Profile {
        <<record>>
        +id long
        +alias String
    }

    class Score {
        <<record>>
        +level int
        +enemies int
        +seconds long
        +date String
    }

    GameWindow *-- ProfilesPanel
    GameWindow --> ProfileStore
    ProfilesPanel --> ProfileStore
    ProfilesPanel ..> Profile : selecciona y muestra
    ProfilesPanel ..> Score : muestra historial
    ProfileStore ..> Profile : devuelve
    ProfileStore ..> Score : devuelve
```

### Responsabilidades

- **GameWindow** crea el panel, conserva el perfil activo y recibe el perfil seleccionado mediante una función de retorno. Al iniciar una partida reinicia `Run`.
- **ProfilesPanel** gestiona los controles de Swing, solicita la lista de perfiles, actualiza el historial y muestra errores de validación o SQL.
- **ProfileStore** ejecuta las operaciones de lectura y escritura en SQLite mediante JDBC.
- **Profile** y **Score** son registros de datos inmutables usados para transportar la información de perfiles y partidas.

## Diagrama de secuencia: administración de perfiles

```mermaid
sequenceDiagram
    actor Usuario
    participant PP as ProfilesPanel
    participant PS as ProfileStore
    participant DB as SQLite

    PP->>PS: profiles()
    PS->>DB: SELECT id, alias FROM profiles
    DB-->>PS: Filas de perfiles
    PS-->>PP: List<Profile>
    PP-->>Usuario: Muestra selector de perfiles

    alt Crear perfil
        Usuario->>PP: Crear perfil e ingresar alias
        PP->>PS: create(alias)
        PS->>PS: Valida alias (1 a 32 caracteres)
        PS->>DB: INSERT INTO profiles
        DB-->>PS: Confirmación
        PP->>PS: profiles()
        PS-->>PP: Lista actualizada
    else Editar alias
        Usuario->>PP: Editar alias
        PP->>PS: rename(id, alias)
        PS->>PS: Valida alias
        PS->>DB: UPDATE profiles
        DB-->>PS: Confirmación
        PP->>PS: profiles()
        PS-->>PP: Lista actualizada
    else Eliminar perfil
        Usuario->>PP: Confirma eliminación
        PP->>PS: delete(id)
        PS->>DB: DELETE FROM profiles
        Note over DB: El historial relacionado se elimina por ON DELETE CASCADE
        DB-->>PS: Confirmación
        PP->>PS: profiles()
        PS-->>PP: Lista actualizada
    else Consultar historial
        Usuario->>PP: Selecciona perfil
        PP->>PS: history(profileId)
        PS->>DB: SELECT partidas por profile_id
        DB-->>PS: Filas del historial
        PS-->>PP: List<Score>
        PP-->>Usuario: Muestra nivel, bajas, tiempo y fecha
    end
```

### Reglas importantes

- El alias se recorta con `strip()` y debe contener entre 1 y 32 caracteres.
- La base de datos impone que el alias sea único sin distinguir mayúsculas y minúsculas.
- Antes de eliminar un perfil, la interfaz solicita confirmación.
- La eliminación en cascada de SQLite borra también las partidas asociadas al perfil.
- Si no hay perfil seleccionado, los botones de jugar, editar y eliminar permanecen deshabilitados.
