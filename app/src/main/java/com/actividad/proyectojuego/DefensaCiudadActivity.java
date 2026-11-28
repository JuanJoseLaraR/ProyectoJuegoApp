package com.actividad.proyectojuego;

// Muestra la selección de robots y los controles del combate.

import android.os.*;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.*;

public final class DefensaCiudadActivity extends InterfazActivity {
    private RepositorioPartida repo;private Partida partida;private LinearLayout panel;private CiudadCombateView campo;
    private final Handler reloj=new Handler(Looper.getMainLooper());private final Map<Integer,TextView> reparaciones=new HashMap<>();
    private int elegido=5,alerta;private TextView turno,vidaRival;private ProgressBar barraRival;private boolean visible;
    private final Runnable tick=new Runnable(){public void run(){if(!visible)return;Partida nueva=repo.cargar();boolean cambio=nueva.defensa.revision!=partida.defensa.revision;partida=nueva;if(cambio)mostrar();actualizarContadores();DefensaCiudad d=partida.defensa;if(d.fase==DefensaCiudad.MONSTRUO&&System.currentTimeMillis()>=d.siguienteAtaque)accion(3,0,0);reloj.postDelayed(this,500);}};
    // Prepara la pantalla o los recursos al abrirse.
    @Override public void onCreate(Bundle estado){super.onCreate(estado);long u=getSharedPreferences("sesion",MODE_PRIVATE).getLong("usuario",0);repo=new RepositorioPartida(this,u);if(!repo.usuarioExiste(u)||!repo.existePartida()){finish();return;}if(estado!=null){elegido=estado.getInt("robot",5);alerta=estado.getInt("alerta",0);}partida=repo.cargar();mostrar();}
    @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putInt("robot",elegido);b.putInt("alerta",alerta);}
    // Retoma las tareas al volver a esta pantalla.
    @Override protected void onResume(){super.onResume();if(partida!=null){partida=repo.cargar();AudioJuego.tema(partida.defensa.enCombate()?"batalla":"laboratorio");visible=true;reloj.post(tick);}}
    @Override protected void onPause(){visible=false;reloj.removeCallbacksAndMessages(null);super.onPause();}
    // Libera los recursos al cerrar esta pantalla.
    @Override protected void onDestroy(){if(repo!=null)repo.close();super.onDestroy();}
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private TextView texto(String s,int size,int color){TextView v=new TextView(this);v.setText(s);v.setTextColor(color);v.setTextSize(size);v.setPadding(0,dp(7),0,dp(7));panel.addView(v);return v;}
    private Button boton(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(0xFFEAF5FF);b.setBackgroundTintList(ColorStateList.valueOf(0xFF2C4B68));panel.addView(b,new LinearLayout.LayoutParams(-1,-2));b.setOnClickListener(v->r.run());return b;}
    private void accion(int a,int id,int valor){try{int antes=partida.defensa.fase;repo.operarDefensa(a,id,valor,partida.defensa.revision);
        DefensaCiudad despues=repo.cargar().defensa;
        AudioJuego.efecto(a==3?(despues.fase==DefensaCiudad.DERROTA?"derrota":despues.fase==DefensaCiudad.VICTORIA?"victoria":antes==DefensaCiudad.DEXTER?"golpe":"impacto"):a==1?"construir":a==0?"alerta":"seleccion");
        if(despues.fase==DefensaCiudad.DERROTA&&antes!=DefensaCiudad.DERROTA){reloj.postDelayed(()->AudioJuego.efecto("monkey"),1600);NotificacionesJuego.revisar(this);}}catch(IllegalStateException e){Toast.makeText(this,e.getMessage(),Toast.LENGTH_LONG).show();}partida=repo.cargar();mostrar();}
    private void mostrar(){
        AudioJuego.tema(partida.defensa.enCombate()?"batalla":"laboratorio");
        reparaciones.clear();campo=null;ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(0xFF101E34);panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(dp(18),dp(16),dp(18),dp(24));scroll.addView(panel);setContentView(scroll);
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(scroll,(v,insets)->{androidx.core.graphics.Insets b=insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars());v.setPadding(b.left,b.top,b.right,b.bottom);return insets;});
        texto("DEFENSA DE LA CIUDAD",25,0xFFFFD166);texto(partida.monedas+" monedas · Victorias: "+partida.defensa.victorias,15,0xFF86EBD5);
        if(partida.defensa.fase==DefensaCiudad.MENU)hangar();else combate();
        boton(partida.defensa.enCombate()?"Volver · el combate queda pendiente":"Volver",this::finish);
    }
    private void hangar(){
        texto("CENTRAL DE EMERGENCIAS / SECTOR URBANO",12,0xFF86EBD5);
        texto("Elige la amenaza",21,0xFFEAF5FF);
        LinearLayout amenazas=new LinearLayout(this);panel.addView(amenazas);
        for(int i=0;i<3;i++){
            final int n=i;LinearLayout tarjeta=new LinearLayout(this);tarjeta.setOrientation(LinearLayout.VERTICAL);tarjeta.setPadding(dp(5),dp(5),dp(5),dp(5));tarjeta.setBackgroundColor(alerta==i?0xFF375777:0xFF1B3049);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(3),0,dp(3),0);amenazas.addView(tarjeta,lp);
            View retrato=new View(this){final SpritesDefensa sprites=new SpritesDefensa(DefensaCiudadActivity.this);protected void onDraw(Canvas c){sprites.monstruo(c,n,new RectF(0,0,getWidth(),getHeight()));}};tarjeta.addView(retrato,new LinearLayout.LayoutParams(-1,dp(88)));
            TextView t=new TextView(this);t.setText((alerta==i?"✓ ":"")+DefensaCiudad.MONSTRUOS[i]+"\n"+new int[]{100,160,230}[i]+" PV · "+new int[]{24,32,42}[i]+" ATQ");t.setTextSize(12);t.setTextColor(0xFFF0E8CF);tarjeta.addView(t);tarjeta.setOnClickListener(v->{alerta=n;AudioJuego.efecto("seleccion");mostrar();});tarjeta.setContentDescription("Elegir "+DefensaCiudad.MONSTRUOS[i]);
        }
        texto("Hangar de despliegue",21,0xFFEAF5FF);
        HorizontalScrollView scroll=new HorizontalScrollView(this);LinearLayout lista=new LinearLayout(this);scroll.addView(lista);panel.addView(scroll);
        for(int id:DefensaCiudad.ROBOTS){Button b=new Button(this);b.setText((id==elegido?"✓ ":"")+CatalogoInventos.NOMBRES[id]);b.setTextSize(12);b.setAllCaps(false);b.setTextColor(0xFFEAF5FF);b.setBackgroundTintList(ColorStateList.valueOf(id==elegido?0xFF326E73:0xFF243B56));lista.addView(b,new LinearLayout.LayoutParams(dp(145),dp(56)));b.setOnClickListener(v->{elegido=id;AudioJuego.efecto("seleccion");mostrar();});}
        int id=elegido;DefensaCiudad d=partida.defensa;
        View retrato=new View(this){final SpritesInventos sprites=new SpritesInventos(DefensaCiudadActivity.this);final Paint tinta=new Paint();protected void onDraw(Canvas c){
            c.drawColor(0xFF172C46);tinta.setColor(0xFF284460);tinta.setStrokeWidth(dp(1));for(int x=0;x<getWidth();x+=dp(24))c.drawLine(x,0,x,getHeight(),tinta);for(int y=0;y<getHeight();y+=dp(24))c.drawLine(0,y,getWidth(),y,tinta);
            tinta.setColor(0xFF568193);c.drawRect(getWidth()*.18f,getHeight()-dp(14),getWidth()*.82f,getHeight()-dp(6),tinta);
            sprites.dibujar(c,id,new RectF(0,0,getWidth(),getHeight()-dp(8)),partida,System.currentTimeMillis());
        }};retrato.setContentDescription(CatalogoInventos.NOMBRES[id]);panel.addView(retrato,new LinearLayout.LayoutParams(-1,dp(220)));
        texto(CatalogoInventos.NOMBRES[id],22,0xFFEAF5FF);
        texto("VIDA "+d.vida(id)+"     ATAQUE "+d.ataque(id),20,0xFF86EBD5);
        texto("Blindaje "+d.nivel(id,false)+"/5 · Armas "+d.nivel(id,true)+"/5",13,0xFFB8CBE0);
        if(partida.construido(id)){
            for(boolean ataque:new boolean[]{false,true})if(d.nivel(id,ataque)<5)boton("Mejorar "+(ataque?"ataque +7":"vida +30")+" · "+d.coste(id,ataque)+" monedas + "+d.piezas(id,ataque)+" "+(ataque?"servos":"placas"),()->accion(1,id,ataque?1:0));
            boton("DESPLEGAR ROBOT · 8 energía",()->accion(0,id,alerta));
        }else boton("Construir en Inventos",()->startActivity(new Intent(this,CatalogoInventosActivity.class)));
        texto("Piedra, papel o tijera decide quién inicia. Después los ataques se alternan. Salir conserva el combate.",14,0xFFB8CBE0);
        texto("COMPUTADORA / RECONSTRUCCIÓN",17,0xFF86EBD5);
        for(int r:DefensaCiudad.ROBOTS)if(partida.construido(r))reparaciones.put(r,texto("",14,0xFFFFD166));
        texto("Reparación automática incluso con la app cerrada. Dexo: 10 min · 2000: 15 min · 3000: 20 min · Cowboy: 8 min. Conservan sus mejoras.",13,0xFFB8CBE0);
        boton("Piezas y suministros",()->startActivity(new Intent(this,PcActivity.class)));
        boton("Música y efectos",()->AudioJuego.ajustes(this));actualizarContadores();
    }
    private void actualizarContadores(){long ahora=System.currentTimeMillis();for(Map.Entry<Integer,TextView> e:reparaciones.entrySet()){int id=e.getKey();e.getValue().setText(CatalogoInventos.NOMBRES[id]+" · "+(partida.defensa.reparando(id,ahora)?"Computadora reconstruyendo: "+DefensaCiudad.reloj(partida.defensa.restante(id,ahora)):partida.construido(id)?"Listo para combatir":"Sin construir"));}}
    private void combate(){
        DefensaCiudad d=partida.defensa;texto(CatalogoInventos.NOMBRES[d.robot]+" vs. "+DefensaCiudad.MONSTRUOS[d.enemigo],18,0xFFEAF5FF);
        barra("Robot",d.vidaRobot,d.vida(d.robot),0xFF63E6C7);barra("Monstruo",d.vidaMonstruo,d.vidaEnemigo(),0xFFFF8577);
        campo=new CiudadCombateView(this,partida);panel.addView(campo,new LinearLayout.LayoutParams(-1,dp(260)));
        if(d.manoDexter>=0)texto("Dexter: "+DefensaCiudad.MANOS[d.manoDexter]+" · Monstruo: "+DefensaCiudad.MANOS[d.manoMonstruo],15,0xFFFFD166);
        if(d.fase==DefensaCiudad.SORTEO){texto(d.manoDexter<0?"Elige piedra, papel o tijera":"Empate: vuelvan a elegir",18,0xFFEAF5FF);for(int i=0;i<3;i++){final int mano=i;boton(DefensaCiudad.MANOS[i],()->accion(2,0,mano));}}
        else if(d.fase==DefensaCiudad.DEXTER){texto("Tu turno · Ataque "+d.ataque(d.robot),18,0xFF63E6C7);boton("¡Atacar!",()->accion(3,0,0));}
        else if(d.fase==DefensaCiudad.MONSTRUO)turno=texto("El monstruo prepara su ataque…",18,0xFFFF8577);
        else{
            texto(d.fase==DefensaCiudad.VICTORIA?"¡Victoria! +"+(120+d.enemigo*80)+" monedas. Placas recuperadas: hasta "+(2+d.enemigo)+" según espacio disponible.":"Tu robot quedó destruido. ¡Monkey entra con su traje y derrota al monstruo! La computadora ya está reconstruyéndolo.",17,0xFFFFD166);
            if(d.fase==DefensaCiudad.DERROTA){reparaciones.put(d.robot,texto("",17,0xFF86EBD5));final CiudadCombateView escenaActual=campo;reloj.postDelayed(()->{if(campo==escenaActual&&partida.defensa.fase==DefensaCiudad.DERROTA){barraRival.setProgress(0);vidaRival.setText("Monstruo · 0 / "+d.vidaEnemigo()+" · derrotado por Monkey");}},3200);}
            boton("Volver a la selección de robots",()->accion(4,0,0));actualizarContadores();
        }
    }
    private void barra(String nombre,int valor,int max,int color){TextView etiqueta=texto(nombre+" · "+valor+" / "+max,14,color);ProgressBar b=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);b.setMax(max);b.setProgress(valor);b.setProgressTintList(ColorStateList.valueOf(color));panel.addView(b,new LinearLayout.LayoutParams(-1,dp(12)));if(nombre.equals("Monstruo")){vidaRival=etiqueta;barraRival=b;}}
}
