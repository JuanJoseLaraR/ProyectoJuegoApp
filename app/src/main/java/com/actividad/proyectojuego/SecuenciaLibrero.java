package com.actividad.proyectojuego;

// Comprueba la secuencia de colores para abrir el acceso al laboratorio.

public final class SecuenciaLibrero {
    private final int[] colores;
    private int paso;
    private boolean fallida, usada;
    public SecuenciaLibrero() {
        colores=new int[4]; java.util.Random random=new java.util.Random();
        for(int i=0;i<4;i++) colores[i]=random.nextInt(4);
    }
    public SecuenciaLibrero(int[] orden) {
        if(orden==null || orden.length!=4) throw new IllegalArgumentException("Secuencia inválida.");
        colores=orden.clone(); for(int c:colores) if(c<0 || c>3) throw new IllegalArgumentException("Color inválido.");
    }
    public int[] colores() { return colores.clone(); }
    public int paso() { return paso; }
    public boolean completa() { return paso==4 && !fallida && !usada; }
    public boolean pulsar(int color) {
        if(color<0 || color>3 || fallida || usada || paso==4) return false;
        if(colores[paso]!=color) { fallida=true; return false; }
        paso++; return true;
    }
    public void consumir() { if(!completa()) throw new IllegalStateException("Completa la secuencia de colores para entrar."); usada=true; }
}
