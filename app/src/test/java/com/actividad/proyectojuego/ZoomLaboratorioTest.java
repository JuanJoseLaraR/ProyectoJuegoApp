package com.actividad.proyectojuego;

// Pruebas que revisan zoom laboratorio.
import org.junit.Test;
import static org.junit.Assert.*;
public class ZoomLaboratorioTest {
 @Test public void vistaInicialTieneTamanoCompactoPositivo(){assertEquals(230,ZoomLaboratorio.alto(230,100));assertEquals(1438,ZoomLaboratorio.ancho(230,100));assertEquals(230f/320f,ZoomLaboratorio.ancho(230,100)/(float)PlanoInventos.ANCHO,.001);}
 @Test public void zoomNoDesapareceNiCreceSinLimite(){assertEquals(50,ZoomLaboratorio.limitar(-100));assertEquals(200,ZoomLaboratorio.limitar(900));assertEquals(115,ZoomLaboratorio.alto(230,0));assertEquals(460,ZoomLaboratorio.alto(230,999));}
 @Test public void mantieneElCentroAlAcercarse(){assertEquals(400,ZoomLaboratorio.centrar(100,400,1000,2000));}
 @Test public void desplazarNoSaleDeLosBordes(){assertEquals(0,ZoomLaboratorio.centrar(0,400,1000,500));assertEquals(100,ZoomLaboratorio.centrar(600,400,1000,500));assertEquals(0,ZoomLaboratorio.centrar(100,400,1000,200));}
}
