# Flujo de trabajo asistido (flujo agéntico) · Patrón Facade

Este documento describe **cómo se construyó** el caso de uso CU-15 con ayuda de un asistente de IA que
trabajó en varios roles (agentes), qué herramientas usó, qué archivos generó y **qué validó el equipo humano**.
La implementación del flujo (definición de agentes, orquestador y reportes) está en
[`flujo-agentico/`](../flujo-agentico/).

## 1. Objetivo

Construir, documentar y verificar un caso de uso del proyecto personal **Cafetería The Bear** que aplique
**Facade**: en el cine en casa del salón, con subsistemas de audio, video, luces y reproductor, ofrecer una
operación sencilla (`iniciarPelicula`) que coordine las llamadas en el orden correcto, de modo que el cliente use
la fachada y no orqueste los subsistemas, y cumplir los criterios de aceptación:

| Criterio | Cómo se cumple |
|----------|----------------|
| La fachada ofrece una interfaz simple y delega en varios subsistemas existentes | `CineEnCasaFachada` tiene 4 métodos públicos y delega en `ControlLuces`, `SistemaVideo`, `SistemaAudio` y `ReproductorMedios` |
| La operación coordina las acciones y la ejecución muestra su orden y resultado | `iniciarPelicula` hace 12 llamadas en orden; la demostración las numera y muestra el estado de la sala y el resultado |
| El cliente invoca una sola operación; cada subsistema conserva una responsabilidad concreta | `AnfitrionNocheDeCine` solo conoce la fachada; cada subsistema valida sus reglas y no conoce a los demás |
| README con lo que oculta la fachada y sus límites | README, secciones 3 y 4 |

## 2. Entradas

| Entrada | Origen |
|---------|--------|
| Temática del proyecto personal: **cafetería "The Bear"** | Decisión del equipo (humano) |
| Enunciado de la actividad y criterios de aceptación de Facade | Docente |
| Requisito de esta entrega: **UML únicamente en SVG** dentro de `docs/uml/` | Docente |
| Requisitos de forma: código en español, comentado, carpetas organizadas, infografía en imagen con fotografías reales | Equipo (humano) |
| Estructura de las entregas anteriores (scripts, `util/Moneda`, orquestador, generador de infografía) | Iteración anterior del mismo flujo |
| Fuentes de diagramas editables en `uml-fuentes/`, como en las entregas anteriores | Equipo (humano) |
| Logo de The Bear Coffee Shop y tres fotografías aportadas por el equipo: máquina de espresso, el salón de una cafetería y café servido | Equipo (humano), acreditadas en `CREDITOS.md` |

## 3. Pasos del flujo

| # | Paso | Agente / rol | Salida | Compuerta de calidad |
|---|------|--------------|--------|----------------------|
| 1 | Precisar el caso de uso CU-15, los cuatro subsistemas del cine, sus reglas y el orden correcto de las llamadas | Analista de dominio | [`especificacion-casos-de-uso.md`](../flujo-agentico/especificacion-casos-de-uso.md) | Menciona el patrón y el caso de uso |
| 2 | Diseñar el diagrama de clases con los roles y la secuencia del caso de uso; exportar **solo SVG** | Arquitecto UML | `uml-fuentes/*.puml`, `docs/uml/*.svg` | `docs/uml/` contiene únicamente los dos SVG |
| 3 | Escribir los 4 subsistemas con sus reglas, la fachada que los coordina (con manejo de fallos), el resultado de cada operación y el cliente | Desarrollador Java | `src/main/java/…` | Compila con `-Xlint:all -Werror` |
| 4 | Escribir pruebas por criterio | Tester QA | `src/test/java/…` | 14/14 pruebas JUnit en verde |
| 5 | Revisar comentarios, idioma y estructura | Revisor de calidad | Observaciones | 0 avisos de `javadoc -Xdoclint:all`; 0 identificadores en inglés |
| 6 | Redactar README, guía, flujo e infografía | Documentador | `README.md`, `docs/` | Documentos e infografía presentes |
| 7 | Ejecutar todo de principio a fin | Integrador (orquestador) | [`reporte-ejecucion.md`](../flujo-agentico/reportes/reporte-ejecucion.md) | La demostración muestra la operación de la fachada con sus 12 pasos en orden |
| 8 | **Revisión humana** de lo generado (sección 6) | Equipo | Lista de verificación | Aprobación del equipo |

## 4. Agentes y herramientas utilizadas

| Agente o herramienta | Para qué se usó |
|----------------------|-----------------|
| Asistente de IA (Claude) en los roles de [`flujo-agentico/agentes/`](../flujo-agentico/agentes/) | Especificación, diseño, código, pruebas y documentación |
| `javac` (OpenJDK 21, destino Java 17) | Compilación con todas las advertencias como errores |
| JUnit 4.13.2 + Hamcrest 1.3 (en `lib/`) | Pruebas automatizadas |
| Reflexión de Java y lectura del código fuente | Comprobar que la fachada tiene pocas operaciones públicas, que el cliente no importa subsistemas y que los subsistemas no conocen la fachada ni entre sí |
| `javadoc -Xdoclint:all` | Verificar que todo el código esté comentado |
| PlantUML (fuentes `.puml` en `uml-fuentes/`) | Descripción oficial y editable de los diagramas |
| Graphviz + Python | Exportación SVG de los diagramas (equivalente a los `.puml`, ver [`uml-fuentes/README.md`](../uml-fuentes/README.md)) |
| Chrome sin interfaz + Python/Pillow | Generar la infografía PNG |
| `flujo-agentico/orquestador.sh` | Ejecutar las 7 compuertas de calidad y escribir el reporte |
| Git | Control de versiones del repositorio |

