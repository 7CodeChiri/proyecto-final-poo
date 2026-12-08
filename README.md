# Untitled Bomberman Game

Roguelike de escritorio en Java Swing. Cruza laberintos, derrota enemigos con bombas y elige una de tres cartas al superar cada nivel. El siguiente mapa se adapta al desempeño del jugador.

## Jugar con el ejecutable

Abre **Actions → Build → Artifacts** en GitHub y descarga la distribución de tu sistema. Descomprime el archivo completo en una carpeta donde tengas permiso de escritura. El paquete incluye el entorno de Java 21 que usa el juego.

- **Windows (x64)**. Descarga `untitled-bomberman-windows` y abre `UntitledBombermanGame.exe`.
- **Linux (x64)**. Descarga `untitled-bomberman-linux`, extrae el archivo `.tar.gz` y ejecuta `./UntitledBombermanGame/bin/UntitledBombermanGame` desde el directorio donde descomprimiste el paquete. El juego requiere una sesión gráfica.

Si quieres generar el ejecutable desde el código, usa un JDK 21 completo con `jpackage` y ejecuta el comando de tu sistema. Maven ejecuta las pruebas antes de crear el paquete.

```powershell
.\mvnw.cmd clean verify -Pdistribucion
```

```bash
./mvnw clean verify -Pdistribucion
```

El resultado queda en `launcher/target/distribucion/UntitledBombermanGame`. Conserva toda esa carpeta junto al ejecutable para poder abrir el juego.

## Compilar y jugar

Instala el **JDK 21** y confirma con `java -version`. El Maven Wrapper descarga **Maven 3.9.9**. La primera compilación requiere Internet.

Clona el repositorio o usa **Code → Download ZIP** y descomprime. Abre PowerShell y entra a la carpeta que contiene `pom.xml`. Si lo descomprimiste en Descargas con el nombre indicado, usa:

```powershell
cd "$env:USERPROFILE\Downloads\Untitled-Bomberman-Game"
```

Si lo descomprimiste en otra carpeta, cambia la ruta por la tuya.

**Windows (PowerShell)**

```powershell
.\mvnw.cmd -version
.\mvnw.cmd clean verify
java -jar .\launcher\target\launcher-0.1.0-SNAPSHOT.jar
```

En NetBeans, abre la misma carpeta mediante **File → Open Project**, selecciona el JDK 21 y ejecuta **Clean and Build** sobre el proyecto padre. Si PowerShell muestra Java 8, puede fallar aunque NetBeans ya haya compilado el proyecto. Configura el JDK 21 para esta sesión antes de ejecutar el Wrapper o el JAR.

```powershell
$env:JAVA_HOME = "C:\ruta\al\jdk-21"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
java -version
.\mvnw.cmd clean verify
java -jar .\launcher\target\launcher-0.1.0-SNAPSHOT.jar
```

Reemplaza la ruta de ejemplo por la carpeta de tu JDK. Si NetBeans ya mostró `BUILD SUCCESS` y el JAR existe, puedes abrirlo directamente con el Java que usa NetBeans. Esta ruta corresponde a una instalación de NetBeans que incluye un JDK compatible.

```powershell
cd "$env:USERPROFILE\Downloads\Untitled-Bomberman-Game"
& "C:\Program Files\Apache NetBeans\jdk\bin\java.exe" -jar ".\launcher\target\launcher-0.1.0-SNAPSHOT.jar"
```

## Jugar y guardar el historial

1. Crea un perfil, selecciónalo y pulsa **Jugar**.
2. Muévete con **WASD o las flechas** y coloca bombas con **Espacio**.
3. Derrota a todos los enemigos, cruza la salida y elige una carta con el mouse.
4. Al perder toda la vida, el juego guarda nivel, bajas y tiempo activo. Pulsa **Perfiles** para consultar la partida, editar el alias o eliminar un perfil de prueba.

SQLite crea `bomberman.db` en el directorio desde el que ejecutas el juego. Puedes definir `BOMBERMAN_DB` para elegir otra ruta. La base local y el archivo `.env` están excluidos del repositorio. [Esquema SQL](db/schema.sql)

## Dificultad adaptable

El primer nivel es equilibrado. Cuando cruzas la salida, la partida mide **daño recibido** y **segundos de juego activo**. Tras elegir una carta, el selector evalúa las reglas en este orden.

| Escenario con los parámetros iniciales | Generador |
| --- | --- |
| Perdió 2 puntos de vida o más | Recuperación · Java |
| Perdió menos de 2 puntos y tardó menos de 45 segundos | Desafío · Scala |
| Perdió menos de 2 puntos y tardó 45 segundos o más | Equilibrado · Java |

Edita [`config/difficulty.json`](config/difficulty.json) y reinicia para cambiar los umbrales o las clases configuradas. `BOMBERMAN_CONFIG` permite elegir otra ruta. Si el archivo externo está ausente, el JAR usa la configuración incorporada.

El selector carga la clase por nombre, verifica que implemente `Strategy`, invoca el constructor y ejecuta la estrategia. La ventana muestra el generador y su motivo. El registro de terminal añade la semilla y las métricas.

## Documentación y entrega

- [Arquitectura](docs/architecture.md) y [diagramas PlantUML](docs/diagrams/)



## Arquitectura del Proyecto

El proyecto está estructurado de forma modular bajo Maven, integrando componentes en **Java** y **Scala**:

* **`domain`**: Contiene las entidades principales del juego (jugador, enemigos, bombas, mapa y reglas de negocio).
* **`adaptive-core`**: Implementa el motor de dificultad adaptativa que ajusta los siguientes niveles según el desempeño del jugador.
* **`persistence` / `db` / `config`**: Gestiona el guardado de partidas, configuraciones y almacenamiento de datos.
* **`plugin-api` / `plugins-java` / `plugins-scala`**: Arquitectura extensible que permite añadir mecánicas, enemigos y comportamientos funcionales en Java y Scala.
* **`launcher`**: Módulo encargado de inicializar la interfaz gráfica de escritorio en Java Swing.

## Documentación Adicional

* Consulta la [Guía de Usuario y Mecánicas](docs/GUIA_USUARIO.md) para conocer los controles, tipos de bombas y sistema de cartas.

- [Pruebas y reporte de cobertura](docs/testing.md)
- [Presentación](docs/presentacion.md) y [guion para la defensa](docs/defensa.md)
- [Doxygen](Doxyfile) y [plantilla de PR](.github/pull_request_template.md)

GitHub Actions compila el JAR y genera informes de Surefire y JaCoCo, documentación de Doxygen y diagramas SVG. Los archivos aparecen en **Actions → Build → Artifacts** cuando termina la ejecución.
