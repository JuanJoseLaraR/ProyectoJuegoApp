package com.actividad.proyectojuego;

// Pruebas que revisan estado visual dexter.
import org.junit.Test;
import static org.junit.Assert.*;
public class EstadoVisualDexterTest {
    @Test public void cadaNecesidadTieneSuExpresion(){for(int i=0;i<5;i++){Necesidades n=new Necesidades();n.energia=n.salud=n.alimentacion=n.felicidad=n.higiene=100;switch(i){case 0:n.energia=20;break;case 1:n.salud=20;break;case 2:n.alimentacion=20;break;case 3:n.felicidad=20;break;case 4:n.higiene=20;}assertEquals(i,EstadoVisualDexter.seleccionar(n));}}
    @Test public void saludCriticaTienePrioridad(){Necesidades n=new Necesidades();n.salud=10;n.energia=0;assertEquals(1,EstadoVisualDexter.seleccionar(n));}
    @Test public void recuperarseDevuelveSpriteNormal(){Necesidades n=new Necesidades();n.energia=n.salud=n.alimentacion=n.felicidad=n.higiene=100;assertEquals(-1,EstadoVisualDexter.seleccionar(n));n.energia=34;assertEquals(0,EstadoVisualDexter.seleccionar(n));n.energia=35;assertEquals(-1,EstadoVisualDexter.seleccionar(n));}
}
