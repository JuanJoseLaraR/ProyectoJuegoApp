package com.actividad.proyectojuego;

// Controla el cambio entre habitación, baño y comedor.

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.function.IntConsumer;

/** Tres destinos compactos; tocar un icono siempre pide confirmación antes del viaje. */
public final class NavegacionCasa {
    private static final String[] NOMBRES={"Habitación","Ducha","Comedor"};
    private static final String[] DESTINOS={"a la habitación","a la ducha","al comedor"};
    private NavegacionCasa() { }
    public static Class<?> destino(int zona){return zona==1?BanoActivity.class:zona==2?ComedorActivity.class:HabitacionActivity.class;}
    public static void agregar(AppCompatActivity a,LinearLayout padre,int actual,IntConsumer ir){
        LinearLayout fila=new LinearLayout(a);padre.addView(fila,new LinearLayout.LayoutParams(-1,-2));
        float d=a.getResources().getDisplayMetrics().density;
        for(int i=0;i<3;i++){
            final int z=i;Button b=new Button(a);b.setAllCaps(false);b.setText(NOMBRES[i]);b.setTextSize(11);b.setTextColor(Color.WHITE);
            b.setContentDescription(i==actual?NOMBRES[i]+", zona actual":"Dirigirse "+DESTINOS[i]);
            Icono icono=new Icono(i);icono.setBounds(0,0,(int)(28*d),(int)(28*d));b.setCompoundDrawables(null,icono,null,null);
            b.setBackgroundTintList(ColorStateList.valueOf(i==actual?0xFF24685F:0xFF304163));b.setEnabled(i!=actual);
            fila.addView(b,new LinearLayout.LayoutParams(0,(int)(72*d),1));b.setOnClickListener(v->ir.accept(z));
        }
    }
    public static void confirmar(AppCompatActivity a,int z,Runnable mover){
        new AlertDialog.Builder(a).setTitle("¿Dirigirse "+DESTINOS[z]+"?").setMessage("Dexter irá "+DESTINOS[z]+".")
            .setPositiveButton("Sí, ir",(d,w)->mover.run()).setNegativeButton("Quedarme aquí",null).show();
    }
    public static void mover(AppCompatActivity a,RepositorioPartida repo,int z){
        try{repo.irCasa(z);a.startActivity(new Intent(a,destino(z)));a.finish();}
        catch(IllegalStateException e){Toast.makeText(a,e.getMessage(),Toast.LENGTH_LONG).show();}
    }
    public static boolean preparar(AppCompatActivity a,RepositorioPartida repo,int z){
        Partida p=repo.cargar();if(p.estancia==z && p.reconstruccion.zona()==0)return true;
        try{repo.irCasa(z);return true;}
        catch(IllegalStateException e){Toast.makeText(a,e.getMessage(),Toast.LENGTH_LONG).show();a.startActivity(new Intent(a,MainActivity.class));a.finish();return false;}
    }
    private static final class Icono extends Drawable {
        private final int tipo;private final Paint p=new Paint();
        Icono(int tipo){this.tipo=tipo;}
        private void r(Canvas c,int color,float x,float y,float w,float h){p.setColor(color);c.drawRect(x,y,x+w,y+h,p);}
        @Override public void draw(Canvas c){c.save();c.translate(getBounds().left,getBounds().top);c.scale(getBounds().width()/24f,getBounds().height()/24f);
            if(tipo==0){r(c,0xFFE8C99C,2,7,2,15);r(c,0xFFB78AE1,4,11,18,8);r(c,0xFFE7EAF4,5,9,6,5);r(c,0xFFE8C99C,20,17,2,5);}
            else if(tipo==1){r(c,0xFF9AE4DD,2,11,20,4);r(c,0xFF63B6CB,4,15,16,4);r(c,0xFFB6D9EC,5,19,3,3);r(c,0xFFB6D9EC,16,19,3,3);r(c,0xFFB6D9EC,17,4,3,8);r(c,0xFFB6D9EC,12,3,8,3);r(c,0xFFF5F7FF,6,8,4,3);}
            else{r(c,0xFFE8EAF1,7,6,12,14);r(c,0xFF86CFC5,9,8,8,10);r(c,0xFFFFCB76,11,10,4,6);r(c,0xFFBAC9DF,2,4,2,18);r(c,0xFFBAC9DF,0,4,6,6);r(c,0xFFBAC9DF,22,4,2,18);}
            c.restore();}
        @Override public void setAlpha(int a){p.setAlpha(a);}
        @Override public void setColorFilter(ColorFilter f){p.setColorFilter(f);}
        @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
}
