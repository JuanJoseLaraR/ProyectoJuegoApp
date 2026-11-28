package com.actividad.proyectojuego;

// Pruebas que revisan quimica.
import org.junit.Test;
import static org.junit.Assert.*;

public class QuimicaTest {
    private static final long AHORA=1000000;
    private Partida preparada(){
        Partida p=new Partida(AHORA);p.monedas=10000;
        for(int i=0;i<3;i++)p.reconstruccion.limpiar(p,0,AHORA);
        p.reconstruccion.mejorar(p,0,3,1,AHORA);p.reconstruccion.visitar(3);
        p.personaje.necesidades.energia=100;
        for(int i=0;i<3;i++)p.reconstruccion.limpiar(p,3,AHORA);
        p.reconstruccion.mejorar(p,3,2,1,AHORA);p.quimica.instalar(p,AHORA);
        for(int i=0;i<3;i++)p.quimica.comprar(p,i);
        return p;
    }
    @Test public void exigeZonaLimpiaYReparadaAntesDeInstalar(){
        Partida p=new Partida(AHORA);assertThrows(IllegalStateException.class,()->p.quimica.instalar(p,AHORA));assertEquals(100,p.monedas);assertFalse(p.quimica.instalada());
    }
    @Test public void instalarDosVecesNoVuelveACobrar(){
        Partida p=preparada();int saldo=p.monedas;assertThrows(IllegalStateException.class,()->p.quimica.instalar(p,AHORA));assertEquals(saldo,p.monedas);
    }
    @Test public void recetaAceptaOrdenInversoYConsumeExactamenteDosReactivos(){
        Partida p=preparada();double energia=p.personaje.necesidades.energia;p.quimica.mezclar(p,1,0,AHORA);
        assertEquals(2,p.quimica.reactivo(0));assertEquals(2,p.quimica.reactivo(1));assertEquals(3,p.quimica.reactivo(2));assertEquals(1,p.quimica.pocion(0));assertEquals(energia-4,p.personaje.necesidades.energia,0);
    }
    @Test public void recetaDobleNecesitaDosUnidades(){
        Partida p=preparada();p.quimica.mezclar(p,1,1,AHORA);String antes=p.quimica.guardar();double energia=p.personaje.necesidades.energia;
        assertEquals(1,p.quimica.reactivo(1));assertThrows(IllegalStateException.class,()->p.quimica.mezclar(p,1,1,AHORA));assertEquals(antes,p.quimica.guardar());assertEquals(energia,p.personaje.necesidades.energia,0);
    }
    @Test public void recetaDesconocidaONoHayEnergiaNoConsumenIngredientes(){
        Partida p=preparada();String antes=p.quimica.guardar();assertThrows(IllegalStateException.class,()->p.quimica.mezclar(p,0,0,AHORA));assertEquals(antes,p.quimica.guardar());
        p.personaje.necesidades.energia=3;assertThrows(IllegalStateException.class,()->p.quimica.mezclar(p,0,1,AHORA));assertEquals(antes,p.quimica.guardar());
    }
    @Test public void beberAplicaEfectoUnaSolaVezYConsumeLaPocion(){
        Partida p=preparada();p.quimica.mezclar(p,0,1,AHORA);p.personaje.necesidades.energia=30;double comida=p.personaje.necesidades.alimentacion;
        p.quimica.beber(p,0,AHORA);assertEquals(55,p.personaje.necesidades.energia,0);assertEquals(comida-5,p.personaje.necesidades.alimentacion,0);assertEquals(0,p.quimica.pocion(0));
        assertThrows(IllegalStateException.class,()->p.quimica.beber(p,0,AHORA));assertEquals(55,p.personaje.necesidades.energia,0);
    }
    @Test public void efectoTemporalPersisteYExpiraSinVolverAAplicarBeneficios(){
        Partida p=preparada();p.quimica.mezclar(p,1,1,AHORA);p.quimica.beber(p,3,AHORA);
        Quimica copia=new Quimica();copia.restaurar(p.quimica.guardar());assertEquals(3,copia.efecto(AHORA+59999));assertEquals(-1,copia.efecto(AHORA+60000));assertEquals(0,copia.restante(AHORA+60000));
        assertEquals(p.quimica.guardar(),copia.guardar());assertFalse(new Partida(AHORA).quimica.instalada());
    }
    @Test public void noMezclaEfectosNiGastaPocionSiNecesidadLlena(){
        Partida p=preparada();p.quimica.mezclar(p,0,2,AHORA);assertThrows(IllegalStateException.class,()->p.quimica.beber(p,1,AHORA));assertEquals(1,p.quimica.pocion(1));
        p.personaje.necesidades.salud=50;p.quimica.beber(p,1,AHORA);assertEquals(70,p.personaje.necesidades.salud,0);
        p.quimica.mezclar(p,0,1,AHORA);assertThrows(IllegalStateException.class,()->p.quimica.beber(p,0,AHORA));assertEquals(1,p.quimica.pocion(0));
    }
    @Test public void dormirImpidePrepararYBeber(){
        Partida p=preparada();p.quimica.mezclar(p,0,1,AHORA);p.descansoHasta=Long.MAX_VALUE;String s=p.quimica.guardar();
        assertThrows(IllegalStateException.class,()->p.quimica.beber(p,0,AHORA));assertThrows(IllegalStateException.class,()->p.quimica.mezclar(p,0,1,AHORA));assertEquals(s,p.quimica.guardar());
    }
}
