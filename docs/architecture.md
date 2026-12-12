# Arquitectura

## Visión general

La aplicación está organizada en módulos con responsabilidades separadas:

- **`launcher`** inicia la aplicación Swing, carga la configuración y abre el almacén JDBC.
- **`domain`** contiene las entidades del juego y los tipos utilizados para intercambiar información.
- **`plugin-api`** define el contrato común `Strategy<I, O>` que deben implementar los generadores de niveles.
- **`adaptive-core`** evalúa las reglas de dificultad configuradas en JSON y selecciona dinámicamente una implementación mediante Reflection.
- **`plugins-java` y `plugins-scala`** contienen las tres estrategias concretas: `BalancedGenerator`, `RecoveryGenerator` y `ChallengeGenerator` (Scala).
- **`persistence`** gestiona los perfiles y el historial mediante JDBC y SQLite. El esquema contempla la eliminación en cascada del historial cuando se elimina un perfil.

En la interfaz, `ProfilesPanel` muestra los perfiles y sus historiales. Durante una partida, `GameWindow` mantiene el perfil activo y coordina la ejecución de `Run`, que administra el tablero, los enemigos, las bombas, las cartas y las estadísticas. El historial se guarda al finalizar la partida por derrota.

## Diagrama de clases

El diagrama presenta las principales clases y relaciones del sistema. La interfaz genérica `Strategy<I, O>` establece el contrato de los generadores: identificar la estrategia, comprobar si admite una solicitud y producir un resultado. Las implementaciones Java y Scala comparten ese contrato, por lo que el núcleo adaptativo puede tratarlas de forma uniforme.

```mermaid
classDiagram
    direction TB

    class Strategy~I,O~ {
        <<interface>>
        +id() String
        +supports(request I) boolean
        +execute(request I) O
    }

    class BalancedGenerator
    class RecoveryGenerator
    class ChallengeGenerator {
        <<Scala>>
    }

    Strategy <|.. BalancedGenerator
    Strategy <|.. RecoveryGenerator
    Strategy <|.. ChallengeGenerator

    class LevelSelector {
        +generate(request LevelRequest) Selection
    }
    class DifficultyConfig {
        +recoveryDamage() int
        +challengeSeconds() int
    }
    class LevelRequest
    class LevelLayout
    class Run
    class Arena
    class Enemy {
        <<abstract>>
    }
    class Patrol
    class Chaser
    class GameWindow
    class ProfilesPanel
    class ProfileStore {
        +create(alias String)
        +profiles() List~Profile~
        +rename(id long, alias String)
        +delete(id long)
        +save(id long, level int, enemies int, seconds long)
        +history(id long) List~Score~
    }

    Enemy <|-- Patrol
    Enemy <|-- Chaser
    GameWindow *-- Run
    GameWindow *-- ProfilesPanel
    GameWindow --> ProfileStore
    ProfilesPanel --> ProfileStore
    Run *-- Arena
    Run *-- "0..*" Enemy
    Run --> LevelSelector
    LevelSelector --> DifficultyConfig
    LevelSelector ..> Strategy : Reflection
    LevelSelector ..> LevelRequest
    LevelSelector ..> LevelLayout
    LevelLayout --> Arena
```

### Cómo leer el diagrama de clases

- **Contrato y polimorfismo:** `Strategy<I, O>` define las operaciones comunes. `BalancedGenerator`, `RecoveryGenerator` y `ChallengeGenerator` lo implementan; el último está desarrollado en Scala.
- **Selección adaptativa:** `LevelSelector` consulta `DifficultyConfig` y carga la estrategia correspondiente mediante Reflection. Depende del contrato, no de la lógica interna de cada generador.
- **Dominio del juego:** `Run` compone una `Arena` y cero o más enemigos. `Patrol` y `Chaser` heredan de la clase abstracta `Enemy`.
- **Interfaz y persistencia:** `GameWindow` coordina la partida y el panel de perfiles. Ambos, junto con `ProfilesPanel`, utilizan `ProfileStore` para las operaciones de perfiles e historial.
- **Resultado de generación:** `LevelLayout` relaciona la arena generada con la información que recibe el flujo de juego.

## Diagrama de secuencia: avance de nivel y guardado

Este diagrama describe la interacción desde que el jugador cruza la salida desbloqueada hasta que comienza el siguiente nivel. También muestra el caso alternativo en el que el jugador pierde toda la vida y se guarda el resultado de la partida.

```mermaid
sequenceDiagram
    actor Jugador
    participant GW as GameWindow
    participant R as Run
    participant LS as LevelSelector
    participant P as Strategy<LevelRequest, LevelLayout>
    participant PS as ProfileStore

    Jugador->>GW: Cruza la salida desbloqueada
    GW->>R: tick()
    R->>R: Registra daño y tiempo
    GW-->>Jugador: Muestra tres cartas
    Jugador->>GW: Elige una carta
    GW->>R: choose(carta)
    R->>R: Aplica mejora
    R->>LS: generate(solicitud)
    LS->>LS: Evalúa reglas y carga clase
    LS->>P: supports() y execute()
    P-->>R: Arena y cantidad de enemigos
    GW-->>Jugador: Muestra el siguiente nivel

    opt Se pierde toda la vida
        GW->>PS: save(perfil, nivel, bajas, segundos)
        GW-->>Jugador: Muestra el fin de la partida
    end
```

### Cómo leer el diagrama de secuencia

1. El jugador cruza la salida y `GameWindow` actualiza el estado de la partida mediante `Run.tick()`.
2. `Run` registra las métricas de daño y tiempo que se utilizarán para adaptar la dificultad.
3. La interfaz presenta tres cartas; el jugador elige una y `Run.choose(carta)` aplica la mejora.
4. `Run` solicita el siguiente nivel a `LevelSelector`.
5. `LevelSelector` evalúa las reglas de dificultad y carga la implementación de `Strategy` correspondiente. La estrategia valida la solicitud y genera el resultado.
6. El juego recibe la arena y la cantidad de enemigos, y muestra el siguiente nivel.
7. **Flujo alternativo:** si el jugador pierde toda la vida, `GameWindow` guarda en `ProfileStore` el perfil, nivel alcanzado, bajas y tiempo de partida, y muestra la pantalla de fin.

## Diagramas complementarios

Los siguientes documentos amplían la arquitectura con flujos específicos del código:

- [Combate y lógica de juego](combat.md): movimiento, bombas, explosiones, enemigos, daño y mejoras. Aclara qué comportamientos están implementados dentro de `Run`.
- [Gestión de perfiles](profiles.md): creación, selección, edición, eliminación y consulta del historial.
- [Persistencia con SQLite](persistence.md): componentes de acceso a datos, modelo relacional, guardado de resultados e inicialización/cierre de la conexión.

Estos diagramas complementan la vista general; no sustituyen el diagrama principal ni pretenden representar cada instrucción interna de todos los módulos.

## Fuentes PlantUML

Se conservan los diagramas originales en PlantUML como fuentes editables:

- [Diagrama de clases (`classes.puml`)](diagrams/classes.puml)
- [Secuencia de avance y guardado (`progression.puml`)](diagrams/progression.puml)

Los diagramas Mermaid anteriores se renderizan directamente en GitHub al visualizar este archivo Markdown. Para generar SVG a partir de las fuentes PlantUML: `plantuml -tsvg docs/diagrams/*.puml`. Para generar la documentación de código con Doxygen y Graphviz: `doxygen Doxyfile`.
