package com.actividad.proyectojuego;

// Muestra los minijuegos, sus controles y resultados.

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.util.Random;

public class MinijuegosActivity extends InterfazActivity {
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Random azar=new Random();
    private final int[] colores={0xFF236E68,0xFF644B91,0xFF926027,0xFF27558B};
    private RepositorioPartida repositorio;
    private RondaMinijuego ronda;
    private LinearLayout panel;
    private TextView estado, marcador;
    private Button[] celdas;
    private long ultimoTick, tiempoLuz;
    private int indiceLuz;
    private boolean visible;
    private boolean dialogoAbierto;
    private int dp(int n) { return Math.round(n*getResources().getDisplayMetrics().density); }
    private String titulo(int tipo) { return new String[]{"","Memoria del laboratorio","Recolector de piezas","Cálculo relámpago","Descifra el código"}[tipo]; }
    // Prepara la pantalla o los recursos al abrirse.
    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved); EdgeToEdge.enable(this);
        long usuario=getSharedPreferences("sesion",MODE_PRIVATE).getLong("usuario",0);
        repositorio=new RepositorioPartida(this,usuario);
        if(!repositorio.usuarioExiste(usuario) || !repositorio.existePartida()) {
            startActivity(new Intent(this,InicioActivity.class)); finish(); return;
        }
        getOnBackPressedDispatcher().addCallback(this,new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { salir(); }
        });
        if(saved!=null) ronda=(RondaMinijuego)saved.getSerializable("ronda");
        if(ronda!=null && ronda.terminada) resultado();
        else if(ronda!=null && ronda.token.equals(repositorio.cargar().rondaActiva)) tablero();
        else menu();
    }
    private void base(String titulo) {
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(0xFF090F1E);
        panel=new LinearLayout(this); panel.setOrientation(LinearLayout.VERTICAL); panel.setPadding(dp(20),dp(16),dp(20),dp(24));
        scroll.addView(panel); setContentView(scroll);
        ViewCompat.setOnApplyWindowInsetsListener(scroll,(v,i)->{ Insets b=i.getInsets(WindowInsetsCompat.Type.systemBars()); v.setPadding(b.left,b.top,b.right,b.bottom); return i; });
        texto("RETROPET / EXPERIMENTOS",13,0xFF63E6C7); texto(titulo,25,Color.WHITE);
    }
    private TextView texto(String s,int tamano,int color) {
        TextView t=new TextView(this); t.setText(s); t.setTextSize(tamano); t.setTextColor(color); t.setPadding(0,dp(8),0,dp(8)); panel.addView(t); return t;
    }
    private Button boton(String s,Runnable accion) {
        Button b=new Button(this); b.setText(s); b.setAllCaps(false); b.setTextColor(Color.WHITE); b.setBackgroundTintList(ColorStateList.valueOf(0xFF304163));
        panel.addView(b,new LinearLayout.LayoutParams(-1,-2)); b.setOnClickListener(v->{AudioJuego.efecto("seleccion");accion.run();}); return b;
    }
    private void menu() {
        handler.removeCallbacksAndMessages(null); ronda=null; base("Minijuegos");
        Partida p=repositorio.cargar();
        texto("Energía: "+(int)p.personaje.necesidades.energia+" / 100 · "+p.monedas+" monedas",16,0xFF63E6C7);
        texto("Cada intento cuesta 12 de energía. Necesitas 40 de salud y estar despierto. Al salir durante una ronda se pierde el intento sin premio.",15,0xFFB8C7E0);
        boton("Alerta: monstruos en la ciudad",()->startActivity(new Intent(this,DefensaCiudadActivity.class)));
        texto("Memoria del laboratorio",20,Color.WHITE);
        texto("Récord: "+p.recordMemoria+" puntos · Victorias: "+p.victoriasMemoria,14,0xFFB8C7E0);
        boton("Jugar memoria",()->instrucciones(RondaMinijuego.MEMORIA));
        texto("Recolector de piezas",20,Color.WHITE);
        texto("También recuperas materiales: 1 chatarra / 30 puntos, 1 tuerca / 50 y 1 circuito / 100.",14,0xFFB8C7E0);
        texto("Récord: "+p.recordPiezas+" puntos · Victorias: "+p.victoriasPiezas,14,0xFFB8C7E0);
        boton("Jugar recolector",()->instrucciones(RondaMinijuego.PIEZAS));
        texto("Nuevos retos · hasta 80 monedas por intento",18,0xFF63E6C7);
        boton("Cálculo relámpago",()->instrucciones(RondaMinijuego.CALCULO));
        boton("Descifra el código",()->instrucciones(RondaMinijuego.CODIGOS));
        boton("Volver al laboratorio",this::volver);
    }
    private void instrucciones(int tipo) {
        base(titulo(tipo));
        texto(tipo==RondaMinijuego.CALCULO ? "Resuelve 8 sumas o multiplicaciones. Elige una de cuatro respuestas. Tienes 10 segundos por pregunta. Cada acierto suma 20 puntos; gana con 5 aciertos. Si se acaba el tiempo, termina el intento."
            : tipo==RondaMinijuego.CODIGOS ? "Descubre qué número sigue en cada serie para desbloquear 8 circuitos. Cada serie avanza siempre la misma cantidad. Tienes 8 segundos por código. Cada acierto suma 20 puntos; gana con 5 aciertos. El tiempo agotado termina el intento."
            : tipo==RondaMinijuego.MEMORIA
            ? "Observa las luces numeradas y repite la secuencia en el mismo orden. Cada ronda añade una luz. Completa las 5 rondas para ganar. Tienes 8 segundos para responder cada secuencia; un error termina el intento.\n\nCada ronda completa: 10 puntos."
            : "Toca únicamente la casilla que muestra PIEZA. Cambia de lugar cada 0.85 segundos. Cada acierto suma 10 puntos; tocar residuos resta 5 y cuenta como error.\n\nTienes 30 segundos. Ganas con al menos 100 puntos; pierdes antes si acumulas 5 errores.",17,Color.WHITE);
        texto("Premio según puntuación: 1 moneda por cada 2 puntos y 1 XP por cada 5 puntos, incluso si no completas el reto. Coste: 12 de energía. Al poner la app en segundo plano la ronda se pausa.",15,0xFFB8C7E0);
        TextView aviso=texto("",15,0xFFFFBD69);
        boton("Comenzar · 12 energía",()->{
            if(ronda!=null && !ronda.terminada) return;
            try {
                ronda=new RondaMinijuego(tipo,repositorio.iniciarMinijuego(tipo));
                if(tipo==RondaMinijuego.MEMORIA) ronda.nuevaSecuencia(azar);
                else if(tipo>=RondaMinijuego.CALCULO) ronda.prepararPregunta(azar);
                tablero(); iniciarReloj();
            } catch(IllegalStateException e) { aviso.setText(e.getMessage()); AyudaNecesidades.mostrar(this,repositorio,e.getMessage(),this::menu); }
        });
        boton("Volver a minijuegos",this::menu);
    }
    private void tablero() {
        base(titulo(ronda.tipo)); marcador=texto("",16,0xFF63E6C7); estado=texto("",17,Color.WHITE);
        int cantidad=ronda.tipo==RondaMinijuego.PIEZAS ? 6 : 4;
        celdas=new Button[cantidad];
        for(int fila=0;fila<cantidad/2;fila++) {
            LinearLayout linea=new LinearLayout(this); panel.addView(linea);
            for(int col=0;col<2;col++) {
                int i=fila*2+col; Button b=new Button(this); celdas[i]=b; b.setTextColor(Color.WHITE); b.setAllCaps(false); b.setTextSize(18);
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(94),1); lp.setMargins(dp(3),dp(3),dp(3),dp(3)); linea.addView(b,lp);
                b.setOnClickListener(v->pulsar(i));
            }
        }
        boton("Salir del intento",this::salir); indiceLuz=0; tiempoLuz=0; pintar(-1);
    }
    private void pintar(int iluminada) {
        if(ronda.tipo>=RondaMinijuego.CALCULO){
            marcador.setText("Reto "+(ronda.rondas+1)+" / 8 · "+ronda.puntos+" puntos · "+((ronda.restante+999)/1000)+" s");
            estado.setText(ronda.pregunta);
            for(int i=0;i<4;i++){celdas[i].setText(String.valueOf(ronda.opciones[i]));celdas[i].setBackgroundTintList(ColorStateList.valueOf(colores[i]));}
            return;
        }
        if(ronda.tipo==RondaMinijuego.MEMORIA) {
            marcador.setText("Ronda "+Math.min(5,ronda.rondas+1)+" / 5 · "+ronda.puntos+" puntos");
            estado.setText(ronda.mostrando ? "Observa la secuencia…" : "Tu turno · "+((ronda.restante+999)/1000)+" s · "+ronda.paso+" / "+ronda.secuencia.size());
            for(int i=0;i<celdas.length;i++) {
                celdas[i].setText((i==iluminada ? "▶ " : "")+(i+1));
                celdas[i].setBackgroundTintList(ColorStateList.valueOf(i==iluminada ? 0xFFFFD174 : colores[i]));
                celdas[i].setTextColor(i==iluminada ? 0xFF090F1E : Color.WHITE);
                celdas[i].setContentDescription("Luz "+(i+1)+(i==iluminada ? " encendida" : ""));
            }
        } else {
            marcador.setText(ronda.puntos+" puntos · Errores "+ronda.errores+" / 5");
            estado.setText("Tiempo: "+((ronda.restante+999)/1000)+" s · Meta: 100 puntos");
            for(int i=0;i<celdas.length;i++) {
                boolean pieza=i==ronda.objetivo; celdas[i].setText(pieza ? "⚙ PIEZA" : "× Residuo");
                celdas[i].setBackgroundTintList(ColorStateList.valueOf(pieza ? 0xFF237C68 : 0xFF3A3047));
            }
        }
    }
    private void pulsar(int i) {
        if(ronda==null || ronda.terminada || !visible) return;
        if(ronda.tipo==RondaMinijuego.MEMORIA) {
            if(ronda.mostrando) return;
            ronda.pulsarMemoria(i);
            if(ronda.terminada) { terminar(); return; }
            if(ronda.mostrando) { ronda.nuevaSecuencia(azar); indiceLuz=0; tiempoLuz=0; }
        } else if(ronda.tipo==RondaMinijuego.PIEZAS) ronda.pulsarPieza(i);
        else ronda.responder(i,azar);
        if(ronda.terminada) terminar(); else pintar(-1);
    }
    private final Runnable tick=new Runnable() {
        @Override public void run() {
            if(!visible || ronda==null || ronda.terminada) return;
            long ahora=SystemClock.elapsedRealtime(), delta=Math.max(0,ahora-ultimoTick); ultimoTick=ahora;
            int luz=-1;
            if(ronda.tipo==RondaMinijuego.MEMORIA && ronda.mostrando) {
                tiempoLuz+=delta;
                if(tiempoLuz>=700) { indiceLuz++; tiempoLuz=0; }
                if(indiceLuz>=ronda.secuencia.size()) { ronda.mostrando=false; ronda.restante=8000; }
                else if(tiempoLuz<500) luz=ronda.secuencia.get(indiceLuz);
            } else {
                ronda.restante=Math.max(0,ronda.restante-delta);
                if(ronda.restante==0) ronda.agotarTiempo();
                if(ronda.tipo==RondaMinijuego.PIEZAS && !ronda.terminada) {
                    ronda.siguientePieza-=delta;
                    if(ronda.siguientePieza<=0) { ronda.objetivo=azar.nextInt(6); ronda.siguientePieza=850; }
                }
            }
            if(ronda.terminada) { terminar(); return; }
            pintar(luz); handler.postDelayed(this,50);
        }
    };
    private void iniciarReloj() {
        handler.removeCallbacksAndMessages(null); ultimoTick=SystemClock.elapsedRealtime();
        if(visible && ronda!=null && !ronda.terminada) handler.post(tick);
    }
    private void terminar() {
        handler.removeCallbacksAndMessages(null);
        repositorio.finalizarMinijuego(ronda.token,ronda.tipo,ronda.puntos,ronda.victoria); AudioJuego.efecto(ronda.victoria?"victoria":"alerta"); resultado();
    }
    private void resultado() {
        base(ronda.victoria ? "¡Experimento completado!" : "Inténtalo de nuevo");
        texto(titulo(ronda.tipo),18,0xFFB8C7E0);
        texto(ronda.puntos+" puntos",32,Color.WHITE);
        texto("Premio: "+(ronda.puntos/2)+" monedas y "+(ronda.puntos/5)+" XP",19,0xFF63E6C7);
        if(ronda.tipo==RondaMinijuego.PIEZAS) texto("Materiales: +"+(ronda.puntos/30)+" chatarra, +"+(ronda.puntos/50)+" tuercas, +"+(ronda.puntos/100)+" circuitos (máximo 999 de cada uno).",15,0xFF63E6C7);
        Partida p=repositorio.cargar();
        texto((ronda.tipo<=RondaMinijuego.PIEZAS ? "Récord: "+(ronda.tipo==RondaMinijuego.MEMORIA ? p.recordMemoria : p.recordPiezas)+" puntos\n" : "")+"Saldo: "+p.monedas+" monedas · Nivel "+p.nivel(),16,Color.WHITE);
        int tipo=ronda.tipo;
        boton("Repetir · 12 energía",()->{ ronda=null; instrucciones(tipo); });
        boton("Elegir otro minijuego",this::menu); boton("Volver al laboratorio",this::volver);
    }
    private void salir() {
        if(ronda!=null && !ronda.terminada) {
            visible=false; dialogoAbierto=true; handler.removeCallbacksAndMessages(null);
            new AlertDialog.Builder(this).setTitle("¿Abandonar el intento?").setMessage("La energía ya utilizada no se recupera y no recibirás premio.")
                .setNegativeButton("Seguir jugando",(d,w)->{ dialogoAbierto=false; visible=true; iniciarReloj(); })
                .setPositiveButton("Abandonar",(d,w)->{ repositorio.finalizarMinijuego(ronda.token,ronda.tipo,0,false); dialogoAbierto=false; visible=true; menu(); })
                .setOnCancelListener(d->{ dialogoAbierto=false; visible=true; iniciarReloj(); }).show();
        } else volver();
    }
    private void volver() { startActivity(new Intent(this,MainActivity.class)); finish(); }
    // Retoma las tareas al volver a esta pantalla.
    @Override protected void onResume() { super.onResume(); visible=!dialogoAbierto; iniciarReloj(); }
    @Override protected void onPause() { visible=false; handler.removeCallbacksAndMessages(null); super.onPause(); }
    @Override protected void onSaveInstanceState(Bundle out) { super.onSaveInstanceState(out); if(ronda!=null) out.putSerializable("ronda",ronda); }
    // Libera los recursos al cerrar esta pantalla.
    @Override protected void onDestroy() { handler.removeCallbacksAndMessages(null); if(repositorio!=null) repositorio.close(); super.onDestroy(); }
}
