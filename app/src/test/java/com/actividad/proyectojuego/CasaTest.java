package com.actividad.proyectojuego;

// Pruebas que revisan casa.

import org.junit.Test;
import static org.junit.Assert.*;

public class CasaTest {
    @Test public void duchaMuestraLosDoceCuadrosEnOrdenDeAcciones(){
        long inicio=20000,fin=inicio+SecuenciaBano.DURACION;
        assertEquals(-1,SecuenciaBano.cuadroDucha(fin,inicio+1999));
        boolean[] vistos=new boolean[12];
        for(int t=2000;t<8000;t+=100){
            int cuadro=SecuenciaBano.cuadroDucha(fin,inicio+t);vistos[cuadro]=true;
            if(t<4000)assertTrue(cuadro<4);
            else if(t<6000)assertTrue(cuadro>=4 && cuadro<8);
            else assertTrue(cuadro>=8 && cuadro<12);
        }
        for(boolean visto:vistos)assertTrue(visto);
        assertEquals(11,SecuenciaBano.cuadroDucha(fin,inicio+7999));
        assertEquals(-1,SecuenciaBano.cuadroDucha(fin,inicio+8000));
        assertEquals(-1,SecuenciaBano.cuadroDucha(fin,fin));
    }
    @Test public void banoRecorreCincoFasesYTerminaSinReiniciarse(){
        long inicio=20000,fin=inicio+SecuenciaBano.DURACION;
        assertEquals(SecuenciaBano.Fase.ENTRANDO,SecuenciaBano.fase(fin,inicio));
        assertEquals(SecuenciaBano.Fase.DUCHA,SecuenciaBano.fase(fin,inicio+2000));
        assertEquals(SecuenciaBano.Fase.SECANDO,SecuenciaBano.fase(fin,inicio+8000));
        assertEquals(SecuenciaBano.Fase.VISTIENDO,SecuenciaBano.fase(fin,inicio+10500));
        assertEquals(SecuenciaBano.Fase.SALIENDO,SecuenciaBano.fase(fin,inicio+12500));
        assertEquals(SecuenciaBano.Fase.LISTO,SecuenciaBano.fase(fin,fin));
        assertEquals(SecuenciaBano.Fase.LISTO,SecuenciaBano.fase(fin,fin+100000));
    }
    @Test public void entradaPasadoElRelojNoProduceFaseInvalida(){
        assertEquals(SecuenciaBano.Fase.ENTRANDO,SecuenciaBano.fase(30000,100));
        assertEquals(SecuenciaBano.Fase.LISTO,SecuenciaBano.fase(0,100));
    }
    @Test public void moverseNoGastaYDormidoSoloPuedeVolverALaCama(){
        Partida p=new Partida(10000);p.irCasa(2,10000);assertEquals(2,p.estancia);assertEquals(100,p.monedas);
        assertThrows(IllegalStateException.class,()->p.dormir(10000));
        p.irCasa(0,10000);p.dormir(10000);
        assertThrows(IllegalStateException.class,()->p.irCasa(1,11000));assertEquals(0,p.estancia);
        assertThrows(IllegalArgumentException.class,()->p.irCasa(3,11000));
    }
    @Test public void mientrasSecaYVisteNoPermiteViajesNiEntrenar(){
        Partida p=new Partida(10000);p.inventario.agregar("jabon",1);p.personaje.necesidades.higiene=20;
        Tienda.usar(p,"jabon",10000);int xp=p.experiencia;
        assertThrows(IllegalStateException.class,()->p.irCasa(2,21000));
        p.actuar(5,21000);assertEquals(xp,p.experiencia);assertEquals(100,p.monedas);
        assertNotNull(p.impedimentoMinijuego(21000));
        p.irCasa(2,24000);assertEquals(2,p.estancia);
    }
    @Test public void comerUsaSoloUnaUnidadYBloqueaConsumoDuranteAnimacion(){
        Partida p=new Partida(10000);p.inventario.agregar("sandwich",2);p.personaje.necesidades.alimentacion=30;
        Tienda.usar(p,"sandwich",10000);assertEquals(1,p.inventario.cantidad("sandwich"));assertEquals("sandwich",p.comidaActiva);assertEquals(14000,p.comerHasta);assertEquals(2,p.estancia);
        assertThrows(IllegalStateException.class,()->Tienda.usar(p,"sandwich",13500));
        assertThrows(IllegalStateException.class,()->p.irCasa(0,13500));
        assertEquals(1,p.inventario.cantidad("sandwich"));assertEquals(5,p.experiencia);assertEquals(100,p.monedas);
        p.irCasa(0,14000);assertEquals(0,p.estancia);
    }
    @Test public void sinComidaNoEmpiezaAnimacionYSigueEnLaMesa(){
        Partida p=new Partida(10000);p.irCasa(2,10000);p.personaje.necesidades.alimentacion=30;
        assertThrows(IllegalStateException.class,()->Tienda.usar(p,"batido",10000));assertEquals(0,p.comerHasta);assertEquals("",p.comidaActiva);assertEquals(2,p.estancia);
    }
    @Test public void banarseConservaElAtuendoElegido(){
        Partida p=new Partida(10000);p.vestuario.comprar(p,2);p.vestuario.vestir(p,2,10000);p.inventario.agregar("jabon",1);p.personaje.necesidades.higiene=20;
        Tienda.usar(p,"jabon",10000);assertEquals(2,p.vestuario.elegido());assertEquals(5,p.vestuario.cuadro(false));
        p.actualizar(p.banoHasta);assertEquals(2,p.vestuario.elegido());assertFalse(p.ocupado(p.banoHasta));
    }
}
