package com.actividad.proyectojuego;

// Muestra los inventos que tienes y las opciones para construirlos.

import android.content.Intent;
import android.graphics.*;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.*;
import androidx.core.graphics.Insets;

/** Colección y fichas de los inventos originales. */
public final class CatalogoInventosActivity extends InterfazActivity {
 private RepositorioPartida repo;private Partida partida;private LinearLayout panel;private int seleccionado=-1;
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private void texto(String s,int tam){TextView t=new TextView(this);t.setText(s);t.setTextSize(tam);t.setTextColor(0xFFE0F3F2);t.setPadding(0,dp(8),0,dp(8));panel.addView(t);}
 private void boton(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setAllCaps(false);panel.addView(b);b.setOnClickListener(v->r.run());}
 // Prepara la pantalla o los recursos al abrirse.
 @Override public void onCreate(Bundle b){super.onCreate(b);repo=new RepositorioPartida(this,getSharedPreferences("sesion",MODE_PRIVATE).getLong("usuario",0));if(!repo.existePartida()){startActivity(new Intent(this,InicioActivity.class));finish();return;}repo.entregarColeccionSolicitada();seleccionado=b==null?getIntent().getIntExtra("invento",-1):b.getInt("invento",-1);if(seleccionado<-1||seleccionado>=CatalogoInventos.NOMBRES.length)seleccionado=-1;dibujar();if(b==null && seleccionado==8 && getIntent().getBooleanExtra("lupa",false))lupa();}
 private void abrir(int id){
  if(id<5){Class<?> actividad=id==0?BarbatronActivity.class:id==1?DexoTransformerActivity.class:InventoEspecialActivity.class;startActivity(new Intent(this,actividad).putExtra("dream",id==2).putExtra("protocore",id==4));return;}
  seleccionado=id;dibujar();
 }
 private void dibujar(){
  partida=repo.cargar();ScrollView sc=new ScrollView(this);sc.setBackgroundColor(0xFF102538);panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(16),dp(12),dp(16),dp(24));sc.addView(panel);setContentView(sc);
  ViewCompat.setOnApplyWindowInsetsListener(sc,(v,i)->{Insets a=i.getInsets(WindowInsetsCompat.Type.systemBars());v.setPadding(a.left,a.top,a.right,a.bottom);return i;});
  texto(seleccionado<0?"Inventos de Dexter":CatalogoInventos.NOMBRES[seleccionado],26);
  texto(partida.monedas+" monedas",16);
  if(seleccionado<0){
   texto("Consulta sus funciones, reúne las piezas y construye cada invento en su sala.",16);
   boton("Buscar componentes", () -> new androidx.appcompat.app.AlertDialog.Builder(this)
       .setTitle("¿Para qué invento buscas piezas?")
       .setItems(CatalogoInventos.NOMBRES, (dialogo, id) -> elegirPieza(id))
       .setNegativeButton("Volver", null).show());
   for(int i=0;i<CatalogoInventos.NOMBRES.length;i++){final int id=i;boton(CatalogoInventos.NOMBRES[i]+" · "+Reconstruccion.ZONAS[CatalogoInventos.ZONAS[i]],()->abrir(id));}
  }else{
   int id=seleccionado;texto(CatalogoInventos.RESUMEN[id],17);texto("Sala: "+Reconstruccion.ZONAS[CatalogoInventos.ZONAS[id]],15);
   if(id>=5&&id<=16){
    panel.addView(new Vista(id),new LinearLayout.LayoutParams(-1,dp(300)));
    int n=id-5;
    if(!partida.proyectos.construido(id)){
     texto(id==16?"Preparar zona de descanso":id==8?"Preparar hábitat y lupa":"Receta de construcción",21);
     for(int k=0;k<3;k++){String pieza=ProyectosRobot.PIEZAS[n][k];texto(Tienda.articulo(pieza).nombre+": "+partida.inventario.cantidad(pieza)+" / "+ProyectosRobot.CANTIDADES[n][k],16);}
     texto("Ensamblaje: "+ProyectosRobot.COSTES[n]+" monedas, 15 energía y 3 higiene. Requiere sala limpia, mesa reparada y 40 de salud.",15);
     boton("Comprar piezas",()->startActivity(new Intent(this,PcActivity.class).putExtra("piezas_inventos",true)));
     if(!partida.proyectos.enObra(id))boton("Iniciar obra en este sitio",()->operar(4));
     boton(id==16?"Preparar espacio de Monkey":"Construir",()->operar(0));
    }else{
     texto(partida.proyectos.colocado(id)?"Instalado en su punto de la sala":"Construido y guardado",17);
     boton(partida.proyectos.colocado(id)?"Guardar invento":"Instalar en su punto · Gratis",()->operar(partida.proyectos.colocado(id)?2:1));
     if(partida.proyectos.colocado(id))boton(ProyectosRobot.accion(id),()->operar(3));
     if(id==16&&partida.proyectos.colocado(id))boton("Saludar a Monkey",()->operar(5));
     if(id==8&&partida.proyectos.colocado(id))boton("Ver a Timmy con la lupa",this::lupa);
    }
    if(partida.reconstruccion.zona()!=CatalogoInventos.ZONAS[id])boton("Ir a su sala",()->{try{repo.reconstruir(RepositorioPartida.Obra.VISITAR,CatalogoInventos.ZONAS[id],0,0);dibujar();}catch(IllegalStateException e){error(e);}});
   }
   boton("Ver todos los inventos",()->{seleccionado=-1;dibujar();});
  }
  if(seleccionado==15){texto(partida.proyectos.caraTransformada()?"Cara transformada":"Cara normal",16);panel.addView(new View(this){private final SpriteRopa ropa=new SpriteRopa(CatalogoInventosActivity.this);@Override protected void onDraw(Canvas c){ropa.dibujar(c,partida.vestuario.cuadro(false),new RectF(0,0,getHeight(),getHeight()),partida.barbatron.estilo(),partida.proyectos.caraTransformada());}},new LinearLayout.LayoutParams(-1,dp(130)));}
  boton("Volver al laboratorio",()->{startActivity(new Intent(this,MainActivity.class));finish();});
 }
 private void elegirPieza(int id) {
  String[] piezas = partida.componentesDe(id);
  String[] opciones = new String[piezas.length];
  for (int i = 0; i < piezas.length; i++) {
   opciones[i] = Tienda.articulo(piezas[i]).nombre + " · Tienes " + partida.inventario.cantidad(piezas[i]);
  }
  new androidx.appcompat.app.AlertDialog.Builder(this)
      .setTitle("Recuperar una pieza · 5 de energía")
      .setItems(opciones, (dialogo, i) -> {
       try {
        repo.buscarComponente(id, piezas[i]);
        dibujar();
        Toast.makeText(this, "Encontraste " + Tienda.articulo(piezas[i]).nombre, Toast.LENGTH_LONG).show();
       } catch (IllegalStateException e) { error(e); }
      }).setNegativeButton("Cancelar", null).show();
 }
 private void lupa(){
  TimmyLupaView v=new TimmyLupaView(this);
  new androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Lupa de Timmy · Vista ampliada").setView(v).setPositiveButton("Cerrar",null).show();
 }
 private void operar(int accion){try{String m=repo.operarProyecto(seleccionado,accion);dibujar();if(accion==0)ComicObra.mostrar(this,partida,seleccionado);if(seleccionado==12&&accion==3)DialogoLoro.mostrar(this);else Toast.makeText(this,m,Toast.LENGTH_LONG).show();}catch(IllegalStateException e){error(e);}}
 private void error(IllegalStateException e){AyudaNecesidades.mostrar(this,repo,e.getMessage(),this::dibujar);}
 private final class Vista extends View {
  private final SpritesInventos sprites=new SpritesInventos(CatalogoInventosActivity.this);private final int id;
  Vista(int id){super(CatalogoInventosActivity.this);this.id=id;setContentDescription(CatalogoInventos.NOMBRES[id]);}
  // Dibuja la escena en la pantalla.
  @Override protected void onDraw(Canvas c){boolean activo=partida.proyectos.activo(id,System.currentTimeMillis());sprites.dibujar(c,id,new RectF(0,0,getWidth(),getHeight()),partida,System.currentTimeMillis());if(activo)postInvalidateDelayed(80);}
 }
 // Retoma las tareas al volver a esta pantalla.
 @Override protected void onResume(){super.onResume();if(panel!=null)dibujar();}
 @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putInt("invento",seleccionado);}
 // Libera los recursos al cerrar esta pantalla.
 @Override protected void onDestroy(){if(repo!=null)repo.close();super.onDestroy();}
}
