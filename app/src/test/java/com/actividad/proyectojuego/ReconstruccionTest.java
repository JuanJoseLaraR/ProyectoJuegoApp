package com.actividad.proyectojuego;

// Pruebas que revisan reconstruccion.

import org.junit.Test;
import static org.junit.Assert.*;

public class ReconstruccionTest {
    private static final long AHORA=100000;
    private Partida rica() { Partida p=new Partida(AHORA); p.monedas=10000; return p; }
    private void limpiar(Partida p,int z) { for(int i=0;i<3;i++) { p.personaje.necesidades.energia=100; p.reconstruccion.limpiar(p,z,AHORA); } }
    private void abrir(Partida p) { limpiar(p,0); p.reconstruccion.mejorar(p,0,3,1,AHORA); }
    private void taller(Partida p) { abrir(p); limpiar(p,2); p.reconstruccion.mejorar(p,2,2,1,AHORA); }
    private void recursos(Partida p) { for(int m=0;m<3;m++) p.reconstruccion.agregarMaterial(m,100); }
    @Test public void empiezaConCincoZonasDestruidasYLaboratorioBloqueado() {
        Partida p=rica(); assertEquals(0,p.reconstruccion.zona());
        for(int z=0;z<5;z++) { assertEquals(3,p.reconstruccion.restos(z)); for(int e=0;e<5;e++) assertEquals(0,p.reconstruccion.mejora(z,e)); }
        assertThrows(IllegalStateException.class,()->p.reconstruccion.visitar(1));
        assertThrows(IllegalStateException.class,()->p.reconstruccion.limpiar(p,1,AHORA));
    }
    @Test public void limpiarCuestaDineroEnergiaYEnsuciaSinReparar() {
        Partida p=rica(); p.reconstruccion.limpiar(p,0,AHORA);
        assertEquals(9988,p.monedas); assertEquals(77,p.personaje.necesidades.energia,0); assertEquals(80,p.personaje.necesidades.higiene,0);
        assertEquals(2,p.reconstruccion.restos(0)); assertEquals(0,p.reconstruccion.mejora(0,2)); assertEquals(3,p.reconstruccion.material(0)); assertEquals(2,p.reconstruccion.material(1));
    }
    @Test public void limpiarNoPuedeRepetirseNiRegalarRecursos() {
        Partida p=rica(); limpiar(p,0); String estado=p.reconstruccion.guardar(); int monedas=p.monedas;
        assertThrows(IllegalStateException.class,()->p.reconstruccion.limpiar(p,0,AHORA)); assertEquals(estado,p.reconstruccion.guardar()); assertEquals(monedas,p.monedas);
    }
    @Test public void faltaDeRecursosNoDescuentaNiLimpia() {
        Partida p=rica(); p.monedas=11; String s=p.reconstruccion.guardar();
        assertThrows(IllegalStateException.class,()->p.reconstruccion.limpiar(p,0,AHORA)); assertEquals(11,p.monedas); assertEquals(s,p.reconstruccion.guardar());
        p.monedas=100; p.personaje.necesidades.energia=7;
        assertThrows(IllegalStateException.class,()->p.reconstruccion.limpiar(p,0,AHORA)); assertEquals(100,p.monedas); assertEquals(s,p.reconstruccion.guardar());
    }
    @Test public void dormirOSaludBajaImpidenObras() {
        Partida p=rica(); p.descansoHasta=AHORA+1000;
        assertThrows(IllegalStateException.class,()->p.reconstruccion.limpiar(p,0,AHORA)); p.descansoHasta=0; p.personaje.necesidades.salud=39;
        assertThrows(IllegalStateException.class,()->p.reconstruccion.limpiar(p,0,AHORA)); assertEquals(10000,p.monedas);
    }
    @Test public void noReparaSobreEscombrosYElLibreroAbreCuatroZonas() {
        Partida p=rica(); assertThrows(IllegalStateException.class,()->p.reconstruccion.mejorar(p,0,3,1,AHORA)); abrir(p);
        assertTrue(p.reconstruccion.accesoLaboratorio());
        for(int z=1;z<5;z++) { p.reconstruccion.visitar(z); assertEquals(z,p.reconstruccion.zona()); assertEquals(3,p.reconstruccion.restos(z)); }
    }
    @Test public void calidadSuperiorNoReparaOtrosMueblesNiPermiteRecomprar() {
        Partida p=rica(); limpiar(p,0); p.reconstruccion.mejorar(p,0,2,3,AHORA);
        assertEquals(3,p.reconstruccion.mejora(0,2)); assertEquals(0,p.reconstruccion.mejora(0,0)); assertFalse(p.reconstruccion.accesoLaboratorio());
        int monedas=p.monedas; assertThrows(IllegalArgumentException.class,()->p.reconstruccion.mejorar(p,0,2,2,AHORA)); assertEquals(monedas,p.monedas);
    }
    @Test public void precioDirectoEquivaleAComprarLasTresCalidades() {
        Partida p=rica(); limpiar(p,0); int directo=p.reconstruccion.precioMejora(0,2,3), inicio=p.monedas;
        for(int n=1;n<=3;n++) p.reconstruccion.mejorar(p,0,2,n,AHORA);
        assertEquals(directo,inicio-p.monedas);
    }
    @Test public void paquetesNoCobranCuandoNoCaben() {
        Partida p=rica(); p.reconstruccion.agregarMaterial(0,998); assertThrows(IllegalStateException.class,()->p.reconstruccion.comprarMaterial(p,0)); assertEquals(10000,p.monedas);
        p.reconstruccion.comprarMaterial(p,2); assertEquals(3,p.reconstruccion.material(2)); assertEquals(9976,p.monedas);
    }
    @Test public void fabricarRequiereTallerYMaterialesSinGastosParciales() {
        Partida p=rica(); recursos(p); assertThrows(IllegalStateException.class,()->p.reconstruccion.fabricar(p,0,AHORA)); assertEquals(10000,p.monedas);
        Partida q=rica(); taller(q); int monedas=q.monedas; int chatarra=q.reconstruccion.material(0);
        assertThrows(IllegalStateException.class,()->q.reconstruccion.fabricar(q,0,AHORA)); assertEquals(monedas,q.monedas); assertEquals(chatarra,q.reconstruccion.material(0));
    }
    @Test public void fabricarConsumeRecetaUnaVezYNoColocaAutomaticamente() {
        Partida p=rica(); taller(p); recursos(p); int chatarra=p.reconstruccion.material(0), monedas=p.monedas;
        p.reconstruccion.fabricar(p,0,AHORA); assertEquals(chatarra-8,p.reconstruccion.material(0)); assertEquals(monedas-30,p.monedas); assertTrue(p.reconstruccion.fabricado(0)); assertEquals(-1,p.reconstruccion.ubicacion(0));
        assertThrows(IllegalStateException.class,()->p.reconstruccion.fabricar(p,0,AHORA)); assertEquals(monedas-30,p.monedas);
    }
    @Test public void colocarMoverSustituirYRetirarConservanInventos() {
        Partida p=rica(); taller(p); recursos(p); p.reconstruccion.fabricar(p,0,AHORA); p.reconstruccion.fabricar(p,1,AHORA);
        assertThrows(IllegalStateException.class,()->p.reconstruccion.colocar(0,1,0));
        p.reconstruccion.colocar(0,2,0); p.reconstruccion.colocar(0,2,3); assertEquals(-1,p.reconstruccion.inventoEn(2,0)); assertEquals(0,p.reconstruccion.inventoEn(2,3));
        p.reconstruccion.colocar(1,2,3); assertEquals(-1,p.reconstruccion.ubicacion(0)); assertTrue(p.reconstruccion.fabricado(0));
        p.reconstruccion.retirar(1); assertEquals(-1,p.reconstruccion.inventoEn(2,3)); assertTrue(p.reconstruccion.fabricado(1));
    }
    @Test public void guardadoConservaTodasLasZonasYNoComparteEstado() {
        Partida p=rica(); taller(p); recursos(p); p.reconstruccion.fabricar(p,0,AHORA); p.reconstruccion.colocar(0,2,3); p.reconstruccion.visitar(2);
        Partida q=rica(); q.reconstruccion.restaurar(p.reconstruccion.guardar()); assertEquals(p.reconstruccion.guardar(),q.reconstruccion.guardar());
        q.reconstruccion.retirar(0); assertEquals(7,p.reconstruccion.ubicacion(0)); assertEquals(-1,q.reconstruccion.ubicacion(0));
    }
    @Test public void partidaAnteriorSinCampoNuevoComienzaDestruida() {
        Reconstruccion r=new Reconstruccion(); r.restaurar(""); assertEquals(3,r.restos(0)); assertFalse(r.accesoLaboratorio());
    }
    @Test public void guardadoInvalidoNoModificaEstado() {
        Partida p=rica(); abrir(p); String antes=p.reconstruccion.guardar();
        assertThrows(IllegalArgumentException.class,()->p.reconstruccion.restaurar("1,0,3")); assertEquals(antes,p.reconstruccion.guardar());
    }
    @Test public void recompensaDeMaterialesNoPuedeDuplicarse() {
        Partida p=rica(); p.rondaActiva="unica"; p.tipoRonda=RondaMinijuego.PIEZAS;
        assertTrue(p.premiar("unica",RondaMinijuego.PIEZAS,100,true)); assertEquals(3,p.reconstruccion.material(0)); assertEquals(2,p.reconstruccion.material(1)); assertEquals(1,p.reconstruccion.material(2));
        assertFalse(p.premiar("unica",RondaMinijuego.PIEZAS,100,true)); assertEquals(3,p.reconstruccion.material(0));
    }
}
