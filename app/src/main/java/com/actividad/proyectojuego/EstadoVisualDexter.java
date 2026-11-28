package com.actividad.proyectojuego;

// Elige la expresión de Dexter según su necesidad más baja.

/** Prioridad de expresión: salud crítica primero; luego la necesidad más baja. */
public final class EstadoVisualDexter {
    public static int seleccionar(Necesidades n){
        if(n.salud<25)return 1;
        double[] valores={n.energia,n.salud,n.alimentacion,n.felicidad,n.higiene};
        int indice=-1;double minimo=35;
        for(int i=0;i<valores.length;i++)if(valores[i]<minimo){minimo=valores[i];indice=i;}
        return indice;
    }
    public static String nombre(int estado){return estado<0?"":new String[]{"Cansado","Salud baja","Tiene hambre","Triste","Necesita un baño"}[estado];}
}
