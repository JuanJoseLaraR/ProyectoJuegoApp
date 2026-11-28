package com.actividad.proyectojuego;

// Pruebas que revisan cuentas.

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class CuentasTest {
    @Test public void reconstruccionPersisteSinMezclarEspaciosNiCobrarAccionesRechazadas() {
        Context c=InstrumentationRegistry.getInstrumentation().getTargetContext();
        String archivo="prueba_obras_"+System.nanoTime()+".db";
        try {
            long id;
            try(RepositorioPartida cuentas=new RepositorioPartida(c,0,archivo)) { id=cuentas.registrar("obras","Laboratorio123"); }
            try(RepositorioPartida r=new RepositorioPartida(c,id,1,archivo); RepositorioPartida otro=new RepositorioPartida(c,id,2,archivo)) {
                r.guardar(new Partida(System.currentTimeMillis())); otro.guardar(new Partida(System.currentTimeMillis()));
                r.reconstruir(RepositorioPartida.Obra.LIMPIAR,0,0,0);
                assertEquals(88,r.cargar().monedas); assertEquals(2,r.cargar().reconstruccion.restos(0));
                try { r.reconstruir(RepositorioPartida.Obra.MEJORAR,0,3,1); fail("Reparó sobre escombros"); }
                catch(IllegalStateException esperado) { }
                assertEquals(88,r.cargar().monedas);
                r.reconstruir(RepositorioPartida.Obra.LIMPIAR,0,0,0); r.reconstruir(RepositorioPartida.Obra.LIMPIAR,0,0,0);
                r.reconstruir(RepositorioPartida.Obra.MEJORAR,0,3,1);
                try { r.reconstruir(RepositorioPartida.Obra.VISITAR,2,0,0); fail("Entró sin secuencia"); } catch(IllegalStateException esperado) { }
                SecuenciaLibrero reto=new SecuenciaLibrero(new int[]{0,1,2,3}); for(int i=0;i<4;i++)reto.pulsar(i);
                r.entrarLaboratorio(reto); r.reconstruir(RepositorioPartida.Obra.VISITAR,2,0,0);
                assertEquals(46,r.cargar().monedas); assertEquals(100,otro.cargar().monedas);
                assertEquals(3,otro.cargar().reconstruccion.restos(0));
            }
            try(RepositorioPartida r=new RepositorioPartida(c,id,1,archivo)) {
                assertEquals(2,r.cargar().reconstruccion.zona()); assertEquals(0,r.cargar().reconstruccion.restos(0));
                assertTrue(r.cargar().reconstruccion.accesoLaboratorio()); assertEquals(9,r.cargar().reconstruccion.material(0));
                r.guardar(new Partida(System.currentTimeMillis())); assertFalse(r.cargar().reconstruccion.accesoLaboratorio());
            }
        } finally { c.deleteDatabase(archivo); }
    }
    @Test public void tresEspaciosMantienenDatosSeparadosYReemplazanSoloUno() {
        Context c=InstrumentationRegistry.getInstrumentation().getTargetContext();
        String archivo="prueba_espacios_"+System.nanoTime()+".db";
        try {
            long id;
            try(RepositorioPartida cuentas=new RepositorioPartida(c,0,archivo)) { id=cuentas.registrar("slots","Laboratorio123"); }
            for(int espacio=1;espacio<=3;espacio++) {
                try(RepositorioPartida r=new RepositorioPartida(c,id,espacio,archivo)) {
                    assertFalse(r.existePartida()); Partida p=new Partida(System.currentTimeMillis());
                    p.personaje.nombre="Dexter "+espacio; p.monedas=100*espacio; p.inventario.agregar("sandwich",espacio);
                    if(espacio==1) {p.inventario.agregar("poster",1);p.inventario.equipar("poster");}
                    p.historia.restaurar(espacio==3,espacio); r.guardar(p);
                    assertTrue(p.ultimoGuardado>0);
                }
            }
            try(RepositorioPartida r=new RepositorioPartida(c,id,2,archivo)) { r.guardar(new Partida(System.currentTimeMillis())); }
            try(RepositorioPartida a=new RepositorioPartida(c,id,1,archivo);
                RepositorioPartida b=new RepositorioPartida(c,id,2,archivo);
                RepositorioPartida d=new RepositorioPartida(c,id,3,archivo)) {
                assertEquals("Dexter 1",a.cargar().personaje.nombre); assertEquals("poster",a.cargar().inventario.equipado(Articulo.Lugar.PARED));
                assertEquals(1,a.cargar().inventario.cantidad("sandwich")); assertEquals(1,a.cargar().historia.escena);
                assertTrue(b.cargar().inventario.cantidades().isEmpty()); assertFalse(b.cargar().historia.introduccionVista);
                assertEquals(300,d.cargar().monedas); assertEquals(3,d.cargar().inventario.cantidad("sandwich")); assertTrue(d.cargar().historia.introduccionVista);
                String token=a.iniciarMinijuego(1); assertFalse(d.finalizarMinijuego(token,1,50,true));
                assertTrue(a.finalizarMinijuego(token,1,50,true)); assertEquals(125,a.cargar().monedas); assertEquals(300,d.cargar().monedas);
            }
        } finally { c.deleteDatabase(archivo); }
    }
    @Test public void guardaIntroduccionSinReiniciarLaPartida() {
        Context c=InstrumentationRegistry.getInstrumentation().getTargetContext();
        String archivo="prueba_historia_"+System.nanoTime()+".db";
        try {
            long id;
            try(RepositorioPartida cuentas=new RepositorioPartida(c,0,archivo)) { id=cuentas.registrar("historia","Laboratorio123"); }
            try(RepositorioPartida r=new RepositorioPartida(c,id,archivo)) {
                Partida p=new Partida(System.currentTimeMillis()); p.monedas=250;
                p.inventario.agregar("poster",1); p.inventario.equipar("poster"); p.historia.avanzar(); p.historia.avanzar(); r.guardar(p);
            }
            try(RepositorioPartida r=new RepositorioPartida(c,id,archivo)) {
                Partida p=r.cargar(); assertEquals(2,p.historia.escena); assertFalse(p.historia.introduccionVista);
                p.historia.irAlObjetivo(); p.historia.terminar(); r.guardar(p);
            }
            try(RepositorioPartida r=new RepositorioPartida(c,id,archivo)) {
                Partida p=r.cargar(); assertTrue(p.historia.introduccionVista); assertEquals(250,p.monedas);
                assertEquals("poster",p.inventario.equipado(Articulo.Lugar.PARED));
                r.guardar(new Partida(System.currentTimeMillis())); assertFalse(r.cargar().historia.introduccionVista);
            }
        } finally { c.deleteDatabase(archivo); }
    }
    @Test public void comprasDecoracionYReinicioPersistenPorCuenta() {
        Context c=InstrumentationRegistry.getInstrumentation().getTargetContext();
        String archivo="prueba_inventario_"+System.nanoTime()+".db";
        try {
            long id,otra;
            try(RepositorioPartida cuentas=new RepositorioPartida(c,0,archivo)) {
                id=cuentas.registrar("cientifico","Laboratorio123"); otra=cuentas.registrar("otro","Laboratorio456");
            }
            try(RepositorioPartida r=new RepositorioPartida(c,id,archivo)) {
                long ahora=System.currentTimeMillis(); Partida p=new Partida(ahora); p.monedas=1000; p.experiencia=400;
                for(int i=0;i<3;i++) p.reconstruccion.limpiar(p,0,ahora);
                p.reconstruccion.mejorar(p,0,3,1,ahora);
                for(int i=0;i<3;i++) p.reconstruccion.limpiar(p,1,ahora);
                p.monedas=1000; r.guardar(p);
                for(String a:new String[]{"poster","matraces","robot","sandwich"}) r.modificarInventario(RepositorioPartida.Operacion.COMPRAR,a);
                for(String a:new String[]{"poster","matraces","robot"}) r.modificarInventario(RepositorioPartida.Operacion.EQUIPAR,a);
            }
            try(RepositorioPartida r=new RepositorioPartida(c,id,archivo); RepositorioPartida b=new RepositorioPartida(c,otra,archivo)) {
                assertEquals(857,r.cargar().monedas); assertEquals(3,r.cargar().inventario.decoraciones().size());
                assertEquals(1,r.cargar().inventario.cantidad("sandwich"));
                b.guardar(new Partida(System.currentTimeMillis())); assertTrue(b.cargar().inventario.cantidades().isEmpty());
                r.irCasa(2);
                r.modificarInventario(RepositorioPartida.Operacion.USAR,"sandwich");
                assertEquals(0,r.cargar().inventario.cantidad("sandwich")); assertEquals(857,r.cargar().monedas);
                r.modificarInventario(RepositorioPartida.Operacion.RETIRAR,"PARED");
                assertEquals(1,r.cargar().inventario.cantidad("poster")); assertNull(r.cargar().inventario.equipado(Articulo.Lugar.PARED));
                Partida ajena=b.cargar(); ajena.inventario.agregar("jabon",1); b.guardar(ajena);
                r.guardar(new Partida(System.currentTimeMillis()));
                assertTrue(r.cargar().inventario.cantidades().isEmpty()); assertTrue(r.cargar().inventario.decoraciones().isEmpty());
                assertEquals(1,b.cargar().inventario.cantidad("jabon"));
            }
        } finally { c.deleteDatabase(archivo); }
    }
    @Test public void migraRecuperaYAislaLasPartidas() {
        Context c=InstrumentationRegistry.getInstrumentation().getTargetContext();
        String archivo="prueba_cuentas_"+System.nanoTime()+".db";
        try {
            try(SQLiteDatabase db=c.openOrCreateDatabase(archivo,Context.MODE_PRIVATE,null)) {
                db.execSQL("CREATE TABLE partida (id INTEGER PRIMARY KEY, nombre TEXT, alimentacion REAL, felicidad REAL, energia REAL, higiene REAL, salud REAL, monedas INTEGER, experiencia INTEGER, actualizado INTEGER, descanso INTEGER, accion INTEGER)");
                db.execSQL("INSERT INTO partida VALUES(1,'Dexter anterior',80,80,85,90,100,321,45,?,0,0)",new Object[]{System.currentTimeMillis()});
                db.setVersion(1);
            }
            long ana, juan;
            try(RepositorioPartida cuentas=new RepositorioPartida(c,0,archivo)) {
                ana=cuentas.registrar("ana","Laboratorio123"); juan=cuentas.registrar("juan","Laboratorio456");
                assertTrue(ana>0); assertTrue(juan>0);
                assertEquals(-1,cuentas.registrar("ana","OtraClave123"));
                assertEquals(ana,cuentas.autenticar("ana","Laboratorio123"));
                assertEquals(-1,cuentas.autenticar("ana","Incorrecta123"));
            }
            try(RepositorioPartida a=new RepositorioPartida(c,ana,archivo);
                RepositorioPartida b=new RepositorioPartida(c,juan,archivo)) {
                assertTrue(a.recuperarAnterior()); assertFalse(b.recuperarAnterior());
                assertEquals(321,a.cargar().monedas); assertEquals("Dexter anterior",a.cargar().personaje.nombre);
                assertTrue(a.cargar().historia.introduccionVista);
                assertFalse(b.existePartida());
                Partida nueva=new Partida(System.currentTimeMillis()); nueva.personaje.nombre="Cerebrito"; b.guardar(nueva);
                assertEquals(100,b.cargar().monedas); assertEquals(321,a.cargar().monedas);
                nueva.monedas=77; b.guardar(nueva); assertEquals(77,b.cargar().monedas);
                String token=b.iniciarMinijuego(RondaMinijuego.MEMORIA);
                assertEquals(73,b.cargar().personaje.necesidades.energia,0.05);
                assertTrue(b.finalizarMinijuego(token,1,50,true));
                assertFalse(b.finalizarMinijuego(token,1,50,true));
                assertEquals(321,a.cargar().monedas);
            }
            try(RepositorioPartida reabrir=new RepositorioPartida(c,juan,archivo)) {
                assertEquals(102,reabrir.cargar().monedas); assertEquals("Cerebrito",reabrir.cargar().personaje.nombre);
                assertEquals(50,reabrir.cargar().recordMemoria); assertEquals(1,reabrir.cargar().victoriasMemoria);
            }
        } finally { c.deleteDatabase(archivo); }
    }
}
