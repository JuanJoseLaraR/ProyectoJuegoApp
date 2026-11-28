package com.actividad.proyectojuego;

// Guarda la limpieza, mejoras y materiales de las zonas.

/** Estado independiente por partida: limpiar no repara ni concede mejoras. */
public final class Reconstruccion {
    public static final String[] ZONAS={"Dormitorio", "Laboratorio · Centro de mando", "Laboratorio · Robótica", "Laboratorio · Energía y química", "Laboratorio · Exposición", "Laboratorio · Hangar de proyectos"};
    public static final String[] CALIDADES={"Destruido", "Básico", "Mejorado", "Avanzado"};
    public static final String[] MATERIALES={"Chatarra", "Tuercas", "Circuitos"};
    public static final String[] INVENTOS={"Robot asistente", "Dexo-traje", "Máquina del tiempo", "Teletransportador", "Computadora central", "Rayo de laboratorio"};
    public static final int[][] RECETAS={{8,6,2},{18,12,6},{20,16,10},{14,10,8},{10,8,6},{8,8,4}};
    public static final int[] COSTES={30,80,120,90,65,45};
    private final int[] restos={3,3,3,3,3,3};
    private final int[][] mejoras=new int[6][6];
    private final int[] materiales=new int[3];
    private final boolean[] fabricados=new boolean[6];
    private final int[] ubicaciones={-1,-1,-1,-1,-1,-1};
    private int zona;
    private static void indice(int n,int limite) { if(n<0 || n>=limite) throw new IllegalArgumentException("Selección desconocida."); }
    public int zona() { return zona; }
    public int restos(int z) { indice(z,6); return restos[z]; }
    public int mejora(int z,int elemento) { indice(z,6); indice(elemento,6); return mejoras[z][elemento]; }
    public int material(int m) { indice(m,3); return materiales[m]; }
    public boolean fabricado(int i) { indice(i,6); return fabricados[i]; }
    public int ubicacion(int i) { indice(i,6); return ubicaciones[i]; }
    public boolean accesoLaboratorio() { return mejoras[0][3]>0; }
    public String elemento(int z,int e) {
        indice(z,6); indice(e,6);
        return (z==0?new String[]{"Paredes","Piso","Cama","Librero secreto","Póster","Armario"}:new String[]{"Paredes","Piso","Mesa de trabajo","Consola","Póster","Almacén"})[e];
    }
    public void restaurarParaPruebas(){
        for(int z=0;z<6;z++){restos[z]=0;java.util.Arrays.fill(mejoras[z],3);}
        for(int m=0;m<3;m++)agregarMaterial(m,100);
        java.util.Arrays.fill(fabricados,true);
    }
    public String siguientePaso() {
        if(restos[0]>0) return "Retira los escombros del dormitorio: quedan "+restos[0]+" montones.";
        if(!accesoLaboratorio()) return "Repara el librero secreto del dormitorio para entrar al laboratorio.";
        if(zona==0) return "Toca el librero del dormitorio y repite la secuencia de colores para entrar al laboratorio.";
        if(restos[2]>0 || mejoras[2][2]==0) return "Limpia Robótica y repara su mesa para fabricar inventos.";
        return "Mejora tus habitaciones, reúne materiales y coloca tus inventos.";
    }
    private void acceso(int z) {
        indice(z,6);
        if(z>0 && !accesoLaboratorio()) throw new IllegalStateException("Primero limpia el dormitorio y repara el librero secreto.");
    }
    public void visitar(int z) { acceso(z); zona=z; }
    private void limpia(int z) { acceso(z); if(restos[z]>0) throw new IllegalStateException("Primero retira todos los escombros de esta zona."); }
    private static void esfuerzo(Partida p,long ahora,int monedas,int energia) {
        p.actualizar(ahora);
        if(p.dormido(ahora)) throw new IllegalStateException("Dexter está descansando.");
        if(p.personaje.necesidades.salud<40) throw new IllegalStateException("Dexter necesita al menos 40 de salud.");
        if(p.personaje.necesidades.energia<energia) throw new IllegalStateException("Necesitas "+energia+" de energía.");
        if(p.monedas<monedas) throw new IllegalStateException("Necesitas "+monedas+" monedas.");
    }
    public String limpiar(Partida p,int z,long ahora) {
        acceso(z);
        if(restos[z]==0) throw new IllegalStateException("Esta zona ya no tiene escombros.");
        esfuerzo(p,ahora,12,8);
        p.monedas-=12; p.personaje.necesidades.cambiar(0,2,-8,-10,0);
        restos[z]--; agregarMaterial(0,3); agregarMaterial(1,2); p.experiencia+=5;
        return "Retiraste un montón: -12 monedas, -8 energía, -10 higiene. Recuperaste 3 de chatarra y 2 tuercas. "+(restos[z]==0?"Ahora puedes reparar los daños.":"Quedan "+restos[z]+" montones.");
    }
    public int precioMejora(int z,int e,int nivel) {
        indice(z,6); indice(e,6);
        if(nivel<1 || nivel>3 || nivel<=mejoras[z][e]) throw new IllegalArgumentException("Elige una mejora superior a la actual.");
        int base=new int[]{20,16,24,18,12,22}[e];
        int precio=0; for(int n=mejoras[z][e]+1;n<=nivel;n++) precio+=base*n;
        return precio;
    }
    public String mejorar(Partida p,int z,int e,int nivel,long ahora) {
        limpia(z); int precio=precioMejora(z,e,nivel); esfuerzo(p,ahora,precio,4*nivel);
        p.monedas-=precio; p.personaje.necesidades.cambiar(0,3,-4*nivel,-3,0); mejoras[z][e]=nivel; p.experiencia+=5;
        return elemento(z,e)+": "+CALIDADES[nivel]+". -"+precio+" monedas, -"+(4*nivel)+" energía, -3 higiene."+(z==0 && e==3?" ¡El acceso secreto al laboratorio está abierto!":"");
    }
    public void agregarMaterial(int m,int cantidad) { indice(m,3); if(cantidad<0) throw new IllegalArgumentException("Cantidad inválida."); materiales[m]=(int)Math.min(999L,(long)materiales[m]+cantidad); }
    public String comprarMaterial(Partida p,int m) {
        indice(m,3); int cantidad=m==2?3:5, precio=new int[]{10,15,24}[m];
        if(materiales[m]+cantidad>999) throw new IllegalStateException("No cabe el paquete completo (máximo 999).");
        if(p.monedas<precio) throw new IllegalStateException("Necesitas "+precio+" monedas.");
        p.monedas-=precio; agregarMaterial(m,cantidad); return "+"+cantidad+" "+MATERIALES[m]+". -"+precio+" monedas.";
    }
    public String fabricar(Partida p,int i,long ahora) {
        indice(i,6); limpia(2);
        if(mejoras[2][2]==0) throw new IllegalStateException("Repara la mesa de Robótica para fabricar.");
        if(fabricados[i]) throw new IllegalStateException("Ya fabricaste este invento; puedes cambiarlo de lugar.");
        for(int m=0;m<3;m++) if(materiales[m]<RECETAS[i][m]) throw new IllegalStateException("Faltan materiales para "+INVENTOS[i]+".");
        esfuerzo(p,ahora,COSTES[i],10);
        for(int m=0;m<3;m++) materiales[m]-=RECETAS[i][m];
        p.monedas-=COSTES[i]; p.personaje.necesidades.cambiar(0,5,-10,-5,0); p.experiencia+=15; fabricados[i]=true;
        return "Fabricaste "+INVENTOS[i]+". Elige una zona y un espacio para exhibirlo. -10 energía, -5 higiene.";
    }
    public static int sitio(int z,int espacio){indice(z,6);indice(espacio,4);return (z==0?16:z==5?20:(z-1)*4)+espacio;}
    public static int zonaDeSitio(int sitio){indice(sitio,24);return sitio>=20?5:sitio>=16?0:1+sitio/4;}
    public int inventoEn(int z,int espacio) {
        indice(z,6); indice(espacio,4); int lugar=sitio(z,espacio);

        for(int i=0;i<6;i++) if(ubicaciones[i]==lugar) return i;
        return -1;
    }
    public String colocar(int i,int z,int espacio) {
        indice(i,6); indice(espacio,4); limpia(z);

        if(!fabricados[i]) throw new IllegalStateException("Primero fabrica este invento.");
        int anterior=inventoEn(z,espacio);
        if(anterior>=0) ubicaciones[anterior]=-1;
        ubicaciones[i]=sitio(z,espacio);
        return INVENTOS[i]+" colocado en "+ZONAS[z]+", espacio "+(espacio+1)+"."+(anterior>=0 && anterior!=i?" El anterior vuelve a tus inventos guardados.":"");
    }
    public String retirar(int i) { indice(i,6); ubicaciones[i]=-1; return "Invento guardado; puedes colocarlo de nuevo."; }
    public String guardar() {
        StringBuilder s=new StringBuilder("3,").append(zona);
        for(int n:restos) s.append(',').append(n);
        for(int[] fila:mejoras) for(int n:fila) s.append(',').append(n);
        for(int n:materiales) s.append(',').append(n);
        for(boolean b:fabricados) s.append(',').append(b?1:0);
        for(int n:ubicaciones) s.append(',').append(n);
        return s.toString();
    }
    public void restaurar(String valor) {
        if(valor==null || valor.isEmpty()) return;
        String[] t=valor.split(",",-1);
        if(!((t.length==47 && t[0].equals("1")) || (t.length==52 && t[0].equals("2")) || (t.length==59 && t[0].equals("3")))) throw new IllegalArgumentException("Estado de reconstrucción desconocido.");
        Reconstruccion r=new Reconstruccion(); int k=1;
        int cantidadZonas=t[0].equals("3")?6:5;
        r.zona=leer(t[k++],0,cantidadZonas-1);
        for(int z=0;z<cantidadZonas;z++) r.restos[z]=leer(t[k++],0,3);
        for(int z=0;z<cantidadZonas;z++) for(int e=0;e<(t[0].equals("1")?5:6);e++) r.mejoras[z][e]=leer(t[k++],0,3);
        for(int m=0;m<3;m++) r.materiales[m]=leer(t[k++],0,999);
        for(int i=0;i<6;i++) r.fabricados[i]=leer(t[k++],0,1)==1;
        boolean[] ocupado=new boolean[24];
        for(int i=0;i<6;i++) {
            int sitio=leer(t[k++],-1,t[0].equals("3")?23:19); r.ubicaciones[i]=sitio;
            if(sitio>=0) {
                if(!r.fabricados[i] || ocupado[sitio]) throw new IllegalArgumentException("Ubicación de invento inválida.");
                ocupado[sitio]=true;
            }
        }
        if(cantidadZonas==5){boolean completa=true;for(int z=0;z<5;z++){if(r.restos[z]!=0)completa=false;for(int e=0;e<6;e++)if(r.mejoras[z][e]!=3)completa=false;}if(completa){r.restos[5]=0;java.util.Arrays.fill(r.mejoras[5],3);}}
        zona=r.zona;
        System.arraycopy(r.restos,0,restos,0,6); for(int z=0;z<6;z++) System.arraycopy(r.mejoras[z],0,mejoras[z],0,6);
        System.arraycopy(r.materiales,0,materiales,0,3); System.arraycopy(r.fabricados,0,fabricados,0,6); System.arraycopy(r.ubicaciones,0,ubicaciones,0,6);
    }
    private static int leer(String t,int min,int max) { int n=Integer.parseInt(t); if(n<min || n>max) throw new IllegalArgumentException("Estado fuera de rango."); return n; }
}
