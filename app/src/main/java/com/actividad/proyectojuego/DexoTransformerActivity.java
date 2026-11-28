package com.actividad.proyectojuego;

// Muestra las acciones disponibles para el Dexo-transformer.
import android.content.Intent;
import android.graphics.*;
import android.os.*;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.*;
import androidx.core.view.*;
import androidx.core.graphics.Insets;
/** Receta, instalación y operación del primer invento interactivo. */
public final class DexoTransformerActivity extends InterfazActivity {
 private RepositorioPartida repo;private Partida partida;private LinearLayout panel;
 private long animacionHasta;private int anterior;private final Handler reloj=new Handler(Looper.getMainLooper());
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private void texto(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(0xFFE6F2EF);t.setPadding(0,dp(7),0,dp(7));panel.addView(t);}
 private void boton(String s,Runnable accion){Button b=new Button(this);b.setAllCaps(false);b.setText(s);panel.addView(b);b.setOnClickListener(v->{if(animacionHasta>SystemClock.elapsedRealtime())return;accion.run();});}
 // Prepara la pantalla o los recursos al abrirse.
 @Override public void onCreate(Bundle b){
  super.onCreate(b);repo=new RepositorioPartida(this,getSharedPreferences("sesion",MODE_PRIVATE).getLong("usuario",0));
  if(!repo.existePartida()){startActivity(new Intent(this,InicioActivity.class));finish();return;}
  if(b!=null){animacionHasta=b.getLong("hasta");anterior=b.getInt("anterior");}
  dibujar();
 }
 private void dibujar(){
  partida=repo.cargar();ScrollView pagina=new ScrollView(this);pagina.setBackgroundColor(0xFF102A39);
  panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(18),dp(12),dp(18),dp(24));pagina.addView(panel);setContentView(pagina);
  ViewCompat.setOnApplyWindowInsetsListener(pagina,(v,i)->{Insets a=i.getInsets(WindowInsetsCompat.Type.systemBars());v.setPadding(a.left,a.top,a.right,a.bottom);return i;});
  texto("DEXO-TRANSFORMER",27);texto("Estación de pilotaje · Hangar",15);
  panel.addView(new Vista(),new LinearLayout.LayoutParams(-1,dp(280)));
  texto(partida.monedas+" monedas · Energía "+Math.round(partida.personaje.necesidades.energia),15);
  if(!partida.dexo.construido()){
   texto("Receta de construcción",20);
   for(int i=0;i<3;i++){String id=DexoTransformer.PIEZAS[i];LinearLayout fila=new LinearLayout(this);panel.addView(fila);
    fila.addView(new SpriteSuministros(this,id),new LinearLayout.LayoutParams(dp(60),dp(60)));
    TextView t=new TextView(this);t.setTextColor(0xFFE6F2EF);t.setText(Tienda.articulo(id).nombre+"\n"+partida.inventario.cantidad(id)+" / "+DexoTransformer.CANTIDADES[i]);fila.addView(t);
   }
   texto("Ensamblaje: 150 monedas, 15 energía y 5 higiene. Necesitas Hangar limpia y su mesa reparada. Las piezas se consumen una sola vez.",15);
   
   if(!repo.cargar().proyectos.enObra(1))boton("Iniciar obra en este sitio",()->{try{repo.iniciarObra(1);dibujar();}catch(IllegalStateException e){error(e);}});
   boton("Comprar piezas en la PC",()->{startActivity(new Intent(this,PcActivity.class).putExtra("piezas_inventos",true));finish();});
   boton("Construir Dexo-transformer",()->confirmar("¿Ensamblar con las piezas y el coste indicados?",0,0));
  }else if(!partida.dexo.colocado()){
   texto("Construido y guardado. Tiene una estación fija en Hangar; no ocupa las plataformas de otros inventos.",16);
   boton("Instalar en Hangar · Gratis",()->operar(1,0));
  }else{
   texto("Modo actual: "+DexoTransformer.ESTILOS[partida.dexo.estilo()],18);
   texto("Toca un modo para ver la transformación. Cada cambio cuesta 3 de energía; no gasta más piezas.",15);
   for(int i=0;i<4;i++){final int estilo=i;boton(DexoTransformer.ESTILOS[i]+(i==partida.dexo.estilo()?" · Actual":""),()->confirmar("¿Cambiar a "+DexoTransformer.ESTILOS[estilo]+" por 3 de energía?",3,estilo));}
   boton("Guardar máquina",()->confirmar("¿Retirar de la estación? El robot queda guardado.",2,0));
  }
  if(partida.reconstruccion.zona()!=5)boton("Ir a Hangar",()->{try{repo.reconstruir(RepositorioPartida.Obra.VISITAR,5,0,0);dibujar();}catch(IllegalStateException e){error(e);}});
  boton("Volver al laboratorio",()->{startActivity(new Intent(this,MainActivity.class));finish();});
 }
 private void confirmar(String s,int a,int e){new AlertDialog.Builder(this).setTitle("Dexo-transformer").setMessage(s).setPositiveButton("Confirmar",(d,w)->operar(a,e)).setNegativeButton("Cancelar",null).show();}
 private void operar(int a,int e){
  try{int antes=repo.cargar().dexo.estilo();String m=repo.operarDexoTransformer(a,e);if(a==3){anterior=antes;animacionHasta=SystemClock.elapsedRealtime()+3000;}dibujar();if(a==0)ComicObra.mostrar(this,repo.cargar(),1);Toast.makeText(this,m,Toast.LENGTH_LONG).show();}
  catch(IllegalStateException ex){error(ex);}
 }
 private void error(IllegalStateException e){AyudaNecesidades.mostrar(this,repo,e.getMessage(),this::dibujar);}
 private final class Vista extends View{
  private final SpritesInventos inventos=new SpritesInventos(DexoTransformerActivity.this);
  private final SpriteRopa sprite=new SpriteRopa(DexoTransformerActivity.this);private final Paint pincel=new Paint();
  Vista(){super(DexoTransformerActivity.this);setContentDescription("Dexo-transformer: armadura blanca, cabina morada, puños mecánicos y cañón.");}
  // Dibuja la escena en la pantalla.
  @Override protected void onDraw(Canvas c){
   float escala=Math.min(getWidth()/300f,getHeight()/280f);c.save();c.translate((getWidth()-300*escala)/2,0);c.scale(escala,escala);
   c.drawColor(0xFF214C60);long restante=partida.dexo.hasta()-System.currentTimeMillis();float fase=restante>0?1-restante/3000f:0;
   inventos.dibujar(c,1,new RectF(20,0,280,260),partida,System.currentTimeMillis());
   pincel.setColor(0xFFA7F4D3);pincel.setTextSize(12);c.drawText(restante>0?"PILOTAJE ACTIVO":DexoTransformer.ESTILOS[partida.dexo.estilo()],30,277,pincel);
   c.restore();if(restante>0)postInvalidateDelayed(50);
  }
 }
 @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putLong("hasta",animacionHasta);b.putInt("anterior",anterior);}
 // Libera los recursos al cerrar esta pantalla.
 @Override protected void onDestroy(){reloj.removeCallbacksAndMessages(null);if(repo!=null)repo.close();super.onDestroy();}
}
