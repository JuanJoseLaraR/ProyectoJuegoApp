package com.actividad.proyectojuego;

// Decide qué avisos enviar y cuándo volver a revisar la partida, sin depender de Android.

import java.util.ArrayList;
import java.util.List;

/** Lógica de avisos: robots listos para defender la ciudad y necesidades bajas de Dexter. */
public final class AvisosJuego {
    private AvisosJuego() { }
    /** Orden de Necesidades.valores(): comida, ánimo, energía, higiene y salud. */
    public static final int[] UMBRALES={25,25,20,25,40};
    /** Una necesidad vuelve a poder avisar cuando sube este margen sobre su umbral. */
    public static final int MARGEN_RECUPERADO=10;
    /** Puntos que pierde cada necesidad por hora con Dexter despierto (ver Necesidades.transcurrir). */
    private static final double[] PERDIDA_POR_HORA={4,2,3,2,5};
    public static final long REVISION_MAXIMA=60*60000L, REVISION_MINIMA=60000L;
    /** Un robot reparado hace más de este tiempo ya no se anuncia (por ejemplo, al instalar la versión nueva). */
    public static final long ANTIGUEDAD_MAXIMA_ROBOT=3*60*60000L;
    public static final String[] TITULOS={
        "Dexter tiene hambre","Dexter está aburrido","Dexter tiene mucho sueño","Dexter necesita un baño","Dexter se siente enfermo"};
    private static final String[] CONSEJOS={
        "Llévalo al comedor para que coma algo.","Juega un minijuego con él para animarlo.","Llévalo a la cama para que descanse.",
        "Mándalo a la ducha con jabón.","Usa un botiquín o una poción para curarlo."};
    private static final String[] NOMBRES={"comida","ánimo","energía","higiene","salud"};

    public static String mensajeNecesidad(int necesidad,double valor) {
        return "Su "+NOMBRES[necesidad]+" bajó a "+Math.round(valor)+" de 100. "+CONSEJOS[necesidad];
    }
    public static String tituloRobot(int id) { return "¡"+CatalogoInventos.NOMBRES[id]+" está listo!"; }
    public static String mensajeRobot() { return "La computadora terminó de reconstruirlo. Ya puede salir a proteger la ciudad."; }

    /** Si la necesidad está bajo su umbral. La energía no cuenta mientras duerme porque se está recuperando. */
    public static boolean baja(int necesidad,double valor,boolean duerme) {
        if(necesidad==2 && duerme) return false;
        return valor<UMBRALES[necesidad];
    }
    public static boolean recuperada(int necesidad,double valor) { return valor>=UMBRALES[necesidad]+MARGEN_RECUPERADO; }

    /** Robots cuya reparación terminó y que todavía no se anunciaron. avisado[i] es el fin ya notificado de ROBOTS[i]. */
    public static List<Integer> robotsListos(Partida p,long[] avisado,long ahora) {
        List<Integer> listos=new ArrayList<>();
        for(int i=0;i<DefensaCiudad.ROBOTS.length;i++) {
            int id=DefensaCiudad.ROBOTS[i]; long fin=p.defensa.finReparacion(id);
            if(fin<=0 || fin>ahora || avisado[i]==fin || !p.construido(id)) continue;
            listos.add(id);
        }
        return listos;
    }
    /** Si el robot se reparó hace tanto que el aviso ya no sirve. */
    public static boolean avisoVencido(Partida p,int id,long ahora) { return ahora-p.defensa.finReparacion(id)>ANTIGUEDAD_MAXIMA_ROBOT; }

    /** Próximo momento en que conviene revisar: fin de una reparación o cuando una necesidad cruce su umbral. */
    public static long proximaRevision(Partida p,boolean[] yaAvisadas,long ahora) {
        long siguiente=ahora+REVISION_MAXIMA;
        for(int id:DefensaCiudad.ROBOTS) if(p.defensa.reparando(id,ahora)) siguiente=Math.min(siguiente,p.defensa.finReparacion(id)+1000);
        Necesidades n=p.personaje.necesidades; double[] v=n.valores(); boolean duerme=p.dormido(ahora);
        for(int i=0;i<v.length;i++) {
            if(yaAvisadas[i] || baja(i,v[i],duerme)) continue;
            if(i==2 && duerme) continue;
            double horas;
            if(i==4) horas=Math.max(0,(n.alimentacion-20)/4)+(v[i]-UMBRALES[i])/PERDIDA_POR_HORA[i];
            else horas=(v[i]-UMBRALES[i])/PERDIDA_POR_HORA[i];
            siguiente=Math.min(siguiente,ahora+(long)(horas*3600000)+30000);
        }
        return Math.max(ahora+REVISION_MINIMA,siguiente);
    }
}
