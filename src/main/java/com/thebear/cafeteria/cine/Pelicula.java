package com.thebear.cafeteria.cine;

/**
 * Película que se proyecta en la noche de cine.
 *
 * @param titulo           título
 * @param duracionMinutos  duración en minutos
 * @param sonidoEnvolvente {@code true} si trae audio 5.1
 */
public record Pelicula(String titulo, int duracionMinutos, boolean sonidoEnvolvente) {

    /**
     * Valida los datos de la película.
     *
     * @throws IllegalArgumentException si el título está vacío o la duración no es positiva
     */
    public Pelicula {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("La película necesita un título");
        }
        if (duracionMinutos <= 0) {
            throw new IllegalArgumentException("La duración debe ser positiva");
        }
    }
}
