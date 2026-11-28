package com.actividad.proyectojuego;

// Coloca el título y los controles sobre el fondo de portada.

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.*;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.graphics.Insets;

/** Controles nativos legibles sobre la ilustracion; respeta barras y recortes. */
public final class PantallaPortada {
    public final LinearLayout pie;
    public final TextView estado;
    public PantallaPortada(Activity a,boolean carga){
        float d=a.getResources().getDisplayMetrics().density;
        FrameLayout raiz=new FrameLayout(a);raiz.addView(new FondoPortada(a),new FrameLayout.LayoutParams(-1,-1));
        LinearLayout contenido=new LinearLayout(a);contenido.setOrientation(1);contenido.setPadding((int)(24*d),(int)(28*d),(int)(24*d),(int)(24*d));
        raiz.addView(contenido,new FrameLayout.LayoutParams(-1,-1));a.setContentView(raiz);
        ViewCompat.setOnApplyWindowInsetsListener(raiz,(v,i)->{Insets b=i.getInsets(WindowInsetsCompat.Type.systemBars());v.setPadding(b.left,b.top,b.right,b.bottom);return i;});
        TextView titulo=texto(a,"LABORATORIO\nDE DEXTER",32,0xFFFFC34D);titulo.setShadowLayer(2,3,4,0xFF170E26);contenido.addView(titulo);
        TextView subtitulo=texto(a,"— EL JUEGO —",20,0xFFFFF4D8);contenido.addView(subtitulo);
        android.view.View espacio=new android.view.View(a);contenido.addView(espacio,new LinearLayout.LayoutParams(1,0,1));
        pie=new LinearLayout(a);pie.setOrientation(1);pie.setPadding((int)(18*d),(int)(18*d),(int)(18*d),(int)(18*d));
        GradientDrawable panel=new GradientDrawable();panel.setColor(0xF0122846);panel.setCornerRadius(6*d);panel.setStroke((int)(2*d),0xFF66D6E8);pie.setBackground(panel);contenido.addView(pie);
        estado=texto(a,carga?"PREPARANDO EL LABORATORIO…":"TU LABORATORIO TE ESPERA",17,0xFFFFF4D8);pie.addView(estado);
        a.getWindow().setStatusBarColor(0xFF122846);a.getWindow().setNavigationBarColor(0xFF122846);
        androidx.core.view.WindowInsetsControllerCompat barras=new androidx.core.view.WindowInsetsControllerCompat(a.getWindow(),raiz);barras.setAppearanceLightStatusBars(false);barras.setAppearanceLightNavigationBars(false);
    }
    public static TextView texto(Activity a,String texto,int tamano,int color){TextView t=new TextView(a);t.setText(texto);t.setTextSize(tamano);t.setTextColor(color);t.setGravity(Gravity.CENTER);t.setTypeface(Typeface.create("monospace",Typeface.BOLD));t.setPadding(0,8,0,12);return t;}
}
