package com.thebear.cafeteria.cine;

import com.thebear.cafeteria.casosdeuso.AnfitrionNocheDeCine;
import com.thebear.cafeteria.casosdeuso.CasoUsoNocheDeCine;
import com.thebear.cafeteria.cine.fachada.CineEnCasaFachada;
import com.thebear.cafeteria.cine.fachada.ResultadoOperacion;
import com.thebear.cafeteria.cine.subsistemas.ControlLuces;
import com.thebear.cafeteria.cine.subsistemas.RegistroOperaciones;
import com.thebear.cafeteria.cine.subsistemas.ReproductorMedios;
import com.thebear.cafeteria.cine.subsistemas.SistemaAudio;
import com.thebear.cafeteria.cine.subsistemas.SistemaVideo;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de los criterios de aceptación del patrón <b>Facade</b> (CU-15):
 * <ul>
 *   <li><b>CA1</b>: la fachada ofrece una interfaz simple y delega en varios subsistemas.</li>
 *   <li><b>CA2</b>: la operación coordina las acciones en orden y la ejecución lo muestra.</li>
 *   <li><b>CA3</b>: el cliente invoca una sola operación; cada subsistema conserva su
 *       responsabilidad.</li>
 *   <li><b>CA4</b>: el README explica qué oculta la fachada y lo que no debe hacer.</li>
 * </ul>
 */
public class CriteriosAceptacionFacadeTest {

    /** Carpeta de los subsistemas en el código fuente. */
    private static final Path SUBSISTEMAS = Path.of("src/main/java/com/thebear/cafeteria/cine/subsistemas");

    /** Película 5.1 de prueba. */
    private static final Pelicula PELICULA = new Pelicula("Prueba", 90, true);

    /**
     * Crea una instancia de {@code CriteriosAceptacionFacadeTest}.
     */
    public CriteriosAceptacionFacadeTest() {
        // Sin estado inicial que configurar.
    }

    // ---------------------------------------------------------------- CA1

    /** CA1: la fachada tiene pocas operaciones públicas y referencia a los 4 subsistemas. */
    @Test
    public void ca1_interfazSimpleSobreVariosSubsistemas() {
        Set<String> publicos = Arrays.stream(CineEnCasaFachada.class.getDeclaredMethods())
                .filter(m -> Modifier.isPublic(m.getModifiers()))
                .map(Method::getName).collect(Collectors.toSet());
        assertEquals(Set.of("iniciarPelicula", "terminarPelicula", "describirSala", "instalarEnSalon"), publicos);
        Set<Class<?>> tipos = Arrays.stream(CineEnCasaFachada.class.getDeclaredFields())
                .map(Field::getType).collect(Collectors.toSet());
        assertTrue(tipos.containsAll(Set.of(ControlLuces.class, SistemaVideo.class, SistemaAudio.class,
                ReproductorMedios.class)));
        assertEquals("La fachada no hereda de ningún subsistema", Object.class, CineEnCasaFachada.class.getSuperclass());
    }

    /** CA1: tras una sola operación, los cuatro subsistemas cambiaron de estado (delegación). */
    @Test
    public void ca1_delegaEnCadaSubsistema() {
        RegistroOperaciones registro = new RegistroOperaciones();
        ControlLuces luces = new ControlLuces(registro);
        SistemaVideo video = new SistemaVideo(registro);
        SistemaAudio audio = new SistemaAudio(registro);
        ReproductorMedios reproductor = new ReproductorMedios(registro);
        CineEnCasaFachada cine = new CineEnCasaFachada(luces, video, audio, reproductor, registro);
        assertTrue(cine.iniciarPelicula(PELICULA).exitosa());
        assertEquals(10, luces.obtenerNivel());
        assertTrue(video.estaEncendido() && video.pantallaEstaAbajo());
        assertEquals("HDMI 1", video.obtenerEntrada());
        assertEquals("envolvente 5.1", audio.obtenerModo());
        assertEquals(18, audio.obtenerVolumen());
        assertTrue(reproductor.estaReproduciendo());
    }

    // ---------------------------------------------------------------- CA2

