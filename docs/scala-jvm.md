
# Integración Java-Scala y dificultad adaptativa

## 1. Objetivo

Mejorar el generador de desafío desarrollado en Scala mediante una dificultad progresiva, validación de solicitudes y programación funcional basada en el rendimiento del jugador.

## 2. Interoperabilidad mediante la JVM

El módulo `plugins-scala` implementa la interfaz Java
`Strategy<LevelRequest, LevelLayout>` mediante la clase
`ChallengeGenerator`.

Java y Scala generan bytecode compatible con la JVM,
permitiendo compartir interfaces, objetos y métodos
dentro del mismo proyecto.

Tecnologías utilizadas:

- Java 21 LTS.
- Scala 3.3.6 LTS.
- Maven Wrapper 3.9.9.
- JUnit 5.
- Java Reflection.

## 3. Dificultad progresiva

La densidad de obstáculos aumenta según el número
del nivel cuando se activa el generador de desafío.

La densidad inicial es de 0.43, con un incremento
de 0.01 por nivel y un límite máximo de 0.60.

| Nivel | Densidad |
| --- | --- |
| 1 | 43 % |
| 5 | 47 % |
| 10 | 52 % |
| 15 | 57 % |
| 18 o superior | 60 % |

El límite evita que la densidad aumente indefinidamente.

## 4. Validación de solicitudes

El método `supports` comprueba las siguientes condiciones:

- La solicitud no debe ser nula.
- El número del nivel debe ser mayor que cero.
- El daño recibido no puede ser negativo.
- El tiempo empleado no puede ser negativo.

El método `execute` utiliza `require` para impedir
la ejecución de solicitudes inválidas mediante
IllegalArgumentException.

## 5. Programación funcional en Scala

Se utiliza una colección inmutable de funciones:

`List[LevelRequest => Int]`

Cada función evalúa una condición del rendimiento
del jugador:

- No recibir daño: un enemigo adicional.
- Completar el nivel en menos de 30 segundos:
  un enemigo adicional.

Las operaciones `map` y `sum` permiten evaluar
las reglas y calcular la bonificación total.

La cantidad máxima de enemigos es de 10.

Esta lógica complementa las reglas originales
del motor adaptativo sin modificar sus umbrales.

## 6. Java Reflection

La interoperabilidad se verifica mediante:

- `Class.forName()`: carga dinámica de la clase Scala.
- `getDeclaredConstructor()`: obtiene su constructor.
- `newInstance()`: crea una instancia del plugin.
- `getMethod()`: obtiene los métodos públicos.
- `invoke()`: ejecuta los métodos dinámicamente.

Las pruebas comprueban que el plugin implementa
el contrato Java y devuelve un objeto `LevelLayout`.

## 7. Pruebas automatizadas

Se incorporaron dos suites adicionales:

| Suite | Pruebas | Fallos | Errores |
| --- | --- | --- | --- |
| ChallengeGeneratorTest | 6 | 0 | 0 |
| ScalaIntegrationTest | 3 | 0 | 0 |
| Total | 9 | 0 | 0 |

### ChallengeGeneratorTest

- Rechazo de solicitudes inválidas.
- Aceptación de solicitudes válidas.
- Adaptación de enemigos según el rendimiento.
- Límite máximo de enemigos.
- Incremento progresivo de obstáculos.
- Límite máximo de densidad.

### ScalaIntegrationTest

- Carga dinámica del plugin Scala.
- Invocación de métodos Scala desde Java.
- Generación de niveles mediante Reflection.

## 8. Reproducción de resultados

En Windows:

```powershell
.\mvnw.cmd clean verify
```

En Linux o macOS:

```bash
./mvnw clean verify
```

Los resultados se encuentran en:

`launcher/target/surefire-reports`

La ejecución local finalizó con BUILD SUCCESS
y las nueve pruebas nuevas fueron exitosas.

## 9. Principios de POO aplicados

- Encapsulamiento mediante atributos y métodos privados.
- Abstracción mediante la interfaz Strategy.
- Polimorfismo mediante la implementación del contrato Java.
- Composición mediante Arena y LevelLayout.

## 10. Conclusión

Las mejoras incorporadas permiten que el generador
Scala adapte progresivamente la dificultad y considere
el rendimiento del jugador.

Las pruebas automatizadas respaldan la lógica
implementada y la interoperabilidad entre Java
y Scala mediante la JVM.

Queda pendiente evaluar el equilibrio de la dificultad
mediante partidas de prueba.
