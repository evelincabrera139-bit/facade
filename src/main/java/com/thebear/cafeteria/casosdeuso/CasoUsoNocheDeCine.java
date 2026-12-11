package com.thebear.cafeteria.casosdeuso;

import com.thebear.cafeteria.cine.Pelicula;
import com.thebear.cafeteria.cine.fachada.CineEnCasaFachada;
import com.thebear.cafeteria.cine.fachada.ResultadoOperacion;
import com.thebear.cafeteria.cine.subsistemas.ControlLuces;
import com.thebear.cafeteria.cine.subsistemas.RegistroOperaciones;
import com.thebear.cafeteria.cine.subsistemas.ReproductorMedios;
import com.thebear.cafeteria.cine.subsistemas.SistemaAudio;
import com.thebear.cafeteria.cine.subsistemas.SistemaVideo;

import java.util.ArrayList;
import java.util.List;

/**
 * <b>CU-15 · Organizar la noche de cine</b> — patrón <b>Facade</b>.
 *
 * <p>Los jueves, el salón de The Bear se convierte en sala de cine. El anfitrión empieza y
 * termina la función con una sola operación de la fachada; la fachada coordina luces, video,
 * audio y reproductor en el orden correcto. Este caso de uso solo instala el equipo (arma la
 * fachada) y muestra los resultados.</p>
 */
public final class CasoUsoNocheDeCine implements CasoDeUso {

    /** Largometraje con sonido 5.1. */
    public static final Pelicula LARGOMETRAJE = new Pelicula("El último espresso", 118, true);

    /** Cortometraje con sonido estéreo. */
    public static final Pelicula CORTOMETRAJE = new Pelicula("Tostado a mano", 14, false);

    /** Crea el caso de uso. */
    public CasoUsoNocheDeCine() {
    }

    /** {@inheritDoc} */
    @Override
    public String obtenerNombre() {
        return "CU-15 Organizar la noche de cine";
    }

    /** {@inheritDoc} */
    @Override
    public String obtenerPatron() {
        return "Facade";
    }

    /** {@inheritDoc} */
    @Override
    public List<String> ejecutar() {
        List<String> bitacora = new ArrayList<>();

        // Escenario 1: función completa.
        RegistroOperaciones registro = new RegistroOperaciones();
        CineEnCasaFachada cine = CineEnCasaFachada.instalarEnSalon(registro);
        AnfitrionNocheDeCine anfitrion = new AnfitrionNocheDeCine(cine);
        bitacora.add("1) Función de \"" + LARGOMETRAJE.titulo() + "\" (" + LARGOMETRAJE.duracionMinutos()
                + " min, sonido 5.1)");
        bitacora.add("   Sala antes: " + cine.describirSala());
        bitacora.add("   Cliente → cine.iniciarPelicula(\"" + LARGOMETRAJE.titulo() + "\")   [1 sola llamada]");
        ResultadoOperacion inicio = anfitrion.empezarFuncion(LARGOMETRAJE);
        agregarPasos(bitacora, inicio);
        bitacora.add("   Sala durante: " + cine.describirSala());
        ResultadoOperacion repetido = anfitrion.empezarFuncion(LARGOMETRAJE);
        bitacora.add("   Cliente → cine.iniciarPelicula(…) otra vez → " + repetido.mensaje()
                + " (" + repetido.pasos().size() + " pasos)");
        bitacora.add("   Cliente → cine.terminarPelicula()   [1 sola llamada]");
        agregarPasos(bitacora, anfitrion.cerrarFuncion());
        bitacora.add("   Sala después: " + cine.describirSala());

        // Escenario 2: la fachada adapta la coordinación a la película.
        RegistroOperaciones registro2 = new RegistroOperaciones();
        AnfitrionNocheDeCine anfitrion2 = new AnfitrionNocheDeCine(CineEnCasaFachada.instalarEnSalon(registro2));
        ResultadoOperacion corto = anfitrion2.empezarFuncion(CORTOMETRAJE);
        String pasoAudio = corto.pasos().stream().filter(p -> p.contains("sonido")).findFirst().orElse("?");
        bitacora.add("2) Cortometraje \"" + CORTOMETRAJE.titulo() + "\" (estéreo) → " + corto.mensaje()
                + " · " + corto.pasos().size() + " pasos; paso " + (corto.pasos().indexOf(pasoAudio) + 1)
                + ": " + pasoAudio);

        // Escenario 3: un subsistema falla y la fachada deja la sala en estado seguro.
        RegistroOperaciones registro3 = new RegistroOperaciones();
        CineEnCasaFachada cineConFalla = new CineEnCasaFachada(new ControlLuces(registro3),
                new SistemaVideo(registro3, true), new SistemaAudio(registro3),
                new ReproductorMedios(registro3), registro3);
        bitacora.add("3) Proyector con la lámpara fundida");
        bitacora.add("   Cliente → cine.iniciarPelicula(\"" + LARGOMETRAJE.titulo() + "\")");
        agregarPasos(bitacora, new AnfitrionNocheDeCine(cineConFalla).empezarFuncion(LARGOMETRAJE));
        bitacora.add("   Sala después: " + cineConFalla.describirSala());

        bitacora.add("Sin fachada, el anfitrión haría " + inicio.pasos().size() + " llamadas a "
                + contarSubsistemas(inicio) + " subsistemas en el orden correcto; con la fachada, 1.");
        return bitacora;
    }

    /**
     * Agrega a la bitácora los pasos numerados y el resultado de una operación.
     *
     * @param bitacora  dónde escribir
     * @param resultado resultado de la fachada
     */
    private static void agregarPasos(List<String> bitacora, ResultadoOperacion resultado) {
        List<String> pasos = resultado.pasos();
        for (int i = 0; i < pasos.size(); i++) {
            bitacora.add(String.format("     %2d. %s", i + 1, pasos.get(i)));
        }
        bitacora.add("   Resultado: " + (resultado.exitosa() ? "" : "✗ ") + resultado.mensaje() + " · "
                + pasos.size() + " pasos en " + contarSubsistemas(resultado) + " subsistemas");
    }

    /**
     * Cuántos subsistemas distintos participaron en una operación.
     *
     * @param resultado resultado de la fachada
     * @return número de subsistemas
     */
    private static long contarSubsistemas(ResultadoOperacion resultado) {
        return resultado.pasos().stream().map(p -> p.substring(0, p.indexOf(']') + 1)).distinct().count();
    }
}
