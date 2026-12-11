# Fuentes editables de los diagramas UML · Patrón Facade

Por requisito de la actividad, **`docs/uml/` contiene únicamente los diagramas en formato SVG**:

| Diagrama | Tipo UML | Entregable (SVG) | Fuente editable |
|----------|----------|------------------|-----------------|
| Roles del patrón Facade | **Clases** | [`docs/uml/diagrama-clases.svg`](../docs/uml/diagrama-clases.svg) | [`diagrama-clases.puml`](diagrama-clases.puml) |
| CU-15 Organizar la noche de cine | **Secuencia** | [`docs/uml/diagrama-secuencia.svg`](../docs/uml/diagrama-secuencia.svg) | [`diagrama-secuencia.puml`](diagrama-secuencia.puml) |

Las fuentes viven aquí, en `uml-fuentes/`, para que los diagramas se puedan **editar** sin mezclar otros
formatos con los entregables.

## Cómo editar y regenerar

```bash
./scripts/generar-diagramas.sh        # escribe solo los .svg en docs/uml/
```

- **Con PlantUML instalado** (comando `plantuml`, o `PLANTUML_JAR=/ruta/plantuml.jar`), el script exporta a SVG
  directamente desde los `.puml`.
- **Sin PlantUML**, usa las fuentes equivalentes de [`exportacion/`](exportacion/): Graphviz (`.dot`) para el
  diagrama de clases y un script de Python para el de secuencia. Así se generaron los SVG incluidos, porque en
  el entorno donde se construyó el proyecto no se pudo ejecutar PlantUML. El contenido (clases, roles,
  relaciones y mensajes) es el mismo que el de los `.puml`.
- En **VS Code**, con la extensión *PlantUML* (jebbs.plantuml): abrir el `.puml` → `Alt+D` para la vista
  previa → *Export Current Diagram* → **SVG**, y guardarlo en `docs/uml/`.

## Roles del patrón en el diagrama de clases

| Estereotipo | Elemento | Rol |
|-------------|----------|-----|
| `«Fachada»` | `CineEnCasaFachada` | Operaciones simples; coordina el orden (en rojo) |
| `«Subsistema»` | `ControlLuces`, `SistemaVideo`, `SistemaAudio`, `ReproductorMedios` | Una responsabilidad concreta cada uno (recuadro punteado) |
| `«Cliente»` | `AnfitrionNocheDeCine` | Solo conoce la fachada |

La flecha roja gruesa "1 sola operación" va del cliente a la fachada; las flechas numeradas 1 a 4 muestran el orden
en que la fachada usa a los subsistemas. Ningún subsistema tiene flechas hacia la fachada ni hacia otro subsistema.

## Diagrama de secuencia

Muestra `iniciarPelicula`: el anfitrión hace una sola llamada y la fachada envía las 12 llamadas numeradas a los
subsistemas en orden (luces → video → audio → reproductor), con `reproducir()` al final, y devuelve el resultado.
