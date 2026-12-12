# Persistencia de perfiles e historial

El módulo `persistence` encapsula el acceso a SQLite mediante JDBC. La clase `ProfileStore` abre la conexión, carga el esquema al iniciar y ofrece operaciones para perfiles y resultados de partidas. La interfaz no ejecuta SQL directamente: utiliza los métodos de este almacén.

## Diagrama de componentes y datos

```mermaid
flowchart TB
    GW[GameWindow]
    PP[ProfilesPanel]
    PS[ProfileStore]
    JDBC[Driver JDBC SQLite]
    DB[(bomberman.db)]

    GW -->|guardar resultado al perder| PS
    PP -->|crear, listar, renombrar, borrar, consultar| PS
    PS -->|sentencias SQL| JDBC
    JDBC --> DB
```

## Modelo relacional

```mermaid
erDiagram
    PROFILES ||--o{ RUNS : registra

    PROFILES {
        INTEGER id PK
        TEXT alias UK
    }

    RUNS {
        INTEGER id PK
        INTEGER profile_id FK
        INTEGER level
        INTEGER enemies
        INTEGER seconds
        TEXT recorded_at
    }
```

- Un perfil puede tener cero o muchas partidas registradas.
- Cada partida pertenece a un único perfil mediante `profile_id`.
- La clave foránea usa `ON DELETE CASCADE`: borrar el perfil elimina sus registros de partidas.
- El alias es obligatorio, único sin distinguir mayúsculas/minúsculas y limitado a 32 caracteres.
- El índice `runs_profile_idx` facilita las consultas del historial por perfil y orden de registro.

## Diagrama de secuencia: guardar una partida

```mermaid
sequenceDiagram
    participant GW as GameWindow
    participant R as Run
    participant PP as ProfilesPanel
    participant PS as ProfileStore
    participant DB as SQLite

    GW->>R: Consulta estado al finalizar el ciclo
    R-->>GW: phase = LOST y estadísticas
    GW->>PS: save(profileId, level, defeated, seconds)
    PS->>DB: INSERT INTO runs(profile_id, level, enemies, seconds)
    DB-->>PS: Confirmación de inserción
    PS-->>GW: Retorno sin error
    GW->>PP: refresh(activeProfile)
    Note over GW,DB: Si ocurre SQLException, la interfaz informa el error
```

## Inicialización y cierre

1. Al iniciar la aplicación, `GameWindow.main` determina la ruta de la base de datos. La variable de entorno `BOMBERMAN_DB` permite reemplazar la ruta predeterminada `bomberman.db`.
2. Se crea `ProfileStore`, que abre la conexión JDBC y activa las claves foráneas con `PRAGMA foreign_keys = ON`.
3. `ProfileStore` lee el recurso `schema.sql` y ejecuta sus sentencias para asegurar que existan las tablas y el índice.
4. Al cerrar la ventana, `GameWindow` detiene el temporizador y llama a `ProfileStore.close()`.

## Operaciones del almacén

| Método | Operación |
| --- | --- |
| `create(alias)` | Inserta un perfil nuevo. |
| `profiles()` | Lista los perfiles ordenados por alias. |
| `rename(id, alias)` | Actualiza el alias del perfil. |
| `delete(id)` | Elimina el perfil; SQLite elimina sus partidas relacionadas. |
| `save(id, level, enemies, seconds)` | Inserta el resultado de una partida. |
| `history(id)` | Recupera las partidas del perfil, de la más reciente a la más antigua. |
| `close()` | Cierra la conexión JDBC. |

**Cuándo se guarda:** en el flujo actual, el resultado se registra cuando el jugador pierde toda la vida. Superar un nivel y elegir una carta no genera por sí solo un registro independiente en la tabla `runs`.
