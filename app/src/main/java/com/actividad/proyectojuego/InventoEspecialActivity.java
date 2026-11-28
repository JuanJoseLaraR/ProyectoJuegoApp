package com.actividad.proyectojuego;

// Muestra las opciones de las máquinas especiales.
import android.content.Intent;
import android.graphics.*;
import android.os.*;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.*;
import androidx.core.graphics.Insets;
import androidx.core.view.*;
public final class InventoEspecialActivity extends InterfazActivity {
 private RepositorioPartida repo;private Partida partida;private InventoEspecial invento;private boolean dream,protocore;private LinearLayout panel;
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private void texto(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(0xFFE2F0F7);t.setPadding(0,dp(7),0,dp(7));panel.addView(t);}
 private void boton(String s,Runnable a){Button b=new Button(this);b.setAllCaps(false);b.setText(s);panel.addView(b);b.setOnClickListener(v->a.run());}
 // Prepara la pantalla o los recursos al abrirse.
 @Override public void onCreate(Bundle b){super.onCreate(b);dream=getIntent().getBooleanExtra("dream",false);protocore=getIntent().getBooleanExtra("protocore",false);repo=new RepositorioPartida(this,getSharedPreferences("sesion",MODE_PRIVATE).getLong("usuario",0));if(!repo.existePartida()){startActivity(new Intent(this,InicioActivity.class));finish();return;}dibujar();}
 private void dibujar(){
  partida=repo.cargar();invento=protocore?partida.protocore:dream?partida.dream:partida.clone;
  ScrollView sc=new ScrollView(this);sc.setBackgroundColor(0xFF102A43);panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(18),dp(12),dp(18),dp(24));sc.addView(panel);setContentView(sc);
  ViewCompat.setOnApplyWindowInsetsListener(sc,(v,i)->{Insets a=i.getInsets(WindowInsetsCompat.Type.systemBars());v.setPadding(a.left,a.top,a.right,a.bottom);return i;});
  texto(invento.nombre(),28);texto(Reconstruccion.ZONAS[invento.zona()],15);panel.addView(new Vista(),new LinearLayout.LayoutParams(-1,dp(280)));
  texto(partida.monedas+" monedas · Energía "+Math.round(partida.personaje.necesidades.energia),15);
  if(!invento.construido()){
   if(!repo.cargar().proyectos.enObra((protocore?4:dream?2:3)))boton("Iniciar obra en este sitio",()->{try{repo.iniciarObra((protocore?4:dream?2:3));dibujar();}catch(IllegalStateException e){error(e);}});
   
   texto("Receta · "+invento.coste()+" monedas, 12 energía y 3 higiene",17);
   for(int i=0;i<3;i++){String id=invento.piezas()[i];texto(Tienda.articulo(id).nombre+" · "+partida.inventario.cantidad(id)+" / "+invento.cantidades()[i],16);}
   texto("Requiere la zona limpia y su mesa reparada. Las piezas de ensamblaje se consumen una vez.",15);
   boton("Construir",()->confirmar(0,"¿Ensamblar con las piezas y el coste indicados?"));
  }else if(!invento.colocado())boton("Instalar en su estación · Gratis",()->operar(1));
  else{
   texto(protocore?"Cada activación consume 1 celda: +20 energía. El núcleo se estabiliza durante 30 segundos.":dream?"Cada sueño usa 1 cristal: +25 energía y +10 ánimo al activar. La proyección dura 12 segundos.":"Cada activación usa 1 gel y 5 energía. Muestra tres clones durante 20 segundos; no duplica inventario ni monedas.",16);
   boton(protocore?"Activar núcleo":dream?"Iniciar sueño":"Activar clonación",()->confirmar(3,protocore?"¿Consumir una celda neurotómica?":dream?"¿Consumir un cristal de sueños?":"¿Consumir un gel y 5 energía?"));
   boton("Guardar máquina",()->confirmar(2,"¿Retirar de su estación?"));
  }
  boton("Comprar piezas y consumibles en la PC",()->{startActivity(new Intent(this,PcActivity.class).putExtra("piezas_inventos",true));finish();});
  if(partida.reconstruccion.zona()!=invento.zona())boton("Ir a su zona",()->{try{repo.reconstruir(RepositorioPartida.Obra.VISITAR,invento.zona(),0,0);dibujar();}catch(IllegalStateException e){error(e);}});
  boton("Volver al laboratorio",()->{startActivity(new Intent(this,MainActivity.class));finish();});
 }
 private void confirmar(int a,String s){new AlertDialog.Builder(this).setTitle(invento.nombre()).setMessage(s).setPositiveButton("Confirmar",(d,w)->operar(a)).setNegativeButton("Cancelar",null).show();}
 private void operar(int a){try{String m=repo.operarEspecial(protocore?2:dream?1:0,a);dibujar();if(a==0)ComicObra.mostrar(this,repo.cargar(),protocore?4:dream?2:3);Toast.makeText(this,m,Toast.LENGTH_LONG).show();}catch(IllegalStateException e){error(e);}}
 private void error(IllegalStateException e){AyudaNecesidades.mostrar(this,repo,e.getMessage(),this::dibujar);}
 private final class Vista extends View{
  private final SpritesInventos inventos=new SpritesInventos(InventoEspecialActivity.this);
  private final SpriteRopa sprite=new SpriteRopa(InventoEspecialActivity.this);
  Vista(){super(InventoEspecialActivity.this);setContentDescription(invento.nombre());}
  // Dibuja la escena en la pantalla.
  @Override protected void onDraw(Canvas c){float ancho=Math.min(getWidth(),getHeight()*300f/280);
   inventos.dibujar(c,protocore?4:dream?2:3,new RectF((getWidth()-ancho)/2,0,(getWidth()+ancho)/2,getHeight()),partida,System.currentTimeMillis());
   if(invento.activo(System.currentTimeMillis()))postInvalidateDelayed(80);
  }
 }
 // Libera los recursos al cerrar esta pantalla.
 @Override protected void onDestroy(){if(repo!=null)repo.close();super.onDestroy();}
}
