package com.thebear.cafeteria.cine.subsistemas;

import java.util.Objects;

/**
 * <b>Subsistema</b>: receptor de audio y bocinas. Se encarga solo del sonido.
 *
 * <p>Valida su propio rango de volumen y exige estar encendido antes de configurarse.</p>
 */
public final class SistemaAudio {

    /** Volumen máximo permitido en el salón. */
    public static final int VOLUMEN_MAXIMO = 40;

    /** Nombre en la bitácora. */
    private static final String NOMBRE = "Audio";

    /** Dónde anota sus acciones. */
    private final RegistroOperaciones registro;

    /** Si el receptor está encendido. */
    private boolean encendido;

    /** Volumen actual. */
    private int volumen;

    /** Modo de sonido actual. */
    private String modo = "apagado";

    /**
     * Crea el sistema de audio apagado.
     *
     * @param registro bitácora compartida
     */
    public SistemaAudio(RegistroOperaciones registro) {
        this.registro = Objects.requireNonNull(registro, "Falta el registro");
    }

    /** Enciende el receptor. */
    public void encender() {
        encendido = true;
        registro.anotar(NOMBRE, "encender receptor");
    }

    /**
     * Elige la entrada de audio.
     *
     * @param nombreEntrada por ejemplo "HDMI 1"
     * @throws IllegalStateException si el receptor está apagado
     */
    public void seleccionarEntrada(String nombreEntrada) {
        exigirEncendido();
        registro.anotar(NOMBRE, "entrada " + nombreEntrada);
    }

    /**
     * Activa el sonido envolvente.
     *
     * @param canales por ejemplo "5.1"
     * @throws IllegalStateException si el receptor está apagado
     */
    public void activarEnvolvente(String canales) {
        exigirEncendido();
        modo = "envolvente " + canales;
        registro.anotar(NOMBRE, "sonido envolvente " + canales);
    }

    /**
     * Usa sonido estéreo.
     *
     * @throws IllegalStateException si el receptor está apagado
     */
    public void usarEstereo() {
        exigirEncendido();
        modo = "estéreo";
        registro.anotar(NOMBRE, "sonido estéreo");
    }

    /**
     * Ajusta el volumen.
     *
     * @param nivel de 0 a {@value #VOLUMEN_MAXIMO}
     * @throws IllegalStateException    si el receptor está apagado
     * @throws IllegalArgumentException si el nivel está fuera de rango
     */
    public void ajustarVolumen(int nivel) {
        exigirEncendido();
        if (nivel < 0 || nivel > VOLUMEN_MAXIMO) {
            throw new IllegalArgumentException("Volumen fuera de rango (0–" + VOLUMEN_MAXIMO + "): " + nivel);
        }
        volumen = nivel;
        registro.anotar(NOMBRE, "volumen " + nivel);
    }

    /** Apaga el receptor. */
    public void apagar() {
        encendido = false;
        modo = "apagado";
        registro.anotar(NOMBRE, "apagar receptor");
    }

    /**
     * Si el receptor está encendido.
     *
     * @return estado del receptor
     */
    public boolean estaEncendido() {
        return encendido;
    }

    /**
     * Modo de sonido actual.
     *
     * @return por ejemplo "envolvente 5.1"
     */
    public String obtenerModo() {
        return modo;
    }

    /**
     * Volumen actual.
     *
     * @return nivel de volumen
     */
    public int obtenerVolumen() {
        return volumen;
    }

    /** Valida la regla de orden propia de este subsistema. */
    private void exigirEncendido() {
        if (!encendido) {
            throw new IllegalStateException("El receptor de audio debe encenderse antes de configurarlo");
        }
    }
}
