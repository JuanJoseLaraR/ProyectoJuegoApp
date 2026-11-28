package com.actividad.proyectojuego;

// Controla preguntas, respuestas, tiempo y puntos de una ronda.

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Random;

/** Reglas independientes de la pantalla y de los temporizadores Android. */
public class RondaMinijuego implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final int MEMORIA = 1, PIEZAS = 2, CALCULO = 3, CODIGOS = 4;
    public final int tipo;
    public final String token;
    public final ArrayList<Integer> secuencia = new ArrayList<>();
    public int paso, rondas, puntos, errores, objetivo = -1;
    public boolean mostrando, terminada, victoria;
    public long restante = 30000, siguientePieza;
    public RondaMinijuego(int tipo, String token) { this.tipo = tipo; this.token = token; }
    // Genera los colores que debe recordar el jugador.
    public void nuevaSecuencia(Random azar) {
        secuencia.add(azar.nextInt(4)); paso = 0; mostrando = true; restante = 8000;
    }
    public void pulsarMemoria(int boton) {
        if (terminada || mostrando || tipo != MEMORIA) return;
        if (boton != secuencia.get(paso)) { terminar(false); return; }
        paso++;
        if (paso == secuencia.size()) {
            rondas++; puntos = rondas * 10; mostrando = true;
            if (rondas == 5) terminar(true);
        }
    }
    public void pulsarPieza(int boton) {
        if (terminada || tipo != PIEZAS || objetivo < 0) return;
        if (boton == objetivo) { puntos += 10; objetivo = -1; }
        else { puntos = Math.max(0, puntos - 5); errores++; if (errores >= 5) terminar(false); }
    }

    public String pregunta="";
    public final int[] opciones=new int[4];
    public static boolean valido(int tipo){return tipo>=MEMORIA && tipo<=CODIGOS;}
    // Prepara el siguiente reto de la ronda.
    public void prepararPregunta(Random azar){
        if(terminada || tipo<CALCULO)return;
        objetivo=azar.nextInt(4);
        int respuesta;
        if(tipo==CALCULO){
            int a=azar.nextInt(16)+2,b=azar.nextInt(12)+1;
            boolean sumar=azar.nextBoolean();
            respuesta=sumar?a+b:a*b;
            pregunta=a+(sumar?" + ":" × ")+b+" = ?";
        }else{
            int a=azar.nextInt(10)+1,paso=azar.nextInt(7)+2;
            respuesta=a+paso*3;
            pregunta=a+" · "+(a+paso)+" · "+(a+2*paso)+" · ?";
        }
        for(int i=0;i<4;i++)opciones[i]=respuesta+(i-objetivo)* (tipo==CALCULO?1:2);
        restante=tipo==CALCULO?10000:8000;
    }
    // Comprueba la respuesta y actualiza los puntos.
    public void responder(int boton,Random azar){
        if(terminada || tipo<CALCULO || boton<0 || boton>3)return;
        if(boton==objetivo)puntos+=20;else errores++;
        rondas++;
        if(rondas>=8)terminar(puntos>=100);else prepararPregunta(azar);
    }
    // Termina la ronda cuando se acaba el tiempo.
    public void agotarTiempo() { terminar(tipo != MEMORIA && puntos >= 100); }
    private void terminar(boolean gano) { terminada = true; victoria = gano; }
}
