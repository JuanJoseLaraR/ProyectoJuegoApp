package com.actividad.proyectojuego;

// Dibuja una escena del laboratorio y sus objetos interactivos.

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

/** Escena provisional dibujada sobre una cuadrícula de píxeles. */
public class LaboratorioView extends View {
    private final Paint pincel = new Paint();
    private final SpriteDexter sprite;
    private final SpriteRopa ropa;
    private Vestuario vestuario;
    private Quimica quimica;
    private Runnable abrirQuimica;
    private Runnable abrirConsola, abrirHerramientas;
    public void alTocarConsola(Runnable r){abrirConsola=r;}
    public void alTocarHerramientas(Runnable r){abrirHerramientas=r;}
    private Reconstruccion reconstruccion;
    private double higiene=100;
    private final EscenarioReconstruccion escenario=new EscenarioReconstruccion();
    private String estado = "Normal";
    private final java.util.EnumMap<Articulo.Lugar,String> decoracion=new java.util.EnumMap<>(Articulo.Lugar.class);
    private long inicioSaludo=-1, proximoSaludo;
    private final Runnable relojAnimacion=new Runnable() {
        @Override public void run() {
            if(!isAttachedToWindow() || !isShown() || getWindowVisibility()!=VISIBLE) return;
            long ahora=SystemClock.uptimeMillis();
            if(ahora>=proximoSaludo) {
                if(AnimacionDexter.puedeSaludar(estado)) inicioSaludo=ahora;
                proximoSaludo=ahora+14000;
            }
            invalidate(); postDelayed(this,100);
        }
    };
    public LaboratorioView(Context context) {
        super(context); sprite=new SpriteDexter(context); ropa=new SpriteRopa(context); setClickable(true); setFocusable(true);
        setContentDescription("Dexter en su laboratorio. Tócalo para saludar.");
    }
    public void mostrar(String valor) { estado = valor; describir(); invalidate(); }
    public void reconstruir(Reconstruccion valor) { reconstruccion=valor; describir(); invalidate(); }
    public void mostrarHigiene(double valor) { higiene=valor; invalidate(); }
    public void mostrarVestuario(Vestuario valor) { vestuario=valor; invalidate(); }
    public void mostrarQuimica(Quimica valor) { quimica=valor; invalidate(); }
    public void alTocarQuimica(Runnable accion) { abrirQuimica=accion; }
    public void reaccionar() {
        if(AnimacionDexter.puedeSaludar(estado)) { inicioSaludo=SystemClock.uptimeMillis(); proximoSaludo=inicioSaludo+14000; }
        invalidate();
    }
    public void decorar(Inventario inventario) {
        decoracion.clear(); decoracion.putAll(inventario.decoraciones());
        describir(); invalidate();
    }
    private void describir() {
        StringBuilder descripcion=new StringBuilder("Laboratorio. Dexter: ").append(estado).append(". Tócalo para saludar.");
        if(reconstruccion!=null) descripcion.append(" ").append(Reconstruccion.ZONAS[reconstruccion.zona()]).append(". Montones de escombros: ").append(reconstruccion.restos(reconstruccion.zona())).append(". ").append(reconstruccion.siguientePaso());
        for(java.util.Map.Entry<Articulo.Lugar,String> e:decoracion.entrySet()) descripcion.append(". ").append(e.getKey().nombre).append(": ").append(Tienda.articulo(e.getValue()).nombre);
        setContentDescription(descripcion);
    }
    @Override public boolean performClick() {
        super.performClick(); reaccionar();
        announceForAccessibility(AnimacionDexter.puedeSaludar(estado)?"¡Hola! Dexter te saluda.":"Dexter está "+estado.toLowerCase(java.util.Locale.ROOT)+".");
        return true;
    }
    private java.util.function.IntConsumer mantener;
    public void alMantener(java.util.function.IntConsumer accion){mantener=accion;}
    private final android.view.GestureDetector gestos=new android.view.GestureDetector(getContext(),new android.view.GestureDetector.SimpleOnGestureListener(){
        public boolean onDown(MotionEvent e){return true;}
        private float[] punto(MotionEvent e){float f=Math.min(getWidth()/160f,getHeight()/100f);return new float[]{(e.getX()-(getWidth()-160*f)/2)/f,(e.getY()-(getHeight()-100*f)/2)/f};}
        public void onLongPress(MotionEvent e){float[] p=punto(e);if(mantener!=null&&p[0]>=0&&p[0]<=160&&p[1]>=0&&p[1]<=100)mantener.accept(p[1]>=79?1:p[0]<38&&p[1]<30?3:p[0]>109&&p[1]>35?2:p[0]>110&&p[1]<30?4:0);}
        public boolean onSingleTapUp(MotionEvent e){float[] p=punto(e);float x=p[0],y=p[1];Runnable a=x>=3&&x<=38&&y>=3&&y<=30?abrirConsola:x>=3&&x<=38&&y>=79?abrirHerramientas:x>=109&&x<=155&&y>=35&&y<=78?abrirQuimica:null;if(a!=null)a.run();else performClick();return true;}
    });
    // Detecta dónde toca el jugador.
    @Override public boolean onTouchEvent(MotionEvent evento){return gestos.onTouchEvent(evento);}
    private void animarSiVisible() {
        if(relojAnimacion==null) return;
        removeCallbacks(relojAnimacion);
        if(isAttachedToWindow() && isShown() && getWindowVisibility()==VISIBLE) post(relojAnimacion);
    }
    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow(); reaccionar(); animarSiVisible();
    }
    @Override protected void onDetachedFromWindow() { removeCallbacks(relojAnimacion); super.onDetachedFromWindow(); }
    @Override protected void onWindowVisibilityChanged(int visibilidad) { super.onWindowVisibilityChanged(visibilidad); animarSiVisible(); }
    @Override public void onVisibilityAggregated(boolean visible) { super.onVisibilityAggregated(visible); animarSiVisible(); }
    private void rect(Canvas c, int color, float x, float y, float w, float h) {
        pincel.setColor(color); c.drawRect(x, y, x+w, y+h, pincel);
    }
    private int color(String hex) { return Color.parseColor(hex); }
    // Dibuja la escena en la pantalla.
    @Override protected void onDraw(Canvas c) {
        super.onDraw(c); c.drawColor(0xFF101B35); c.save();
        float escala=Math.min(getWidth()/160f,getHeight()/100f);
        c.translate((getWidth()-160*escala)/2,(getHeight()-100*escala)/2); c.scale(escala,escala);
        if(reconstruccion!=null) escenario.dibujar(c,reconstruccion);
        else {
        rect(c,color("#101B35"),0,0,160,100);
        for(int x=0;x<160;x+=20) rect(c,color("#203051"),x,0,1,78);
        rect(c,color("#25385A"),0,78,160,22);
        for(int x=0;x<160;x+=16) rect(c,color("#35496A"),x,78,1,22);
        rect(c,color("#070E20"),10,12,44,28); rect(c,color("#17526A"),13,15,38,22);
        rect(c,color("#62E8C2"),17,20,20,2); rect(c,color("#62E8C2"),17,25,12,2);
        rect(c,color("#40547A"),8,50,45,5); rect(c,color("#344568"),12,55,5,24);
        rect(c,color("#344568"),43,55,5,24);
        rect(c,color("#40547A"),119,18,29,59); rect(c,color("#070E20"),122,22,23,22);
        rect(c,color("#62E8C2"),126,28,15,10);
        for(int y=50;y<70;y+=7) rect(c,color("#7390BB"),124,y,18,2);
        }
        if(reconstruccion==null || (reconstruccion.restos(reconstruccion.zona())==0)) dibujarDecoracion(c);
        long ahora=SystemClock.uptimeMillis();
        int cuadro=AnimacionDexter.cuadro(estado,ahora,inicioSaludo);
        if(quimica!=null && quimica.instalada() && reconstruccion!=null && reconstruccion.zona()==3) {
            for(int i=0;i<3;i++) {
                int x=116+i*11;rect(c,0xFFCEE7EE,x+2,42,3,6);rect(c,0xFFCEE7EE,x,48,8,11);
                rect(c,new int[]{0xFFEF6488,0xFF64BEEF,0xFF83DA9A}[i],x+1,51,6,7);
                rect(c,0xFFBFE7E7,x+3,38-(ahora/300+i)%3,2,2);
            }
        }
        rect(c,0xFF29334E,5,4,30,20);rect(c,0xFF66DCC5,8,7,24,13);rect(c,0xFF183847,10,9,20,3);
        rect(c,0xFFFFCE72,12,14,5,4);rect(c,0xFFA991D9,23,14,5,4);
        rect(c,0xFFABBBD1,16,24,8,3);
        rect(c,0xFF333049,6,83,29,12);rect(c,0xFFC47A65,8,85,25,8);rect(c,0xFFBACADB,15,80,12,4);
        pincel.setColor(0xFFF2E3BB);pincel.setTextSize(5);c.drawText("PC",16,30,pincel);c.drawText("OBRAS",10,99,pincel);
        int efecto=quimica==null?-1:quimica.efecto(System.currentTimeMillis());
        c.save();
        if(efecto==3) { c.translate(80,88);c.scale(0.58f,0.58f);c.translate(-80,-88); }
        if(vestuario==null || vestuario.elegido()==0) sprite.dibujar(c,cuadro,estado,ahora);
        else ropa.dibujar(c,vestuario.cuadro("Dormido".equals(estado)),new android.graphics.RectF(43,14+(ahora/750)%2,117,88));
        if(higiene<75) rect(c,0xFF75645C,69,65,3,2);
        if(higiene<50) { rect(c,0xFF75645C,78,69,4,2); rect(c,0xFF938278,73,62,2,2); }
        if(higiene<25) { rect(c,0xFF64534D,84,72,3,2); rect(c,0xFF938278,66,70,2,3); }
        c.restore();
        if(efecto>=0) {
            int brillo=new int[]{0xFF6DD8FF,0xFF8BE7AB,0xFFFFD568,0xFFC19BFF}[efecto];
            for(int i=0;i<4;i++)rect(c,brillo,52+i*18,31+(ahora/120+i*11)%49,2,2);
        }
        pincel.setTypeface(android.graphics.Typeface.MONOSPACE); pincel.setTextSize(7);
        boolean saludando=AnimacionDexter.puedeSaludar(estado) && inicioSaludo>=0 && ahora-inicioSaludo<AnimacionDexter.DURACION_SALUDO;
        if(saludando) {
            rect(c,0xFF090F1E,98,25,29,12); pincel.setColor(0xFF63E6C7); c.drawText("Hola!",101,33,pincel);
        } else if("Dormido".equals(estado)) {
            pincel.setColor(0xFFB8C7E0); c.drawText("Z z",101,30-(ahora/600)%3,pincel);
        } else if("Enfermo".equals(estado)) {
            rect(c,0xFFEE91A5,105,27,4,12); rect(c,0xFFEE91A5,101,31,12,4);
        } else if("Triste".equals(estado)) {
            pincel.setColor(0xFFB8C7E0); c.drawText("...",104,33,pincel);
        }
        c.restore();
    }
    public void dibujarDecoracion(Canvas c) {
        String pared=decoracion.get(Articulo.Lugar.PARED);
        if("poster".equals(pared)) {
            rect(c,0xFF79549D,66,3,30,20); rect(c,0xFFECE4CC,68,5,26,16);
            rect(c,0xFF79549D,72,12,18,2); rect(c,0xFF79549D,80,7,2,12);
            rect(c,0xFF79549D,74,8,3,3); rect(c,0xFF79549D,86,16,3,3); rect(c,0xFFEC8E3D,79,11,4,4);
        } else if("pantalla".equals(pared)) {
            rect(c,0xFF708CB1,62,3,38,19); rect(c,0xFF081322,64,5,34,15);
            for(int i=0;i<5;i++) rect(c,0xFF63E6C7,67+i*5,16-i*2,3,2+i*2);
        } else if("poster_planetas".equals(pared)) {
            // Sol y planetas sobre fondo de espacio.
            rect(c,0xFF3A2A33,66,3,30,20); rect(c,0xFF1E2A52,68,5,26,16);
            rect(c,0xFFFFBD69,68,9,3,8); rect(c,0xFFF2CF64,68,11,4,4);
            rect(c,0xFF8A75AF,74,12,22,1);
            rect(c,0xFFE45F66,75,10,2,2); rect(c,0xFF5AABEE,79,11,3,3); rect(c,0xFF7BC87A,80,12,1,1);
            rect(c,0xFFE1B774,84,10,4,4); rect(c,0xFFF6EBDC,83,12,6,1); rect(c,0xFF78CEFF,91,11,2,2);
            rect(c,0xFFE8E6ED,72,6,1,1); rect(c,0xFFE8E6ED,88,7,1,1); rect(c,0xFFE8E6ED,78,18,1,1); rect(c,0xFFE8E6ED,92,17,1,1);
        } else if("pizarra".equals(pared)) {
            // Marco de madera, pizarrón verde y trazos de gis.
            rect(c,0xFF834847,64,3,34,20); rect(c,0xFF24473B,66,5,30,15);
            rect(c,0xFFE8E6ED,68,7,6,1); rect(c,0xFFE8E6ED,75,7,2,1); rect(c,0xFFE8E6ED,78,7,7,1);
            rect(c,0xFFE8E6ED,68,10,11,1); rect(c,0xFFE8E6ED,81,10,4,1); rect(c,0xFFE8E6ED,87,9,6,3);
            rect(c,0xFF24473B,88,10,4,1); rect(c,0xFFE8E6ED,70,14,9,1); rect(c,0xFFE8E6ED,81,13,1,3); rect(c,0xFFE8E6ED,80,14,3,1);
            rect(c,0xFFE8E6ED,85,14,7,1);
            rect(c,0xFF5D3540,66,20,30,2); rect(c,0xFFF6EBDC,70,19,3,1); rect(c,0xFFF2CF64,76,19,2,1);
        }
        String mesa=decoracion.get(Articulo.Lugar.MESA);
        if("matraces".equals(mesa)) {
            for(int i=0;i<3;i++) {
                int x=16+i*10; rect(c,0xFFBCE6EE,x+2,32-i*2,4,8); rect(c,0xFFBCE6EE,x,39-i,8,11+i);
                rect(c,i==0?0xFFA66DDF:i==1?0xFF63E6C7:0xFFFFBD69,x+1,43-i,6,6+i);
            }
        } else if("microscopio".equals(mesa)) {
            rect(c,0xFFC8D9EE,18,47,25,3); rect(c,0xFF708CB1,33,30,4,17);
            rect(c,0xFFC8D9EE,23,27,17,5); rect(c,0xFF081322,22,31,6,8);
            rect(c,0xFF63E6C7,23,38,4,3); rect(c,0xFFC8D9EE,20,43,16,3);
        } else if("lampara_lava".equals(mesa)) {
            // Vidrio morado con dos burbujas naranjas que suben y bajan.
            long t=SystemClock.uptimeMillis();
            rect(c,0xFF708CB1,26,27,8,3); rect(c,0xFF8E5FB8,26,30,8,15); rect(c,0xFFA66DDF,27,30,2,15);
            rect(c,0xFFFF9F5A,28,32+(t/300)%10,4,3); rect(c,0xFFFFBD69,29,42-(t/420)%9,3,2);
            rect(c,0xFF708CB1,25,45,10,5); rect(c,0xFF081322,24,49,12,1);
        } else if("maqueta_cohete".equals(mesa)) {
            // Cohete blanco y rojo sobre una base de madera.
            rect(c,0xFFE45F66,27,22,2,2); rect(c,0xFFE45F66,26,24,4,3);
            rect(c,0xFFC8D9EE,25,27,6,13); rect(c,0xFF5AABEE,27,30,2,2); rect(c,0xFF8A9AB2,25,36,6,1);
            rect(c,0xFFE45F66,23,35,2,6); rect(c,0xFFE45F66,31,35,2,6);
            rect(c,0xFF8E7562,27,40,2,7); rect(c,0xFF834847,19,47,18,3);
        }
        String suelo=decoracion.get(Articulo.Lugar.SUELO);
        if("robot".equals(suelo)) {
            rect(c,0xFF081322,137,92,6,5); rect(c,0xFF081322,150,92,6,5);
            rect(c,0xFF708CB1,138,80,17,13); rect(c,0xFFC8D9EE,136,69,21,12);
            rect(c,0xFF63E6C7,139,73,5,4); rect(c,0xFF63E6C7,149,73,5,4);
            rect(c,0xFFC8D9EE,133,82,4,8); rect(c,0xFFC8D9EE,156,82,3,8);
            rect(c,0xFFFFBD69,145,65,3,4); rect(c,0xFFFFBD69,144,84,5,5);
        } else if("reactor".equals(suelo)) {
            rect(c,0xFF708CB1,136,69,21,27); rect(c,0xFF081322,139,73,15,18);
            rect(c,0xFF63E6C7,144,75,5,14); rect(c,0xFF63E6C7,141,79,11,6);
            rect(c,0xFFFFBD69,136,66,21,3); rect(c,0xFFFFBD69,136,93,21,3);
        } else if("puf".equals(suelo)) {
            // Puf azul con estrellas amarillas.
            rect(c,0xFF5AABEE,138,80,18,4); rect(c,0xFF3C7DB8,136,83,22,12); rect(c,0xFF2A4F7A,136,94,22,2);
            rect(c,0xFFF2CF64,140,87,2,2); rect(c,0xFFF2CF64,151,89,2,2); rect(c,0xFFF2CF64,146,85,1,1); rect(c,0xFFE8E6ED,155,86,1,1);
        } else if("telescopio".equals(suelo)) {
            // Tubo en escalera de píxeles apuntando hacia arriba, sobre un trípode.
            rect(c,0xFF2E2531,135,77,3,3);
            rect(c,0xFF5AABEE,137,74,6,4); rect(c,0xFF5AABEE,142,71,6,4); rect(c,0xFF5AABEE,147,68,6,4);
            rect(c,0xFF3C7DB8,152,66,4,5); rect(c,0xFFC8D9EE,155,67,1,3); rect(c,0xFFFFBD69,143,72,2,2);
            rect(c,0xFF4A3B48,141,77,8,3);
            rect(c,0xFF4A3B48,139,80,2,15); rect(c,0xFF4A3B48,144,80,2,16); rect(c,0xFF4A3B48,149,80,2,15);
            rect(c,0xFF4A3B48,137,94,3,2); rect(c,0xFF4A3B48,150,94,3,2);
        }
    }
}
