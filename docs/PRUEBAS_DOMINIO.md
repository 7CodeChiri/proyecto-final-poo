# Pruebas Unitarias del Módulo Domain

El módulo `domain` cuenta con pruebas unitarias en JUnit 5 ubicadas en `domain/src/test/java/pe/poo/game/` para validar el comportamiento central del juego sin depender de la interfaz gráfica.

## Clases Evaluadas
* **`EnemyTest`**: Verifica las operaciones de coordenadas (`Cell`), la persecución del enemigo `Chaser` hacia el jugador y el movimiento aleatorio acotado de `Patrol`.
* **`ArenaTest`**: Comprueba los límites exteriores del tablero, las zonas libres de inicio/salida y la destrucción de cajas (`clearCrate`).
* **`LevelLayoutTest`**: Valida la asignación correcta de la arena y el conteo de enemigos por nivel.
* **`LevelRequestTest`**: Asegura el registro de métricas de partida (nivel, semilla, daño recibido y tiempo).

## Ejecución de Pruebas
Para ejecutar únicamente las pruebas del módulo de dominio con Maven:

```bash
./mvnw test -pl domain
```
*(En Windows utilizar `mvnw.cmd test -pl domain`)*.
