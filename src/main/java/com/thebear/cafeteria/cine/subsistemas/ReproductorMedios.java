package com.thebear.cafeteria.cine.subsistemas;

import com.thebear.cafeteria.cine.Pelicula;

import java.util.Objects;

/**
 * <b>Subsistema</b>: reproductor de películas. Se encarga solo del contenido.
 *
 * <p>Exige estar encendido para cargar y tener una película cargada para reproducir.</p>
 */
public final class ReproductorMedios {

    /** Nombre en la bitácora. */
    private static final String NOMBRE = "Reproductor";

    /** Dónde anota sus acciones. */
    private final RegistroOperaciones registro;

    /** Si el reproductor está encendido. */
    private boolean encendido;

    /** Película cargada, o {@code null}. */
    private Pelicula cargada;

    /** Si está reproduciendo. */
    private boolean reproduciendo;

    /**
     * Crea el reproductor apagado.
     *
     * @param registro bitácora compartida
     */
    public ReproductorMedios(RegistroOperaciones registro) {
        this.registro = Objects.requireNonNull(registro, "Falta el registro");
    }

    /** Enciende el reproductor. */
    public void encender() {
        encendido = true;
        registro.anotar(NOMBRE, "encender");
    }

    /**
     * Carga una película.
     *
     * @param pelicula la película
     * @throws IllegalStateException si el reproductor está apagado
     */
    public void cargar(Pelicula pelicula) {
        if (!encendido) {
            throw new IllegalStateException("El reproductor debe encenderse antes de cargar una película");
        }
        cargada = Objects.requireNonNull(pelicula, "Falta la película");
        registro.anotar(NOMBRE, "cargar \"" + pelicula.titulo() + "\" (" + pelicula.duracionMinutos() + " min)");
    }

    /**
     * Inicia la reproducción.
     *
     * @throws IllegalStateException si no hay película cargada
     */
    public void reproducir() {
        if (cargada == null) {
            throw new IllegalStateException("No hay película cargada");
        }
        reproduciendo = true;
        registro.anotar(NOMBRE, "reproducir");
    }

    /** Detiene la reproducción y expulsa la película. */
    public void detener() {
        reproduciendo = false;
        cargada = null;
        registro.anotar(NOMBRE, "detener");
    }

    /** Apaga el reproductor. */
    public void apagar() {
        encendido = false;
        registro.anotar(NOMBRE, "apagar");
    }

    /**
     * Si está reproduciendo.
     *
     * @return estado de reproducción
     */
    public boolean estaReproduciendo() {
        return reproduciendo;
    }
}
