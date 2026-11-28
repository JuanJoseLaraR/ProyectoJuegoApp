package com.actividad.proyectojuego;

// Controla reactivos, mezclas, pociones y sus efectos.

/** Reactivos y efectos ficticios del juego, guardados por partida. */
public final class Quimica {
    public static final String[] REACTIVOS={"Rojo","Azul","Verde"};
    public static final String[] NOMBRES={"Chispa energética","Tónico reparador","Burbuja alegre","Mini-Dexter"};
    public static final String[] EFECTOS={"+25 energía, -5 alimentación","+20 salud, -8 energía","+25 felicidad, -5 higiene","Dexter pequeño durante 60 segundos; +10 felicidad, -5 energía"};
    public static final int[][] RECETAS={{0,1},{0,2},{1,2},{1,1}};
    private boolean mesa;
    private final int[] reactivos=new int[3], pociones=new int[4];
    private int efecto=-1;
    private long efectoHasta;
    private static void indice(int i,int max) { if(i<0 || i>=max)throw new IllegalArgumentException("Selección desconocida."); }
    public boolean instalada(){return mesa;}
    public int reactivo(int i){indice(i,3);return reactivos[i];}
    public int pocion(int i){indice(i,4);return pociones[i];}
    public int efecto(long ahora){return ahora<efectoHasta?efecto:-1;}
    public long restante(long ahora){return Math.max(0,efectoHasta-ahora);}
    private void zona(Partida p) {
        if(p.reconstruccion.zona()!=3)throw new IllegalStateException("Visita la zona de Energía y química.");
        if(p.reconstruccion.restos(3)>0 || p.reconstruccion.mejora(3,2)==0)throw new IllegalStateException("Limpia esta zona y repara su mesa de trabajo primero.");
    }
    private void despierto(Partida p,long ahora,int energia){
        p.actualizar(ahora);
        if(p.dormido(ahora))throw new IllegalStateException("Despierta a Dexter primero.");
        if(p.personaje.necesidades.energia<energia)throw new IllegalStateException("Necesitas "+energia+" de energía.");
    }
    public String instalar(Partida p,long ahora){
        zona(p); if(mesa)throw new IllegalStateException("La mesa de química ya está instalada.");
        despierto(p,ahora,8); if(p.monedas<50)throw new IllegalStateException("Necesitas 50 monedas.");
        p.monedas-=50;p.personaje.necesidades.cambiar(0,0,-8,-3,0);mesa=true;
        return "Mesa de química instalada. -50 monedas, -8 energía, -3 higiene.";
    }
    public String comprar(Partida p,int i){
        indice(i,3);zona(p);if(!mesa)throw new IllegalStateException("Instala la mesa de química primero.");
        if(reactivos[i]>96)throw new IllegalStateException("No cabe el paquete (máximo 99).");
        if(p.monedas<12)throw new IllegalStateException("Necesitas 12 monedas.");
        p.monedas-=12;reactivos[i]+=3;return "Compraste 3 reactivos de color "+REACTIVOS[i]+".";
    }
    public static int resultado(int a,int b){
        indice(a,3);indice(b,3);
        for(int i=0;i<4;i++)if((RECETAS[i][0]==a && RECETAS[i][1]==b)||(RECETAS[i][1]==a && RECETAS[i][0]==b))return i;
        return -1;
    }
    public String mezclar(Partida p,int a,int b,long ahora){
        int i=resultado(a,b);zona(p);if(!mesa)throw new IllegalStateException("Instala la mesa primero.");
        if(i<0)throw new IllegalStateException("Esa mezcla no tiene receta. No se gastaron reactivos.");
        if(pociones[i]>=9)throw new IllegalStateException("Ya tienes 9 de esta poción.");
        if(reactivos[a]<(a==b?2:1) || reactivos[b]<1)throw new IllegalStateException("Faltan reactivos para esta mezcla.");
        despierto(p,ahora,4);reactivos[a]--;reactivos[b]--;pociones[i]++;
        p.personaje.necesidades.cambiar(0,0,-4,-3,0);p.experiencia+=5;
        return "Preparaste "+NOMBRES[i]+". -4 energía, -3 higiene; +5 XP. Puedes beberla o guardarla.";
    }
    public String beber(Partida p,int i,long ahora){
        indice(i,4);zona(p);if(pociones[i]==0)throw new IllegalStateException("No tienes esta poción.");
        despierto(p,ahora,i==1?8:i==3?5:0);
        if(efecto(ahora)>=0)throw new IllegalStateException("Espera a que termine el efecto actual antes de beber otra.");
        Necesidades n=p.personaje.necesidades;
        if((i==0 && n.energia>=100)||(i==1 && n.salud>=100)||(i==2 && n.felicidad>=100))throw new IllegalStateException("Esa necesidad ya está llena. Guarda la poción para después.");
        pociones[i]--;
        if(i==0)n.cambiar(-5,0,25,0,0);
        if(i==1)n.cambiar(0,0,-8,0,20);
        if(i==2)n.cambiar(0,25,0,-5,0);
        if(i==3)n.cambiar(0,10,-5,0,0);
        efecto=i;efectoHasta=ahora+(i==3?60000:15000);
        return "Dexter bebió "+NOMBRES[i]+": "+EFECTOS[i]+".";
    }
    public String guardar(){return "1,"+(mesa?1:0)+","+reactivos[0]+","+reactivos[1]+","+reactivos[2]+","+pociones[0]+","+pociones[1]+","+pociones[2]+","+pociones[3]+","+efecto+","+efectoHasta;}
    public void restaurar(String s){
        if(s==null || s.isEmpty())return;
        String[] t=s.split(",");if(t.length!=11 || !t[0].equals("1"))throw new IllegalArgumentException("Química inválida.");
        int[] n=new int[9];for(int i=0;i<9;i++)n[i]=Integer.parseInt(t[i+1]);long hasta=Long.parseLong(t[10]);
        if(n[0]<0 || n[0]>1 || n[8]<-1 || n[8]>3 || hasta<0)throw new IllegalArgumentException("Efecto inválido.");
        for(int i=1;i<8;i++)if(n[i]<0 || n[i]>(i<4?99:9))throw new IllegalArgumentException("Cantidad inválida.");
        mesa=n[0]==1;System.arraycopy(n,1,reactivos,0,3);System.arraycopy(n,4,pociones,0,4);efecto=n[8];efectoHasta=hasta;
    }
}
