package com.actividad.proyectojuego;

// Controla la construcción de la máquina y los estilos de barba.
/** Invento interactivo con ubicación fija; independiente en cada partida. */
public final class Barbatron {
 public static final String[] ESTILOS={"Sin barba","Bigote de herradura","Perilla y patillas","Barba completa"};
 public static final String[] PIEZAS={"motor_barba","espejo_barba","cartucho_barba"};
 public static final int[] CANTIDADES={1,4,1};
 private boolean construido,colocado;
 private int estilo;private long hasta;private int anterior;
 public long hasta(){return hasta;}public int anterior(){return anterior;}
 public void recibirConstruido(){construido=true;}
 public boolean construido(){return construido;}
 public boolean colocado(){return colocado;}
 public int estilo(){return estilo;}
 private void disponible(Partida p,long ahora){
  p.actualizar(ahora);
  if(p.dormido(ahora)||p.ocupado(ahora))throw new IllegalStateException("Espera a que Dexter despierte o termine su actividad.");
  if(hasta>ahora||p.proyectos.activo(15,ahora))throw new IllegalStateException("Espera a que termine la transformación.");
  if(p.reconstruccion.zona()!=2)throw new IllegalStateException("Ve a Robótica para trabajar con el Barba-a-tron.");
  if(p.reconstruccion.restos(2)>0||p.reconstruccion.mejora(2,2)==0)throw new IllegalStateException("Limpia Robótica y repara la mesa de trabajo.");
 }
 public String construir(Partida p,long ahora){
  disponible(p,ahora);
  if(construido)throw new IllegalStateException("Ya construiste el Barba-a-tron.");
  if(p.personaje.necesidades.energia<10)throw new IllegalStateException("Necesitas 10 de energía.");
  if(p.personaje.necesidades.salud<40)throw new IllegalStateException("Necesitas 40 de salud.");
  if(p.monedas<60)throw new IllegalStateException("Necesitas 60 monedas para ensamblarlo.");
  for(int i=0;i<3;i++)if(p.inventario.cantidad(PIEZAS[i])<CANTIDADES[i])throw new IllegalStateException("Faltan piezas: consulta la receta y cómpralas en la PC.");
  for(int i=0;i<3;i++)for(int j=0;j<CANTIDADES[i];j++)p.inventario.consumir(PIEZAS[i]);
  p.monedas-=60;p.personaje.necesidades.cambiar(0,0,-10,-3,0);construido=true;
  return "Barba-a-tron construido. Ya puedes instalarlo en su estación de Robótica.";
 }
 public String colocar(Partida p,boolean valor,long ahora){
  disponible(p,ahora);if(!construido)throw new IllegalStateException("Construye primero el Barba-a-tron.");
  colocado=valor;return valor?"Instalado en la estación de barbería de Robótica.":"Barba-a-tron guardado; puedes reinstalarlo gratis.";
 }
 public String usar(Partida p,int nuevo,long ahora){
  if(nuevo<0||nuevo>3)throw new IllegalArgumentException("Estilo desconocido.");
  disponible(p,ahora);
  if(!construido||!colocado)throw new IllegalStateException("Instala el Barba-a-tron antes de usarlo.");
  if(nuevo==estilo)throw new IllegalStateException("Dexter ya tiene ese aspecto.");
  if(p.personaje.necesidades.energia<3)throw new IllegalStateException("Necesitas 3 de energía.");
  p.personaje.necesidades.cambiar(0,0,-3,0,0);anterior=estilo;estilo=nuevo;hasta=ahora+3000;return "Nuevo aspecto: "+ESTILOS[nuevo]+".";
 }
 public String guardar(){return "2,"+(construido?1:0)+","+(colocado?1:0)+","+estilo+","+hasta+","+anterior;}
 public void restaurar(String s){
  if(s==null||s.isEmpty())return;String[] t=s.split(",");
  if(!((t.length==4&&t[0].equals("1"))||(t.length==6&&t[0].equals("2"))))throw new IllegalArgumentException("Barba-a-tron inválido.");
  int a=Integer.parseInt(t[1]),b=Integer.parseInt(t[2]),e=Integer.parseInt(t[3]);
  if(a<0||a>1||b<0||b>a||e<0||e>3||a==0&&e!=0)throw new IllegalArgumentException("Barba-a-tron inválido.");
  long h=t.length==6?Long.parseLong(t[4]):0;int previo=t.length==6?Integer.parseInt(t[5]):e;
  if(h<0||previo<0||previo>3||a==0&&h!=0)throw new IllegalArgumentException("Animación inválida.");
  construido=a==1;colocado=b==1;estilo=e;hasta=h;anterior=previo;
 }
}
