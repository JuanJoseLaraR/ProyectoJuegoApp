package com.actividad.proyectojuego;

// Guarda las escenas y diálogos de la introducción.

/** Introducción independiente de las futuras misiones y recetas de inventos. */
public final class Historia {
    public static final int ULTIMA_ESCENA=5;
    public static final String OBJETIVO="Ayuda a Dexter a reconstruir su laboratorio";
    public boolean introduccionVista;
    public int escena;
    public void avanzar() { escena=Math.min(ULTIMA_ESCENA,escena+1); }
    public void retroceder() { escena=Math.max(0,escena-1); }
    public void irAlObjetivo() { escena=ULTIMA_ESCENA; }
    public void terminar() {
        if(escena!=ULTIMA_ESCENA) throw new IllegalStateException("Primero consulta el propósito de la aventura.");
        introduccionVista=true;
    }
    public void restaurar(boolean vista,int paso) { introduccionVista=vista; escena=Math.max(0,Math.min(ULTIMA_ESCENA,paso)); }
    public String titulo() {
        return new String[]{"Un experimento extraordinario","Un botón demasiado tentador","Una reacción inesperada","Lo que quedó del laboratorio","Un nuevo asistente","Reconstruyamos juntos"}[escena];
    }
    public enum Voz {
        DEXTER("Dexter"), DEE_DEE("Dee Dee"), NARRADOR("Narrador"), OBJETIVO("Tu objetivo");
        public final String nombre;
        Voz(String nombre) { this.nombre=nombre; }
    }
    public static final class Dialogo {
        public final Voz voz;
        public final String texto;
        Dialogo(Voz voz,String texto) { this.voz=voz; this.texto=texto; }
    }
    public Dialogo[] dialogos() {
        return new Dialogo[][]{
            {new Dialogo(Voz.NARRADOR,"En su laboratorio secreto, Dexter está a punto de probar su último invento."),
             new Dialogo(Voz.DEXTER,"¡Por fin! Mi amplificador de energía está listo. Con él podré alimentar todos mis inventos. Solo debo terminar una última prueba…")},
            {new Dialogo(Voz.DEE_DEE,"¡Ooooh! ¿Y este botón qué hace?"),
             new Dialogo(Voz.DEXTER,"¡Dee Dee, no lo toques!")},
            {new Dialogo(Voz.DEXTER,"¡Nooo! ¡La energía se está saliendo de control!"),
             new Dialogo(Voz.NARRADOR,"Un estruendo sacude el laboratorio. Por suerte, Dexter y Dee Dee logran ponerse a salvo.")},
            {new Dialogo(Voz.NARRADOR,"El humo se disipa. La explosión dañó el laboratorio y el dormitorio: la cama, los pósteres y el librero secreto están destrozados. Habrá que empezar retirando los escombros."),
             new Dialogo(Voz.DEXTER,"Mi laboratorio… ¡Años de trabajo!")},
            {new Dialogo(Voz.DEXTER,"Tendré que reconstruir mis máquinas. ¿Serás mi asistente?"),
             new Dialogo(Voz.DEXTER,"Ayúdame a cuidarme, reunir recursos y convertir este desastre en un laboratorio aún mejor.")},
            {new Dialogo(Voz.OBJETIVO,"Cuida a Dexter y ayúdalo a reconstruir su laboratorio, un invento a la vez.\n\nPara empezar:\n• Atiende su comida, descanso, higiene, felicidad y salud.\n• Juega para ganar monedas y experiencia.\n• Limpia el dormitorio y repara el librero secreto.\n• Abre las cinco zonas del laboratorio, repara sus daños y fabrica inventos con chatarra, tuercas y circuitos."),
             new Dialogo(Voz.DEXTER,"¡Manos a la ciencia! Y esta vez… nada de tocar botones sin permiso.")}
        }[escena];
    }
    public String hablante() { return dialogos()[0].voz.nombre; }
    public String dialogo() {
        StringBuilder texto=new StringBuilder();
        for(Dialogo d:dialogos()) { if(texto.length()>0) texto.append("\n\n"); texto.append(d.texto); }
        return texto.toString();
    }
}
