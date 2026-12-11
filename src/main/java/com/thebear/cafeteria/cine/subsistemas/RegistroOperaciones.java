package com.thebear.cafeteria.cine.subsistemas;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Bitácora compartida donde cada subsistema anota, en orden, lo que hizo.
 *
 * <p>Sirve para mostrar en consola el <b>orden</b> en que la fachada coordinó las
 * llamadas y para verificarlo en las pruebas. No contiene lógica del cine.</p>
 */
public final class RegistroOperaciones {

    /** Acciones en el orden en que ocurrieron. */
    private final List<String> acciones = new ArrayList<>();

    /** Crea un registro vacío. */
    public RegistroOperaciones() {
    }

    /**
     * Anota una acción de un subsistema.
     *
     * @param subsistema nombre corto del subsistema, por ejemplo "Luces"
     * @param accion     qué hizo
     */
    public void anotar(String subsistema, String accion) {
        acciones.add("[" + subsistema + "] " + accion);
    }

    /**
     * Número de acciones anotadas hasta ahora.
     *
     * @return cantidad de acciones
     */
    public int contar() {
        return acciones.size();
    }

    /**
     * Acciones anotadas desde una posición, útil para ver solo las de una operación.
     *
     * @param desde índice inicial (inclusive)
     * @return copia inmodificable de las acciones
     */
    public List<String> desde(int desde) {
        return Collections.unmodifiableList(new ArrayList<>(acciones.subList(desde, acciones.size())));
    }

    /**
     * Todas las acciones anotadas.
     *
     * @return copia inmodificable
     */
    public List<String> todas() {
        return desde(0);
    }
}
