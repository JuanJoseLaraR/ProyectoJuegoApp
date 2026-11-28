package com.actividad.proyectojuego;

// Guarda la ropa comprada, el atuendo elegido y los temas de habitación.

/** La pijama de dormir no reemplaza el atuendo elegido para despertar. */
public final class Vestuario {
    public static final String[] NOMBRES={"Bata de científico","Pijama de rayas rojas","Mono de mecánico","Traje de protección","Traje espacial"};
    public static final int[] PRECIOS={0,0,45,80,120};
    public static final String[] TEMAS={"Dormitorio clásico","Azul científico","Violeta espacial"};
    public static final int[] PRECIO_TEMAS={0,30,45};
    private int prendas=3, elegido, tema, temas=1;
    private static void indice(int i,int max) { if(i<0 || i>=max) throw new IllegalArgumentException("Selección desconocida."); }
    public boolean tiene(int i) { indice(i,5); return (prendas&(1<<i))!=0; }
    public int elegido() { return elegido; }
    public int tema() { return tema; }
    public boolean tieneTema(int i) { indice(i,3); return (temas&(1<<i))!=0; }
    public int cuadro(boolean dormido) { return dormido?1:new int[]{4,0,5,6,7}[elegido]; }
    public String comprar(Partida p,int i) {
        indice(i,5); if(tiene(i)) throw new IllegalStateException("Ya tienes esta prenda.");
        if(p.monedas<PRECIOS[i]) throw new IllegalStateException("No tienes suficientes monedas.");
        p.monedas-=PRECIOS[i]; prendas|=1<<i; return NOMBRES[i]+" añadido al armario.";
    }
    public String vestir(Partida p,int i,long ahora) {
        indice(i,5); p.actualizar(ahora);
        if(p.dormido(ahora)) throw new IllegalStateException("Despierta a Dexter antes de cambiar su ropa.");
        if(!tiene(i)) throw new IllegalStateException("Compra esta prenda en la tienda.");
        elegido=i; return "Dexter lleva: "+NOMBRES[i]+".";
    }
    public String decorar(Partida p,int i) {
        indice(i,3);
        if(p.reconstruccion.mejora(0,0)==0) throw new IllegalStateException("Repara las paredes del dormitorio antes de cambiar el diseño.");
        if(!tieneTema(i)) {
            if(p.monedas<PRECIO_TEMAS[i]) throw new IllegalStateException("No tienes suficientes monedas.");
            p.monedas-=PRECIO_TEMAS[i]; temas|=1<<i;
        }
        tema=i; return "Diseño aplicado: "+TEMAS[i]+". Puedes volver a usar los diseños comprados sin pagar.";
    }
    public String guardar() { return "1,"+prendas+","+elegido+","+tema+","+temas; }
    public void restaurar(String s) {
        if(s==null || s.isEmpty()) return;
        String[] t=s.split(","); if(t.length!=5 || !"1".equals(t[0])) throw new IllegalArgumentException("Vestuario desconocido.");
        int p=Integer.parseInt(t[1]),e=Integer.parseInt(t[2]),color=Integer.parseInt(t[3]),c=Integer.parseInt(t[4]);
        indice(e,5); indice(color,3);
        if(p<3 || p>31 || (p&3)!=3 || (p&(1<<e))==0 || c<1 || c>7 || (c&1)==0 || (c&(1<<color))==0) throw new IllegalArgumentException("Vestuario inválido.");
        prendas=p; elegido=e; tema=color; temas=c;
    }
}
