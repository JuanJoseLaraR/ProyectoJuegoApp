package com.actividad.proyectojuego;

// Comprueba los nuevos espacios de decoración del dormitorio y el cielo de la ventana.

import static org.junit.Assert.*;
import org.junit.Test;

public class DecoracionDormitorioTest {
    @Test public void techoRepisaYAlfombraSoloCabenEnElDormitorio() {
        Inventario i=new Inventario(); i.agregar("movil_planetas",1); i.agregar("hormiguero",1); i.agregar("alfombra_atomo",1);
        i.zona(2);
        assertThrows(IllegalStateException.class,()->i.equipar("movil_planetas"));
        assertNull(i.equipado(Articulo.Lugar.TECHO));
        i.zona(0); i.equipar("movil_planetas"); i.equipar("hormiguero"); i.equipar("alfombra_atomo");
        assertEquals("movil_planetas",i.equipado(Articulo.Lugar.TECHO));
        assertEquals("hormiguero",i.equipado(Articulo.Lugar.REPISA));
        assertEquals("alfombra_atomo",i.equipado(Articulo.Lugar.ALFOMBRA));
        assertEquals(3,i.decoraciones().size());
    }
    @Test public void unSoloObjetoPorEspacio() {
        Inventario i=new Inventario(); i.agregar("alfombra_atomo",1); i.agregar("alfombra_galaxia",1); i.zona(0);
        i.equipar("alfombra_atomo"); i.equipar("alfombra_galaxia");
        assertEquals("alfombra_galaxia",i.equipado(Articulo.Lugar.ALFOMBRA));
        assertEquals(1,i.cantidad("alfombra_atomo"));
    }
    @Test public void losNuevosObjetosDeParedMesaYSueloSirvenEnElLaboratorio() {
        Inventario i=new Inventario(); i.agregar("telescopio",1); i.zona(3); i.equipar("telescopio");
        assertEquals("telescopio",i.equipado(Articulo.Lugar.SUELO));
    }
    @Test public void nuevasDecoracionesSeCompranUnaVezYRespetanNivel() {
        Partida p=new Partida(0); p.monedas=1000;
        Tienda.comprar(p,"lampara_lava");
        assertThrows(IllegalStateException.class,()->Tienda.comprar(p,"lampara_lava"));
        assertThrows(IllegalStateException.class,()->Tienda.comprar(p,"alfombra_galaxia"));
        p.experiencia=200; Tienda.comprar(p,"alfombra_galaxia");
        assertEquals(1000-40-60,p.monedas);
    }
    @Test public void ventanaSeOscureceDeNocheOAlDormir() {
        assertEquals(MomentoDia.DIA,MomentoDia.momento(12,false));
        assertEquals(MomentoDia.ATARDECER,MomentoDia.momento(18,false));
        assertEquals(MomentoDia.NOCHE,MomentoDia.momento(19,false));
        assertEquals(MomentoDia.NOCHE,MomentoDia.momento(3,false));
        assertEquals(MomentoDia.DIA,MomentoDia.momento(7,false));
        assertEquals(MomentoDia.NOCHE,MomentoDia.momento(12,true));
    }
}
