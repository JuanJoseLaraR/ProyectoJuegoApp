package com.actividad.proyectojuego;

// Pruebas que revisan animacion dexter.

import org.junit.Test;
import static org.junit.Assert.*;

public class AnimacionDexterTest {
    @Test public void saludoUsaLaSegundaFilaYRegresaAReposo() {
        assertEquals(4,AnimacionDexter.cuadro("Normal",1000,1000));
        assertEquals(5,AnimacionDexter.cuadro("Normal",1200,1000));
        assertEquals(6,AnimacionDexter.cuadro("Normal",1400,1000));
        assertTrue(AnimacionDexter.cuadro("Normal",2600,1000)<4);
    }
    @Test public void dormidoMantieneOjosCerradosSinSaludar() {
        assertFalse(AnimacionDexter.puedeSaludar("Dormido"));
        assertEquals(2,AnimacionDexter.cuadro("Dormido",1200,1000));
    }
    @Test public void losCuadrosSiempreQuedanDentroDeLaHoja() {
        for(String estado:new String[]{"Normal","Feliz","Triste","Enfermo","Dormido"}) {
            for(long t=0;t<30000;t+=50) {
                int n=AnimacionDexter.cuadro(estado,t,1000);
                assertTrue(n>=0 && n<8);
            }
        }
        assertEquals(2,AnimacionDexter.cuadro("Normal",4000,-1));
    }
}
