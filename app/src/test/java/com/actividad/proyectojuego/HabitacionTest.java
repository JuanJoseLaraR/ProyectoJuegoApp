package com.actividad.proyectojuego;

// Pruebas que revisan habitacion.

import org.junit.Test;
import static org.junit.Assert.*;

public class HabitacionTest {
    @Test public void duermeHastaDespertarloAunqueLaEnergiaEsteLlena() {
        Partida p=new Partida(10000); p.dormir(10000); p.actualizar(10000+24*3600000L);
        assertTrue(p.dormido(p.ultimaActualizacion)); assertEquals(100,p.personaje.necesidades.energia,0);
        assertEquals(Long.MAX_VALUE,p.descansoHasta); p.despertar(p.ultimaActualizacion); assertFalse(p.dormido(p.ultimaActualizacion));
    }
    @Test public void alternarSuenoNoRegalaEnergiaNiExperiencia() {
        Partida p=new Partida(10000); double energia=p.personaje.necesidades.energia;
        for(int i=0;i<20;i++) { p.dormir(10000); p.despertar(10000); }
        assertEquals(energia,p.personaje.necesidades.energia,0); assertEquals(0,p.experiencia);
    }
    @Test public void relojAtrasNoAlargaElDescansoYaContabilizado() {
        Partida p=new Partida(10000); p.personaje.necesidades.energia=30; p.dormir(10000); p.actualizar(3610000);
        p.actualizar(10000); assertEquals(50,p.personaje.necesidades.energia,0); p.despertar(3610000);
        p.actualizar(7210000); assertEquals(47,p.personaje.necesidades.energia,0);
    }
    @Test public void pijamaTemporalConservaAtuendoAlDespertar() {
        Partida p=new Partida(10000); p.vestuario.comprar(p,2); p.vestuario.vestir(p,2,10000); p.dormir(10000);
        assertEquals(1,p.vestuario.cuadro(p.dormido(10000))); assertEquals(2,p.vestuario.elegido());
        assertThrows(IllegalStateException.class,()->p.vestuario.vestir(p,0,10000));
        p.despertar(10000); assertEquals(5,p.vestuario.cuadro(false));
    }
    @Test public void compraNoSeDuplicaYRechazaSaldoInsuficiente() {
        Partida p=new Partida(10000); p.vestuario.comprar(p,2); assertEquals(55,p.monedas);
        assertThrows(IllegalStateException.class,()->p.vestuario.comprar(p,2)); assertEquals(55,p.monedas);
        assertThrows(IllegalStateException.class,()->p.vestuario.comprar(p,4)); assertFalse(p.vestuario.tiene(4)); assertEquals(55,p.monedas);
        assertThrows(IllegalStateException.class,()->p.vestuario.vestir(p,4,10000));
    }
    @Test public void guardaRopaYDisenosPorPartida() {
        Partida p=new Partida(10000); p.monedas=1000;
        for(int i=0;i<3;i++)p.reconstruccion.limpiar(p,0,10000);
        p.reconstruccion.mejorar(p,0,0,1,10000); p.vestuario.decorar(p,2); int saldo=p.monedas;
        p.vestuario.decorar(p,0); p.vestuario.decorar(p,2); assertEquals(saldo,p.monedas);
        p.vestuario.comprar(p,4); p.vestuario.vestir(p,4,10000);
        Vestuario copia=new Vestuario(); copia.restaurar(p.vestuario.guardar()); assertEquals(p.vestuario.guardar(),copia.guardar());
        assertEquals(0,new Partida(10000).vestuario.elegido()); assertFalse(new Vestuario().tiene(4));
    }
    @Test public void disenosNoCubrenParedesDestruidas() {
        Partida p=new Partida(10000);
        assertThrows(IllegalStateException.class,()->p.vestuario.decorar(p,1)); assertEquals(100,p.monedas); assertEquals(0,p.vestuario.tema());
    }
    @Test public void secuenciaIncorrectaNuncaAbreLaPuerta() {
        SecuenciaLibrero r=new SecuenciaLibrero(new int[]{0,1,2,3});
        assertTrue(r.pulsar(0)); assertFalse(r.pulsar(2)); assertFalse(r.pulsar(1)); assertFalse(r.completa());
        assertThrows(IllegalStateException.class,r::consumir);
    }
    @Test public void secuenciaCompletaSoloSeConsumeUnaVez() {
        SecuenciaLibrero r=new SecuenciaLibrero(new int[]{0,0,2,3});
        assertFalse(r.completa()); for(int n:new int[]{0,0,2,3})assertTrue(r.pulsar(n)); assertTrue(r.completa());
        r.consumir(); assertFalse(r.completa()); assertFalse(r.pulsar(0)); assertThrows(IllegalStateException.class,r::consumir);
    }
    @Test public void restaurarSecuenciaNoDaAccesoSinRepetirla() {
        SecuenciaLibrero r=new SecuenciaLibrero(new int[]{0,1,2,3}); r.pulsar(0);
        SecuenciaLibrero copia=new SecuenciaLibrero(r.colores()); assertEquals(0,copia.paso()); assertFalse(copia.completa());
        int[] externo=r.colores(); externo[0]=3; assertEquals(0,r.colores()[0]);
    }
    @Test public void vestuarioInvalidoNoSobrescribeLoAnterior() {
        Vestuario r=new Vestuario(); String antes=r.guardar();
        assertThrows(IllegalArgumentException.class,()->r.restaurar("1,3,4,0,1")); assertEquals(antes,r.guardar());
    }
}
