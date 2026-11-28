package com.actividad.proyectojuego;

// Muestra la mesa de química y las opciones para mezclar.

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public final class QuimicaActivity extends InterfazActivity {
    private RepositorioPartida repo;
    private Partida partida;
    private LinearLayout panel;
    private TextView efecto;
    private int primero,segundo=1;
    private String mensaje="";
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Runnable reloj=new Runnable(){public void run(){if(efecto!=null){long ahora=System.currentTimeMillis();int i=partida.quimica.efecto(ahora);efecto.setText(i<0?"Sin efecto activo.":Quimica.NOMBRES[i]+" · "+((partida.quimica.restante(ahora)+999)/1000)+" s de efecto visual");}handler.postDelayed(this,1000);}};
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private void texto(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(0xFFE3EBF6);t.setPadding(0,dp(8),0,dp(8));panel.addView(t);}
    private Button boton(String s,Runnable accion){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(0xFFFFFFFF);b.setBackgroundTintList(ColorStateList.valueOf(0xFF304D62));panel.addView(b,new LinearLayout.LayoutParams(-1,-2));b.setOnClickListener(v->accion.run());return b;}
    // Prepara la pantalla o los recursos al abrirse.
    @Override public void onCreate(Bundle saved){
        super.onCreate(saved);long usuario=getSharedPreferences("sesion",MODE_PRIVATE).getLong("usuario",0);repo=new RepositorioPartida(this,usuario);
        if(!repo.usuarioExiste(usuario)||!repo.existePartida()){startActivity(new Intent(this,InicioActivity.class));finish();return;}
        if(saved!=null){primero=saved.getInt("a");segundo=saved.getInt("b",1);}
        getOnBackPressedDispatcher().addCallback(this,new androidx.activity.OnBackPressedCallback(true){public void handleOnBackPressed(){volver();}});
        dibujar();
    }
    private void dibujar(){
        partida=repo.cargar();ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(0xFF090F1E);panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(dp(16),dp(12),dp(16),dp(24));scroll.addView(panel);setContentView(scroll);
        ViewCompat.setOnApplyWindowInsetsListener(scroll,(v,i)->{Insets b=i.getInsets(WindowInsetsCompat.Type.systemBars());v.setPadding(b.left,b.top,b.right,b.bottom);return i;});
        texto("Mesa de química",25);texto(partida.monedas+" monedas · Energía "+Math.round(partida.personaje.necesidades.energia)+" · Higiene "+Math.round(partida.personaje.necesidades.higiene),14);
        if(partida.reconstruccion.zona()!=3){texto("Visita Energía y química desde Cambiar zona del laboratorio.",16);boton("Volver",this::volver);return;}
PanoramaLaboratorio vista=new PanoramaLaboratorio(this,null);vista.mostrar(partida);
            android.widget.HorizontalScrollView recorrido=new android.widget.HorizontalScrollView(this);
            recorrido.addView(vista,new android.widget.HorizontalScrollView.LayoutParams(dp(1438),dp(230)));
            panel.addView(recorrido,new LinearLayout.LayoutParams(-1,dp(230)));
        if(!mensaje.isEmpty())texto(mensaje,15);
        efecto=new TextView(this);efecto.setTextColor(0xFF76E4CE);panel.addView(efecto);
        if(!partida.quimica.instalada()){
            texto("Limpia esta zona y repara su mesa de trabajo. Después instala los matraces y el mezclador.",16);
            boton("Instalar mesa de química · 50 monedas / 8 energía",()->operar(RepositorioPartida.Mezcla.INSTALAR,0,0));
        }else{
            boton("Recetario de bebidas",()->new androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Preparar una bebida").setItems(new String[]{"Chispa cítrica","Nutribatido","Fórmula Total"},(d,r)->new androidx.appcompat.app.AlertDialog.Builder(this).setTitle(Tienda.articulo(Bebidas.IDS[r]).nombre).setMessage(Bebidas.descripcion(r)).setPositiveButton("Preparar",(a,b)->{try{mensaje=repo.prepararBebida(r);}catch(IllegalStateException e){mensaje=e.getMessage();AyudaNecesidades.mostrar(this,repo,mensaje,this::dibujar);}dibujar();Toast.makeText(this,mensaje,Toast.LENGTH_LONG).show();}).setNegativeButton("Cancelar",null).show()).show());
            boton("Comprar ingredientes en la PC",()->{startActivity(new Intent(this,PcActivity.class));finish();});
            texto("Reactivos de fantasía",20);
            for(int i=0;i<3;i++){final int n=i;boton(Quimica.REACTIVOS[i]+": "+partida.quimica.reactivo(i)+" · Comprar 3 por 12 monedas",()->operar(RepositorioPartida.Mezcla.COMPRAR,n,0));}
            texto("Mezcla dos reactivos",20);selector(true);selector(false);
            texto("Cada preparación consume los dos reactivos, 4 energía y 3 higiene. Obtienes una poción y 5 XP.",14);
            boton("Mezclar y guardar poción",()->operar(RepositorioPartida.Mezcla.PREPARAR,primero,segundo));
            texto("Recetario y pociones guardadas",20);
            for(int i=0;i<4;i++){
                final int n=i;int[] r=Quimica.RECETAS[i];texto(Quimica.NOMBRES[i]+" · Tienes "+partida.quimica.pocion(i)+" / 9",18);
                texto(Quimica.REACTIVOS[r[0]]+" + "+Quimica.REACTIVOS[r[1]]+"\n"+Quimica.EFECTOS[i],14);
                boton("Beber "+Quimica.NOMBRES[i],()->new androidx.appcompat.app.AlertDialog.Builder(this).setTitle("¿Beber esta poción?").setMessage(Quimica.EFECTOS[n]+". Se consume una unidad. Los cambios en necesidades son inmediatos; el efecto visual es temporal.").setPositiveButton("Beber",(d,w)->operar(RepositorioPartida.Mezcla.BEBER,n,0)).setNegativeButton("Cancelar",null).show()).setEnabled(partida.quimica.pocion(i)>0);
            }
            texto("Un efecto a la vez: las primeras tres pociones muestran destellos durante 15 s; Mini-Dexter dura 60 s. El tiempo continúa con la app cerrada.",13);
        }
        texto("Mezclas, pociones y efectos se guardan en este espacio de partida.",13);boton("Volver al laboratorio",this::volver);
    }
    private void selector(boolean a){Spinner s=new Spinner(this);ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,Quimica.REACTIVOS);s.setAdapter(adapter);s.setSelection(a?primero:segundo);panel.addView(s,new LinearLayout.LayoutParams(-1,dp(48)));s.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(android.widget.AdapterView<?> p,android.view.View v,int pos,long id){if(a)primero=pos;else segundo=pos;}public void onNothingSelected(android.widget.AdapterView<?> p){}});s.setContentDescription(a?"Primer reactivo":"Segundo reactivo");}
    private void operar(RepositorioPartida.Mezcla op,int a,int b){try{mensaje=repo.quimica(op,a,b);}catch(IllegalStateException|IllegalArgumentException e){mensaje=e.getMessage();AyudaNecesidades.mostrar(this,repo,mensaje,this::dibujar);}dibujar();Toast.makeText(this,mensaje,Toast.LENGTH_LONG).show();}
    private void volver(){startActivity(new Intent(this,MainActivity.class));finish();}
    // Retoma las tareas al volver a esta pantalla.
    @Override protected void onResume(){super.onResume();handler.post(reloj);}
    @Override protected void onPause(){handler.removeCallbacksAndMessages(null);super.onPause();}
    @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putInt("a",primero);b.putInt("b",segundo);}
    // Libera los recursos al cerrar esta pantalla.
    @Override protected void onDestroy(){handler.removeCallbacksAndMessages(null);if(repo!=null)repo.close();super.onDestroy();}
}
