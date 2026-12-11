<p align="center"><img src="docs/infografia/fotos/logo-the-bear.jpg" alt="Logo de The Bear Coffee Shop" width="220"></p>

# ☕ Cafetería The Bear — Patrón Facade

Caso de uso del proyecto personal **Cafetería The Bear** que aplica **Facade** (Fachada) en Java: los jueves, el
salón de The Bear se convierte en **sala de cine en casa**, con cuatro subsistemas: **luces**, **video**
(proyector y pantalla), **audio** (receptor y bocinas) y **reproductor**. El anfitrión no los toca: llama
**una sola operación**, `iniciarPelicula(pelicula)`, y la fachada `CineEnCasaFachada` coordina las 12 llamadas
necesarias **en el orden correcto**. Al final, `terminarPelicula()` deja la sala como estaba.

![Infografía del patrón](docs/infografia_patron.png)

## Contenido

1. [Problema y caso de uso](#1-problema-y-caso-de-uso)
2. [Patrón aplicado](#2-patrón-aplicado)
3. [Complejidad que oculta la fachada](#3-complejidad-que-oculta-la-fachada)
4. [Lo que la fachada no hace](#4-lo-que-la-fachada-no-hace)
5. [Demostración en ejecución](#5-demostración-en-ejecución)
6. [¿Cuándo conviene? Ventajas y limitaciones](#6-cuándo-conviene-ventajas-y-limitaciones)
7. [Estructura de carpetas](#7-estructura-de-carpetas)
8. [Requisitos](#8-requisitos)
9. [Instrucciones para ejecutar](#9-instrucciones-para-ejecutar)
10. [Pruebas](#10-pruebas)
11. [UML, infografía y flujo agéntico](#11-uml-infografía-y-flujo-agéntico)

## 1. Problema y caso de uso

**Problema.** Para empezar una película en el salón hay que: bajar las luces, encender el proyector, bajar la
pantalla, elegir la entrada y el modo de imagen, encender el receptor de audio, elegir su entrada, decidir si el
sonido es envolvente o estéreo, ajustar el volumen, encender el reproductor, cargar la película y, por último,
reproducirla. Son **12 llamadas a 4 equipos**, y el **orden** importa: el proyector no acepta entrada si está
apagado, el receptor no acepta volumen si está apagado, y si se reproduce antes de tener imagen y sonido, se pierde
el inicio. Si cada anfitrión (o cada pantalla del sistema) hiciera esto por su cuenta, repetiría la secuencia, se
equivocaría en el orden y quedaría atado a los detalles de cada equipo.

**Caso de uso CU-15 · Organizar la noche de cine.**

| | |
|---|---|
| **Actor** | Anfitrión de la noche de cine |
| **Flujo principal** | 1. El anfitrión elige la película y llama `iniciarPelicula`. 2. La fachada atenúa luces, prepara video y audio (5.1 o estéreo según la película) y, al final, reproduce. 3. Al terminar, llama `terminarPelicula`: la fachada detiene, apaga equipos, sube la pantalla y enciende las luces. |
| **Flujos alternos** | A. Un equipo falla (lámpara del proyector fundida): la fachada informa el error y deja la sala en estado seguro (luces al 100 %). B. Iniciar con una película ya en reproducción, o terminar sin película: se rechaza sin tocar los equipos. |
| **Postcondición** | El anfitrión hizo **1 llamada** por operación; los subsistemas recibieron 12 (inicio) y 6 (fin) en el orden correcto |

## 2. Patrón aplicado

**Facade** (estructural, GoF): **proporciona una interfaz unificada y simple para un conjunto de interfaces de un
subsistema.** Define una interfaz de más alto nivel que hace que el subsistema sea más fácil de usar, sin
reemplazarlo: los subsistemas siguen existiendo y pueden usarse directamente.

| Rol | Elemento | Responsabilidad |
|-----|----------|-----------------|
| **Fachada** | [`CineEnCasaFachada`](src/main/java/com/thebear/cafeteria/cine/fachada/CineEnCasaFachada.java) | Operaciones simples: `iniciarPelicula`, `terminarPelicula`, `describirSala`. Sabe **a quién** pedir cada cosa y **en qué orden**; no sabe hacerlas |
| Subsistema | [`ControlLuces`](src/main/java/com/thebear/cafeteria/cine/subsistemas/ControlLuces.java) | Nivel de luz (valida 0–100 %) |
| Subsistema | [`SistemaVideo`](src/main/java/com/thebear/cafeteria/cine/subsistemas/SistemaVideo.java) | Proyector y pantalla; exige estar encendido antes de configurar; puede fallar (lámpara) |
| Subsistema | [`SistemaAudio`](src/main/java/com/thebear/cafeteria/cine/subsistemas/SistemaAudio.java) | Receptor: entrada, 5.1 o estéreo, volumen (valida 0–40) |
| Subsistema | [`ReproductorMedios`](src/main/java/com/thebear/cafeteria/cine/subsistemas/ReproductorMedios.java) | Cargar y reproducir; exige película cargada |
| Apoyo | [`RegistroOperaciones`](src/main/java/com/thebear/cafeteria/cine/subsistemas/RegistroOperaciones.java), [`Pelicula`](src/main/java/com/thebear/cafeteria/cine/Pelicula.java), [`ResultadoOperacion`](src/main/java/com/thebear/cafeteria/cine/fachada/ResultadoOperacion.java) | Bitácora del orden, datos de la película y resultado de cada operación |
| **Cliente** | [`AnfitrionNocheDeCine`](src/main/java/com/thebear/cafeteria/casosdeuso/AnfitrionNocheDeCine.java) | Solo conoce la fachada: `empezarFuncion` = `cine.iniciarPelicula(pelicula)` |

```java
public ResultadoOperacion iniciarPelicula(Pelicula pelicula) {     // CineEnCasaFachada
    luces.atenuar(10);                                             // 1. luces
    video.encenderProyector(); video.bajarPantalla();              // 2. video
    video.seleccionarEntrada("HDMI 1"); video.ajustarModo("cine");
    audio.encender(); audio.seleccionarEntrada("HDMI 1");          // 3. audio
    if (pelicula.sonidoEnvolvente()) audio.activarEnvolvente("5.1"); else audio.usarEstereo();
    audio.ajustarVolumen(18);
    reproductor.encender(); reproductor.cargar(pelicula);          // 4. reproductor
    reproductor.reproducir();                                      //    al final
    …
}

// Cliente: una sola operación
anfitrion.empezarFuncion(pelicula);   // → cine.iniciarPelicula(pelicula)
```

## 3. Complejidad que oculta la fachada

Al anfitrión le basta saber "quiero ver esta película". La fachada le oculta:

| Complejidad oculta | Cómo la resuelve la fachada |
|---|---|
| **Cuántos equipos hay** (4) y cómo se llaman sus métodos | El cliente solo ve `iniciarPelicula` y `terminarPelicula` |
| **12 llamadas** para empezar y 6 para terminar | Una llamada del cliente por operación |
| **El orden** entre subsistemas: luces → video → audio → reproductor; reproducir **al final**; al terminar, detener primero y encender luces al último | La secuencia está escrita una sola vez, en la fachada |
| **El orden dentro** de cada equipo (encender antes de configurar) | La fachada siempre enciende primero |
| **Decisiones según los datos**: 5.1 o estéreo según la película | `if (pelicula.sonidoEnvolvente())` dentro de la fachada |
| **Valores de configuración**: entrada HDMI 1, modo "cine", luz 10 %, volumen 18 | Constantes de la fachada |
| **Qué hacer si algo falla**: apagar lo encendido y encender las luces | `restaurarSala()` y un `ResultadoOperacion` con el motivo |

Así, si mañana cambia el orden (por ejemplo, encender el audio antes que el video) o se agrega una máquina de
palomitas, se modifica **solo** la fachada; el cliente no cambia.

## 4. Lo que la fachada no hace

**No elimina la complejidad: la mueve y la ordena.** Las 12 llamadas siguen ocurriendo (se ven numeradas en la
demostración); cada subsistema sigue validando sus reglas (volumen 0–40, encender antes de configurar, película
cargada antes de reproducir) y puede fallar (la lámpara). La fachada solo pone esa complejidad **detrás de una
puerta** y escribe la secuencia una vez. Por eso:

- **Los subsistemas siguen existiendo y siguen siendo accesibles.** Un técnico puede ajustar el volumen
  directamente en `SistemaAudio` (hay una prueba que lo hace). La fachada es un atajo para el caso común, no una
  jaula; si se necesita algo que la fachada no ofrece, se usa el subsistema.
- **Los fallos de los subsistemas siguen llegando.** La fachada los maneja (restaura la sala), pero no puede hacer
  que el proyector funcione: el resultado informa "la lámpara del proyector está fundida".
- **Hay que mantener la fachada** cuando cambian los subsistemas: si el receptor cambia de método, hay que
  actualizar la fachada (aunque, a cambio, el cliente no se entera).

**No debe concentrar todas las responsabilidades.** El riesgo de una fachada es convertirse en un **objeto dios**
que "sabe hacer todo". En este proyecto se evita así:

| Responsabilidad | Dónde está | Por qué no en la fachada |
|---|---|---|
| Validar el rango de luz y de volumen | `ControlLuces`, `SistemaAudio` | Es conocimiento del equipo; si la fachada lo duplicara, habría dos reglas que mantener |
| Exigir encender antes de configurar | `SistemaVideo`, `SistemaAudio`, `ReproductorMedios` | Protege al equipo también cuando se usa sin la fachada |
| Cómo se enciende un proyector, se baja la pantalla o se carga una película | Cada subsistema | Es su trabajo concreto |
| **Coordinar**: orden, valores por defecto, restaurar ante fallo | `CineEnCasaFachada` | Es lo único que ningún subsistema puede saber por sí solo |

La fachada **no** guarda el estado de los equipos (se lo pregunta a cada uno en `describirSala`), **no** tiene lógica
de negocio de la cafetería (precios, reservas, palomitas) y **no** expone a los subsistemas para que el cliente los
use a través de ella. Su **responsabilidad** es una: coordinar. Si empezara a crecer con funciones ajenas (cobrar
boletos, mandar avisos), habría que dividirla en varias fachadas o mover esa lógica a sus propios servicios.

## 5. Demostración en ejecución

`./scripts/ejecutar.sh` (o **Run** en VS Code):

```text
==============================================
   CAFETERÍA THE BEAR · Patrón Facade
==============================================

▶ CU-15 Organizar la noche de cine  [Facade]
----------------------------------------------
  1) Función de "El último espresso" (118 min, sonido 5.1)
     Sala antes: luces 100 % · proyector apagado, pantalla arriba · audio apagado · reproductor detenido
     Cliente → cine.iniciarPelicula("El último espresso")   [1 sola llamada]
        1. [Luces] atenuar al 10 %
        2. [Video] encender proyector
        3. [Video] bajar pantalla
        4. [Video] entrada HDMI 1
        5. [Video] modo de imagen "cine"
        6. [Audio] encender receptor
        7. [Audio] entrada HDMI 1
        8. [Audio] sonido envolvente 5.1
        9. [Audio] volumen 18
       10. [Reproductor] encender
       11. [Reproductor] cargar "El último espresso" (118 min)
       12. [Reproductor] reproducir
     Resultado: ▶ "El último espresso" en reproducción · 12 pasos en 4 subsistemas
     Sala durante: luces 10 % · proyector encendido, pantalla abajo · audio envolvente 5.1, volumen 18 · reproductor reproduciendo
     Cliente → cine.iniciarPelicula(…) otra vez → Ya hay una película en reproducción; termínela primero (0 pasos)
     Cliente → cine.terminarPelicula()   [1 sola llamada]
        1. [Reproductor] detener
        2. [Reproductor] apagar
        3. [Audio] apagar receptor
        4. [Video] apagar proyector
        5. [Video] subir pantalla
        6. [Luces] encender al 100 %
     Resultado: ■ Función terminada; sala lista con luces al 100 % · 6 pasos en 4 subsistemas
     Sala después: luces 100 % · proyector apagado, pantalla arriba · audio apagado · reproductor detenido
  2) Cortometraje "Tostado a mano" (estéreo) → ▶ "Tostado a mano" en reproducción · 12 pasos; paso 8: [Audio] sonido estéreo
  3) Proyector con la lámpara fundida
     Cliente → cine.iniciarPelicula("El último espresso")
        1. [Luces] atenuar al 10 %
        2. [Video] encender proyector → FALLA: lámpara fundida
        3. [Luces] encender al 100 %
     Resultado: ✗ No se pudo iniciar la película: la lámpara del proyector está fundida; la sala quedó con luces al 100 % · 3 pasos en 2 subsistemas
     Sala después: luces 100 % · proyector apagado, pantalla arriba · audio apagado · reproductor detenido
  Sin fachada, el anfitrión haría 12 llamadas a 4 subsistemas en el orden correcto; con la fachada, 1.
```

| Evidencia | Qué demuestra |
|-----------|---------------|
| "Cliente → cine.iniciarPelicula(…) [1 sola llamada]" y los pasos 1 a 12 | El cliente hace 1 llamada; la fachada coordina 12 en orden (luces → video → audio → reproductor, reproducir al final) |
| "Sala antes / durante / después" | Resultado de la operación en cada subsistema |
| Segunda llamada a `iniciarPelicula` (0 pasos) | La fachada rechaza una operación fuera de lugar sin tocar los equipos |
| `terminarPelicula` (6 pasos) | Orden inverso: detener primero, luces al final |
| Escenario 2, paso 8 "sonido estéreo" | La coordinación se adapta a la película |
| Escenario 3, lámpara fundida | La fachada no elimina el fallo del subsistema, pero lo maneja y deja la sala segura |
| Última línea | 12 llamadas a 4 subsistemas sin fachada, 1 con fachada |

## 6. ¿Cuándo conviene? Ventajas y limitaciones

**Conviene cuando** un conjunto de clases es complicado de usar para el caso común (muchas llamadas, orden estricto),
cuando se quiere que el cliente dependa de una sola entrada en lugar de muchos subsistemas, o para organizar un
sistema en capas (cada capa ofrece una fachada a la de arriba). Ejemplos: "iniciar película", "procesar pedido"
(inventario + pago + envío), SLF4J (*Simple Logging Facade for Java*, una fachada sobre Logback o Log4j), los servicios de aplicación de una arquitectura en
capas, o el botón de la máquina de espresso que coordina molino, bomba y caldera.

**Ventajas:** el cliente usa una operación simple; el orden se escribe una vez y no se repite; bajo acoplamiento
(el cliente no conoce los subsistemas); los subsistemas siguen disponibles para usos avanzados; un punto natural
para manejar fallos y restaurar el estado.

**Limitaciones:** no elimina la complejidad interna, solo la oculta ([sección 4](#4-lo-que-la-fachada-no-hace)); si
concentra demasiadas responsabilidades se vuelve un objeto dios difícil de mantener; ofrece solo los casos comunes;
hay que actualizarla cuando cambian los subsistemas.

## 7. Estructura de carpetas

```text
fa-the-bear/
├── README.md                          ← este documento
├── pom.xml                            ← compilación opcional con Maven
├── lib/                               ← JUnit 4.13.2 y Hamcrest 1.3 (sin internet)
├── scripts/
│   ├── compilar.sh                    ← compila código y pruebas
│   ├── probar.sh                      ← ejecuta las pruebas JUnit
│   ├── ejecutar.sh                    ← ejecuta la demostración
│   ├── generar-diagramas.sh           ← exporta los UML a SVG en docs/uml/
│   └── comun.sh                       ← rutas compartidas por los scripts
├── src/
│   ├── main/java/com/thebear/cafeteria/
│   │   ├── AplicacionCafeteria.java   ← punto de entrada de la demostración
│   │   ├── casosdeuso/
│   │   │   ├── CasoDeUso.java
│   │   │   ├── CasoUsoNocheDeCine.java            ← CU-15 (instala el equipo y muestra resultados)
│   │   │   └── AnfitrionNocheDeCine.java          ← cliente (solo conoce la fachada)
│   │   ├── cine/
│   │   │   ├── Pelicula.java
│   │   │   ├── fachada/
│   │   │   │   ├── CineEnCasaFachada.java         ← FACHADA
│   │   │   │   └── ResultadoOperacion.java
│   │   │   └── subsistemas/
│   │   │       ├── ControlLuces.java              ← luces
│   │   │       ├── SistemaVideo.java              ← proyector y pantalla
│   │   │       ├── SistemaAudio.java              ← receptor y bocinas
│   │   │       ├── ReproductorMedios.java         ← reproductor
│   │   │       ├── RegistroOperaciones.java       ← bitácora del orden
│   │   │       └── FalloSubsistemaException.java
│   │   └── util/Moneda.java                       ← utilidad común del proyecto
│   └── test/java/com/thebear/cafeteria/
│       ├── casosdeuso/CasosDeUsoTest.java
│       └── cine/CriteriosAceptacionFacadeTest.java   ← criterios CA1 a CA4
├── docs/
│   ├── flujo_agentico.md              ← flujo de trabajo asistido y validación humana
│   ├── infografia_patron.png          ← infografía del patrón
│   ├── infografia/                    ← logo, fotos, créditos y generador de la infografía
│   ├── patrones/15-fachada.md         ← guía del patrón
│   └── uml/                           ← ÚNICAMENTE SVG
│       ├── diagrama-clases.svg        ← roles del patrón
│       └── diagrama-secuencia.svg     ← CU-15
├── uml-fuentes/                       ← fuentes editables de los diagramas (.puml) y su README
└── flujo-agentico/
    ├── agentes/                       ← los 6 agentes del flujo
    ├── especificacion-casos-de-uso.md
    ├── orquestador.sh                 ← ejecuta las 7 compuertas de calidad
    └── reportes/reporte-ejecucion.md
```

## 8. Requisitos

- **JDK 17 o superior** (probado con OpenJDK 21). Comprobar con `java -version`.
- **Visual Studio Code** con la extensión *Extension Pack for Java* (Microsoft), o cualquier IDE Java.
- Opcional: **Maven 3.8+**. JUnit y Hamcrest ya vienen en `lib/`, así que los scripts no necesitan internet.
- Opcional, para editar y regenerar diagramas: **PlantUML** (o la extensión *PlantUML* de VS Code), o Graphviz + Python 3.
- Opcional, para regenerar la infografía: Python 3 con Pillow y Google Chrome o Chromium.
- Los equipos del cine son **simulados**: no se necesita hardware ni red.

## 9. Instrucciones para ejecutar

### En Visual Studio Code

1. **File → Open Folder…** y elegir esta carpeta (la que contiene `pom.xml`). Esperar a que abajo diga *Java: Ready*.
2. Abrir `src/main/java/com/thebear/cafeteria/AplicacionCafeteria.java` y presionar **Run** (o **F5**).

### Con los scripts (Linux, macOS o Git Bash en Windows)

```bash
./scripts/compilar.sh
./scripts/ejecutar.sh
```

### En Windows con PowerShell

```powershell
mkdir build\clases
javac -encoding UTF-8 -d build\clases (Get-ChildItem -Recurse src\main\java\*.java).FullName
java -cp build\clases com.thebear.cafeteria.AplicacionCafeteria
```

Si los acentos o los símbolos (`→`, `▶`, `■`, `✗`) se ven mal en la consola de Windows, ejecutar antes `chcp 65001`.

### Con Maven

```bash
mvn -q compile exec:java
```

La salida esperada está en la [sección 5](#5-demostración-en-ejecución).

## 10. Pruebas

```bash
./scripts/compilar.sh && ./scripts/probar.sh     # o: mvn test   ·   en VS Code: 🧪 Testing → ▶ Run Tests
```

```text
=== Ejecutando pruebas JUnit ===
JUnit version 4.13.2
..............
Time: 0.07

OK (14 tests)
```

Las 12 pruebas de [`CriteriosAceptacionFacadeTest`](src/test/java/com/thebear/cafeteria/cine/CriteriosAceptacionFacadeTest.java)
cubren los criterios:

| Criterio | Pruebas |
|----------|---------|
| **CA1** · Interfaz simple que delega en varios subsistemas | `ca1_interfazSimpleSobreVariosSubsistemas` (solo 4 métodos públicos; referencia a los 4 subsistemas), `ca1_delegaEnCadaSubsistema` (los 4 cambian de estado) |
| **CA2** · Coordina en orden y la ejecución muestra orden y resultado | `ca2_iniciarPeliculaRespetaElOrden` (los 12 pasos exactos), `ca2_terminarPeliculaRespetaElOrden`, `ca2_laCoordinacionSeAdaptaALaPelicula`, `ca2_fallaDeUnSubsistemaSeManeja`, `ca2_operacionesFueraDeLugar`, `ca2_laEjecucionMuestraOrdenYResultado` |
| **CA3** · El cliente invoca una sola operación; cada subsistema conserva su responsabilidad | `ca3_elClienteSoloUsaLaFachada` (no importa subsistemas), `ca3_cadaSubsistemaEsIndependiente` (no conocen a la fachada ni entre sí), `ca3_cadaSubsistemaConservaSuResponsabilidad` (sus reglas valen también sin la fachada) |
| **CA4** · README con lo que oculta la fachada y sus límites | `ca4_elReadmeExplicaLoQueOcultaYSusLimites` |

Además: [`CasosDeUsoTest`](src/test/java/com/thebear/cafeteria/casosdeuso/CasosDeUsoTest.java) (2 pruebas que
verifican la salida de la demostración). El flujo completo se comprueba con `./flujo-agentico/orquestador.sh`
([reporte](flujo-agentico/reportes/reporte-ejecucion.md)).

## 11. UML, infografía y flujo agéntico

- **UML** ([`docs/uml/`](docs/uml/)): **únicamente SVG**, como pide la actividad.

  | Diagrama de clases (roles del patrón) | Diagrama de secuencia (CU-15) |
  |---|---|
  | ![Clases](docs/uml/diagrama-clases.svg) | ![Secuencia](docs/uml/diagrama-secuencia.svg) |

  Las fuentes editables (`.puml`) están en [`uml-fuentes/`](uml-fuentes/), fuera de `docs/uml/`; ahí se explica
  cómo modificarlas y volver a exportar a SVG.
- **Infografía** ([`docs/infografia_patron.png`](docs/infografia_patron.png)): definición, funcionamiento, los 12
  pasos ocultos, cuándo usarlo, ventajas y limitaciones, con el logo y fotografías reales.
- **Flujo agéntico** ([`docs/flujo_agentico.md`](docs/flujo_agentico.md)): objetivo, entradas, pasos, agentes y
  herramientas, archivos generados y validación humana.
- **Guía del patrón**: [`docs/patrones/15-fachada.md`](docs/patrones/15-fachada.md).

---

<sub>Proyecto académico. "The Bear" es el nombre de la cafetería del proyecto personal; los equipos del cine y las
películas son simulados. El logo y las fotografías se acreditan en `docs/infografia/fotos/CREDITOS.md`.</sub>
