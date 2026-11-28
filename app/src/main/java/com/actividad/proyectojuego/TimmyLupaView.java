package com.actividad.proyectojuego;

// Muestra a Timmy ampliado y sus movimientos al tocarlo.
import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.*;

final class TimmyLupaView extends View {
 private final SpritesCompaneros sprites;
 private final Paint p=new Paint();
 private long inicio=SystemClock.uptimeMillis();
 TimmyLupaView(Context c){super(c);sprites=new SpritesCompaneros(c);setClickable(true);setContentDescription("Timmy bajo la lupa: salta y aterriza. Toca para repetir el salto.");}
 @Override protected void onMeasure(int w,int h){int ancho=MeasureSpec.getSize(w);int alto=Math.round(320*getResources().getDisplayMetrics().density);setMeasuredDimension(resolveSize(ancho,w),resolveSize(alto,h));}
 // Dibuja la escena en la pantalla.
 @Override protected void onDraw(Canvas c){
  c.drawColor(0xFF102B40);float e=Math.min(getWidth()/320f,getHeight()/320f);c.save();c.translate((getWidth()-320*e)/2,0);c.scale(e,e);
  p.setColor(0xFF718EA4);p.setStrokeWidth(16);c.drawLine(238,238,285,285,p);
  p.setColor(0xFF8CE6DF);c.drawCircle(150,145,124,p);p.setColor(0xFF243F56);c.drawCircle(150,145,117,p);
  c.save();Path lente=new Path();lente.addCircle(150,145,114,Path.Direction.CW);c.clipPath(lente);
  p.setColor(0xFF4B8995);c.drawRect(20,232,280,264,p);p.setColor(0xFFA4E7DD);c.drawRect(20,232,280,236,p);
  sprites.dibujar(c,8,new RectF(56,45,244,235),true,SystemClock.uptimeMillis()-inicio);c.restore();
  p.setColor(0xFFDDF5ED);p.setTextSize(13);c.drawText("Toca la lupa para repetir",48,305,p);c.restore();
  if(isAttachedToWindow()&&isShown())postInvalidateDelayed(100);
 }
 // Detecta dónde toca el jugador.
 @Override public boolean onTouchEvent(MotionEvent e){if(e.getAction()==MotionEvent.ACTION_UP){performClick();inicio=SystemClock.uptimeMillis()-900;invalidate();}return true;}
 @Override public boolean performClick(){super.performClick();return true;}
}
