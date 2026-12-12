# Combate y lógica de juego

Este documento detalla cómo se ejecuta una partida durante un nivel. La lógica de movimiento, bombas, explosiones, daño, enemigos y mejoras está concentrada en `Run`; no existen clases independientes `Bomb` o `Explosion` en la implementación actual. Las bombas y las llamas se representan mediante colecciones asociadas a posiciones del tablero.

## Diagrama de clases del combate

```mermaid
classDiagram
    direction TB

    class Run {
        -List~Enemy~ enemies
        -Map~Cell, Long~ bombs
        -Map~Cell, Long~ flames
        -Set~Cell~ blast
        -Arena arena
        -Cell player
        -int health
        -int capacity
        -int range
        -boolean shield
        +move(direction)
        +placeBomb()
        +tick(millis)
        +choose(card)
    }

    class Arena {
        +WIDTH
        +HEIGHT
        +at(x, y) Tile
        +clearCrate(x, y)
    }

    class Enemy {
        <<abstract>>
        -Cell cell
        +cell() Cell
        +move(options, player, random)
        #choose(options, player, random) Cell*
    }

    class Patrol {
        +choose(options, player, random) Cell
    }

    class Chaser {
        +choose(options, player, random) Cell
    }

    class Cell {
        <<record>>
        +x int
        +y int
        +plus(other) Cell
        +distance(other) int
    }

    class Card {
        <<enumeration>>
        EXTRA
        RANGE
        HEAL
        SPEED
        SHIELD
        HEART
    }

    Enemy <|-- Patrol
    Enemy <|-- Chaser
    Run *-- Arena : administra
    Run *-- "0..*" Enemy : administra
    Run ..> Cell : posiciones
    Enemy --> Cell : ubicación
    Run ..> Card : aplica mejora
```

### Cómo leerlo

- **Run** es el coordinador de una partida: conserva la vida, las estadísticas, el estado del nivel, la posición del jugador y las colecciones de bombas y llamas.
- **Arena** representa el mapa mediante celdas de tipo suelo, pared o caja. Una explosión puede destruir una caja con `clearCrate`.
- **Enemy** define el comportamiento común de los enemigos. **Patrol** escoge una posición disponible al azar; **Chaser** escoge una que reduzca la distancia al jugador.
- **Cell** es un tipo de dato (`record`) que representa coordenadas y ofrece operaciones para sumar direcciones y calcular distancia.
- **Card** enumera las seis mejoras posibles. `Run.choose` modifica capacidad de bombas, alcance, vida, velocidad o escudo según la carta elegida.

## Diagrama de secuencia: ciclo de combate

```mermaid
sequenceDiagram
    actor Jugador
    participant GW as GameWindow
    participant R as Run
    participant A as Arena
    participant E as Enemy

    Jugador->>GW: Mantiene una tecla de movimiento
    GW->>R: move(direccion)
    R->>A: at(x, y)
    A-->>R: tipo de celda
    R-->>GW: Actualiza posición si hay suelo libre

    Jugador->>GW: Pulsa Espacio
    GW->>R: placeBomb()
    R->>R: Registra posición y tiempo de detonación

    loop Mientras la partida está en PLAY
        GW->>R: tick(25 ms)
        R->>R: Avanza reloj y procesa detonaciones
        R->>A: at(x, y) para cada tramo de explosión
        opt La explosión alcanza una caja
            R->>A: clearCrate(x, y)
        end
        R->>R: Actualiza llamas y elimina enemigos alcanzados
        opt Llega el turno de movimiento enemigo
            loop Cada enemigo activo
                R->>E: move(opciones, jugador, random)
                E-->>R: Nueva celda elegida
            end
        end
        R->>R: Comprueba colisión, escudo y vida
    end

    alt Vida llega a cero
        R-->>GW: phase = LOST
        GW-->>Jugador: Muestra fin de partida
    else Todos los enemigos fueron derrotados y el jugador está en la salida
        R-->>GW: phase = CARDS y ofrece mejoras
        GW-->>Jugador: Muestra tres cartas
    end
```

### Flujo de combate

1. `GameWindow` recibe las teclas y delega el movimiento o la colocación de bombas en `Run`.
2. `Run.move` permite avanzar únicamente si la partida está activa, el movimiento está habilitado y la celda de destino es suelo sin bomba.
3. `Run.placeBomb` registra la posición y el instante de detonación, respetando la capacidad simultánea.
4. El temporizador de la interfaz ejecuta `Run.tick` en intervalos de simulación. Este método resuelve detonaciones, propagación de explosiones, destrucción de cajas, llamas y bajas.
5. En sus turnos, los enemigos reciben las posiciones disponibles. Cada subtipo decide su movimiento mediante su propia implementación de `choose`.
6. El sistema comprueba el contacto del jugador con llamas o enemigos. El escudo absorbe un golpe; de lo contrario, disminuyen la vida y aumenta el daño recibido.
7. La partida cambia a `LOST` si la vida llega a cero. Cambia a `CARDS` cuando no quedan enemigos y el jugador alcanza la salida.

**Nota de alcance:** las bombas, explosiones, llamas y cartas no son clases de dominio independientes en el código actual; se modelan dentro de `Run` mediante mapas, conjuntos y una enumeración. El diagrama refleja esa implementación en lugar de inventar clases.
