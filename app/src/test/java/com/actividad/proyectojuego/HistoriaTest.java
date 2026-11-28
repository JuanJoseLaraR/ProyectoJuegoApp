package com.actividad.proyectojuego;

// Pruebas que revisan historia.

import org.junit.Test;
import static org.junit.Assert.*;

public class HistoriaTest {
    @Test public void cadaIntervencionTieneUnSoloHablante() {
        Historia h=new Historia();
        for(int escena=0;escena<=Historia.ULTIMA_ESCENA;escena++) {
            h.restaurar(false,escena);
            for(Historia.Dialogo d:h.dialogos()) {
                assertNotNull(d.voz); assertFalse(d.texto.isEmpty());
                assertFalse(d.texto.contains("Dexter:")); assertFalse(d.texto.contains("Dee Dee:"));
            }
        }
        h.restaurar(false,1);
        assertEquals(Historia.Voz.DEE_DEE,h.dialogos()[0].voz);
        assertEquals(Historia.Voz.DEXTER,h.dialogos()[1].voz);
        h.restaurar(false,2);
        assertEquals(Historia.Voz.NARRADOR,h.dialogos()[1].voz);
    }
    @Test public void partidaNuevaRequiereIntroduccion() {
        Partida p=new Partida(10000);
        assertFalse(p.historia.introduccionVista); assertEquals(0,p.historia.escena);
    }
    @Test public void saltarMuestraPropositoAntesDeEntrar() {
        Historia h=new Historia(); h.irAlObjetivo();
        assertEquals(5,h.escena); assertFalse(h.introduccionVista);
        assertTrue(h.dialogo().contains("Cuida a Dexter")); h.terminar(); assertTrue(h.introduccionVista);
    }
    @Test public void noSeTerminaAntesDeConsultarObjetivo() {
        Historia h=new Historia(); assertThrows(IllegalStateException.class,h::terminar);
        assertFalse(h.introduccionVista);
    }
    @Test public void avanzarRetrocederYRestaurarMantienenLimites() {
        Historia h=new Historia(); h.retroceder(); assertEquals(0,h.escena);
        for(int i=0;i<20;i++) h.avanzar(); assertEquals(5,h.escena);
        h.restaurar(false,3); assertEquals(3,h.escena); h.retroceder(); assertEquals(2,h.escena);
        h.restaurar(true,99); assertEquals(5,h.escena); assertTrue(h.introduccionVista);
        h.restaurar(false,-1); assertEquals(0,h.escena);
    }
    @Test public void terminarHistoriaNoDaPremiosNiBorraObjetos() {
        Partida p=new Partida(10000); p.inventario.agregar("poster",1); p.inventario.equipar("poster");
        p.historia.irAlObjetivo(); p.historia.terminar(); p.historia.terminar();
        assertEquals(100,p.monedas); assertEquals(0,p.experiencia);
        assertEquals("poster",p.inventario.equipado(Articulo.Lugar.PARED));
    }
}
