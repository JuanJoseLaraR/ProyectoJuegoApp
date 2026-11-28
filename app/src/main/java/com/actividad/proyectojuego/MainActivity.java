package com.actividad.proyectojuego;

// Abre la partida y coordina las opciones principales del juego.

import android.content.res.ColorStateList;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends InterfazActivity {
    private Partida partida;
    private RepositorioPartida repositorio;
    private LaboratorioView laboratorio;
    private PanelNecesidades hud;
    private TextView resumen, estado, mensaje, tituloZona, proposito;
    private final TextView[] etiquetas = new TextView[5];
    private final ProgressBar[] barras = new ProgressBar[5];
    private final String[] nombres = {"Alimentación", "Felicidad", "Energía", "Higiene", "Salud"};
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable reloj = new Runnable() {
        @Override public void run() { actualizar(); repositorio.guardar(partida); handler.postDelayed(this, 10000); }
    };
    private int dp(int valor) { return Math.round(valor * getResources().getDisplayMetrics().density); }
    private TextView texto(String valor, int size, int color) {
        TextView t = new TextView(this); t.setText(valor); t.setTextSize(size); t.setTextColor(color);
        t.setPadding(0,dp(5),0,dp(5)); return t;
    }
    private GradientDrawable fondo(int color) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(12)); return d;
    }
    // Prepara la pantalla o los recursos al abrirse.
    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved); EdgeToEdge.enable(this);
        long usuario = getSharedPreferences("sesion", MODE_PRIVATE).getLong("usuario", 0);
        repositorio = new RepositorioPartida(this, usuario);
        if (!repositorio.usuarioExiste(usuario) || !repositorio.existePartida()) {
            startActivity(new Intent(this, InicioActivity.class)); finish(); return;
        }
         repositorio.entregarColeccionSolicitada();
         partida = repositorio.cargar();
        if(!partida.historia.introduccionVista) {
            partida=null; startActivity(new Intent(this,HistoriaActivity.class)); finish(); return;
        }
        if(partida.reconstruccion.zona()==0 || partida.dormido(System.currentTimeMillis())) {
            Class<?> destino=NavegacionCasa.destino(partida.dormido(System.currentTimeMillis())?0:partida.estancia);
            partida=null; startActivity(new Intent(this,destino)); finish(); return;
        }
        if(!getIntent().getBooleanExtra("vista_compacta",false)){
            partida=null;startActivity(new Intent(this,ExposicionActivity.class).putExtra("saludar",getIntent().getBooleanExtra("entrada_laboratorio",false)));finish();return;
        }
        getOnBackPressedDispatcher().addCallback(this,new androidx.activity.OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { abrirDormitorio(); }
        });
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(Color.rgb(9,15,30));
        LinearLayout raiz = new LinearLayout(this); raiz.setOrientation(LinearLayout.VERTICAL); raiz.setPadding(dp(20),dp(16),dp(20),dp(24));
        scroll.addView(raiz); setContentView(scroll);
        ViewCompat.setOnApplyWindowInsetsListener(scroll,(v,insets)->{
            Insets bars=insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left,bars.top,bars.right,bars.bottom); return insets;
        });
        TextView marca=texto("RETROPET / LAB 01",12,Color.rgb(99,230,199)); marca.setTypeface(Typeface.MONOSPACE,Typeface.BOLD); raiz.addView(marca);
        tituloZona=texto("El laboratorio de Dexter",25,Color.WHITE); tituloZona.setTypeface(null,Typeface.BOLD); raiz.addView(tituloZona);
        resumen=texto("",14,Color.rgb(184,199,224)); raiz.addView(resumen);
        proposito=texto("",14,0xFFB8C7E0);
        proposito.setPadding(dp(12),dp(10),dp(12),dp(10)); proposito.setBackground(fondo(0xFF1C2841)); raiz.addView(proposito);
        laboratorio=new LaboratorioView(this); raiz.addView(laboratorio,new LinearLayout.LayoutParams(-1,dp(230)));
        Button zonas=new Button(this);zonas.setText("Cambiar zona del laboratorio (5)");zonas.setAllCaps(false);raiz.addView(zonas);
        zonas.setOnClickListener(v->new androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Zonas del laboratorio").setItems(java.util.Arrays.copyOfRange(Reconstruccion.ZONAS,1,Reconstruccion.ZONAS.length),(d,i)->{
            handler.removeCallbacks(reloj);partida.actualizar(System.currentTimeMillis());partida.reconstruccion.visitar(i+1);repositorio.guardar(partida);
            partida=null;startActivity(new Intent(this,MainActivity.class));finish();
        }).setNegativeButton("Cancelar",null).show());
        if(partida.reconstruccion.zona()==3){
            laboratorio.alTocarQuimica(this::abrirQuimica);
        }
        estado=texto("",15,Color.rgb(99,230,199)); raiz.addView(estado);
        mensaje=texto("Bienvenido, científico. Cuida a Dexter entre experimentos.",15,Color.WHITE);
        mensaje.setPadding(dp(12),dp(10),dp(12),dp(10)); mensaje.setBackground(fondo(Color.rgb(28,40,65)));
        mensaje.setAccessibilityLiveRegion(android.view.View.ACCESSIBILITY_LIVE_REGION_POLITE); raiz.addView(mensaje);
        hud=new PanelNecesidades(this);raiz.addView(hud,new LinearLayout.LayoutParams(-1,dp(108)));
        Button amplia=new Button(this);amplia.setText("Vista amplia · Inventos gigantes");amplia.setAllCaps(false);raiz.addView(amplia);amplia.setOnClickListener(v->abrirPantalla(ExposicionActivity.class));
        Button remodelar=new Button(this);remodelar.setText("Remodelar");remodelar.setAllCaps(false);raiz.addView(remodelar);remodelar.setOnClickListener(v->abrirReconstruccion());
        Button menu=new Button(this);menu.setText("Perfil y opciones");menu.setAllCaps(false);raiz.addView(menu);menu.setOnClickListener(v->menu());
        laboratorio.alTocarConsola(()->abrirPantalla(PcActivity.class));
        laboratorio.alTocarHerramientas(this::abrirReconstruccion);
        laboratorio.alMantener(e->{repositorio.guardar(partida);MenuObjeto.abrir(this,repositorio,partida.reconstruccion.zona(),e,()->{partida=repositorio.cargar();actualizar();});});
        actualizar();
    }
    private void menu(){
        if(partida==null)return;
        String[] opciones={"Guardar partida","Volver a la habitación","Mis suministros","Minijuegos","Repetir historia","Mis partidas"};
        new androidx.appcompat.app.AlertDialog.Builder(this).setTitle(partida.personaje.nombre+" · Nivel "+partida.nivel()).setItems(opciones,(d,i)->{
            switch(i){case 0:repositorio.guardar(partida);mensaje.setText("Partida guardada.");break;case 1:abrirDormitorio();break;case 2:abrirTienda("inventario","TODOS");break;case 3:abrirMinijuegos();break;case 4:abrirHistoria();break;case 5:abrirPantalla(InicioActivity.class);break;}
        }).setNegativeButton("Cerrar",null).show();
    }
    private void abrirPantalla(Class<?> clase){
        if(partida==null)return;
        handler.removeCallbacks(reloj);partida.actualizar(System.currentTimeMillis());repositorio.guardar(partida);
        partida=null;startActivity(new Intent(this,clase));finish();
    }
    private void actualizar() {
        long ahora=System.currentTimeMillis(); partida.actualizar(ahora);
        resumen.setText(partida.personaje.nombre+" | Nivel "+partida.nivel()+"  •  "+partida.experiencia+" XP  •  "+partida.monedas+" monedas");
        String actual=partida.personaje.estado(partida.dormido(ahora));
        estado.setText(actual+" · Reconstrucción en marcha");
        laboratorio.mostrar(actual);
        tituloZona.setText(Reconstruccion.ZONAS[partida.reconstruccion.zona()]);
        proposito.setText("TU SIGUIENTE PASO\n"+partida.reconstruccion.siguientePaso());
        laboratorio.reconstruir(partida.reconstruccion);
        laboratorio.mostrarHigiene(partida.personaje.necesidades.higiene);
        laboratorio.mostrarVestuario(partida.vestuario);
        laboratorio.mostrarQuimica(partida.quimica);
        laboratorio.decorar(partida.inventario);
        hud.mostrar(partida);
    }
    private void abrirMinijuegos() {
        if(partida==null) return;
        handler.removeCallbacks(reloj); partida.actualizar(System.currentTimeMillis()); repositorio.guardar(partida);
        partida=null; startActivity(new Intent(this,MinijuegosActivity.class)); finish();
    }
    private void abrirReconstruccion() {
        if(partida==null) return;
        handler.removeCallbacks(reloj); partida.actualizar(System.currentTimeMillis()); repositorio.guardar(partida);
        partida=null; startActivity(new Intent(this,ReconstruccionActivity.class)); finish();
    }
    private void abrirDormitorio() {
        if(partida==null) return;
        handler.removeCallbacks(reloj); partida.actualizar(System.currentTimeMillis());
        partida.irCasa(0,System.currentTimeMillis()); repositorio.guardar(partida); partida=null;
        startActivity(new Intent(this,HabitacionActivity.class)); finish();
    }
    private void abrirQuimica(){
        if(partida==null)return;
        handler.removeCallbacks(reloj);partida.actualizar(System.currentTimeMillis());repositorio.guardar(partida);
        partida=null;startActivity(new Intent(this,QuimicaActivity.class));finish();
    }
    private void abrirTienda(String seccion,String categoria) {
        if(partida==null) return;
        handler.removeCallbacks(reloj); partida.actualizar(System.currentTimeMillis()); repositorio.guardar(partida);
        Intent destino=new Intent(this,TiendaActivity.class).putExtra("seccion",seccion).putExtra("categoria",categoria);
        partida=null; startActivity(destino); finish();
    }
    private void abrirHistoria() {
        if(partida==null) return;
        handler.removeCallbacks(reloj); partida.actualizar(System.currentTimeMillis()); repositorio.guardar(partida);
        partida=null; startActivity(new Intent(this,HistoriaActivity.class).putExtra("repetir",true)); finish();
    }
    // Retoma las tareas al volver a esta pantalla.
    @Override protected void onResume(){super.onResume(); if(partida!=null) handler.post(reloj);}
    @Override protected void onPause(){handler.removeCallbacks(reloj); if(partida!=null) { partida.actualizar(System.currentTimeMillis()); repositorio.guardar(partida); } super.onPause();}
    // Libera los recursos al cerrar esta pantalla.
    @Override protected void onDestroy(){handler.removeCallbacks(reloj); if(repositorio!=null) repositorio.close(); super.onDestroy();}
}

