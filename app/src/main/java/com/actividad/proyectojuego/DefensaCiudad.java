package com.actividad.proyectojuego;

// Controla los turnos, daños, mejoras y reparación de los robots.

/** Estado de combate y reparaciones independiente de la interfaz y del espacio de guardado. */
public final class DefensaCiudad {
    public static final int[] ROBOTS={1,5,6,13};
    public static final String[] MONSTRUOS={"Garra violeta","Cangrejo acorazado","Coloso de magma"};
    public static final String[] MANOS={"Piedra","Papel","Tijera"};
    public static final int MENU=0,SORTEO=1,DEXTER=2,MONSTRUO=3,VICTORIA=4,DERROTA=5;
    private final int[] blindaje=new int[4],armas=new int[4];
    private final long[] repararHasta=new long[4];
    public int fase,robot=1,enemigo,vidaRobot,vidaMonstruo,victorias,revision;
    public int manoDexter=-1,manoMonstruo=-1,ultimoAtacante;
    public long siguienteAtaque;
    public static int indice(int id){for(int i=0;i<ROBOTS.length;i++)if(ROBOTS[i]==id)return i;throw new IllegalArgumentException("Robot de combate desconocido.");}
    public static boolean combatiente(int id){for(int r:ROBOTS)if(r==id)return true;return false;}
    public int nivel(int id,boolean ataque){return (ataque?armas:blindaje)[indice(id)];}
    public int vida(int id){return new int[]{120,150,190,100}[indice(id)]+nivel(id,false)*30;}
    public int ataque(int id){return new int[]{24,30,34,28}[indice(id)]+nivel(id,true)*7;}
    public int vidaEnemigo(){return new int[]{100,160,230}[enemigo];}
    public int ataqueEnemigo(){return new int[]{24,32,42}[enemigo];}
    public int coste(int id,boolean ataque){return 100*(nivel(id,ataque)+1);}
    public int piezas(int id,boolean ataque){return 2+nivel(id,ataque);}
    public static String pieza(boolean ataque){return ataque?"servo_dexo":"placa_dexo";}
    public boolean enCombate(){return fase>=SORTEO&&fase<=MONSTRUO;}
    public boolean reparando(int id,long ahora){return combatiente(id)&&repararHasta[indice(id)]>ahora;}
    public long restante(int id,long ahora){return Math.max(0,repararHasta[indice(id)]-ahora);}
    /** Momento en que la computadora termina de reconstruir el robot; 0 si nunca se ha reparado. */
    public long finReparacion(int id){return repararHasta[indice(id)];}
    public static String reloj(long ms){long s=(ms+999)/1000;return String.format(java.util.Locale.ROOT,"%02d:%02d",s/60,s%60);}
    public void disponible(int id,long ahora){if(reparando(id,ahora))throw new IllegalStateException("La computadora reconstruye este robot: "+reloj(restante(id,ahora))+".");if(enCombate()&&robot==id)throw new IllegalStateException("Este robot está defendiendo la ciudad.");}
    // Mejora el robot usando monedas y piezas.
    public void mejorar(Partida p,int id,boolean ataque,long ahora){
        indice(id);if(enCombate())throw new IllegalStateException("Termina el combate antes de mejorar robots.");
        disponible(id,ahora);if(!p.construido(id))throw new IllegalStateException("Construye primero este robot.");
        int n=nivel(id,ataque),precio=coste(id,ataque),cantidad=piezas(id,ataque);
        if(n>=5)throw new IllegalStateException("Mejora máxima alcanzada.");
        if(p.monedas<precio||p.inventario.cantidad(pieza(ataque))<cantidad)throw new IllegalStateException("Necesitas "+precio+" monedas y "+cantidad+" "+Tienda.articulo(pieza(ataque)).nombre+".");
        for(int i=0;i<cantidad;i++)p.inventario.consumir(pieza(ataque));p.monedas-=precio;(ataque?armas:blindaje)[indice(id)]++;revision++;
    }
    // Prepara la vida del robot y del monstruo para el combate.
    public void iniciar(Partida p,int id,int monstruo,long ahora){
        indice(id);if(enCombate())throw new IllegalStateException("Ya hay un combate pendiente.");
        if(monstruo<0||monstruo>2)throw new IllegalArgumentException("Alerta desconocida.");
        disponible(id,ahora);if(!p.construido(id))throw new IllegalStateException("Construye este robot en Inventos.");
        if(p.ocupado(ahora)||p.dormido(ahora)||!p.rondaActiva.isEmpty())throw new IllegalStateException("Termina la actividad de Dexter antes de salir.");
        if(p.dexo.hasta()>ahora)throw new IllegalStateException("Espera a que termine la demostración.");
        for(int r:new int[]{5,6,13})if(p.proyectos.activo(r,ahora))throw new IllegalStateException("Espera a que termine la demostración.");
        if(p.personaje.necesidades.energia<8||p.personaje.necesidades.salud<40)throw new IllegalStateException("Necesitas 8 de energía y 40 de salud.");
        p.personaje.necesidades.cambiar(0,0,-8,0,0);robot=id;enemigo=monstruo;vidaRobot=vida(id);vidaMonstruo=vidaEnemigo();fase=SORTEO;manoDexter=manoMonstruo=-1;ultimoAtacante=0;siguienteAtaque=0;revision++;
    }
    // Usa piedra, papel o tijera para elegir quién ataca primero.
    public void sortear(int mano,int rival,long ahora){
        if(fase!=SORTEO)throw new IllegalStateException("El orden ya está decidido.");
        if(mano<0||mano>2||rival<0||rival>2)throw new IllegalArgumentException("Mano inválida.");
        manoDexter=mano;manoMonstruo=rival;
        if(mano!=rival){fase=(mano-rival+3)%3==1?DEXTER:MONSTRUO;siguienteAtaque=ahora+900;}revision++;
    }
    // Aplica el daño y comprueba si terminó el combate.
    public void golpear(Partida p,long ahora){
        if(fase!=DEXTER&&fase!=MONSTRUO)throw new IllegalStateException("No hay un ataque pendiente.");
        if(ahora<siguienteAtaque)throw new IllegalStateException("Espera al siguiente turno.");
        ultimoAtacante=fase;
        if(fase==DEXTER){vidaMonstruo=Math.max(0,vidaMonstruo-ataque(robot));fase=MONSTRUO;}
        else {vidaRobot=Math.max(0,vidaRobot-ataqueEnemigo());fase=DEXTER;}
        if(vidaMonstruo==0){fase=VICTORIA;victorias++;p.monedas=Math.addExact(p.monedas,120+enemigo*80);int libres=99-p.inventario.cantidad("placa_dexo");if(libres>0)p.inventario.agregar("placa_dexo",Math.min(libres,2+enemigo));}
        else if(vidaRobot==0){fase=DERROTA;repararHasta[indice(robot)]=ahora+new long[]{600000,900000,1200000,480000}[indice(robot)];}
        siguienteAtaque=ahora+1000;revision++;
    }
    // Cierra el resultado para volver a elegir un combate.
    public void cerrar(){if(enCombate())throw new IllegalStateException("El combate sigue pendiente.");fase=MENU;revision++;}
    // Convierte el estado del combate en texto para guardarlo.
    public String guardar(){StringBuilder s=new StringBuilder("1");for(int i=0;i<4;i++)s.append(',').append(blindaje[i]).append(',').append(armas[i]).append(',').append(repararHasta[i]);for(long n:new long[]{fase,robot,enemigo,vidaRobot,vidaMonstruo,victorias,revision,manoDexter,manoMonstruo,ultimoAtacante,siguienteAtaque})s.append(',').append(n);return s.toString();}
    // Recupera el combate desde los datos guardados.
    public void restaurar(String s){
        if(s==null||s.isEmpty())return;String[] t=s.split(",",-1);if(t.length!=24||!t[0].equals("1"))throw new IllegalArgumentException("Defensa inválida.");
        DefensaCiudad d=new DefensaCiudad();for(int i=0;i<4;i++){d.blindaje[i]=Integer.parseInt(t[1+i*3]);d.armas[i]=Integer.parseInt(t[2+i*3]);d.repararHasta[i]=Long.parseLong(t[3+i*3]);if(d.blindaje[i]<0||d.blindaje[i]>5||d.armas[i]<0||d.armas[i]>5||d.repararHasta[i]<0)throw new IllegalArgumentException("Mejoras inválidas.");}
        d.fase=Integer.parseInt(t[13]);d.robot=Integer.parseInt(t[14]);indice(d.robot);d.enemigo=Integer.parseInt(t[15]);d.vidaRobot=Integer.parseInt(t[16]);d.vidaMonstruo=Integer.parseInt(t[17]);d.victorias=Integer.parseInt(t[18]);d.revision=Integer.parseInt(t[19]);d.manoDexter=Integer.parseInt(t[20]);d.manoMonstruo=Integer.parseInt(t[21]);d.ultimoAtacante=Integer.parseInt(t[22]);d.siguienteAtaque=Long.parseLong(t[23]);
        if(d.fase<0||d.fase>5||d.enemigo<0||d.enemigo>2||d.vidaRobot<0||d.vidaRobot>d.vida(d.robot)||d.vidaMonstruo<0||d.vidaMonstruo>d.vidaEnemigo()||d.victorias<0||d.revision<0||d.manoDexter< -1||d.manoDexter>2||d.manoMonstruo< -1||d.manoMonstruo>2||d.siguienteAtaque<0)throw new IllegalArgumentException("Combate inválido.");
        System.arraycopy(d.blindaje,0,blindaje,0,4);System.arraycopy(d.armas,0,armas,0,4);System.arraycopy(d.repararHasta,0,repararHasta,0,4);
        fase=d.fase;robot=d.robot;enemigo=d.enemigo;vidaRobot=d.vidaRobot;vidaMonstruo=d.vidaMonstruo;victorias=d.victorias;revision=d.revision;manoDexter=d.manoDexter;manoMonstruo=d.manoMonstruo;ultimoAtacante=d.ultimoAtacante;siguienteAtaque=d.siguienteAtaque;
    }
}
