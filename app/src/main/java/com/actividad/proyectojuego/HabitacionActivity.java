package com.actividad.proyectojuego;

// Controla la cama, el librero y el armario de la habitación.

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public final class HabitacionActivity extends InterfazActivity implements HabitacionView.Acciones {
    private PanelNecesidades hud;
    private RepositorioPartida repo;
    private Partida partida;
    private HabitacionView vista;
    private TextView resumen, necesidades, aviso, titulo;
    private LinearLayout colores, objetos;
    private final Button[] teclas=new Button[4];
    private Button volver, repetir;
    private boolean frente, observando, entrando;
    private SecuenciaLibrero reto;
    private long inicioDespertar=-1;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private static final String[] NOMBRES={"Rojo","Azul","Verde","Amarillo"};
    private final Runnable reloj=new Runnable() { @Override public void run() { actualizar(); handler.postDelayed(this,5000); } };
    private int dp(int n) { return Math.round(n*getResources().getDisplayMetrics().density); }
    private TextView texto(LinearLayout padre,String s,int tam,int color) { TextView t=new TextView(this); t.setText(s); t.setTextSize(tam); t.setTextColor(color); t.setPadding(0,dp(6),0,dp(6)); padre.addView(t); return t; }
    private Button boton(LinearLayout padre,String s,Runnable accion) {
        Button b=new Button(this); b.setText(s); b.setAllCaps(false); b.setTextColor(Color.WHITE); b.setBackgroundTintList(ColorStateList.valueOf(0xFF304163)); padre.addView(b,new LinearLayout.LayoutParams(-1,-2)); b.setOnClickListener(v->{AudioJuego.efecto("seleccion");accion.run();}); return b;
    }
    // Prepara la pantalla o los recursos al abrirse.
    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        long usuario=getSharedPreferences("sesion",MODE_PRIVATE).getLong("usuario",0); repo=new RepositorioPartida(this,usuario);
        if(!repo.usuarioExiste(usuario) || !repo.existePartida()) { startActivity(new Intent(this,InicioActivity.class)); finish(); return; }
        partida=repo.cargar();
        if(!partida.historia.introduccionVista) { startActivity(new Intent(this,HistoriaActivity.class)); finish(); return; }
        // Llegar al dormitorio cierra la puerta; volver a entrar requiere una nueva secuencia.
        if(!NavegacionCasa.preparar(this,repo,0))return;
        if(saved!=null) {
            frente=saved.getBoolean("frente"); inicioDespertar=saved.getLong("despertar",-1);
            int[] orden=saved.getIntArray("secuencia"); if(orden!=null) reto=new SecuenciaLibrero(orden);
        }
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(0xFF090F1E);
        LinearLayout panel=new LinearLayout(this); panel.setOrientation(LinearLayout.VERTICAL); panel.setPadding(dp(16),dp(12),dp(16),dp(24)); scroll.addView(panel); setContentView(scroll);
        ViewCompat.setOnApplyWindowInsetsListener(scroll,(v,insets)->{Insets b=insets.getInsets(WindowInsetsCompat.Type.systemBars());v.setPadding(b.left,b.top,b.right,b.bottom);return insets;});
        texto(panel,"EL DORMITORIO DE DEXTER",12,0xFF63E6C7); titulo=texto(panel,"Mi habitación",26,Color.WHITE);
        resumen=texto(panel,"",14,0xFFFFD174);
        hud=new PanelNecesidades(this);panel.addView(hud,new LinearLayout.LayoutParams(-1,dp(108)));
        NavegacionCasa.agregar(this,panel,0,this::viajar);
        vista=new HabitacionView(this,this); panel.addView(vista,new LinearLayout.LayoutParams(-1,dp(290))); vista.despertar(inicioDespertar);
        aviso=texto(panel,"Toca para usar · Mantén presionado para restaurar o mejorar.",15,Color.WHITE); aviso.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        objetos=new LinearLayout(this); objetos.setOrientation(LinearLayout.VERTICAL); panel.addView(objetos);
        colores=new LinearLayout(this); panel.addView(colores);
        for(int i=0;i<4;i++) {
            final int n=i; Button b=new Button(this); teclas[i]=b; b.setText((i+1)+"\n"+NOMBRES[i]); b.setTextSize(11); b.setAllCaps(false); b.setTextColor(0xFF111A2D); b.setBackgroundTintList(ColorStateList.valueOf(HabitacionView.COLORES[i]));
            b.setContentDescription("Color "+(i+1)+": "+NOMBRES[i]); colores.addView(b,new LinearLayout.LayoutParams(0,dp(62),1)); b.setOnClickListener(v->pulsar(n));
        }
        repetir=boton(panel,"Activar / repetir secuencia",()->{ if(!ocupado()) { reto=new SecuenciaLibrero(); mostrarSecuencia(); } });
        volver=boton(panel,"Alejarse del librero",this::alejarse);
        necesidades=texto(panel,"",14,0xFFBDCBDD); necesidades.setVisibility(View.GONE);
        boton(panel,"Remodelar",this::remodelar);
        boton(panel,"Perfil y partida",this::menu);
        boton(panel,"Música y sonidos",()->AudioJuego.ajustes(this));
        getOnBackPressedDispatcher().addCallback(this,new androidx.activity.OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { if(frente) alejarse(); else abrir(InicioActivity.class,null); }
        });
        actualizar();
        if(saved==null && getIntent().getBooleanExtra("armario",false)) vista.post(this::armario);
    }
    @Override public void mejorar(int elemento){if(!frente&&!ocupado())MenuObjeto.abrir(this,repo,0,elemento,this::actualizar);}
    private void viajar(int z){
        if(ocupado() || frente)return;
        NavegacionCasa.confirmar(this,z,()->NavegacionCasa.mover(this,repo,z));
    }
    private boolean ocupado() { return vista!=null && (vista.animando() || entrando); }
    @Override public void pc(){if(!frente)abrir(PcActivity.class,null);}
    @Override public void bano(){viajar(1);}
    @Override public void comida(){viajar(2);}
    @Override public void juegos(){if(!frente)abrir(MinijuegosActivity.class,null);}
    @Override public void remodelar(){if(!frente)abrir(ReconstruccionActivity.class,null);}
    private void menu(){
        if(ocupado())return;
        if(frente){alejarse();return;}
        new AlertDialog.Builder(this).setTitle(partida.personaje.nombre+" · Nivel "+partida.nivel()).setItems(new String[]{"Guardar partida","Diseño del dormitorio","Entrenar · +10 monedas","Mis partidas"},(d,i)->{
            if(i==0){repo.guardar(repo.cargar());informar("Partida guardada.");}
            else if(i==1)diseno();else if(i==2){Partida p=repo.cargar();String m=p.actuar(5,System.currentTimeMillis());repo.guardar(p);informar(m);actualizar();if(m.startsWith("Para entrenar"))AyudaNecesidades.mostrar(this,repo,m,this::actualizar);}else abrir(InicioActivity.class,null);
        }).setNegativeButton("Cerrar",null).show();
    }
    private void informar(String s) { aviso.setText(s); Toast.makeText(this,s,Toast.LENGTH_SHORT).show(); }
    private void actualizar() {
        if(vista==null || isFinishing()) return;
        partida=repo.cargar(); hud.mostrar(partida); boolean duerme=partida.dormido(System.currentTimeMillis());
        titulo.setText(frente?"El librero secreto":duerme?"Dexter está durmiendo":"Mi habitación");
        resumen.setText(partida.monedas+" monedas · Energía "+Math.round(partida.personaje.necesidades.energia)+" / 100 · Espacio "+repo.espacio());
        Necesidades n=partida.personaje.necesidades;
        necesidades.setText("Comida "+Math.round(n.alimentacion)+" · Felicidad "+Math.round(n.felicidad)+"\nHigiene "+Math.round(n.higiene)+" · Salud "+Math.round(n.salud)+"\n"+(duerme?"Duerme con su pijama. Toca la cama para despertarlo.":"Ropa: "+Vestuario.NOMBRES[partida.vestuario.elegido()]));
        vista.mostrar(partida,frente); objetos.setVisibility(frente?View.GONE:View.VISIBLE);
        colores.setVisibility(frente && reto!=null?View.VISIBLE:View.GONE); repetir.setVisibility(frente?View.VISIBLE:View.GONE); volver.setVisibility(frente?View.VISIBLE:View.GONE);
        repetir.setEnabled(!observando && !entrando); volver.setEnabled(!entrando);
        for(Button b:teclas) b.setEnabled(frente && reto!=null && !observando && !entrando);
    }
    @Override public void cama() {
        if(ocupado() || frente) return;
        partida=repo.cargar(); boolean dormido=partida.dormido(System.currentTimeMillis());
        new AlertDialog.Builder(this).setTitle(dormido?"¿Despertar a Dexter?":"¿Dormir en la cama?")
            .setMessage(dormido?"La cama lo levantará y el cambiador le pondrá su ropa elegida.":"Se pondrá la pijama de rayas y recuperará energía mientras duerme. Tú decides cuándo despertarlo; también descansa con la app cerrada."+(partida.reconstruccion.mejora(0,2)==0?"\nMientras reparas la cama puede descansar en el colchón provisional.":""))
            .setPositiveButton(dormido?"Despertarlo":"Dormir",(d,w)->{
                try {
                    String m=repo.habitacion(dormido?RepositorioPartida.Habitacion.DESPERTAR:RepositorioPartida.Habitacion.DORMIR,0);
                    if(dormido) {inicioDespertar=SystemClock.uptimeMillis();vista.despertar(inicioDespertar);}
                    actualizar(); informar(m);
                } catch(IllegalStateException e) { AyudaNecesidades.mostrar(this,repo,e.getMessage(),this::actualizar); }
            }).setNegativeButton("Cancelar",null).show();
    }
    @Override public void armario() {
        if(ocupado() || frente) return; partida=repo.cargar();
        if(partida.dormido(System.currentTimeMillis())) { informar("Primero despierta a Dexter tocando la cama."); return; }
        java.util.ArrayList<String> nombres=new java.util.ArrayList<>(); java.util.ArrayList<Integer> ids=new java.util.ArrayList<>();
        for(int i=0;i<5;i++) if(partida.vestuario.tiene(i)) { ids.add(i); nombres.add(Vestuario.NOMBRES[i]+(partida.vestuario.elegido()==i?" · Puesto":"")); }
        new AlertDialog.Builder(this).setTitle("Armario · Elegir ropa").setItems(nombres.toArray(new String[0]),(d,i)->{
            try { informar(repo.habitacion(RepositorioPartida.Habitacion.VESTIR,ids.get(i))); actualizar(); }
            catch(IllegalStateException e) { AyudaNecesidades.mostrar(this,repo,e.getMessage(),this::actualizar); }
        }).setNeutralButton("Comprar ropa",(d,w)->abrir(TiendaActivity.class,"ropa")).setNegativeButton("Cerrar",null).show();
    }
    private void diseno() {
        if(ocupado()) return; partida=repo.cargar(); String[] nombres=new String[3];
        for(int i=0;i<3;i++) nombres[i]=Vestuario.TEMAS[i]+(partida.vestuario.tieneTema(i)?" · Disponible":" · "+Vestuario.PRECIO_TEMAS[i]+" monedas");
        new AlertDialog.Builder(this).setTitle("Diseño de paredes y piso").setItems(nombres,(d,i)->{
            try { informar(repo.habitacion(RepositorioPartida.Habitacion.DISENO,i)); actualizar(); }
            catch(IllegalStateException e) { AyudaNecesidades.mostrar(this,repo,e.getMessage(),this::actualizar); }
        }).setNegativeButton("Cancelar",null).show();
    }
    @Override public void librero() {
        if(ocupado() || observando) return;
        partida=repo.cargar();
        if(partida.dormido(System.currentTimeMillis())) { informar("Dexter está dormido. Toca la cama para despertarlo."); return; }
        if(!frente) { frente=true; actualizar(); informar("Estás frente al librero. Tócalo de nuevo para activar la secuencia."); return; }
        reto=new SecuenciaLibrero(); mostrarSecuencia();
    }
    private void mostrarSecuencia() {
        partida=repo.cargar();
        if(!partida.reconstruccion.accesoLaboratorio()) { reto=null; observando=false; actualizar(); informar("Primero limpia el dormitorio y repara el librero en Remodelar."); return; }
        if(partida.dormido(System.currentTimeMillis())) { reto=null; actualizar(); informar("Despierta a Dexter primero."); return; }
        if(reto==null) reto=new SecuenciaLibrero();
        reto=new SecuenciaLibrero(reto.colores()); observando=true; actualizar(); aviso.setText("Observa el orden de los cuatro colores…");
        int[] orden=reto.colores();
        for(int i=0;i<4;i++) {
            final int color=orden[i], paso=i;
            handler.postDelayed(()->{vista.iluminar(color);aviso.setText("Paso "+(paso+1)+": "+NOMBRES[color]);},500+i*800L);
            handler.postDelayed(()->vista.iluminar(-1),1050+i*800L);
        }
        handler.postDelayed(()->{observando=false;aviso.setText("Tu turno: repite los colores en el mismo orden. 0 / 4");actualizar();},3700);
    }
    private void pulsar(int color) {
        if(observando || entrando || reto==null || !frente) return;
        if(!reto.pulsar(color)) { reto=null; vista.iluminar(-1); actualizar(); informar("Ese color no era. Puedes repetir la secuencia sin gastar monedas ni energía."); return; }
        vista.iluminar(color); handler.postDelayed(()->vista.iluminar(-1),200);
        aviso.setText("Correcto · "+reto.paso()+" / 4");
        if(reto.completa()) {
            entrando=true; actualizar(); vista.abrir(SystemClock.uptimeMillis()); aviso.setText("¡Secuencia correcta! Abriendo el laboratorio…");
            handler.postDelayed(()->{
                try { repo.entrarLaboratorio(reto); startActivity(new Intent(this,MainActivity.class).putExtra("entrada_laboratorio",true)); finish(); }
                catch(IllegalStateException e) { entrando=false; vista.abrir(-1); reto=null; actualizar(); informar(e.getMessage()); }
            },1450);
        }
    }
    private void alejarse() {
        if(entrando) return;
        handler.removeCallbacksAndMessages(null); observando=false; reto=null; frente=false; vista.iluminar(-1); actualizar(); handler.postDelayed(reloj,5000);
        aviso.setText("Toca para usar · Mantén presionado para restaurar o mejorar.");
    }
    private void abrir(Class<?> destino,String seccion) {
        if(ocupado()) return; handler.removeCallbacksAndMessages(null);
        Intent i=new Intent(this,destino); if(seccion!=null)i.putExtra("seccion",seccion); startActivity(i); finish();
    }
    // Retoma las tareas al volver a esta pantalla.
    @Override protected void onResume() {
        super.onResume(); if(vista!=null) { handler.post(reloj); if(frente && reto!=null) mostrarSecuencia(); }
    }
    // Pausa las tareas que no deben seguir fuera de la pantalla.
    @Override protected void onPause() {
        handler.removeCallbacksAndMessages(null); observando=false; entrando=false; if(vista!=null){vista.iluminar(-1);vista.abrir(-1);} super.onPause();
    }
    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out); out.putBoolean("frente",frente); out.putLong("despertar",inicioDespertar); if(reto!=null)out.putIntArray("secuencia",reto.colores());
    }
    // Libera los recursos al cerrar esta pantalla.
    @Override protected void onDestroy() { handler.removeCallbacksAndMessages(null); if(repo!=null)repo.close(); super.onDestroy(); }
}
