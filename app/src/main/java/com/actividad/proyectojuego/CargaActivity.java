package com.actividad.proyectojuego;

// Carga la partida y muestra un consejo mientras esperas.
import android.content.Intent;
import android.graphics.Color;
import android.os.*;
import android.view.Gravity;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.concurrent.*;

/** Lee la partida fuera del hilo de UI; no muestra progreso ficticio. */
public final class CargaActivity extends AppCompatActivity {
 private final ExecutorService trabajo=Executors.newSingleThreadExecutor();
 private final Handler h=new Handler(Looper.getMainLooper());
 // Prepara la pantalla o los recursos al abrirse.
 @Override public void onCreate(Bundle b){super.onCreate(b);PantallaPortada pantalla=new PantallaPortada(this,true);LinearLayout l=pantalla.pie;TextView t=pantalla.estado;ProgressBar barra=new ProgressBar(this);l.addView(barra);
  l.addView(PantallaPortada.texto(this,"CONSEJOS DEL JUEGO",14,0xFFFFC34D));
  String[] consejos={"Cuida la comida, energía, higiene, ánimo y salud de Dexter.","Toca los espacios + del laboratorio para colocar o construir inventos.","Compra piezas y consumibles desde la computadora del laboratorio.","Mejora la vida y el ataque de tus robots antes de defender la ciudad.","Si un robot cae en combate, la computadora lo reconstruye. Consulta su contador.","Piedra, papel o tijera decide quién ataca primero en el combate.","Usa el zoom del laboratorio para ver completos tus inventos gigantes."};
  TextView consejo=PantallaPortada.texto(this,consejos[new java.util.Random().nextInt(consejos.length)],15,0xFFFFF4D8);consejo.setTypeface(android.graphics.Typeface.create("sans-serif",0));l.addView(consejo);
  h.postDelayed(new Runnable(){public void run(){if(isFinishing()||isDestroyed())return;consejo.setText(consejos[new java.util.Random().nextInt(consejos.length)]);h.postDelayed(this,5000);}},5000);
  long inicio=SystemClock.uptimeMillis();
  trabajo.execute(()->{String error=null;try(RepositorioPartida r=new RepositorioPartida(this,getSharedPreferences("sesion",MODE_PRIVATE).getLong("usuario",0))){if(!r.existePartida())throw new IllegalStateException();r.cargar();}catch(RuntimeException e){error="No se pudo cargar. Vuelve a tus partidas e inténtalo de nuevo.";}final String fallo=error;
   h.postDelayed(()->{if(isFinishing()||isDestroyed())return;if(fallo!=null){t.setText(fallo);barra.setVisibility(android.view.View.GONE);Button volver=new Button(this);volver.setText("Tus partidas");l.addView(volver);volver.setOnClickListener(v->{startActivity(new Intent(this,InicioActivity.class));finish();});}else{startActivity(new Intent(this,MainActivity.class));finish();}},Math.max(0,1800-(SystemClock.uptimeMillis()-inicio)));
  });
 }
 // Libera los recursos al cerrar esta pantalla.
 @Override protected void onDestroy(){h.removeCallbacksAndMessages(null);trabajo.shutdownNow();super.onDestroy();}
}
