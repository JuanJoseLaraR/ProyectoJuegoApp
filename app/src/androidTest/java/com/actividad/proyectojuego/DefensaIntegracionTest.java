package com.actividad.proyectojuego;

// Pruebas que revisan defensa integracion.

import android.content.Context;
import android.graphics.*;
import android.media.MediaPlayer;
import android.content.res.AssetFileDescriptor;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class DefensaIntegracionTest {
    @Test public void turnoGuardadoRechazaRevisionViejaYAislaEspacios(){
        Context c=InstrumentationRegistry.getInstrumentation().getTargetContext();String archivo="prueba_defensa_"+System.nanoTime()+".db";
        try{long id;try(RepositorioPartida cuentas=new RepositorioPartida(c,0,archivo)){id=cuentas.registrar("defensa","Laboratorio123");}
            try(RepositorioPartida a=new RepositorioPartida(c,id,1,archivo);RepositorioPartida b=new RepositorioPartida(c,id,2,archivo)){
                Partida p=new Partida(System.currentTimeMillis());EntregaInventos.aplicar(p);p.monedas=700;a.guardar(p);b.guardar(new Partida(System.currentTimeMillis()));
                a.operarDefensa(0,5,0,0);String guardado=a.cargar().defensa.guardar();assertEquals(1,a.cargar().defensa.fase);
                try{a.operarDefensa(0,6,0,0);fail("Aceptó una revisión vieja");}catch(IllegalStateException esperado){}
                assertEquals(guardado,a.cargar().defensa.guardar());assertEquals(0,b.cargar().defensa.fase);assertEquals(100,b.cargar().monedas);
            }
            try(RepositorioPartida a=new RepositorioPartida(c,id,1,archivo)){assertEquals(5,a.cargar().defensa.robot);assertEquals(1,a.cargar().defensa.fase);assertEquals(700,a.cargar().monedas);}
        }finally{c.deleteDatabase(archivo);}
    }
    @Test public void spritesSeDibujanConTodosLosAtuendosYEstados(){
        Context c=InstrumentationRegistry.getInstrumentation().getTargetContext();SpriteRopa sprite=new SpriteRopa(c);Bitmap b=Bitmap.createBitmap(200,220,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(b);
        try{for(int ropa=0;ropa<5;ropa++)for(int estado=0;estado<5;estado++){
            Partida p=new Partida(System.currentTimeMillis());p.vestuario.restaurar("1,31,"+ropa+",0,1");Necesidades n=p.personaje.necesidades;n.energia=n.salud=n.alimentacion=n.felicidad=n.higiene=100;
            switch(estado){case 0:n.energia=10;break;case 1:n.salud=10;break;case 2:n.alimentacion=10;break;case 3:n.felicidad=10;break;case 4:n.higiene=10;}
            canvas.drawColor(Color.TRANSPARENT,PorterDuff.Mode.CLEAR);sprite.dibujarEstado(canvas,new RectF(0,20,200,220),p,System.currentTimeMillis());assertTrue(b.getPixel(100,100)!=Color.TRANSPARENT);
        }SpritesDefensa defensa=new SpritesDefensa(c);for(int id:DefensaCiudad.ROBOTS)defensa.averia(canvas,id,new RectF(0,0,200,200));for(int i=0;i<3;i++){defensa.monstruo(canvas,i,new RectF(0,0,200,200));defensa.monkey(canvas,i,new RectF(0,0,200,200));}}finally{b.recycle();}
    }
    @Test public void todosLosSonidosSePuedenAbrirSinDescomprimir() throws Exception {
        Context c=InstrumentationRegistry.getInstrumentation().getTargetContext();
        for(String file:c.getAssets().list("audio")){MediaPlayer m=new MediaPlayer();try(AssetFileDescriptor fd=c.getAssets().openFd("audio/"+file)){m.setDataSource(fd.getFileDescriptor(),fd.getStartOffset(),fd.getLength());m.prepare();assertTrue(file,m.getDuration()>0);}finally{m.release();}}
    }
}
