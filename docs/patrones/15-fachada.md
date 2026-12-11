# Facade (Fachada)

> Patrón estructural (GoF) · Caso de uso: **CU-15 Organizar la noche de cine** · Paquetes: `com.thebear.cafeteria.cine.fachada`, `com.thebear.cafeteria.cine.subsistemas`

![Máquina de espresso sirviendo en una taza blanca.](../infografia/fotos/fachada-espresso.jpg)
*Un botón de la máquina de espresso coordina molino, bomba y caldera: eso es una fachada. Imagen aportada por el equipo (uso académico), ver [créditos](../infografia/fotos/CREDITOS.md).*

📊 **Infografía (imagen):** [`../infografia_patron.png`](../infografia_patron.png)

## 1. Definición conceptual

**Proporciona una interfaz unificada y simple para un conjunto de interfaces de un subsistema** (GoF). Define una
interfaz de más alto nivel que facilita su uso, sin reemplazar a los subsistemas.

## 2. Problema en la Cafetería The Bear

Para empezar la noche de cine hay que hacer 12 llamadas a 4 equipos (luces, video, audio y reproductor) en un orden
estricto. Si cada anfitrión lo hiciera por su cuenta, repetiría la secuencia y se equivocaría en el orden.

## 3. Solución aplicada

`CineEnCasaFachada` ofrece `iniciarPelicula(pelicula)` y `terminarPelicula()`, que coordinan a los subsistemas en el
orden correcto y manejan los fallos. El cliente, `AnfitrionNocheDeCine`, solo conoce la fachada.

## 4. Participantes

| Rol en el patrón | Clase | Responsabilidad |
|---|---|---|
| Fachada | `CineEnCasaFachada` | Coordinar: orden, valores por defecto, restaurar ante fallo. |
| Subsistema | `ControlLuces` | Nivel de luz. |
| Subsistema | `SistemaVideo` | Proyector y pantalla. |
| Subsistema | `SistemaAudio` | Receptor, 5.1 o estéreo, volumen. |
| Subsistema | `ReproductorMedios` | Cargar y reproducir. |
| Cliente | `AnfitrionNocheDeCine` | Una sola llamada por operación. |

## 5. Diagramas UML

![Diagrama de clases de Facade](../uml/diagrama-clases.svg)

Diagrama de secuencia del caso de uso: [`../uml/diagrama-secuencia.svg`](../uml/diagrama-secuencia.svg)

Fuente editable: [`uml-fuentes/diagrama-clases.puml`](../../uml-fuentes/diagrama-clases.puml)

## 6. Fragmento clave del código

```java
// Cliente: una sola operación
anfitrion.empezarFuncion(pelicula);         // → cine.iniciarPelicula(pelicula)

// Dentro de la fachada: 12 llamadas en orden
luces.atenuar(10);
video.encenderProyector(); …
audio.encender(); …
reproductor.cargar(pelicula);
reproductor.reproducir();                  // al final
```

## 7. Ventajas

- El cliente usa una operación simple y no conoce los subsistemas.
- El orden se escribe una sola vez.
- Los subsistemas siguen disponibles para usos avanzados.

## 8. Limitaciones

- No elimina la complejidad interna, solo la oculta.
- Si concentra demasiadas responsabilidades, se vuelve un objeto dios.
- Hay que actualizarla cuando cambian los subsistemas.

## 9. ¿Cuándo usarlo?

Cuando el caso común exige muchas llamadas en orden a varios subsistemas y el cliente no necesita conocerlos.

## 10. Cómo comprobarlo

```bash
./scripts/compilar.sh && ./scripts/ejecutar.sh
```

Pruebas: [`src/test/java/com/thebear/cafeteria/cine/CriteriosAceptacionFacadeTest.java`](../../src/test/java/com/thebear/cafeteria/cine/CriteriosAceptacionFacadeTest.java)

Qué oculta y qué no hace: [README, secciones 3 y 4](../../README.md#3-complejidad-que-oculta-la-fachada).

## 11. Infografía

![Infografía del patrón Facade](../infografia_patron.png)

---
[← Volver al README](../../README.md)
