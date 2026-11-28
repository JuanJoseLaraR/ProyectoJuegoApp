package com.actividad.proyectojuego;

// Pruebas que revisan minijuegos.

import org.junit.Test;
import java.util.Random;
import static org.junit.Assert.*;

public class MinijuegosTest {
    @Test public void memoriaExigeRepetirCincoSecuencias() {
        RondaMinijuego r=new RondaMinijuego(1,"ronda"); Random azar=new Random(7);
        for(int nivel=0;nivel<5;nivel++) {
            r.nuevaSecuencia(azar);
            r.pulsarMemoria(r.secuencia.get(0)); assertEquals(0,r.paso);
            r.mostrando=false;
            for(int boton:r.secuencia) r.pulsarMemoria(boton);
        }
        assertTrue(r.terminada); assertTrue(r.victoria); assertEquals(50,r.puntos);
    }
    @Test public void memoriaPierdeAlEquivocarseOAgotarTiempo() {
        RondaMinijuego r=new RondaMinijuego(1,"ronda"); r.nuevaSecuencia(new Random(2)); r.mostrando=false;
        r.pulsarMemoria((r.secuencia.get(0)+1)%4); assertTrue(r.terminada); assertFalse(r.victoria);
        RondaMinijuego tiempo=new RondaMinijuego(1,"otra"); tiempo.agotarTiempo(); assertFalse(tiempo.victoria);
    }
    @Test public void unaPiezaNoSePuedeCobrarDosVeces() {
        RondaMinijuego r=new RondaMinijuego(2,"ronda"); r.objetivo=3;
        r.pulsarPieza(3); r.pulsarPieza(3); assertEquals(10,r.puntos);
    }
    @Test public void cincoErroresTerminanRecolectorSinPuntosNegativos() {
        RondaMinijuego r=new RondaMinijuego(2,"ronda"); r.objetivo=3;
        for(int i=0;i<5;i++) r.pulsarPieza(2);
        assertEquals(0,r.puntos); assertTrue(r.terminada); assertFalse(r.victoria);
        r.pulsarPieza(3); assertEquals(0,r.puntos);
    }
    @Test public void recolectorGanaSoloConLaMetaAlTerminarTiempo() {
        RondaMinijuego r=new RondaMinijuego(2,"ronda");
        for(int i=0;i<10;i++) {r.objetivo=i%6; r.pulsarPieza(i%6);}
        assertFalse(r.terminada); r.agotarTiempo(); assertTrue(r.victoria);
        RondaMinijuego insuficiente=new RondaMinijuego(2,"otra"); insuficiente.puntos=90; insuficiente.agotarTiempo(); assertFalse(insuficiente.victoria);
    }
    @Test public void premiosSonProporcionalesYNoSeDuplican() {
        Partida p=new Partida(10000); p.rondaActiva="uno"; p.tipoRonda=1;
        assertFalse(p.premiar("otro",1,50,true));
        assertTrue(p.premiar("uno",1,50,true));
        assertFalse(p.premiar("uno",1,50,true));
        assertEquals(125,p.monedas); assertEquals(10,p.experiencia); assertEquals(50,p.recordMemoria);
        assertEquals(1,p.victoriasMemoria); assertEquals(1,p.partidasJugadas);
        p.rondaActiva="dos"; p.tipoRonda=1; assertTrue(p.premiar("dos",1,20,false));
        assertEquals(50,p.recordMemoria); assertEquals(135,p.monedas);
    }
    @Test public void descansoSaludYEnergiaRestringenAcceso() {
        Partida p=new Partida(10000); assertNull(p.impedimentoMinijuego(10000));
        p.personaje.necesidades.energia=11; assertNotNull(p.impedimentoMinijuego(10000));
        p.personaje.necesidades.energia=12; assertNull(p.impedimentoMinijuego(10000));
        p.personaje.necesidades.salud=39; assertNotNull(p.impedimentoMinijuego(10000));
        p.personaje.necesidades.salud=100; p.descansoHasta=20000; assertNotNull(p.impedimentoMinijuego(10000));
    }
}
