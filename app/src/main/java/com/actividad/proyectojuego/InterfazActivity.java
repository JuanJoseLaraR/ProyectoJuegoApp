package com.actividad.proyectojuego;

// Aplica los colores, letras y botones comunes de los menús.

import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.WeakHashMap;

/** Apariencia compartida de los controles; las escenas conservan su propio arte. */
public class InterfazActivity extends AppCompatActivity {
    private final WeakHashMap<View,Boolean> decoradas=new WeakHashMap<>();
    private static final int TINTA=0xFF302439, PAPEL=0xFFFFF4D8, MORADO=0xFF68428B;
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    // Retoma las tareas al volver a esta pantalla.
    @Override protected void onResume(){super.onResume();
        androidx.core.view.WindowInsetsControllerCompat barras=new androidx.core.view.WindowInsetsControllerCompat(getWindow(),getWindow().getDecorView());
        barras.setAppearanceLightStatusBars(true);barras.setAppearanceLightNavigationBars(true);
        // El permiso se pide ya dentro del juego, no en la portada ni durante el inicio de sesión.
        if(!(this instanceof InicioActivity||this instanceof HistoriaActivity))NotificacionesJuego.pedirPermiso(this);
    }
    // Al salir de una pantalla se revisan los avisos y se programa la siguiente revisión.
    @Override protected void onPause(){super.onPause();NotificacionesJuego.revisar(this);}
    // Prepara la pantalla o los recursos al abrirse.
    @Override protected void onCreate(Bundle b){super.onCreate(b);
        getWindow().setStatusBarColor(TINTA);getWindow().setNavigationBarColor(TINTA);
        getWindow().setBackgroundDrawable(new ColorDrawable(PAPEL));
        View raiz=findViewById(android.R.id.content);
        raiz.getViewTreeObserver().addOnGlobalLayoutListener(()->decorar(raiz));
    }
    private GradientDrawable panel(int color){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(6));d.setStroke(dp(2),TINTA);return d;}
    private void decorar(View v){
        if(!decoradas.containsKey(v)){
            decoradas.put(v,true);
            if(v instanceof Button){
                Button b=(Button)v;b.setBackgroundTintList(null);
                StateListDrawable fondo=new StateListDrawable();
                fondo.addState(new int[]{-android.R.attr.state_enabled},panel(0xFFD8C8E5));
                fondo.addState(new int[]{android.R.attr.state_pressed},panel(0xFFFFC34D));
                fondo.addState(new int[]{},panel(0xFFFFE5A4));b.setBackground(fondo);
                b.setTextColor(new ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{}},new int[]{MORADO,TINTA}));
                b.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));b.setAllCaps(false);
                b.setMinHeight(dp(48));b.setPadding(dp(10),dp(8),dp(10),dp(8));
                if(b.getLayoutParams() instanceof ViewGroup.MarginLayoutParams){ViewGroup.MarginLayoutParams m=(ViewGroup.MarginLayoutParams)b.getLayoutParams();m.setMargins(Math.max(m.leftMargin,dp(3)),Math.max(m.topMargin,dp(5)),Math.max(m.rightMargin,dp(3)),Math.max(m.bottomMargin,dp(5)));}
            }else if(v instanceof EditText){
                TextView t=(TextView)v;t.setTextColor(TINTA);t.setHintTextColor(MORADO);t.setBackground(panel(0xFFFFFCF1));t.setPadding(dp(12),dp(10),dp(12),dp(10));
            }else if(v instanceof TextView&&v.getTag(R.id.color_propio)==null){
                TextView t=(TextView)v;t.setTextColor(TINTA);
                float sp=t.getTextSize()/getResources().getDisplayMetrics().scaledDensity;
                if(sp>=23){t.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));t.setTextColor(MORADO);t.setPadding(t.getPaddingLeft(),dp(8),t.getPaddingRight(),dp(10));}
                else {t.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));t.setLineSpacing(dp(2),1.05f);}
            }
            if((v instanceof ViewGroup||v instanceof TextView)&&v.getBackground() instanceof ColorDrawable){
                int color=((ColorDrawable)v.getBackground()).getColor();
                if(android.graphics.Color.blue(color)>android.graphics.Color.red(color)&&android.graphics.Color.red(color)<110)v.setBackgroundColor(PAPEL);
            }
            if(!(v instanceof Button)&&v.getBackground() instanceof GradientDrawable){
                GradientDrawable fondo=(GradientDrawable)v.getBackground();
                ColorStateList colores=fondo.getColor();
                if(colores!=null){int color=colores.getDefaultColor();
                    if(android.graphics.Color.blue(color)>android.graphics.Color.red(color)&&android.graphics.Color.red(color)<110){
                        fondo.setColor(0xFFF0E4F4);fondo.setStroke(dp(2),MORADO);fondo.setCornerRadius(dp(6));
                    }
                }
            }
        }
        if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)decorar(g.getChildAt(i));}
    }
}
