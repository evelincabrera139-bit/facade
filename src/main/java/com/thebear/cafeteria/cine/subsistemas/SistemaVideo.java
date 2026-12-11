package com.thebear.cafeteria.cine.subsistemas;

import java.util.Objects;

/**
 * <b>Subsistema</b>: proyector y pantalla motorizada. Se encarga solo de la imagen.
 *
 * <p>Tiene sus propias reglas de orden: no acepta entrada ni modo de imagen si el
 * proyector está apagado.</p>
 */
public final class SistemaVideo {

    /** Nombre en la bitácora. */
    private static final String NOMBRE = "Video";

    /** Dónde anota sus acciones. */
    private final RegistroOperaciones registro;

    /** Simula una lámpara fundida para mostrar el manejo de fallos. */
    private final boolean lamparaFundida;

    /** Si el proyector está encendido. */
    private boolean encendido;

    /** Si la pantalla está abajo. */
    private boolean pantallaAbajo;

    /** Entrada seleccionada. */
    private String entrada = "ninguna";

    /**
     * Crea el sistema de video en buen estado.
     *
     * @param registro bitácora compartida
     */
    public SistemaVideo(RegistroOperaciones registro) {
        this(registro, false);
    }

    /**
     * Crea el sistema de video indicando el estado de la lámpara.
     *
     * @param registro       bitácora compartida
     * @param lamparaFundida {@code true} para simular el fallo al encender
     */
    public SistemaVideo(RegistroOperaciones registro, boolean lamparaFundida) {
        this.registro = Objects.requireNonNull(registro, "Falta el registro");
        this.lamparaFundida = lamparaFundida;
    }

    /**
     * Enciende el proyector.
     *
     * @throws FalloSubsistemaException si la lámpara está fundida
     */
    public void encenderProyector() {
        if (lamparaFundida) {
            registro.anotar(NOMBRE, "encender proyector → FALLA: lámpara fundida");
            throw new FalloSubsistemaException("la lámpara del proyector está fundida");
        }
        encendido = true;
        registro.anotar(NOMBRE, "encender proyector");
    }

    /** Baja la pantalla motorizada. */
    public void bajarPantalla() {
        pantallaAbajo = true;
        registro.anotar(NOMBRE, "bajar pantalla");
    }

    /**
     * Elige la entrada de video.
     *
     * @param nombreEntrada por ejemplo "HDMI 1"
     * @throws IllegalStateException si el proyector está apagado
     */
    public void seleccionarEntrada(String nombreEntrada) {
        exigirEncendido();
        entrada = nombreEntrada;
        registro.anotar(NOMBRE, "entrada " + nombreEntrada);
    }

    /**
     * Ajusta el modo de imagen.
     *
     * @param modo por ejemplo "cine"
     * @throws IllegalStateException si el proyector está apagado
     */
    public void ajustarModo(String modo) {
        exigirEncendido();
        registro.anotar(NOMBRE, "modo de imagen \"" + modo + "\"");
    }

    /** Sube la pantalla. */
    public void subirPantalla() {
        pantallaAbajo = false;
        registro.anotar(NOMBRE, "subir pantalla");
    }

    /** Apaga el proyector. */
    public void apagarProyector() {
        encendido = false;
        entrada = "ninguna";
        registro.anotar(NOMBRE, "apagar proyector");
    }

    /**
     * Si el proyector está encendido.
     *
     * @return estado del proyector
     */
    public boolean estaEncendido() {
        return encendido;
    }

    /**
     * Si la pantalla está abajo.
     *
     * @return estado de la pantalla
     */
    public boolean pantallaEstaAbajo() {
        return pantallaAbajo;
    }

    /**
     * Entrada de video seleccionada.
     *
     * @return nombre de la entrada
     */
    public String obtenerEntrada() {
        return entrada;
    }

    /** Valida la regla de orden propia de este subsistema. */
    private void exigirEncendido() {
        if (!encendido) {
            throw new IllegalStateException("El proyector debe encenderse antes de configurarlo");
        }
    }
}
