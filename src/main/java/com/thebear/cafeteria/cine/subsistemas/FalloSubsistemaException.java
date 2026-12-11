package com.thebear.cafeteria.cine.subsistemas;

/**
 * Error de un equipo del cine (por ejemplo, la lámpara del proyector fundida).
 */
public final class FalloSubsistemaException extends RuntimeException {

    /** Versión de serialización. */
    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción.
     *
     * @param mensaje descripción del fallo
     */
    public FalloSubsistemaException(String mensaje) {
        super(mensaje);
    }
}