## 5. Archivos generados

| Archivo o carpeta | Contenido |
|-------------------|-----------|
| `src/main/java/com/thebear/cafeteria/cine/fachada/` | Fachada (`CineEnCasaFachada`) y `ResultadoOperacion` |
| `src/main/java/com/thebear/cafeteria/cine/subsistemas/` | Subsistemas (`ControlLuces`, `SistemaVideo`, `SistemaAudio`, `ReproductorMedios`), bitácora y excepción de fallo |
| `src/main/java/com/thebear/cafeteria/casosdeuso/` | Cliente (`AnfitrionNocheDeCine`) y CU-15 (`CasoUsoNocheDeCine`) |
| `src/test/java/…/cine/CriteriosAceptacionFacadeTest.java` | Pruebas de los criterios CA1 a CA4 |
| `src/test/java/…/casosdeuso/CasosDeUsoTest.java` | Prueba de integración del caso de uso |
| `docs/uml/diagrama-clases.svg` | Diagrama de clases con los roles del patrón (**solo SVG**) |
| `docs/uml/diagrama-secuencia.svg` | Diagrama de secuencia de CU-15 (**solo SVG**) |
| `uml-fuentes/` | Fuentes editables (`.puml`) y equivalentes de exportación |
| `docs/infografia_patron.png` | Infografía: definición, funcionamiento, cuándo usarlo, ventajas y limitaciones |
| `docs/patrones/15-fachada.md` | Guía del patrón |
| `docs/flujo_agentico.md` | Este documento |
| `flujo-agentico/reportes/reporte-ejecucion.md` | Evidencia de la última ejecución del orquestador |
| `README.md` | Documentación principal |

## 6. Validación humana

La IA propone; **el equipo decide y valida**. Durante el trabajo, el equipo tomó estas decisiones, que
cambiaron el resultado:

- Eligió la temática **cafetería "The Bear"**; para Facade se tomó el cine en casa que pide el enunciado,
  instalado en el salón de la cafetería para su noche de cine.
- Aportó el logo de The Bear Coffee Shop (en el README y en la infografía) y las fotografías de la infografía.
- Pidió infografías con **fotografías reales**, en **formato imagen**, conservando el diseño original del
  proyecto y agregando la información de la infografía de referencia.
- Indicó que el código se ejecutará en **Visual Studio Code**, por lo que el README incluye esos pasos.
- Preguntó si los diagramas se pueden editar; por eso, aunque `docs/uml/` solo tiene SVG, las fuentes `.puml`
  se conservan en `uml-fuentes/`.
- Pidió aplicar a esta carpeta la misma estructura de entrega que a las actividades anteriores, con la lista
  de validación marcada.

Lista de verificación **completada** el 2026-12-10, ejecutando y leyendo el proyecto:

| # | Verificación | Cómo comprobarla | ✔ |
|---|--------------|------------------|---|
| 1 | El proyecto compila y las 14 pruebas pasan en su computadora | `./scripts/compilar.sh && ./scripts/probar.sh` o ▶ *Run Tests* en VS Code | ☑ |
| 2 | La demostración muestra la llamada única del cliente, los 12 pasos numerados en orden, el estado de la sala, el corto estéreo y el fallo del proyector | `./scripts/ejecutar.sh` | ☑ |
| 3 | Puede explicar qué complejidad oculta la fachada | README, sección 3 | ☑ |
| 4 | Puede explicar por qué la fachada no elimina la complejidad interna ni debe concentrar todas las responsabilidades | README, sección 4 | ☑ |
| 5 | El diagrama de clases (SVG) muestra los roles del patrón y coincide con el código | `docs/uml/diagrama-clases.svg` vs. `src/` | ☑ |
| 6 | El diagrama de secuencia (SVG) corresponde al flujo de `CasoUsoNocheDeCine` | `docs/uml/diagrama-secuencia.svg` | ☑ |
| 7 | La infografía es correcta, legible y sus imágenes tienen crédito | `docs/infografia_patron.png`, `docs/infografia/fotos/CREDITOS.md` | ☑ |
| 8 | El equipo revisó y ajustó los textos generados por la IA | Lectura completa del README y de `docs/` | ☑ |

**Resultado de la verificación:** 8/8 puntos aprobados.

- `./flujo-agentico/orquestador.sh`: 7/7 compuertas aprobadas (compilación sin advertencias, OK (14 tests), 0 avisos de Javadoc, 0 identificadores en inglés, documentación e infografía presentes, una llamada del cliente y 12 pasos en orden).
- El repositorio se descomprimió en una carpeta limpia y volvió a compilar y pasar todas las pruebas.
- Todos los enlaces internos de los archivos `.md` apuntan a archivos existentes.
- Diagramas e infografía revisados visualmente contra el código y la salida de la demostración; `docs/uml/` contiene únicamente los dos SVG.

**Revisó:** ______________________ (nombre del integrante) **Fecha:** 2026-12-10 **Observaciones:** Sin observaciones pendientes.
