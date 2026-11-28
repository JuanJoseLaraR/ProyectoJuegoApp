package com.actividad.proyectojuego;

// Permite registrarse, iniciar sesión y elegir una partida.

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class InicioActivity extends InterfazActivity {
    private final ExecutorService trabajo = Executors.newSingleThreadExecutor();
    private RepositorioPartida repositorio;
    private LinearLayout panel;
    private long usuario;
    private boolean ocupado;
    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }
    // Prepara la pantalla o los recursos al abrirse.
    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved); EdgeToEdge.enable(this);
        usuario = getSharedPreferences("sesion", MODE_PRIVATE).getLong("usuario", 0);
        repositorio = new RepositorioPartida(this, usuario);
        if (!repositorio.usuarioExiste(usuario)) {
            usuario = 0; getSharedPreferences("sesion", MODE_PRIVATE).edit().clear().apply();
        }
        if (usuario > 0) {  menu(); } else acceso(false);
    }
    private void base(String titulo, String descripcion) {
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(0xFF090F1E);
        panel = new LinearLayout(this); panel.setOrientation(LinearLayout.VERTICAL); panel.setPadding(dp(24),dp(24),dp(24),dp(24));
        scroll.addView(panel); setContentView(scroll);
        ViewCompat.setOnApplyWindowInsetsListener(scroll, (v, insets) -> {
            Insets b = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(b.left,b.top,b.right,b.bottom); return insets;
        });
        texto("RETROPET / LAB 01", 13, 0xFF63E6C7);
        TextView cabecera = texto(titulo, 27, Color.WHITE); cabecera.setTypeface(null, Typeface.BOLD);
        texto(descripcion, 15, 0xFFB8C7E0);
    }
    private TextView texto(String valor, int tamano, int color) {
        TextView t = new TextView(this); t.setText(valor); t.setTextSize(tamano); t.setTextColor(color);
        t.setPadding(0,dp(8),0,dp(8)); panel.addView(t); return t;
    }
    private EditText campo(String etiqueta, boolean secreto, int limite) {
        texto(etiqueta, 14, 0xFFB8C7E0);
        EditText e = new EditText(this); e.setTextColor(Color.WHITE); e.setSingleLine(true);
        e.setContentDescription(etiqueta); e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(limite)});
        e.setInputType(InputType.TYPE_CLASS_TEXT | (secreto ? InputType.TYPE_TEXT_VARIATION_PASSWORD : InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS));
        e.setSaveEnabled(!secreto); panel.addView(e,new LinearLayout.LayoutParams(-1,dp(52))); return e;
    }
    private Button boton(String titulo, Runnable accion) {
        Button b = new Button(this); b.setText(titulo); b.setAllCaps(false); b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(ColorStateList.valueOf(0xFF304163));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,-2); lp.topMargin=dp(8); panel.addView(b,lp);
        b.setOnClickListener(v -> { if (!ocupado) accion.run(); }); return b;
    }
    private void acceso(boolean registro) {
        base(registro ? "Tu cuenta de científico" : "Bienvenido al laboratorio", "Cuenta local: tus partidas se guardan en este dispositivo y funcionan sin Internet.");
        EditText nombre = campo("Usuario (3 a 20 letras, números o _)",false,20);
        EditText clave = campo("Contraseña (mínimo 8 caracteres)",true,64);
        EditText repetir = registro ? campo("Repite la contraseña",true,64) : null;
        TextView resultado = texto("",14,0xFFFFBD69);
        resultado.setAccessibilityLiveRegion(android.view.View.ACCESSIBILITY_LIVE_REGION_POLITE);
        boton(registro ? "Crear cuenta" : "Iniciar sesión", () -> {
            String n=nombre.getText().toString().trim().toLowerCase(Locale.ROOT), c=clave.getText().toString();
            if (!n.matches("[a-z0-9_]{3,20}")) { nombre.setError("Usa entre 3 y 20 letras sin acentos, números o _"); return; }
            if (c.length()<8 || c.trim().isEmpty()) { clave.setError("Escribe al menos 8 caracteres"); return; }
            if (registro && !c.equals(repetir.getText().toString())) { repetir.setError("Las contraseñas no coinciden"); return; }
            ocupado=true; nombre.setEnabled(false); clave.setEnabled(false); if(repetir!=null) repetir.setEnabled(false);
            resultado.setText("Verificando cuenta…");
            trabajo.execute(() -> {
                long id=-1; String error=null;
                try (RepositorioPartida cuentas = new RepositorioPartida(getApplicationContext())) {
                    id=registro ? cuentas.registrar(n,c) : cuentas.autenticar(n,c);
                    if(id<=0) error=registro ? "Ese usuario ya existe. Elige otro nombre o inicia sesión." : "Usuario o contraseña incorrectos.";
                } catch (RuntimeException ex) { error="No se pudo abrir la cuenta. Inténtalo nuevamente."; }
                final long obtenido=id; final String fallo=error;
                runOnUiThread(() -> {
                    if(isFinishing() || isDestroyed()) return;
                    ocupado=false;
                    if(fallo!=null) { resultado.setText(fallo); nombre.setEnabled(true); clave.setEnabled(true); if(repetir!=null) repetir.setEnabled(true); return; }
                    usuario=obtenido; getSharedPreferences("sesion", MODE_PRIVATE).edit().putLong("usuario",usuario).putString("nombre",n).apply();
                    repositorio.close(); repositorio=new RepositorioPartida(this,usuario); menu();
                });
            });
        });
        boton(registro ? "Ya tengo cuenta" : "Crear una cuenta", () -> acceso(!registro));
        texto("La cuenta no se sincroniza con otros teléfonos. Conserva tu contraseña.",12,0xFF97A7C2);
    }
    private void menu() {
        base("Tus partidas", "Toca una tarjeta para jugar. Mantén presionado para borrarla o reemplazarla.");
        for(int n=1;n<=EspaciosPartida.TOTAL;n++){
            final int espacio=n;
            try(RepositorioPartida lectura=new RepositorioPartida(this,usuario,espacio)){
                LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setPadding(dp(10),dp(8),dp(10),dp(8));
                android.graphics.drawable.GradientDrawable fondo=new android.graphics.drawable.GradientDrawable();fondo.setColor(0xFF192B43);fondo.setCornerRadius(dp(16));card.setBackground(fondo);
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(12);panel.addView(card,lp);
                TextView label=new TextView(this);label.setTextColor(Color.WHITE);label.setTextSize(16);card.addView(label);
                if(lectura.existePartida()){
                    Partida p=lectura.cargar();label.setText("ESPACIO "+espacio+" · "+p.personaje.nombre+" · Nv. "+p.nivel());
                    card.addView(new VistaPartida(this,p),new LinearLayout.LayoutParams(-1,dp(112)));
                    TextView detalle=new TextView(this);detalle.setTextColor(0xFF91DFC9);detalle.setText(VistaPartida.lugar(p)+" · "+p.monedas+" monedas");card.addView(detalle);
                    card.setOnClickListener(v->{seleccionar(espacio);abrirJuego();});
                    final String nombre=p.personaje.nombre;
                    card.setOnLongClickListener(v->{opcionesPartida(espacio,nombre);return true;});
                }else{label.setText("+  Nueva partida · Espacio "+espacio);card.setMinimumHeight(dp(80));card.setOnClickListener(v->{seleccionar(espacio);nuevaPartida();});}
                card.setFocusable(true);
            }
        }
        boton("Cerrar sesión",()->{
            getSharedPreferences("sesion",MODE_PRIVATE).edit().clear().apply(); usuario=0;
            repositorio.close(); repositorio=new RepositorioPartida(this); acceso(false);
        });
    }
    // Opciones al mantener presionada una partida guardada.
    private void opcionesPartida(int espacio,String nombre) {
        new AlertDialog.Builder(this).setTitle("Espacio "+espacio+" · "+nombre)
            .setItems(new String[]{"Borrar partida","Reemplazar con una nueva","Cancelar"},(d,opcion)->{
                if(opcion==0) confirmarBorrado(espacio,nombre);
                else if(opcion==1) { seleccionar(espacio); nuevaPartida(); }
            }).show();
    }
    // Segunda confirmación antes de borrar; no se puede deshacer.
    private void confirmarBorrado(int espacio,String nombre) {
        AlertDialog aviso=new AlertDialog.Builder(this).setTitle("¿Borrar la partida de "+nombre+"?")
            .setMessage("Se borrará el espacio "+espacio+" con su progreso, monedas, inventario y decoración. Los otros espacios se conservan.\n\nEsta acción no se puede deshacer.")
            .setNegativeButton("Conservar partida",null)
            .setPositiveButton("Sí, borrar",(d,w)->{
                try(RepositorioPartida borrado=new RepositorioPartida(this,usuario,espacio)) { borrado.borrarPartida(); }
                catch(RuntimeException e) { android.widget.Toast.makeText(this,"No se pudo borrar la partida. Inténtalo nuevamente.",android.widget.Toast.LENGTH_LONG).show(); return; }
                NotificacionesJuego.revisar(this);
                android.widget.Toast.makeText(this,"Partida del espacio "+espacio+" borrada.",android.widget.Toast.LENGTH_SHORT).show();
                menu();
            }).show();
        aviso.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(0xFFC0392B);
    }
    private void seleccionar(int espacio) {
        RepositorioPartida.seleccionarEspacio(this,usuario,espacio);
        repositorio.close(); repositorio=new RepositorioPartida(this,usuario,espacio);
    }
    private void nuevaPartida() {
        base("Nueva partida · Espacio "+repositorio.espacio(), "Dexter · El laboratorio de Dexter");
        LaboratorioView escena=new LaboratorioView(this); panel.addView(escena,new LinearLayout.LayoutParams(-1,dp(190)));
        texto("Un pequeño genio con grandes experimentos. Necesita comida, descanso, diversión y un laboratorio limpio.",16,Color.WHITE);
        EditText nombre=campo("Nombre del personaje (1 a 20 caracteres)",false,20); nombre.setText("Dexter");
        texto("Un accidente dejó sus experimentos en ruinas. Conviértete en su asistente: cuídalo y ayúdalo a reconstruir el laboratorio.",15,0xFF63E6C7);
        boton("Comenzar la aventura con Dexter", () -> {
            String valor=nombre.getText().toString().trim();
            if(valor.isEmpty()) { nombre.setError("Escribe un nombre"); return; }
            Runnable crear=()->{ Partida p=new Partida(System.currentTimeMillis()); p.personaje.nombre=valor; repositorio.guardar(p); abrirJuego(); };
            if(repositorio.existePartida()) new AlertDialog.Builder(this).setTitle("Reemplazar espacio "+repositorio.espacio()+": "+repositorio.cargar().personaje.nombre)
                .setMessage("Se reemplazará solamente la partida de este espacio. Los otros dos espacios se conservarán. Esta acción no se puede deshacer.")
                .setNegativeButton("Conservar partida",null).setPositiveButton("Reemplazar y comenzar",(d,w)->crear.run()).show();
            else crear.run();
        });
        boton("Volver",this::menu);
    }
    private void abrirJuego() { startActivity(new Intent(this,CargaActivity.class)); finish(); }
    // Libera los recursos al cerrar esta pantalla.
    @Override protected void onDestroy() { trabajo.shutdown(); if(repositorio!=null) repositorio.close(); super.onDestroy(); }
}
