package com.thebear.cafeteria.casosdeuso;

import com.thebear.cafeteria.cine.Pelicula;
import com.thebear.cafeteria.cine.fachada.CineEnCasaFachada;
import com.thebear.cafeteria.cine.fachada.ResultadoOperacion;

import java.util.Objects;

/**
 * <b>Cliente</b> del patrón Facade: el anfitrión de la noche de cine en el salón.
 *
 * <p>Solo conoce la fachada. Para empezar la función invoca <b>una sola operación</b>
 * ({@code iniciarPelicula}); no sabe que existen luces, proyector, receptor ni reproductor,
 * ni en qué orden hay que usarlos.</p>
 */
public final class AnfitrionNocheDeCine {

    /** La única dependencia del cliente: la fachada. */
    private final CineEnCasaFachada cine;

    /**
     * Crea el anfitrión.
     *
     * @param cine fachada del cine en casa
     */
    public AnfitrionNocheDeCine(CineEnCasaFachada cine) {
        this.cine = Objects.requireNonNull(cine, "El anfitrión necesita la fachada del cine");
    }

    /**
     * Empieza la función con una sola llamada a la fachada.
     *
     * @param pelicula película elegida
     * @return resultado con los pasos coordinados por la fachada
     */
    public ResultadoOperacion empezarFuncion(Pelicula pelicula) {
        return cine.iniciarPelicula(pelicula);
    }

    /**
     * Termina la función con una sola llamada a la fachada.
     *
     * @return resultado con los pasos coordinados por la fachada
     */
    public ResultadoOperacion cerrarFuncion() {
        return cine.terminarPelicula();
    }
}
