package com.actividad.proyectojuego;

// Pruebas que revisan partida.

import org.junit.Test;
import static org.junit.Assert.*;

public class PartidaTest {
    @Test public void deterioraAlReabrirSinPulsarBotones() {
        Partida p = new Partida(10000);
        p.actualizar(3610000);
        assertEquals(76, p.personaje.necesidades.alimentacion, 0.001);
        assertEquals(82, p.personaje.necesidades.energia, 0.001);
    }
    @Test public void separaTiempoDormidoYDespierto() {
        Partida p = new Partida(10000);
        p.personaje.necesidades.energia = 40;
        p.actuar(2, 10000);
        p.actualizar(3610000);
        assertEquals(60, p.personaje.necesidades.energia, 0.001);
        assertTrue(p.dormido(3610000));
        p.despertar(3610000); p.actualizar(5410000);
        assertEquals(58.5,p.personaje.necesidades.energia,0.001);
        assertFalse(p.dormido(5410000));
    }
    @Test public void bloqueaCompraSinSaldo() {
        Partida p = new Partida(10000); p.monedas = 0;
        p.actuar(0, 10000);
        assertEquals(80, p.personaje.necesidades.alimentacion, 0.001);
        assertEquals(0, p.experiencia);
    }
    @Test public void noRepitePremioDuranteEspera() {
        Partida p = new Partida(10000);
        p.actuar(5, 10000); p.actuar(5, 11000);
        assertEquals(110, p.monedas); assertEquals(5, p.experiencia);
    }
    @Test public void limitaNecesidadesTrasAusenciaLarga() {
        Partida p = new Partida(10000); p.actualizar(10000 + 1000L * 3600000);
        for(double n : p.personaje.necesidades.valores()) assertTrue(n >= 0 && n <= 100);
    }
    @Test public void relojAtrasNoRegalaEnergia() {
        Partida p = new Partida(10000); p.actualizar(5000);
        assertEquals(10000, p.ultimaActualizacion);
        assertEquals(85, p.personaje.necesidades.energia, 0.001);
    }
}
