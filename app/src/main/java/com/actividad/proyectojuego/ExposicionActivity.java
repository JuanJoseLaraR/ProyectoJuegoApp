package com.actividad.proyectojuego;

// Muestra un invento y permite usarlo o guardarlo.
import android.content.*;
import android.os.*;
import android.widget.*;
import androidx.appcompat.app.*;
import androidx.core.graphics.Insets;
import androidx.core.view.*;
import java.util.*;

/** Laboratorio principal panorámico, con cinco sectores y una entrada interactiva. */
public final class ExposicionActivity extends InterfazActivity {
 private RepositorioPartida repo;private Partida partida;private PanoramaLaboratorio escena;private TextView titulo,resumen,voz;private PanelNecesidades hud;private HorizontalScrollView horizontal;
 private ScrollView vertical;private TextView porcentaje;private Button menos,mas;private int zoom=100;
 private final Handler handler=new Handler(Looper.getMainLooper());
 private final Runnable reloj=new Runnable(){public void run(){actualizar();handler.postDelayed(this,5000);}};
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private TextView texto(LinearLayout l,String s,int tam,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(tam);t.setTextColor(color);t.setPadding(0,dp(3),0,dp(3));l.addView(t);return t;}
 private void boton(LinearLayout l,String s,Runnable accion){Button b=new Button(this);b.setText(s);b.setTextSize(12);b.setAllCaps(false);l.addView(b,new LinearLayout.LayoutParams(0,dp(50),1));b.setOnClickListener(v->{AudioJuego.efecto("seleccion");accion.run();});}
 // Prepara la pantalla o los recursos al abrirse.
 @Override public void onCreate(Bundle b){super.onCreate(b);repo=new RepositorioPartida(this,getSharedPreferences("sesion",MODE_PRIVATE).getLong("usuario",0));if(!repo.existePartida()){abrir(InicioActivity.class);return;}partida=repo.cargar();if(partida.reconstruccion.zona()==0){abrir(MainActivity.class);return;}
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(12),dp(8),dp(12),dp(8));panel.setBackgroundColor(0xFF0D233C);ScrollView pagina=new ScrollView(this);pagina.setFillViewport(true);pagina.setBackgroundColor(0xFF0D233C);pagina.addView(panel);setContentView(pagina);
  ViewCompat.setOnApplyWindowInsetsListener(pagina,(v,i)->{Insets a=i.getInsets(WindowInsetsCompat.Type.systemBars());v.setPadding(dp(12)+a.left,dp(8)+a.top,dp(12)+a.right,dp(8)+a.bottom);return i;});
  titulo=texto(panel,"",21,0xFFE8F5FF);resumen=texto(panel,"",12,0xFFBDDCEC);
  voz=texto(panel,"Desliza para explorar · Toca las estaciones o los espacios de construcción",13,0xFF93E7DE);voz.setAccessibilityLiveRegion(android.view.View.ACCESSIBILITY_LIVE_REGION_POLITE);
  horizontal=new HorizontalScrollView(this);horizontal.setHorizontalScrollBarEnabled(true);
  escena=new PanoramaLaboratorio(this,new PanoramaLaboratorio.Acciones(){public void invento(int id){menuSitio(id);}public void protocore(){startActivity(new Intent(ExposicionActivity.this,InventoEspecialActivity.class).putExtra("protocore",true));finish();}public void computadora(){computadoraCentral();}public void plataforma(int s){elegir(s);}public void mejorar(int e){MenuObjeto.abrir(ExposicionActivity.this,repo,partida.reconstruccion.zona(),e,ExposicionActivity.this::actualizar);}public void estacion(){if((partida.reconstruccion.zona()==4&&partida.dream.colocado())||(partida.reconstruccion.zona()==3&&partida.clone.colocado())){startActivity(new Intent(ExposicionActivity.this,InventoEspecialActivity.class).putExtra("dream",partida.reconstruccion.zona()==4));finish();return;}if(partida.reconstruccion.zona()==5&&partida.dexo.colocado()){abrir(DexoTransformerActivity.class);return;}if(partida.reconstruccion.zona()==2&&partida.barbatron.colocado()){abrir(BarbatronActivity.class);return;}abrir(partida.reconstruccion.zona()==3?QuimicaActivity.class:ReconstruccionActivity.class);}});
  zoom=ZoomLaboratorio.limitar(b==null?100:b.getInt("zoom",100));
  vertical=new ScrollView(this);vertical.setFillViewport(true);vertical.setNestedScrollingEnabled(true);
  vertical.addView(escena,new ScrollView.LayoutParams(ZoomLaboratorio.ancho(dp(230),zoom),ZoomLaboratorio.alto(dp(230),zoom)));
  horizontal.addView(vertical,new HorizontalScrollView.LayoutParams(ZoomLaboratorio.ancho(dp(230),zoom),dp(230)));
  panel.addView(horizontal,new LinearLayout.LayoutParams(-1,dp(230)));
  LinearLayout controles=new LinearLayout(this);controles.setGravity(android.view.Gravity.CENTER_VERTICAL);panel.addView(controles);
  menos=new Button(this);menos.setText("−");menos.setContentDescription("Alejar laboratorio");controles.addView(menos,new LinearLayout.LayoutParams(dp(56),dp(48)));menos.setOnClickListener(v->cambiarZoom(zoom-25));
  porcentaje=new TextView(this);porcentaje.setTextColor(0xFFBDEBE5);porcentaje.setGravity(android.view.Gravity.CENTER);porcentaje.setContentDescription("Restablecer zoom a 100 por ciento");controles.addView(porcentaje,new LinearLayout.LayoutParams(0,dp(48),1));porcentaje.setOnClickListener(v->cambiarZoom(100));
  mas=new Button(this);mas.setText("+");mas.setContentDescription("Acercar laboratorio");controles.addView(mas,new LinearLayout.LayoutParams(dp(56),dp(48)));mas.setOnClickListener(v->cambiarZoom(zoom+25));etiquetaZoom();
  hud=new PanelNecesidades(this);panel.addView(hud,new LinearLayout.LayoutParams(-1,dp(108)));
  LinearLayout acciones=new LinearLayout(this);panel.addView(acciones);boton(acciones,"Zonas (5)",this::zonas);boton(acciones,"Remodelar",()->abrir(ReconstruccionActivity.class));boton(acciones,"Perfil",this::perfil);
  LinearLayout viajes=new LinearLayout(this);panel.addView(viajes);boton(viajes,"Habitación",this::salir);boton(viajes,"Minijuegos",()->abrir(MinijuegosActivity.class));
  boton(panel,"Música y sonidos",()->AudioJuego.ajustes(this));
  boton(panel,"Alerta de ciudad · Robots y reparaciones",()->abrir(DefensaCiudadActivity.class));
  LinearLayout coleccion=new LinearLayout(this);panel.addView(coleccion);boton(coleccion,"Inventos",()->abrir(CatalogoInventosActivity.class));
  getOnBackPressedDispatcher().addCallback(this,new androidx.activity.OnBackPressedCallback(true){public void handleOnBackPressed(){salir();}});
  actualizar();if(b==null&&partida.reconstruccion.zona()==1)saludo();
  if(b!=null){int x=b.getInt("desplazamiento");int y=b.getInt("desplazamiento_y");horizontal.post(()->{horizontal.scrollTo(x,0);vertical.scrollTo(0,y);});}
 }
 private void etiquetaZoom(){porcentaje.setText(zoom+"% · Toca para restablecer");menos.setEnabled(zoom>50);mas.setEnabled(zoom<200);}
 private void cambiarZoom(int valor){int nuevo=ZoomLaboratorio.limitar(valor);if(nuevo==zoom)return;int anteriorAncho=escena.getLayoutParams().width,anteriorAlto=escena.getLayoutParams().height;int ancho=ZoomLaboratorio.ancho(dp(230),nuevo),alto=ZoomLaboratorio.alto(dp(230),nuevo);
  int x=ZoomLaboratorio.centrar(horizontal.getScrollX(),horizontal.getWidth(),anteriorAncho,ancho),y=ZoomLaboratorio.centrar(vertical.getScrollY(),vertical.getHeight(),anteriorAlto,alto);zoom=nuevo;
  vertical.setLayoutParams(new HorizontalScrollView.LayoutParams(ancho,dp(230)));escena.setLayoutParams(new ScrollView.LayoutParams(ancho,alto));etiquetaZoom();horizontal.post(()->{horizontal.scrollTo(x,0);vertical.scrollTo(0,y);});
 }
 private void actualizar(){if(escena==null||isFinishing())return;partida=repo.cargar();titulo.setText(Reconstruccion.ZONAS[partida.reconstruccion.zona()]);resumen.setText(partida.personaje.nombre+" · Nivel "+partida.nivel()+" · "+partida.monedas+" monedas");hud.mostrar(partida);escena.mostrar(partida);}
 private void saludo(){if(partida.reconstruccion.mejora(1,3)==0){voz.setText("Computadora sin conexión. Mantén presionada la consola para restaurarla.");return;}escena.saludar();voz.setText("COMPUTADORA: ¡Bienvenido, Dexter! El laboratorio te estaba esperando.");}
 private void computadoraCentral(){new AlertDialog.Builder(this).setTitle("Computadora central").setItems(new String[]{"DexterShop · Compras y suministros","Estado del laboratorio","Saludar","Defensa de la ciudad / reconstrucción de robots"},(d,i)->{if(i==0)abrir(PcActivity.class);else if(i==1)new AlertDialog.Builder(this).setTitle("Diagnóstico").setMessage(partida.reconstruccion.siguientePaso()).setPositiveButton("Listo",null).show();else if(i==2)saludo();else abrir(DefensaCiudadActivity.class);}).setNegativeButton("Cerrar",null).show();}
 private void zonas(){new AlertDialog.Builder(this).setTitle("Cinco sectores del laboratorio").setItems(Arrays.copyOfRange(Reconstruccion.ZONAS,1,Reconstruccion.ZONAS.length),(d,i)->{try{repo.reconstruir(RepositorioPartida.Obra.VISITAR,i+1,0,0);actualizar();horizontal.scrollTo(0,0);vertical.scrollTo(0,0);if(i==0)saludo();else voz.setText("Desliza para explorar · Toca la estación o un espacio para construir");}catch(IllegalStateException e){AyudaNecesidades.mostrar(this,repo,e.getMessage(),this::actualizar);}}).setNegativeButton("Cerrar",null).show();}
 private void perfil(){new AlertDialog.Builder(this).setTitle(partida.personaje.nombre).setItems(new String[]{"Guardar partida","Volver a la habitación","Mis suministros","Minijuegos","Mis partidas"},(d,i)->{if(i==0){repo.guardar(repo.cargar());Toast.makeText(this,"Partida guardada",Toast.LENGTH_SHORT).show();}else if(i==1)salir();else if(i==2){startActivity(new Intent(this,TiendaActivity.class).putExtra("seccion","inventario"));finish();}else abrir(i==3?MinijuegosActivity.class:InicioActivity.class);}).setNegativeButton("Cerrar",null).show();}
 private void abrir(Class<?> destino){startActivity(new Intent(this,destino));finish();}
 private void salir(){try{repo.irCasa(0);abrir(HabitacionActivity.class);}catch(IllegalStateException e){Toast.makeText(this,e.getMessage(),Toast.LENGTH_LONG).show();}}
 private void ficha(int id){
  Class<?> pantalla=id==0?BarbatronActivity.class:id==1?DexoTransformerActivity.class:id<5?InventoEspecialActivity.class:CatalogoInventosActivity.class;
  startActivity(new Intent(this,pantalla).putExtra("invento",id).putExtra("dream",id==2).putExtra("protocore",id==4));
 }
 private void menuSitio(int sitio){
  actualizar();
  if(partida.instalado(sitio) && (sitio==8||sitio==12||sitio==16)){
   String[] opciones=sitio==8?new String[]{"Observar con la lupa","Dar una placa de metal","Ver ficha"}:sitio==16?new String[]{"Saludar a Monkey","Dar una fruta","Ver ficha"}:new String[]{"Escuchar al perico","Ver ficha"};
   new AlertDialog.Builder(this).setTitle(CatalogoInventos.NOMBRES[sitio]).setItems(opciones,(dialogo,i)->{
    if(i==opciones.length-1){ficha(sitio);return;}
    if(sitio==8 && i==0){startActivity(new Intent(this,CatalogoInventosActivity.class).putExtra("invento",8).putExtra("lupa",true));return;}
    try{String mensaje=repo.operarProyecto(sitio,sitio==16&&i==0?5:3);actualizar();voz.setText(mensaje);if(sitio==12)DialogoLoro.mostrar(this);}catch(IllegalStateException e){AyudaNecesidades.mostrar(this,repo,e.getMessage(),this::actualizar);}
   }).setNegativeButton("Cerrar",null).show();return;
  }
  if(partida.instalado(sitio)||partida.proyectos.enObra(sitio)){ficha(sitio);return;}
  ArrayList<Integer> ids=new ArrayList<>();ids.add(sitio);
  for(int id=0;id<CatalogoInventos.NOMBRES.length;id++)
   if(id!=sitio && CatalogoInventos.ZONAS[id]==CatalogoInventos.ZONAS[sitio] && !partida.instalado(id))ids.add(id);
  String[] opciones=new String[ids.size()];
  for(int i=0;i<ids.size();i++){int id=ids.get(i);opciones[i]=CatalogoInventos.NOMBRES[id]+(partida.construido(id)?" · Listo para instalar":" · Ver receta");}
  new AlertDialog.Builder(this).setTitle("Estaciones de esta sala").setItems(opciones,(d,i)->ficha(ids.get(i))).setNegativeButton("Volver",null).show();
 }
 private void elegir(int sitio){actualizar();int z=partida.reconstruccion.zona();ArrayList<String> nombres=new ArrayList<>();ArrayList<Integer> ids=new ArrayList<>();int actual=partida.reconstruccion.inventoEn(z,sitio);
  if(actual>=0){nombres.add("Guardar "+Reconstruccion.INVENTOS[actual]);ids.add(-1);}
  for(int i=0;i<Reconstruccion.INVENTOS.length;i++)if(partida.reconstruccion.fabricado(i)){nombres.add(Reconstruccion.INVENTOS[i]+(i==actual?" · Colocado":""));ids.add(i);}
  if(ids.isEmpty()){new AlertDialog.Builder(this).setMessage("Construye un invento desde Remodelar → Inventos.").setPositiveButton("Entendido",null).show();return;}
  new AlertDialog.Builder(this).setTitle("Plataforma "+(sitio+1)).setItems(nombres.toArray(new String[0]),(d,i)->{int id=ids.get(i);new AlertDialog.Builder(this).setMessage(id<0?"¿Guardar este invento?":"¿Colocar "+Reconstruccion.INVENTOS[id]+" aquí? Se moverá de su ubicación anterior. El objeto sustituido quedará guardado.").setPositiveButton("Confirmar",(a,b)->{try{repo.reconstruir(id<0?RepositorioPartida.Obra.RETIRAR:RepositorioPartida.Obra.COLOCAR,z,id<0?actual:id,sitio);actualizar();}catch(IllegalStateException e){AyudaNecesidades.mostrar(this,repo,e.getMessage(),this::actualizar);}}).setNegativeButton("Cancelar",null).show();}).setNegativeButton("Cerrar",null).show();
 }
 // Retoma las tareas al volver a esta pantalla.
 @Override protected void onResume(){super.onResume();if(escena!=null)handler.post(reloj);}
 @Override protected void onPause(){handler.removeCallbacksAndMessages(null);super.onPause();}
 @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putInt("zoom",zoom);if(horizontal!=null)b.putInt("desplazamiento",horizontal.getScrollX());if(vertical!=null)b.putInt("desplazamiento_y",vertical.getScrollY());}
 // Libera los recursos al cerrar esta pantalla.
 @Override protected void onDestroy(){handler.removeCallbacksAndMessages(null);if(repo!=null)repo.close();super.onDestroy();}
}
