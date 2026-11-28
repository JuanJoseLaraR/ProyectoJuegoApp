package com.actividad.proyectojuego;

// Controla los proyectos, su construcción y sus efectos.

/** Construcción y activación transaccionales de los robots y el reloj temporal. */
public final class ProyectosRobot {
 public static final String[][] PIEZAS={
 {"casco_2000","servo_dexo","placa_dexo"},{"nucleo_3000","servo_dexo","placa_dexo"},{"reloj_temporal","bobina_clone","cristal_dream"},
 {"terrario_timmy","madera","espejo_barba"},{"carroceria_oso","servo_dexo","placa_dexo"},{"alas_nave","nucleo_dexo","placa_dexo"},
 {"arnes_ave","alas_nave","servo_dexo"},{"pico_loro","servo_dexo","bobina_clone"},{"sombrero_robot","servo_dexo","placa_dexo"},
 {"mano_robot","servo_dexo","placa_dexo"},{"casco_facial","espejo_barba","bobina_clone"},{"cojin_monkey","madera","fruta"}};
 public static final int[][] CANTIDADES={{1,6,8},{1,8,12},{1,3,4},{1,2,1},{1,4,4},{2,1,6},{1,2,2},{1,2,1},{1,4,6},{1,5,5},{1,4,2},{1,2,2}};
 public static final int[] COSTES={200,300,160,60,150,180,90,80,160,140,100,40};
 private final boolean[] construido=new boolean[12],colocado=new boolean[12];
 private final long[] hasta=new long[12];private boolean cara;
 private int obras;
 public boolean enObra(int id){return (obras & (1<<bitObra(id)))!=0;}
 private int bitObra(int id){CatalogoInventos.validar(id);return id<5?id+12:indice(id);}
 void marcarObra(int id,boolean valor){int bit=1<<bitObra(id);obras=valor?obras|bit:obras&~bit;}
 private int indice(int id){if(id<5||id>16)throw new IllegalArgumentException("Proyecto inválido.");return id-5;}
 public boolean caraTransformada(){return cara;}
 public static String accion(int id){return id==8?"Alimentar a Timmy · 1 placa de metal":id==16?"Dar fruta a Monkey · 1 fruta":id==15?"Cambiar cara / volver a normal · 3 energía":id==14?"Recuperar 1 chatarra · 3 energía":id==12?"Escuchar al loro · 3 energía":"Activar · 3 energía";}
 public void recibirTodos(){java.util.Arrays.fill(construido,true);obras=0;}
 public boolean construido(int id){return construido[indice(id)];}
 public boolean colocado(int id){return colocado[indice(id)];}
 public long hasta(int id){return hasta[indice(id)];}
 public boolean activo(int id,long ahora){return hasta[indice(id)]>ahora;}
 // Aplica la acción elegida sobre un proyecto.
 public String operar(Partida p,int id,int accion,long ahora){
  if(accion==3&&DefensaCiudad.combatiente(id))p.defensa.disponible(id,ahora);
  int i=indice(id);if(accion<0||accion>5)throw new IllegalArgumentException("Acción inválida.");
  p.actualizar(ahora);
  if(p.dormido(ahora)||p.ocupado(ahora))throw new IllegalStateException("Espera a que Dexter termine su actividad.");
  if(id==15&&p.barbatron.hasta()>ahora)throw new IllegalStateException("Espera a que termine el Barba-a-tron.");
  int z=CatalogoInventos.ZONAS[id];
  if(p.reconstruccion.zona()!=z)throw new IllegalStateException("Ve a "+Reconstruccion.ZONAS[z]+".");
  if(p.reconstruccion.restos(z)>0||p.reconstruccion.mejora(z,2)==0)throw new IllegalStateException("Limpia esta sala y repara su mesa.");
  if(accion==4 && !construido[i]){obras |= 1<<i;return "Obra señalizada.";}
  if(accion==5 && id==16 && colocado[i]){
   if(!activo(id,ahora))hasta[i]=ahora+2500;
   return "Monkey te saluda desde su zona de descanso.";
  }
  if(accion>=4)throw new IllegalStateException("Acción no disponible.");
  if(activo(id,ahora))throw new IllegalStateException("Espera a que termine la demostración.");
  if(accion==0){
   if(construido[i])throw new IllegalStateException("Ya construiste este invento.");
   if(p.monedas<COSTES[i])throw new IllegalStateException("Faltan monedas.");
   if(p.personaje.necesidades.energia<15||p.personaje.necesidades.salud<40)throw new IllegalStateException("Necesitas 15 de energía y 40 de salud.");
   for(int n=0;n<3;n++)if(p.inventario.cantidad(PIEZAS[i][n])<CANTIDADES[i][n])throw new IllegalStateException("Faltan piezas de la receta.");
   for(int n=0;n<3;n++)for(int k=0;k<CANTIDADES[i][n];k++)p.inventario.consumir(PIEZAS[i][n]);
   p.monedas-=COSTES[i];p.personaje.necesidades.cambiar(0,0,-15,-3,0);if(enObra(id)){colocado[i]=true;obras &= ~(1<<i);}construido[i]=true;
   return colocado[i]?"Proyecto terminado e instalado.":"Construido. Ya puedes instalarlo en su punto de la sala.";
  }
  if(!construido[i])throw new IllegalStateException("Construye primero este invento.");
  if(accion==1||accion==2){colocado[i]=accion==1;return colocado[i]?"Invento instalado.":"Invento guardado.";}
  if(!colocado[i])throw new IllegalStateException("Instala primero el invento.");
  if(id!=8&&id!=16&&p.personaje.necesidades.energia<3)throw new IllegalStateException("Necesitas 3 de energía.");
  if(id==8||id==16){String alimento=id==8?"placa_dexo":"fruta";if(p.inventario.cantidad(alimento)<1)throw new IllegalStateException("Necesitas 1 "+Tienda.articulo(alimento).nombre+".");p.inventario.consumir(alimento);p.personaje.necesidades.cambiar(0,6,0,0,0);hasta[i]=ahora+30000;return id==8?"Timmy está feliz. +6 ánimo.":"Monkey recibió su fruta. +6 ánimo.";}
  if(id==14&&p.reconstruccion.material(0)>=999)throw new IllegalStateException("Tu almacén de chatarra está lleno.");
  p.personaje.necesidades.cambiar(0,id==12?4:0,-3,0,0);hasta[i]=ahora+(id==14||id==12?30000:12000);
  if(id==14){p.reconstruccion.agregarMaterial(0,1);return "El brazo recuperó 1 chatarra.";}
  if(id==15){cara=!cara;return cara?"Cara transformada. Tu ropa se conserva.":"Dexter volvió a su cara normal.";}
  return id==12?new String[]{"¡Circuitos en orden!", "¡Alerta de plumas en el radar!", "¡Sistema de alpiste en línea!"}[(int)((ahora/1000)%3)]:"Demostración activada durante 12 segundos.";
 }
 // Prepara los datos de los proyectos para guardarlos.
 public String guardar(){StringBuilder s=new StringBuilder("2,"+(cara?1:0));for(int i=0;i<12;i++)s.append(',').append(construido[i]?1:0).append(',').append(colocado[i]?1:0).append(',').append(hasta[i]);if(obras!=0)s.append(",").append(obras);return s.toString();}
 // Recupera los proyectos desde sus datos guardados.
 public void restaurar(String s){
  if(s==null||s.isEmpty())return;String[] t=s.split(",",-1);boolean viejo=t.length==10&&t[0].equals("1");
  if(!viejo&&((t.length!=38&&t.length!=39)||!t[0].equals("2")))throw new IllegalArgumentException("Proyectos inválidos.");
  int rostro=viejo?0:Integer.parseInt(t[1]);if(rostro<0||rostro>1)throw new IllegalArgumentException("Cara inválida.");
  boolean[] a=new boolean[12],b=new boolean[12];long[] h=new long[12];int inicio=viejo?1:2;
  for(int i=0;i<(viejo?3:12);i++){int x=Integer.parseInt(t[inicio+i*3]),y=Integer.parseInt(t[inicio+1+i*3]);h[i]=Long.parseLong(t[inicio+2+i*3]);if(x<0||x>1||y<0||y>x||h[i]<0||x==0&&h[i]!=0)throw new IllegalArgumentException("Proyecto inválido.");a[i]=x==1;b[i]=y==1;}
  if(rostro==1&&!a[10])throw new IllegalArgumentException("Falta el mutador.");
  obras=t.length==39?Integer.parseInt(t[38]):0;
  System.arraycopy(a,0,construido,0,12);System.arraycopy(b,0,colocado,0,12);System.arraycopy(h,0,hasta,0,12);cara=rostro==1;
 }
}
