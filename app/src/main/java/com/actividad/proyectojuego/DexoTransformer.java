package com.actividad.proyectojuego;

// Controla la construcción, colocación y uso del Dexo-transformer.
/** Invento interactivo con ubicación fija; independiente en cada partida. */
public final class DexoTransformer {
 public static final String[] ESTILOS={"En exhibición","Puños mecánicos","Cañón de pruebas","Saludo del robot"};
 public static final String[] PIEZAS={"servo_dexo","placa_dexo","nucleo_dexo"};
 public static final int[] CANTIDADES={4,6,1};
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
  if(p.reconstruccion.zona()!=5)throw new IllegalStateException("Ve a Hangar para trabajar con el Dexo-transformer.");
  if(p.reconstruccion.restos(5)>0||p.reconstruccion.mejora(5,2)==0)throw new IllegalStateException("Limpia Hangar y repara la mesa de trabajo.");
 }
 public String construir(Partida p,long ahora){
  disponible(p,ahora);
  if(construido)throw new IllegalStateException("Ya construiste el Dexo-transformer.");
  if(p.personaje.necesidades.energia<15)throw new IllegalStateException("Necesitas 15 de energía.");
  if(p.personaje.necesidades.salud<40)throw new IllegalStateException("Necesitas 40 de salud.");
  if(p.monedas<150)throw new IllegalStateException("Necesitas 150 monedas para ensamblarlo.");
  for(int i=0;i<3;i++)if(p.inventario.cantidad(PIEZAS[i])<CANTIDADES[i])throw new IllegalStateException("Faltan piezas: consulta la receta y cómpralas en la PC.");
  for(int i=0;i<3;i++)for(int j=0;j<CANTIDADES[i];j++)p.inventario.consumir(PIEZAS[i]);
  p.monedas-=150;p.personaje.necesidades.cambiar(0,0,-15,-5,0);construido=true;
  return "Dexo-transformer construido. Ya puedes instalarlo en su estación de Hangar.";
 }
 public String colocar(Partida p,boolean valor,long ahora){
  disponible(p,ahora);if(!construido)throw new IllegalStateException("Construye primero el Dexo-transformer.");
  colocado=valor;return valor?"Instalado en la estación de pilotaje de Hangar.":"Dexo-transformer guardado; puedes reinstalarlo gratis.";
 }
 public String usar(Partida p,int nuevo,long ahora){
  p.defensa.disponible(1,ahora);
  if(nuevo<0||nuevo>3)throw new IllegalArgumentException("Estilo desconocido.");
  disponible(p,ahora);
  if(!construido||!colocado)throw new IllegalStateException("Instala el Dexo-transformer antes de usarlo.");
  if(nuevo==0&&nuevo==estilo)throw new IllegalStateException("Ese modo ya está activo.");
  if(p.personaje.necesidades.energia<3)throw new IllegalStateException("Necesitas 3 de energía.");
  p.personaje.necesidades.cambiar(0,0,-3,0,0);anterior=estilo;estilo=nuevo;hasta=ahora+3000;return "Modo del robot: "+ESTILOS[nuevo]+".";
 }
 public String guardar(){return "2,"+(construido?1:0)+","+(colocado?1:0)+","+estilo+","+hasta+","+anterior;}
 public void restaurar(String s){
  if(s==null||s.isEmpty())return;String[] t=s.split(",");
  if(!((t.length==4&&t[0].equals("1"))||(t.length==6&&t[0].equals("2"))))throw new IllegalArgumentException("Dexo-transformer inválido.");
  int a=Integer.parseInt(t[1]),b=Integer.parseInt(t[2]),e=Integer.parseInt(t[3]);
  if(a<0||a>1||b<0||b>a||e<0||e>3||a==0&&e!=0)throw new IllegalArgumentException("Dexo-transformer inválido.");
  long h=t.length==6?Long.parseLong(t[4]):0;int previo=t.length==6?Integer.parseInt(t[5]):e;
  if(h<0||previo<0||previo>3||a==0&&h!=0)throw new IllegalArgumentException("Animación inválida.");
  construido=a==1;colocado=b==1;estilo=e;hasta=h;anterior=previo;
 }
}
