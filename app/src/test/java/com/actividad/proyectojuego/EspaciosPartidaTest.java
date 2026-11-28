package com.actividad.proyectojuego;

// Pruebas que revisan espacios partida.

import org.junit.Test;
import static org.junit.Assert.*;

public class EspaciosPartidaTest {
    @Test public void soloExistenTresEspaciosValidos() {
        for(int i=1;i<=3;i++) assertEquals(i,EspaciosPartida.validar(i));
        assertThrows(IllegalArgumentException.class,()->EspaciosPartida.validar(0));
        assertThrows(IllegalArgumentException.class,()->EspaciosPartida.validar(4));
    }
}
