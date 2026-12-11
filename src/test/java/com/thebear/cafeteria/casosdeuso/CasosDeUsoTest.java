package com.thebear.cafeteria.casosdeuso;

import com.thebear.cafeteria.AplicacionCafeteria;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de integración del caso de uso CU-15 (Facade): se ejecuta de principio a fin.
 */
public class CasosDeUsoTest {

    /**
     * Crea una instancia de {@code CasosDeUsoTest}.
     */
    public CasosDeUsoTest() {
        // Sin estado inicial que configurar.
    }

    /** El catálogo contiene el caso de uso del patrón. */
    @Test
    public void elCatalogoContieneElCasoDeUso() {
        List<CasoDeUso> casos = AplicacionCafeteria.catalogoCasosDeUso();
        assertEquals(1, casos.size());
        assertEquals("Facade", casos.get(0).obtenerPatron());
        assertEquals("CU-15 Organizar la noche de cine", casos.get(0).obtenerNombre());
    }

    /** La demostración cubre la función completa, el corto estéreo y el fallo del proyector. */
    @Test
    public void laDemostracionCubreTodosLosCasos() {
        String bitacora = String.join("\n", new CasoUsoNocheDeCine().ejecutar());
        assertTrue(bitacora.contains("Sala durante: luces 10 % · proyector encendido, pantalla abajo"));
        assertTrue(bitacora.contains("Ya hay una película en reproducción; termínela primero (0 pasos)"));
        assertTrue(bitacora.contains("paso 8: [Audio] sonido estéreo"));
        assertTrue(bitacora.contains("[Video] encender proyector → FALLA: lámpara fundida"));
        assertTrue(bitacora.contains("Sin fachada, el anfitrión haría 12 llamadas a 4 subsistemas en el orden correcto; con la fachada, 1."));
    }
}
