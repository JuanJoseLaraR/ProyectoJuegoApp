package com.actividad.proyectojuego;

// Comprueba cuándo se avisa de robots listos y necesidades bajas.

import static org.junit.Assert.*;
import java.util.List;
import org.junit.Test;

public class AvisosJuegoTest {
    @Test public void necesidadBajaSoloBajoSuUmbral() {
        assertTrue(AvisosJuego.baja(0,24,false));
        assertFalse(AvisosJuego.baja(0,25,false));
        assertTrue(AvisosJuego.baja(4,39,false));
        assertFalse(AvisosJuego.baja(2,5,true));
        assertTrue(AvisosJuego.baja(2,5,false));
        assertFalse(AvisosJuego.recuperada(0,30));
        assertTrue(AvisosJuego.recuperada(0,35));
    }
    @Test public void revisaCuandoLaComidaCruzaElUmbral() {
        Partida p=new Partida(0); Necesidades n=p.personaje.necesidades;
        n.alimentacion=26; n.felicidad=100; n.energia=100; n.higiene=100; n.salud=100;
        // (26-25)/4 = 15 minutos, más medio minuto de margen.
        assertEquals(15*60000L+30000,AvisosJuego.proximaRevision(p,new boolean[5],0));
        // Si falta mucho, se vuelve a revisar como máximo en una hora.
        n.alimentacion=45;
        assertEquals(AvisosJuego.REVISION_MAXIMA,AvisosJuego.proximaRevision(p,new boolean[5],0));
    }
    @Test public void nuncaRevisaDemasiadoProntoNiDemasiadoTarde() {
        Partida p=new Partida(0);
        assertTrue(AvisosJuego.proximaRevision(p,new boolean[]{true,true,true,true,true},0)<=AvisosJuego.REVISION_MAXIMA);
        Necesidades n=p.personaje.necesidades; n.alimentacion=25.001;
        assertTrue(AvisosJuego.proximaRevision(p,new boolean[5],0)>=AvisosJuego.REVISION_MINIMA);
    }
    @Test public void robotDestruidoSeAnunciaAlTerminarLaReparacion() {
        Partida p=new Partida(0);
        // Un robot que nunca se ha reparado no genera aviso.
        assertTrue(AvisosJuego.robotsListos(p,new long[4],1000).isEmpty());
        p.proyectos.recibirTodos();
        p.defensa.restaurar("1,0,0,0,0,0,600000,0,0,0,0,0,0,0,1,0,0,0,0,0,-1,-1,0,0");
        assertTrue(AvisosJuego.robotsListos(p,new long[4],599999).isEmpty());
        List<Integer> listos=AvisosJuego.robotsListos(p,new long[4],600000);
        assertEquals(1,listos.size()); assertEquals(5,(int)listos.get(0));
        // Ya avisado: no se repite.
        assertTrue(AvisosJuego.robotsListos(p,new long[]{0,600000,0,0},600000).isEmpty());
        assertTrue(AvisosJuego.avisoVencido(p,5,600000+AvisosJuego.ANTIGUEDAD_MAXIMA_ROBOT+1));
        assertEquals(600000+1000,AvisosJuego.proximaRevision(p,new boolean[]{true,true,true,true,true},0));
    }
}
