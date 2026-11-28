package com.actividad.proyectojuego;

// Elige las frases que dice el loro robot.

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;

/** Réplicas originales con el humor del laboratorio, no citas de episodios. */
final class DialogoLoro {
 private static final String[] FRASES={
  "¡Alerta! ¡Alerta! ¡Dee Dee se acerca!",
  "¡No toques ese botón!\n¡Ese tampoco!",
  "¡Laboratorio secreto!\n...Ups. ¿Eso era secreto?",
  "¡Soy un loro científico!\n¿Dónde está mi alpiste?",
  "¡Experimento perfecto!\nBueno... casi perfecto."
 };
 static void mostrar(Context contexto){
  float densidad=contexto.getResources().getDisplayMetrics().density;
  LinearLayout contenido=new LinearLayout(contexto);contenido.setOrientation(1);int margen=Math.round(18*densidad);contenido.setPadding(margen,0,margen,margen);
  View retrato=new View(contexto){private final SpritesInventos sprites=new SpritesInventos(contexto);
   // Dibuja la escena en la pantalla.
   @Override protected void onDraw(Canvas c){sprites.dibujar(c,12,new RectF(0,0,getWidth(),getHeight()),false,0);}
  };
  retrato.setContentDescription("Robot-parrot sobre su percha");contenido.addView(retrato,new LinearLayout.LayoutParams(-1,Math.round(150*densidad)));
  TextView frase=new TextView(contexto);frase.setTextSize(19);frase.setTextColor(0xFF172C40);frase.setPadding(margen,margen,margen,margen);
  frase.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
  GradientDrawable fondo=new GradientDrawable();fondo.setColor(0xFFE1F4D4);fondo.setCornerRadius(8*densidad);fondo.setStroke(Math.round(3*densidad),0xFF507863);frase.setBackground(fondo);
  contenido.addView(frase,new LinearLayout.LayoutParams(-1,-2));int[] indice={(int)(System.currentTimeMillis()/1000%FRASES.length)};frase.setText(FRASES[indice[0]]);
  AlertDialog dialogo=new AlertDialog.Builder(contexto).setTitle("Robot-parrot dice…").setView(contenido).setPositiveButton("Otra frase",null).setNegativeButton("Volver al laboratorio",null).create();
  dialogo.setOnShowListener(d->dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{indice[0]=(indice[0]+1)%FRASES.length;frase.setText(FRASES[indice[0]]);}));dialogo.show();
 }
}
