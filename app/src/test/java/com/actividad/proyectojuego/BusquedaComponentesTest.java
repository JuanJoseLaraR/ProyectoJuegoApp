package com.actividad.proyectojuego;

// Pruebas que revisan busqueda componentes.

import org.junit.Test;
import static org.junit.Assert.*;

public class BusquedaComponentesTest {
    @Test public void recuperaCadaPiezaDeLasDiecisieteRecetas() {
        for (int id = 0; id < 17; id++) {
            Partida partida = new Partida(1);
            for (String pieza : partida.componentesDe(id)) {
                double anterior = partida.personaje.necesidades.energia;
                partida.buscarComponente(id, pieza, 1);
                assertEquals(1, partida.inventario.cantidad(pieza));
                assertEquals(anterior - 5, partida.personaje.necesidades.energia, 0);
            }
        }
    }

    @Test public void inventarioLlenoConservaEnergia() {
        Partida partida = new Partida(1);
        String pieza = partida.componentesDe(0)[0];
        partida.inventario.agregar(pieza, 99);
        double anterior = partida.personaje.necesidades.energia;
        assertThrows(IllegalStateException.class, () -> partida.buscarComponente(0, pieza, 1));
        assertEquals(anterior, partida.personaje.necesidades.energia, 0);
        assertEquals(99, partida.inventario.cantidad(pieza));
    }
}
