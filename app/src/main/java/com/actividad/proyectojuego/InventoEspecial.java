package com.actividad.proyectojuego;

// Controla Dream Machine, Clone-o-matic y Neurotomic Protocore.
/** Dream Machine y Clone-o-matic: efectos temporales persistidos sin duplicar premios. */
public final class InventoEspecial {
 public final boolean dream,protocore;
 private boolean construido,colocado;private long hasta;
 public InventoEspecial(boolean dream){this.dream=dream;this.protocore=false;}
 public InventoEspecial(){dream=false;protocore=true;}
 public String nombre(){return protocore?"Neurotomic Protocore":dream?"Dream Machine":"Clone-o-matic";}
 public int zona(){return protocore?1:dream?4:3;}
 public int coste(){return protocore?180:dream?100:120;}
 public String[] piezas(){return protocore?new String[]{"anillo_proto","estabilizador_proto","celda_proto"}:dream?new String[]{"proyector_dream","cupula_dream","cristal_dream"}:new String[]{"camara_clone","bobina_clone","gel_clone"};}
 public int[] cantidades(){return protocore?new int[]{3,1,3}:dream?new int[]{1,1,3}:new int[]{1,2,3};}
 public void recibirConstruido(){construido=true;}
 public boolean construido(){return construido;}public boolean colocado(){return colocado;}
 public long hasta(){return hasta;}public boolean activo(long ahora){return hasta>ahora;}
 private void disponible(Partida p,long ahora){
  p.actualizar(ahora);
  if(p.dormido(ahora)||p.ocupado(ahora))throw new IllegalStateException("Espera a que Dexter termine su actividad.");
  if(p.reconstruccion.zona()!=zona())throw new IllegalStateException("Ve a "+Reconstruccion.ZONAS[zona()]+".");
  if(p.reconstruccion.restos(zona())>0||p.reconstruccion.mejora(zona(),2)==0)throw new IllegalStateException("Limpia la zona y repara su mesa.");
 }
 public String operar(Partida p,int accion,long ahora){
  disponible(p,ahora);
  if(activo(ahora))throw new IllegalStateException("La máquina todavía está funcionando.");
  if(accion==0){
   if(construido)throw new IllegalStateException("Ya construiste este invento.");
   if(p.personaje.necesidades.energia<12)throw new IllegalStateException("Necesitas 12 de energía.");
   if(p.personaje.necesidades.salud<40)throw new IllegalStateException("Necesitas 40 de salud.");
   if(p.monedas<coste())throw new IllegalStateException("Necesitas "+coste()+" monedas.");
   String[] ids=piezas();int[] cantidades=cantidades();
   for(int i=0;i<3;i++)if(p.inventario.cantidad(ids[i])<cantidades[i])throw new IllegalStateException("Faltan piezas de la receta. Puedes comprarlas en la PC.");
   for(int i=0;i<3;i++)for(int j=0;j<cantidades[i];j++)p.inventario.consumir(ids[i]);
   p.monedas-=coste();p.personaje.necesidades.cambiar(0,0,-12,-3,0);construido=true;
   return nombre()+" construida. Instálala en su estación.";
  }
  if(!construido)throw new IllegalStateException("Construye primero la máquina.");
  if(accion==1||accion==2){colocado=accion==1;return colocado?"Máquina instalada.":"Máquina guardada.";}
  if(accion!=3)throw new IllegalArgumentException("Acción desconocida.");
  if(!colocado)throw new IllegalStateException("Instala primero la máquina.");
  if(!dream&&!protocore&&p.personaje.necesidades.energia<5)throw new IllegalStateException("Necesitas 5 de energía.");
  if((protocore&&p.personaje.necesidades.energia>=100)||(dream&&p.personaje.necesidades.energia>=100&&p.personaje.necesidades.felicidad>=100))throw new IllegalStateException("Dexter ya tiene energía y ánimo completos.");
  String consumible=piezas()[2];
  if(p.inventario.cantidad(consumible)==0)throw new IllegalStateException("Necesitas 1 "+Tienda.articulo(consumible).nombre+".");
  p.inventario.consumir(consumible);
  // Beneficio aplicado una vez al activar; el estado temporal sobrevive al cierre.
  p.personaje.necesidades.cambiar(0,dream?10:0,protocore?20:dream?25:-5,0,0);
  hasta=ahora+(protocore?30000:dream?12000:20000);
  return protocore?"Núcleo activado: +20 energía. Estabilización durante 30 segundos.":dream?"Sueño iniciado: +25 energía y +10 ánimo.":"Clones holográficos activados durante 20 segundos.";
 }
 public String guardar(){return "1,"+(construido?1:0)+","+(colocado?1:0)+","+hasta;}
 public void restaurar(String s){
  if(s==null||s.isEmpty())return;String[] t=s.split(",");
  if(t.length!=4||!t[0].equals("1"))throw new IllegalArgumentException("Invento inválido.");
  int a=Integer.parseInt(t[1]),b=Integer.parseInt(t[2]);long h=Long.parseLong(t[3]);
  if(a<0||a>1||b<0||b>a||h<0||a==0&&h!=0)throw new IllegalArgumentException("Invento inválido.");
  construido=a==1;colocado=b==1;hasta=h;
 }
}
