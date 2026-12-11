package com.thebear.cafeteria.cine.fachada;

import java.util.List;

/**
 * Resultado de una operación de la fachada: si salió bien, un mensaje y los pasos que
 * coordinó, en orden.
 *
 * @param exitosa {@code true} si la operación terminó bien
 * @param mensaje resumen para el usuario
 * @param pasos   acciones de los subsistemas, en el orden en que ocurrieron
 */
public record ResultadoOperacion(boolean exitosa, String mensaje, List<String> pasos) {

    /**
     * Copia la lista de pasos para que el resultado sea inmutable.
     */
    public ResultadoOperacion {
        pasos = List.copyOf(pasos);
    }
}