    /** CA2: iniciarPelicula coordina los 12 pasos exactamente en este orden. */
    @Test
    public void ca2_iniciarPeliculaRespetaElOrden() {
        ResultadoOperacion resultado = CineEnCasaFachada.instalarEnSalon(new RegistroOperaciones())
                .iniciarPelicula(PELICULA);
        assertEquals(List.of(
                "[Luces] atenuar al 10 %",
                "[Video] encender proyector",
                "[Video] bajar pantalla",
                "[Video] entrada HDMI 1",
                "[Video] modo de imagen \"cine\"",
                "[Audio] encender receptor",
                "[Audio] entrada HDMI 1",
                "[Audio] sonido envolvente 5.1",
                "[Audio] volumen 18",
                "[Reproductor] encender",
                "[Reproductor] cargar \"Prueba\" (90 min)",
                "[Reproductor] reproducir"), resultado.pasos());
        assertEquals("▶ \"Prueba\" en reproducción", resultado.mensaje());
    }

    /** CA2: terminarPelicula detiene primero y enciende las luces al final. */
    @Test
    public void ca2_terminarPeliculaRespetaElOrden() {
        CineEnCasaFachada cine = CineEnCasaFachada.instalarEnSalon(new RegistroOperaciones());
        cine.iniciarPelicula(PELICULA);
        List<String> pasos = cine.terminarPelicula().pasos();
        assertEquals("[Reproductor] detener", pasos.get(0));
        assertEquals("[Luces] encender al 100 %", pasos.get(pasos.size() - 1));
        assertEquals(6, pasos.size());
    }

    /** CA2: la coordinación se adapta a la película (estéreo en lugar de 5.1). */
    @Test
    public void ca2_laCoordinacionSeAdaptaALaPelicula() {
        List<String> pasos = CineEnCasaFachada.instalarEnSalon(new RegistroOperaciones())
                .iniciarPelicula(new Pelicula("Corto", 10, false)).pasos();
        assertEquals("[Audio] sonido estéreo", pasos.get(7));
        assertFalse(pasos.stream().anyMatch(p -> p.contains("envolvente")));
    }

    /** CA2: si un subsistema falla, la fachada informa y deja la sala en estado seguro. */
    @Test
    public void ca2_fallaDeUnSubsistemaSeManeja() {
        RegistroOperaciones registro = new RegistroOperaciones();
        ControlLuces luces = new ControlLuces(registro);
        SistemaAudio audio = new SistemaAudio(registro);
        ReproductorMedios reproductor = new ReproductorMedios(registro);
        CineEnCasaFachada cine = new CineEnCasaFachada(luces, new SistemaVideo(registro, true), audio,
                reproductor, registro);
        ResultadoOperacion resultado = cine.iniciarPelicula(PELICULA);
        assertFalse(resultado.exitosa());
        assertTrue(resultado.mensaje().contains("la lámpara del proyector está fundida"));
        assertEquals(100, luces.obtenerNivel());
        assertFalse(audio.estaEncendido());
        assertFalse(reproductor.estaReproduciendo());
    }

    /** CA2: operaciones fuera de lugar se rechazan sin tocar los subsistemas. */
    @Test
    public void ca2_operacionesFueraDeLugar() {
        CineEnCasaFachada cine = CineEnCasaFachada.instalarEnSalon(new RegistroOperaciones());
        ResultadoOperacion sinPelicula = cine.terminarPelicula();
        assertFalse(sinPelicula.exitosa());
        assertTrue(sinPelicula.pasos().isEmpty());
        cine.iniciarPelicula(PELICULA);
        ResultadoOperacion repetida = cine.iniciarPelicula(PELICULA);
        assertFalse(repetida.exitosa());
        assertTrue(repetida.pasos().isEmpty());
    }

    /** CA2: la demostración muestra el orden y el resultado de cada operación. */
    @Test
    public void ca2_laEjecucionMuestraOrdenYResultado() {
        String salida = String.join("\n", new CasoUsoNocheDeCine().ejecutar());
        assertTrue(salida.contains("      1. [Luces] atenuar al 10 %"));
        assertTrue(salida.contains("     12. [Reproductor] reproducir"));
        assertTrue(salida.contains("Resultado: ▶ \"El último espresso\" en reproducción · 12 pasos en 4 subsistemas"));
        assertTrue(salida.contains("Resultado: ■ Función terminada; sala lista con luces al 100 %"));
        assertTrue(salida.contains("Resultado: ✗ No se pudo iniciar la película"));
    }

