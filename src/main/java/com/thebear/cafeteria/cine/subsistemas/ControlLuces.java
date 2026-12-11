package com.thebear.cafeteria.cine.subsistemas;

import java.util.Objects;

/**
 * <b>Subsistema</b>: iluminación del salón. Su única responsabilidad es el nivel de luz.
 */
public final class ControlLuces {

    /** Nombre en la bitácora. */
    private static final String NOMBRE = "Luces";

    /** Dónde anota sus acciones. */
    private final RegistroOperaciones registro;

    /** Nivel actual, de 0 a 100 %. */
    private int nivel = 100;

    /**
     * Crea el control de luces encendido al 100 %.
     *
     * @param registro bitácora compartida
     */
    public ControlLuces(RegistroOperaciones registro) {
        this.registro = Objects.requireNonNull(registro, "Falta el registro");
    }

    /**
     * Baja la intensidad de las luces.
     *
     * @param porcentaje nivel deseado, de 0 a 100
     * @throws IllegalArgumentException si el nivel está fuera de rango
     */
    public void atenuar(int porcentaje) {
        if (porcentaje < 0 || porcentaje > 100) {
            throw new IllegalArgumentException("Nivel de luz fuera de rango: " + porcentaje);
        }
        nivel = porcentaje;
        registro.anotar(NOMBRE, "atenuar al " + porcentaje + " %");
    }

    /** Enciende todas las luces al 100 %. */
    public void encenderTodas() {
        nivel = 100;
        registro.anotar(NOMBRE, "encender al 100 %");
    }

    /**
     * Nivel de luz actual.
     *
     * @return porcentaje de 0 a 100
     */
    public int obtenerNivel() {
        return nivel;
    }
}
