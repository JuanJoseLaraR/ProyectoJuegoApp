package com.actividad.proyectojuego;

// Dibuja la habitación y detecta los objetos que tocas.

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

/** Habitación y acercamiento en primera persona, dibujados en una cuadrícula 256 × 176. */
public final class HabitacionView extends View {
    public interface Acciones {
        void cama(); void librero(); void armario();
        default void pc() { } default void bano() { } default void comida() { }
        default void mejorar(int elemento) { }
        default void remodelar() { } default void juegos() { }
    }
    private final Paint p=new Paint();
    private final SpriteRopa sprite;
    private LaboratorioView adornos;
    private final EscenarioReconstruccion inventos=new EscenarioReconstruccion();
    private final RectF destino=new RectF();
    private final Acciones acciones;
    private Partida partida;
    private boolean frente;
    private int luz=-1;
    private long despertar=-1, abrir=-1;
    /** Lámpara de techo y de pie; se guardan para que sigan igual al volver al dormitorio. */
    private boolean luces;
    public static final int[] COLORES={0xFFE45F66,0xFF5AABEE,0xFF7BC87A,0xFFF2CF64};
    private final Runnable reloj=new Runnable() {
        @Override public void run() {
            if(isAttachedToWindow() && isShown()) { invalidate(); postDelayed(this,50); }
        }
    };
    public HabitacionView(Context c,Acciones acciones) {
        super(c); this.acciones=acciones; sprite=new SpriteRopa(c); setClickable(true); setFocusable(true);
        luces=c.getSharedPreferences("habitacion",Context.MODE_PRIVATE).getBoolean("luces",true);
    }
    /** Enciende o apaga las dos lámparas de la habitación. */
    public void alternarLuces() {
        luces=!luces; getContext().getSharedPreferences("habitacion",Context.MODE_PRIVATE).edit().putBoolean("luces",luces).apply();
        AudioJuego.efecto("seleccion"); announceForAccessibility(luces?"Lámparas encendidas":"Lámparas apagadas"); invalidate();
    }
    public void mostrar(Partida p,boolean frente) {
        partida=p; this.frente=frente;
        setContentDescription(frente?"Librero visto de frente, en primera persona. Toca para activar la secuencia.":"Dormitorio. Librero a la izquierda; cama al fondo y armario a la derecha. Toca un mueble para usarlo."); invalidate();
    }
    public void iluminar(int color) { luz=color; invalidate(); }
    public void despertar(long inicio) { despertar=inicio; invalidate(); }
    public void abrir(long inicio) { abrir=inicio; invalidate(); }
    public boolean animando() { long ahora=SystemClock.uptimeMillis(); return (despertar>=0 && ahora-despertar<3800) || (abrir>=0 && ahora-abrir<1400); }
    private void r(Canvas c,int color,float x,float y,float w,float h) { p.setColor(color); c.drawRect(x,y,x+w,y+h,p); }
    private void linea(Canvas c,int color,float... pts) { p.setColor(color); p.setStrokeWidth(1); for(int i=0;i<pts.length-2;i+=2)c.drawLine(pts[i],pts[i+1],pts[i+2],pts[i+3],p); }
    private void poligono(Canvas c,int color,float... pts) {
        Path path=new Path(); path.moveTo(pts[0],pts[1]); for(int i=2;i<pts.length;i+=2)path.lineTo(pts[i],pts[i+1]); path.close(); p.setColor(color); c.drawPath(path,p);
    }
    private void t(Canvas c,String s,float x,float y,int color,int size) { p.setColor(color); p.setTypeface(Typeface.MONOSPACE); p.setTextSize(size); c.drawText(s,x,y,p); }
    // Dibuja la escena en la pantalla.
    @Override protected void onDraw(Canvas c) {
        super.onDraw(c); c.drawColor(0xFF100F21); if(partida==null) return;
        c.save(); float escala=Math.min(getWidth()/256f,getHeight()/176f);
        c.translate((getWidth()-256*escala)/2,(getHeight()-176*escala)/2); c.scale(escala,escala); c.clipRect(0,0,256,176);
        if(frente) libreroFrontal(c); else habitacion(c); c.restore();
    }
    private void habitacion(Canvas c) {
        Reconstruccion estado=partida.reconstruccion; int tema=partida.vestuario.tema();
        int pared=estado.mejora(0,0), piso=estado.mejora(0,1), cama=estado.mejora(0,2);
        int[] paredes={0xFFD0AF55,0xFF6A94A8,0xFF9280B7}, laterales={0xFF927C40,0xFF435F80,0xFF605075};
        r(c,pared==0?0xFF75634B:paredes[tema],0,0,256,120);
        poligono(c,pared==0?0xFF514A43:laterales[tema],0,0,62,22,62,112,0,158);
        poligono(c,pared==0?0xFF4C4340:laterales[tema],223,18,256,0,256,159,223,112);
        poligono(c,piso==0?0xFF59443B:tema==0?0xFF85513A:tema==1?0xFF324E68:0xFF534264,0,158,62,112,223,112,256,159,256,176,0,176);
        for(int x=0;x<260;x+=24) linea(c,0xFF44383A,128+(x-128)/2f,112,x,176);
        for(int y=128;y<176;y+=16) linea(c,0xFF44383A,0,y,256,y);
        r(c,0xFF2A202A,63,109,159,3);
        // Ventana y luz rectangular, como la habitación de referencia.
        int momento=MomentoDia.momento(java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY),partida.dormido(System.currentTimeMillis()));
        r(c,0xFF64475D,194,24,26,39); cielo(c,momento);
        r(c,0xFFE3C48A,205,27,2,32); r(c,0xFFE3C48A,197,43,20,2); r(c,0xFF71518D,192,21,30,8);
        // Luz que entra por la ventana: sol de día, naranja al atardecer y luna tenue de noche.
        if(pared>0) poligono(c,momento==MomentoDia.DIA?0x55F9DB74:momento==MomentoDia.ATARDECER?0x44FF9F5A:0x1FA9C4FF,197,48,219,42,180,119,124,119);
        // Librero lateral y puerta secreta oculta.
        int calidad=estado.mejora(0,3);
        r(c,0xFF362233,8,15,51,133); r(c,calidad>=2?0xFF68445D:0xFF532C36,10,17,47,127);
        for(int f=0;f<5;f++) {
            r(c,0xFF261E2B,13,22+f*24,41,19);
            for(int b=0;b<6;b++) if(calidad>0 || (b+f)%3!=0) {
                int col=new int[]{0xFFB4C65F,0xFFDDC36B,0xFF83964B,0xFFDBA598,0xFFA76E4D,0xFF809E78}[(b+f)%6];
                r(c,col,15+b*6,24+f*24,5,16); r(c,0x66352D2A,15+b*6,35+f*24,5,1);
            }
            r(c,0xFF834847,10,42+f*24,47,3);
        }
        if(calidad==0) { linea(c,0xFF171820,21,17,29,42,20,62,32,88,21,119); r(c,0xFF2B2528,30,122,24,18); }
        if(calidad==3) { r(c,0xFFD6BF73,8,15,2,132); r(c,0xFFD6BF73,57,15,2,132); }
        // Póster de científico y átomo.
        int poster=estado.mejora(0,4);
        r(c,poster==0?0xFF807E78:0xFF69A6C7,98,29,34,38);
        r(c,0xFFD9D5CC,105,35,20,12); r(c,0xFFE1D5C5,108,43,14,13); r(c,0xFFBA8298,114,44,4,12);
        r(c,0xFF343545,111,45,2,2); r(c,0xFF343545,120,45,2,2);
        if(poster==0) { poligono(c,0xFF75634B,113,43,132,52,132,67,121,67); }
        else t(c,"EINSTEIN",100,64,0xFF253C54,5);
        r(c,0xFFD9D1BA,68,36,22,24); linea(c,0xFF4F526D,72,42,86,54,79,39,74,55,86,44,72,42); r(c,0xFF8A75AF,77,46,4,4);
        // Mesita y lámpara.
        r(c,0xFF5D3540,72,87,20,24); r(c,0xFF875065,70,84,24,4); r(c,0xFFB596B7,80,73,3,11); r(c,0xFF924F92,75,68,13,7);
        // PC sobre la mesita: monitor, teclado y aplicación de compras.
        r(c,0xFF292E47,66,65,31,23); r(c,0xFF62DCC9,69,68,25,16);
        r(c,0xFF1C5360,71,70,21,3); r(c,0xFFF3D67D,73,76,6,5); r(c,0xFFC896DD,84,76,6,5);
        r(c,0xFFA2AFC2,78,88,8,3); r(c,0xFFA2AFC2,67,92,29,4);
        t(c,"PC",77,106,0xFFFFEEC9,6);
        long tiempo=despertar<0?Long.MAX_VALUE:SystemClock.uptimeMillis()-despertar;
        float elevacion=tiempo<700?(float)tiempo/700*8:tiempo<1500?8*(1-(tiempo-700)/800f):0;
        float giro=tiempo>=700 && tiempo<1500?-65*(float)Math.sin((tiempo-700)/800f*Math.PI):0;
        // Base hidráulica, cabecero, colchón y cobija.
        r(c,0xFF5D3434,141,62,47,10); r(c,0xFF5D3434,143,67,4,40); r(c,0xFF5D3434,185,67,4,40);
        r(c,0xFF6E8799,158,112-elevacion,6,17+elevacion); r(c,0xFF6E8799,182,112-elevacion,6,17+elevacion);
        c.save(); c.translate(0,-elevacion); c.rotate(giro,187,111);
        r(c,cama==0?0xFF78696C:0xFFEADCC5,133,88,62,25);
        r(c,cama==0?0xFF8A7E7A:0xFFF6EBDC,136,87,17,10);
        r(c,cama==0?0xFF625968:cama==1?0xFF617CB4:cama==2?0xFF8C6DAB:0xFF50ABAE,154,89,41,23);
        r(c,0xFF5E3D3F,132,112,65,4);
        if(cama==0) { linea(c,0xFF362F39,163,90,157,99,174,104,166,112); r(c,0xFFB7AAA0,176,107,8,3); }
        c.restore();
        // Armario, separado del librero y accesible aunque queden daños cosméticos.
        r(c,0xFF342735,223,67,31,90); r(c,new int[]{0xFF504344,0xFF714B46,0xFF486E89,0xFF776098}[estado.mejora(0,5)],225,70,27,83); r(c,0xFF402C36,238,70,2,83);
        r(c,0xFFDAB76E,234,109,2,5); r(c,0xFFDAB76E,242,109,2,5);
        if(pared==0) { linea(c,0xFF302A31,239,74,231,82,236,88); linea(c,0xFF302A31,89,0,85,17,92,25,86,35); r(c,0xFF514A43,153,27,20,15); }
        if(piso==0) { r(c,0xFF29272E,60,150,24,5); linea(c,0xFF272531,200,130,193,143,208,152,199,174); }
        if(piso>0) { r(c,0xFF5C2949,87,143,79,22); r(c,0xFF993D5C,92,146,69,16); }
        boolean dormido=partida.dormido(System.currentTimeMillis());
        if(estado.restos(0)==0) decoracionExtra(c,dormido);
        for(int n=0;n<estado.restos(0);n++) { int x=16+n*81; r(c,0xFF2D2930,x,159,42,9); r(c,0xFF8F7D70,x+4,153,13,10); r(c,0xFF6F7781,x+20,155,10,8); r(c,0xFFB49C73,x+29,161,11,5); }
        // Objetos de acceso directo; permanecen utilizables durante la reconstrucción.
        r(c,0xFF282B3B,65,153,31,16);r(c,0xFFBC665D,67,155,27,12);
        r(c,0xFFC8C9D4,75,150,12,4);t(c,"OBRAS",67,174,0xFFFFEEC9,5);
        r(c,0xFF26324E,177,147,33,17);r(c,0xFF9277C5,179,149,29,12);
        r(c,0xFFD3DCEB,183,152,3,7);r(c,0xFFD3DCEB,181,154,7,3);r(c,0xFF6CDBBF,201,152,3,3);
        t(c,"JUEGOS",178,174,0xFFFFEEC9,5);
        boolean duerme=partida.dormido(System.currentTimeMillis());
        if(tiempo<1500) {
            float a=Math.max(0,(tiempo-700)/800f); float x=150-30*a,y=77-55*(float)Math.sin(Math.PI*a);
            destino.set(x,y,x+44,y+44); sprite.dibujar(c,tiempo<700?1:2,destino);
        } else if(tiempo<3800) {
            destino.set(103,85,155,137); sprite.dibujar(c,tiempo<2800?3:partida.vestuario.cuadro(false),destino);
            float bajada=tiempo<2100?(tiempo-1500)/600f:tiempo<2900?1:1-(tiempo-2900)/900f;
            float y=-80+164*Math.max(0,bajada);
            r(c,0xFF859AAE,102,y,55,66); r(c,0xFF344B67,105,y+3,49,60);
            r(c,0xFF64DCC9,102,y+62,55,4); r(c,0xFFE9C46C,111,y+8,4,4); r(c,0xFFB9CDD8,126,-10,5,y+10);
            if(tiempo>2100 && tiempo<2800) t(c,"CAMBIANDO",107,y+35,0xFF63E6C7,5);
        } else if(duerme) {
            c.save(); c.rotate(-90,164,97); destino.set(143,76,185,118); sprite.dibujar(c,1,destino); c.restore();
            t(c,"Z z",168,76-(SystemClock.uptimeMillis()/700)%3,0xFFE8E6ED,8);
            r(c,0x660D1327,0,0,256,176);
            if(estado.restos(0)==0) estrellasNocturnas(c);
        } else {
            c.save();if(partida.quimica.efecto(System.currentTimeMillis())==3){c.translate(129,137);c.scale(0.58f,0.58f);c.translate(-129,-137);}
            destino.set(103,85+(SystemClock.uptimeMillis()/750)%2,155,137); sprite.dibujarEstado(c,destino,partida,System.currentTimeMillis());c.restore();
        }
        if(estado.restos(0)==0){if(adornos==null)adornos=new LaboratorioView(getContext());adornos.decorar(partida.inventario);c.save();c.translate(48,16);c.scale(.95f,.95f);adornos.dibujarDecoracion(c);c.restore();}
        if(estado.restos(0)==0)for(int i=0;i<4;i++){int objeto=estado.inventoEn(0,i);if(objeto>=0)inventos.invento(c,objeto,67+i*37,135,0xFF79D9C1);}
        // De noche, con Dexter despierto y las lámparas apagadas, la habitación queda a oscuras.
        if(momento==MomentoDia.NOCHE && !duerme && !luces && estado.restos(0)==0) { r(c,0x550D1327,0,0,256,176); estrellasNocturnas(c); }
        t(c,"LIBRERO",15,151,0xFFF1DFC0,5); t(c,"CAMA",154,127,0xFFF1DFC0,5); t(c,"ARMARIO",221,165,0xFFF1DFC0,5);
    }
    /** Decoración del dormitorio: lámparas, banderines, pósteres, reloj, planta, globo y tabla periódica. */
    private void decoracionExtra(Canvas c,boolean dormido) {
        boolean encendidas=luces&&!dormido;
        decoracionComprada(c);
        // Banderines de colores colgados en la pared del fondo.
        linea(c,0xFF5B4A3A,64,6,82,10,100,11,118,10,140,6);
        int[] banderas={0xFFE45F66,0xFFF2CF64,0xFF5AABEE,0xFF7BC87A,0xFFC896DD,0xFFFF9F5A};
        int[] alturas={8,9,10,11,10,8};
        for(int i=0;i<6;i++) { int bx=67+i*12, by=alturas[i]; poligono(c,banderas[i],bx,by,bx+8,by,bx+4,by+8); }
        // Lámpara de techo con su cono de luz.
        r(c,0xFF3E3445,159,0,2,7);
        poligono(c,0xFF5AABEE,151,7,169,7,174,14,146,14); r(c,0xFF3C7DB8,146,13,28,2);
        r(c,encendidas?0xFFFFF3B0:0xFF8D8A80,156,15,8,3);
        if(encendidas) { poligono(c,0x26FFF1B8,146,15,174,15,204,110,116,110); r(c,0x55FFF6C8,154,14,12,5); }
        // Póster del cohete sobre la cama, a un lado de los adornos comprados para la pared.
        c.save(); c.translate(4,0);
        r(c,0xFF3A2A33,137,22,22,33); r(c,0xFF1E2A52,139,24,18,29);
        for(int i=0;i<5;i++) r(c,0xFFE8E6ED,141+(i*7)%15,26+(i*5)%22,1,1);
        r(c,0xFFE5E4EC,146,30,4,13); r(c,0xFFE5E4EC,147,28,2,2); r(c,0xFF5AABEE,147,33,2,2);
        r(c,0xFFE45F66,144,39,2,5); r(c,0xFFE45F66,150,39,2,5);
        r(c,0xFFFFBD69,147,43,2,3+(int)((SystemClock.uptimeMillis()/200)%2)); r(c,0xFFF2CF64,141,49,6,3);
        t(c,"LUNA",141,58,0xFFFFEEC9,4);
        c.restore();
        // Reloj de pared con la hora real del teléfono.
        r(c,0xFF3A2A33,171,28,14,14); r(c,0xFF3A2A33,169,30,18,10); r(c,0xFFF6EBDC,172,30,12,10); r(c,0xFFF6EBDC,171,31,14,8);
        java.util.Calendar hora=java.util.Calendar.getInstance();
        double minutos=hora.get(java.util.Calendar.MINUTE)/60.0*Math.PI*2, horas=(hora.get(java.util.Calendar.HOUR)+hora.get(java.util.Calendar.MINUTE)/60.0)/12*Math.PI*2;
        linea(c,0xFF302439,178,35,178+(float)Math.sin(horas)*3,35-(float)Math.cos(horas)*3);
        linea(c,0xFFE45F66,178,35,178+(float)Math.sin(minutos)*5,35-(float)Math.cos(minutos)*4.5f);
        r(c,0xFF302439,177,34,2,2);
        // Tabla periódica en la pared lateral derecha, siguiendo la perspectiva.
        poligono(c,0xFF3A2A33,226,22,253,9,253,41,226,54);
        poligono(c,0xFFF0E8D6,228,23,251,12,251,39,228,51);
        int[] celdas={0xFFE45F66,0xFF5AABEE,0xFF7BC87A,0xFFF2CF64,0xFFC896DD};
        for(int fila=0;fila<3;fila++) for(int col=0;col<4;col++) {
            if(fila==0&&(col==1||col==2)) continue;
            // Coordenadas enteras para que cada celda caiga en la cuadrícula de píxeles.
            int x0=230+col*5, x1=x0+4, y0=26+fila*7;
            int d0=-Math.round((x0-228)*0.48f), d1=-Math.round((x1-228)*0.48f);
            poligono(c,celdas[(fila*4+col)%5],x0,y0+d0,x1,y0+d1,x1,y0+5+d1,x0,y0+5+d0);
        }
        // Lámpara de pie entre la cama y el armario.
        if(encendidas) { poligono(c,0x22FFE7A0,201,77,217,77,226,126,192,126); r(c,0x44FFE7A0,198,64,22,15); }
        poligono(c,encendidas?0xFFF7D774:0xFFB59A55,202,66,216,66,219,77,199,77);
        r(c,0xFF8E6F35,199,76,20,2);
        r(c,0xFF4A3B48,208,78,2,46); r(c,0xFF4A3B48,203,124,12,3); r(c,0xFF2E2531,204,127,10,1);
        // Planta y globo terráqueo sobre el librero.
        r(c,0xFFA76E4D,45,9,10,6); r(c,0xFF7E4D35,45,9,10,2);
        r(c,0xFF5FA65A,49,1,2,8); r(c,0xFF7BC87A,44,3,5,3); r(c,0xFF7BC87A,51,2,5,3); r(c,0xFF4F8D4C,46,6,4,2); r(c,0xFF4F8D4C,51,5,4,2);
        r(c,0xFF6B5547,19,13,8,2); r(c,0xFF8E7562,22,11,2,2);
        r(c,0xFF4E8FD6,19,3,8,8); r(c,0xFF4E8FD6,18,4,10,6); r(c,0xFF7BC87A,20,4,3,3); r(c,0xFF7BC87A,24,7,3,2);
        r(c,0xFFD6BF73,17,2,1,10);
    }
    /** Cielo de la ventana: día, atardecer o noche con luna, estrellas y ciudad. */
    private void cielo(Canvas c,int momento) {
        if(momento==MomentoDia.DIA) { r(c,0xFFB9BCE7,197,27,20,32); return; }
        if(momento==MomentoDia.ATARDECER) {
            r(c,0xFF8A75AF,197,27,20,8); r(c,0xFFE98A6B,197,35,20,10); r(c,0xFFFF9F5A,197,45,20,8); r(c,0xFFF2CF64,197,53,20,6);
            r(c,0xFFFFE08A,209,50,6,4); r(c,0xFF5C3A4E,197,56,20,3); return;
        }
        r(c,0xFF1B2452,197,27,20,32); r(c,0xFF232D63,197,45,20,14);
        r(c,0xFFF6EED0,210,30,5,5); r(c,0xFF1B2452,212,30,3,4);
        long fase=SystemClock.uptimeMillis()/500;
        int[][] estrellas={{199,30},{203,37},{208,33},{214,40},{199,47},{215,48}};
        for(int i=0;i<estrellas.length;i++) r(c,(fase+i)%3==0?0xFFFFFFE0:0xFF9FA8D6,estrellas[i][0],estrellas[i][1],1,1);
        r(c,0xFF101631,197,54,20,5); r(c,0xFF101631,199,50,4,4); r(c,0xFF101631,208,52,5,2); r(c,0xFF101631,214,51,3,3);
        r(c,0xFFF2CF64,200,52,1,1); r(c,0xFFF2CF64,210,55,1,1); r(c,0xFFF2CF64,204,56,1,1); r(c,0xFFF2CF64,215,53,1,1);
    }
    /** Objetos comprados para el techo, la repisa y la alfombra del dormitorio. */
    private void decoracionComprada(Canvas c) {
        java.util.Map<Articulo.Lugar,String> puestos=partida.inventario.decoraciones();
        long tiempo=SystemClock.uptimeMillis();
        String alfombra=puestos.get(Articulo.Lugar.ALFOMBRA);
        if("alfombra_atomo".equals(alfombra)) {
            r(c,0xFF2A4F7A,87,143,79,22); r(c,0xFF3C7DB8,90,145,73,18); r(c,0xFF5AABEE,90,145,73,1);
            r(c,0xFFE8E6ED,110,149,36,1); r(c,0xFFE8E6ED,110,155,36,1); r(c,0xFFE8E6ED,108,150,2,5); r(c,0xFFE8E6ED,146,150,2,5);
            r(c,0xFFE8E6ED,124,145,1,14); r(c,0xFFE8E6ED,131,145,1,14);
            r(c,0xFFF2CF64,125,150,6,5); r(c,0xFFE45F66,115,148,3,3); r(c,0xFFE45F66,139,154,3,3); r(c,0xFFE45F66,126,144,3,2);
        } else if("alfombra_galaxia".equals(alfombra)) {
            r(c,0xFF141A3A,87,143,79,22); r(c,0xFF1E2A52,90,145,73,18);
            r(c,0xFF8E5FB8,112,150,32,5); r(c,0xFFC896DD,120,148,16,9); r(c,0xFFF6EBDC,125,150,6,5);
            r(c,0xFF8E5FB8,106,153,8,2); r(c,0xFF8E5FB8,142,148,8,2);
            r(c,0xFFF7EE8A,100,148,1,1); r(c,0xFFF7EE8A,104,157,1,1); r(c,0xFFF7EE8A,151,146,1,1); r(c,0xFFF7EE8A,155,156,1,1); r(c,0xFFF7EE8A,117,145,1,1);
            for(int y=145;y<163;y+=3) { r(c,0xFFE1B774,86,y,2,1); r(c,0xFFE1B774,165,y,2,1); }
        }
        String repisa=puestos.get(Articulo.Lugar.REPISA);
        if(repisa!=null) { r(c,0xFF834847,100,80,30,2); r(c,0xFF5D3540,103,82,2,3); r(c,0xFF5D3540,125,82,2,3); }
        if("hormiguero".equals(repisa)) {
            r(c,0xFF7BC87A,106,65,18,2); r(c,0xFF5D3540,106,67,18,13); r(c,0xFFC9A46A,107,68,16,11); r(c,0xFFDCE9EE,107,68,16,2);
            r(c,0xFF8E6A3E,109,72,10,1); r(c,0xFF8E6A3E,118,72,1,4); r(c,0xFF8E6A3E,110,75,9,1); r(c,0xFF8E6A3E,110,75,1,3);
            for(int i=0;i<3;i++) { int paso=(int)((tiempo/260+i*4)%10); r(c,0xFF302439,i==1?118:109+paso,i==1?72+paso%4:i==0?72:75,1,1); }
        } else if("trofeo".equals(repisa)) {
            r(c,0xFFF2CF64,110,68,9,6); r(c,0xFFF2CF64,111,74,7,1); r(c,0xFFFFF6C8,111,69,1,3);
            r(c,0xFFF2CF64,108,69,2,1); r(c,0xFFF2CF64,107,69,1,3); r(c,0xFFF2CF64,119,69,2,1); r(c,0xFFF2CF64,121,69,1,3);
            r(c,0xFFD9A93E,113,75,3,2); r(c,0xFF5D3540,110,77,9,3); r(c,0xFFF2CF64,113,78,3,1);
        }
        String techo=puestos.get(Articulo.Lugar.TECHO);
        int vaiven=(int)((tiempo/700)%2);
        if("movil_planetas".equals(techo)) {
            r(c,0xFF3E3445,200,0,1,4); r(c,0xFF8E7562,186,4,30,1);
            r(c,0xFF3E3445,188,5,1,6); r(c,0xFF3E3445,200,5,1,8); r(c,0xFF3E3445,213,5,1,5);
            r(c,0xFFE45F66,186+vaiven,11,4,4); r(c,0xFFF2CF64,198-vaiven,13,5,5); r(c,0xFFE1B774,196-vaiven,15,9,1);
            r(c,0xFF5AABEE,211+vaiven,10,4,4); r(c,0xFF7BC87A,212+vaiven,11,1,1);
        } else if("avion_colgante".equals(techo)) {
            r(c,0xFF3E3445,201,0,1,8);
            r(c,0xFFE45F66,192,6+vaiven,2,3); r(c,0xFFE45F66,198,7+vaiven,8,2); r(c,0xFFE5E4EC,192,9+vaiven,20,3);
            r(c,0xFF5AABEE,203,9+vaiven,2,1); r(c,0xFFE45F66,212,9+vaiven,2,3); r(c,0xFFE45F66,198,12+vaiven,7,1);
            r(c,0xFF3E3445,214,(tiempo/120)%2==0?7+vaiven:9+vaiven,1,(tiempo/120)%2==0?7:3);
        }
    }
    /** Estrellas pegadas en la pared que sólo se ven con la luz apagada. */
    private void estrellasNocturnas(Canvas c) {
        float[][] puntos={{70,24},{94,16},{94,32},{150,18},{188,14},{240,62},{191,72}};
        long fase=SystemClock.uptimeMillis()/400;
        for(int i=0;i<puntos.length;i++) {
            int color=(fase+i)%4==0?0xFFFFFFE0:0xCCF7EE8A; float x=puntos[i][0],y=puntos[i][1];
            r(c,color,x,y-1,1,3); r(c,color,x-1,y,3,1);
        }
    }
    private void libreroFrontal(Canvas c) {
        r(c,0xFFAE934F,0,0,256,176); r(c,0xFF563842,17,9,222,157); r(c,0xFF241F2D,23,15,210,145);
        long tiempo=abrir<0?0:SystemClock.uptimeMillis()-abrir;
        if(abrir>=0) {
            r(c,0xFF7993A6,23,15,210,145); r(c,0xFF182D40,25,17,206,141);
            int separacion=(int)Math.min(104,tiempo/10);
            r(c,0xFFA8BBC6,25-separacion,17,103,141); r(c,0xFF889EAE,128+separacion,17,103,141);
            r(c,0xFF62DCC9,124-separacion,17,3,141); r(c,0xFF62DCC9,128+separacion,17,3,141);
            t(c,"ACCESO CONCEDIDO",66,172,0xFF112C32,7); return;
        }
        for(int f=0;f<4;f++) {
            for(int b=0;b<17;b++) {
                int color=new int[]{0xFFA9BA5A,0xFFDED373,0xFFD1A294,0xFF91AB67,0xFFB47551}[(b+f)%5];
                r(c,color,28+b*12,20+f*34,10,27); r(c,0x66412F34,28+b*12,38+f*34,10,2);
            }
            r(c,0xFF79464D,22,48+f*34,212,5);
        }
        for(int i=0;i<4;i++) {
            int x=40+i*47;
            if(luz==i) r(c,0xFFFFF7DC,x-3,119,29,37);
            r(c,COLORES[i],x,122,23,30); t(c,""+(i+1),x+8,141,0xFF162033,9);
        }
        t(c,"TOCA EL LIBRERO",79,172,0xFF241F2D,6);
    }
    private final android.view.GestureDetector gestos=new android.view.GestureDetector(getContext(),new android.view.GestureDetector.SimpleOnGestureListener(){
        @Override public boolean onDown(MotionEvent e){return true;}
        private float[] punto(MotionEvent e){float f=Math.min(getWidth()/256f,getHeight()/176f);return new float[]{(e.getX()-(getWidth()-256*f)/2)/f,(e.getY()-(getHeight()-176*f)/2)/f};}
        @Override public void onLongPress(MotionEvent e){if(animando()||frente)return;float[] q=punto(e);float x=q[0],y=q[1];if(x<0||x>256||y<0||y>176)return;
            int objeto=x>217&&y>60?5:x<64&&y>10&&y<155?3:x>=129&&x<=200&&y>=58&&y<135?2:x>=98&&x<=132&&y>=29&&y<=67?4:y>=120?1:0;
            performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);acciones.mejorar(objeto);
        }
        @Override public boolean onSingleTapUp(MotionEvent e){if(animando())return true;float[] q=punto(e);float x=q[0],y=q[1];if(x<0||x>256||y<0||y>176)return false;performClick();
            if(!frente&&partida!=null&&partida.reconstruccion.restos(0)==0&&((x>=144&&x<=176&&y<=17)||(x>=199&&x<=219&&y>=64&&y<=128))){alternarLuces();return true;}
            if(frente)acciones.librero();else if(x>=64&&x<=102&&y>=64&&y<=112)acciones.pc();else if(x>=60&&x<=100&&y>=145)acciones.remodelar();else if(x>=169&&x<=216&&y>=138)acciones.juegos();else if(x<64&&y>10&&y<155)acciones.librero();else if(x>217&&y>60)acciones.armario();else if(x>=129&&x<=200&&y>=58&&y<135)acciones.cama();return true;
        }
    });
    // Detecta dónde toca el jugador.
    @Override public boolean onTouchEvent(MotionEvent e){return gestos.onTouchEvent(e);}
    @Override public boolean performClick() { super.performClick(); return true; }
    private void animar() { removeCallbacks(reloj); if(isAttachedToWindow() && isShown()) post(reloj); }
    @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); animar(); }
    @Override protected void onDetachedFromWindow() { removeCallbacks(reloj); super.onDetachedFromWindow(); }
    @Override public void onVisibilityAggregated(boolean v) { super.onVisibilityAggregated(v); if(reloj!=null) { if(v)animar(); else removeCallbacks(reloj); } }
}
