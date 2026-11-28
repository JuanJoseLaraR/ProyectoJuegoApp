package com.actividad.proyectojuego;

// Permite avanzar por la historia inicial.

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class HistoriaActivity extends InterfazActivity {
    private RepositorioPartida repositorio;
    private Historia historia;
    private boolean repeticion, saliendo;
    private LinearLayout panel;
    private int dp(int n) { return Math.round(n*getResources().getDisplayMetrics().density); }
    // Prepara la pantalla o los recursos al abrirse.
    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved); EdgeToEdge.enable(this);
        long usuario=getSharedPreferences("sesion",MODE_PRIVATE).getLong("usuario",0);
        repositorio=new RepositorioPartida(this,usuario);
        if(!repositorio.usuarioExiste(usuario) || !repositorio.existePartida()) {
            startActivity(new Intent(this,InicioActivity.class)); finish(); return;
        }
        Partida p=repositorio.cargar();
        repeticion=getIntent().getBooleanExtra("repetir",false) && p.historia.introduccionVista;
        if(p.historia.introduccionVista && !repeticion) { entrar(); return; }
        historia=repeticion?new Historia():p.historia;
        if(repeticion && saved!=null) historia.restaurar(false,saved.getInt("escena",0));
        getOnBackPressedDispatcher().addCallback(this,new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() {
                if(historia.escena>0) { historia.retroceder(); if(guardar()) dibujar(); }
                else if(repeticion) entrar();
                else { startActivity(new Intent(HistoriaActivity.this,InicioActivity.class)); finish(); }
            }
        });
        dibujar();
    }
    private TextView texto(String s,int tamano,int color) {
        TextView t=new TextView(this); t.setText(s); t.setTextSize(tamano); t.setTextColor(color);
        t.setPadding(0,dp(7),0,dp(7)); panel.addView(t); return t;
    }
    private void boton(String s,Runnable accion) {
        Button b=new Button(this); b.setText(s); b.setTextColor(Color.WHITE); b.setAllCaps(false);
        b.setBackgroundTintList(ColorStateList.valueOf(0xFF304163)); panel.addView(b,new LinearLayout.LayoutParams(-1,-2));
        b.setOnClickListener(v->{ if(!saliendo) accion.run(); });
    }
    private void dibujar() {
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(0xFF090F1E);
        panel=new LinearLayout(this); panel.setOrientation(LinearLayout.VERTICAL); panel.setPadding(dp(20),dp(16),dp(20),dp(24));
        scroll.addView(panel); setContentView(scroll);
        ViewCompat.setOnApplyWindowInsetsListener(scroll,(v,i)->{ Insets b=i.getInsets(WindowInsetsCompat.Type.systemBars()); v.setPadding(b.left,b.top,b.right,b.bottom); return i; });
        texto("PRÓLOGO · EL GRAN ACCIDENTE",12,0xFF63E6C7);
        texto("Escena "+(historia.escena+1)+" de "+(Historia.ULTIMA_ESCENA+1),13,0xFFB8C7E0);
        TextView titulo=texto(historia.titulo(),25,Color.WHITE); titulo.setTypeface(null,Typeface.BOLD);
        panel.addView(new EscenaHistoriaView(this,historia.escena),new LinearLayout.LayoutParams(-1,dp(220)));
        for(Historia.Dialogo linea:historia.dialogos()) panel.addView(new GloboDialogo(this,linea));
        boton("Guardar partida · Espacio "+repositorio.espacio(),()->{
            try {
                Partida p=repositorio.cargar();
                if(!repeticion) p.historia.restaurar(historia.introduccionVista,historia.escena);
                repositorio.guardar(p);
                Toast.makeText(this,"Partida guardada en el espacio "+repositorio.espacio(),Toast.LENGTH_SHORT).show();
            } catch(RuntimeException e) { Toast.makeText(this,"No se pudo guardar. Inténtalo nuevamente.",Toast.LENGTH_LONG).show(); }
        });
        boolean ultimo=historia.escena==Historia.ULTIMA_ESCENA;
        boton(ultimo?(repeticion?"Volver al laboratorio":"¡Vamos a reconstruir! → Entrar"):"Siguiente →",()->{
            if(ultimo) { if(!repeticion) historia.terminar(); if(guardar()) entrar(); }
            else { historia.avanzar(); if(guardar()) dibujar(); }
        });
        if(historia.escena>0) boton("← Anterior",()->{historia.retroceder(); if(guardar()) dibujar();});
        if(!ultimo) boton(repeticion?"Cerrar historia":"Saltar al propósito del juego",()->{
            if(repeticion) entrar(); else { historia.irAlObjetivo(); if(guardar()) dibujar(); }
        });
    }
    private boolean guardar() {
        if(repeticion) return true;
        try {
            Partida actual=repositorio.cargar(); actual.historia.restaurar(historia.introduccionVista,historia.escena);
            repositorio.guardar(actual); return true;
        } catch(RuntimeException e) {
            Toast.makeText(this,"No se pudo guardar la escena. Inténtalo nuevamente.",Toast.LENGTH_LONG).show(); return false;
        }
    }
    private void entrar() {
        if(saliendo) return;
        saliendo=true; startActivity(new Intent(this,MainActivity.class)); finish();
    }
    @Override protected void onSaveInstanceState(Bundle out) { super.onSaveInstanceState(out); if(historia!=null) out.putInt("escena",historia.escena); }
    // Libera los recursos al cerrar esta pantalla.
    @Override protected void onDestroy() { if(repositorio!=null) repositorio.close(); super.onDestroy(); }
}