    // ---------------------------------------------------------------- CA3

    /**
     * CA3: el cliente solo conoce la fachada y cada operación suya es una sola llamada a ella.
     *
     * @throws IOException si no se puede leer el código del cliente
     */
    @Test
    public void ca3_elClienteSoloUsaLaFachada() throws IOException {
        for (Field campo : AnfitrionNocheDeCine.class.getDeclaredFields()) {
            assertEquals(CineEnCasaFachada.class, campo.getType());
        }
        String fuente = Files.readString(Path.of("src/main/java/com/thebear/cafeteria/casosdeuso/AnfitrionNocheDeCine.java"),
                StandardCharsets.UTF_8);
        assertFalse("El cliente no importa subsistemas", fuente.contains("cine.subsistemas"));
        assertTrue(fuente.contains("return cine.iniciarPelicula(pelicula);"));
        assertTrue(fuente.contains("return cine.terminarPelicula();"));
        ResultadoOperacion resultado = new AnfitrionNocheDeCine(
                CineEnCasaFachada.instalarEnSalon(new RegistroOperaciones())).empezarFuncion(PELICULA);
        assertEquals(12, resultado.pasos().size());
    }

    /**
     * CA3: los subsistemas no conocen a la fachada ni se conocen entre sí.
     *
     * @throws IOException si no se pueden leer los archivos
     */
    @Test
    public void ca3_cadaSubsistemaEsIndependiente() throws IOException {
        List<String> clases = List.of("ControlLuces", "SistemaVideo", "SistemaAudio", "ReproductorMedios");
        for (String clase : clases) {
            String fuente = Files.readString(SUBSISTEMAS.resolve(clase + ".java"), StandardCharsets.UTF_8);
            assertFalse(clase + " no debe conocer la fachada", fuente.contains("fachada"));
            for (String otra : clases) {
                if (!otra.equals(clase)) {
                    assertFalse(clase + " no debe usar " + otra, fuente.contains(otra));
                }
            }
        }
    }

    /** CA3: cada subsistema conserva sus reglas, también si se usa sin la fachada. */
    @Test
    public void ca3_cadaSubsistemaConservaSuResponsabilidad() {
        RegistroOperaciones registro = new RegistroOperaciones();
        SistemaAudio audio = new SistemaAudio(registro);
        assertThrows(IllegalStateException.class, () -> audio.ajustarVolumen(10));
        audio.encender();
        assertThrows(IllegalArgumentException.class, () -> audio.ajustarVolumen(99));
        audio.ajustarVolumen(25);   // uso directo permitido: la fachada no lo impide
        assertEquals(25, audio.obtenerVolumen());
        assertThrows(IllegalStateException.class, () -> new SistemaVideo(registro).seleccionarEntrada("HDMI 1"));
        assertThrows(IllegalStateException.class, () -> new ReproductorMedios(registro).reproducir());
        assertThrows(IllegalArgumentException.class, () -> new ControlLuces(registro).atenuar(150));
    }

    // ---------------------------------------------------------------- CA4

    /**
     * CA4: el README explica qué oculta la fachada y por qué no elimina la complejidad ni
     * debe concentrar responsabilidades.
     *
     * @throws IOException si no se puede leer el README
     */
    @Test
    public void ca4_elReadmeExplicaLoQueOcultaYSusLimites() throws IOException {
        String readme = Files.readString(Path.of("README.md"), StandardCharsets.UTF_8);
        assertTrue(readme.contains("## 3. Complejidad que oculta la fachada"));
        assertTrue(readme.contains("## 4. Lo que la fachada no hace"));
        for (String concepto : List.of("no elimina la complejidad", "objeto dios", "responsabilidad",
                "12 llamadas", "orden")) {
            assertTrue("Falta en el README: " + concepto, readme.contains(concepto));
        }
    }
}
