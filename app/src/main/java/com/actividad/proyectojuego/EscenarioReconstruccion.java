package com.actividad.proyectojuego;

// Dibuja las zonas del laboratorio durante su reconstrucción.

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;

/** Capas de escenario en coordenadas de píxel: daños, reparaciones y objetos reales. */
public final class EscenarioReconstruccion {
    private final Paint p=new Paint();
    private void r(Canvas c,int color,float x,float y,float w,float h) { p.setColor(color); c.drawRect(x,y,x+w,y+h,p); }
    private void linea(Canvas c,int color,float... puntos) {
        p.setColor(color); p.setStrokeWidth(1);
        for(int i=0;i<puntos.length-2;i+=2) c.drawLine(puntos[i],puntos[i+1],puntos[i+2],puntos[i+3],p);
    }
    private void texto(Canvas c,String s,int x,int y,int color) { p.setColor(color); p.setTextSize(4); p.setTypeface(Typeface.MONOSPACE); c.drawText(s,x,y,p); }
    public void dibujar(Canvas c,Reconstruccion estado) {
        int z=estado.zona(), pared=estado.mejora(z,0), piso=estado.mejora(z,1);
        int[] fondos={0xFF424052,0xFF173747,0xFF32314F,0xFF153E40,0xFF392F48,0xFF233C62};
        int[] acentos={0xFFE4A66C,0xFF5BE1CD,0xFFB297ED,0xFF9DE084,0xFFE9A3BE,0xFF8CBAFF};
        int acento=acentos[z];
        r(c,pared==0?0xFF393640:fondos[z],0,0,160,76);
        for(int x=0;x<160;x+=20) {
            r(c,0xFF252635,x,0,1,76);
            if(pared>=2) r(c,acento,x+2,3,1,66);
        }
        r(c,0xFF171D2C,0,72,160,5);
        r(c,piso==0?0xFF4C4242:piso==1?0xFF635A59:piso==2?0xFF34495C:0xFF24394B,0,77,160,23);
        for(int x=0;x<160;x+=16) linea(c,0xFF202B37,x,77,x+7,100);
        for(int y=82;y<100;y+=8) r(c,0xFF202B37,0,y,160,1);
        if(pared==0) {
            linea(c,0xFF111821,9,0,12,11,7,18,15,26,12,40);
            linea(c,0xFF111821,125,0,121,12,130,21,122,33,127,43);
            r(c,0xFF28272E,25,16,25,18); r(c,0xFF28272E,30,11,14,28);
            r(c,0xFF28272E,100,22,17,14);
        } else {
            r(c,acento,9,7,31,2); r(c,acento,120,7,31,2);
            if(pared==3) { r(c,0xFFDBF6F5,8,4,144,1); r(c,acento,8,68,144,1); }
        }
        if(piso==0) {
            r(c,0xFF171D2C,18,86,19,5); r(c,0xFF171D2C,111,91,24,4);
            linea(c,0xFF171D2C,45,78,50,85,44,91,55,99);
        } else if(piso==3) { r(c,acento,0,79,160,1); r(c,acento,0,98,160,1); }
        if(z==0) dormitorio(c,estado); else laboratorio(c,estado,acento);
        poster(c,estado.mejora(z,4),acento);
        if(z>0){int almacen=estado.mejora(z,5);r(c,almacen==0?0xFF51464C:almacen==1?0xFF7B858B:almacen==2?0xFF6A8FA9:0xFF9180B4,43,52,18,22);r(c,0xFF273747,51,53,1,20);r(c,acento,48,62,2,3);if(almacen==0)linea(c,0xFF282330,45,54,50,60,47,66);}

        int montones=estado.restos(z);
        for(int n=0;n<montones;n++) {
            int x=8+n*55;
            r(c,0xFF252630,x,88,35,8); r(c,0xFF75666B,x+3,86,13,5);
            r(c,0xFFAAA0A2,x+14,83,9,8); r(c,0xFF876345,x+22,88,11,4);
            r(c,0xFF576A77,x+5,82,7,4); r(c,0xFFB39668,x+25,84,5,3);
            linea(c,0xFFAC6B53,x,94,x+11,89,x+16,94,x+30,92);
        }
    }
    private void dormitorio(Canvas c,Reconstruccion e) {
        int cama=e.mejora(0,2), librero=e.mejora(0,3);
        if(cama==0) {
            r(c,0xFF372D32,5,62,43,13); r(c,0xFF60546A,7,59,17,8);
            r(c,0xFF897789,28,68,19,7); r(c,0xFF4C3431,8,76,7,5);
            linea(c,0xFFBBBBBA,22,64,27,60,28,68,32,62,34,69);
            r(c,0xFF191F2D,34,70,8,3);
        } else {
            r(c,cama==3?0xFFB3DCE0:0xFF684E48,5,53,3,29);
            r(c,0xFF282936,8,75,39,3); r(c,0xFF684E48,42,71,3,12);
            r(c,0xFFE9DFCE,8,60,38,14); r(c,0xFFFBF0E0,10,59,10,6);
            r(c,cama==1?0xFF6480A3:cama==2?0xFF9473BA:0xFF52C8BF,21,61,25,13);
            r(c,0xFFC7C7D0,21,61,25,2);
            if(cama>=2) r(c,0xFFEDD7AC,30,65,5,5);
            if(cama==3) { r(c,0xFF77EDDF,7,78,40,2); r(c,0xFFB3DCE0,43,54,3,18); }
        }
        r(c,0xFF151C2A,114,22,37,56);
        if(librero==0) {
            r(c,0xFF624737,115,25,4,47); r(c,0xFF624737,146,37,4,40);
            r(c,0xFF82634B,118,45,19,3); r(c,0xFF82634B,128,62,18,3);
            r(c,0xFFB98654,122,36,4,9); r(c,0xFFB35D72,130,40,5,5);
            r(c,0xFF4F4546,120,69,20,8); r(c,0xFFB3A080,127,72,8,3);
            linea(c,0xFF252334,146,25,139,33,145,40);
        } else {
            r(c,librero==3?0xFF829DB3:0xFF8D6446,111,20,22,57);
            for(int fila=0;fila<3;fila++) {
                r(c,0xFF342E36,114,25+fila*15,16,11);
                for(int libro=0;libro<4;libro++) r(c,new int[]{0xFFD5A568,0xFF82AC91,0xFFB46E80,0xFF93A2C2}[libro],115+libro*4,27+fila*15,3,9);
            }
            r(c,0xFF68DFCF,136,26,2,45); r(c,0xFF68DFCF,138,26,10,2);
            r(c,0xFF254751,140,43,7,3); r(c,0xFF426774,138,70,12,4);
            if(librero>=2) r(c,0xFFE9D497,112,20,21,2);
            texto(c,"LAB",138,39,0xFF9DEFE0);
        }
    }
    private void laboratorio(Canvas c,Reconstruccion e,int acento) {
        int z=e.zona(), mesa=e.mejora(z,2), consola=e.mejora(z,3);
        r(c,0xFF151D29,7,28,44,22);
        if(consola==0) {
            r(c,0xFF4E4E5A,8,29,42,20); r(c,0xFF202331,11,32,36,14);
            linea(c,0xFFB9909A,18,32,26,37,24,42,35,45);
            r(c,0xFF3B3941,37,47,8,7);
        } else {
            r(c,consola==3?0xFFBAD9E5:0xFF60798F,8,29,42,20); r(c,0xFF0F2636,10,31,38,16);
            for(int i=0;i<5;i++) r(c,acento,13+i*6,35+(i%2)*3,4,8-(i%2)*3);
            if(consola>=2) { r(c,acento,10,26,38,1); r(c,acento,10,51,38,1); }
        }
        if(mesa==0) {
            r(c,0xFF625B61,110,60,35,4); r(c,0xFF453E48,112,64,4,11);
            r(c,0xFF625B61,137,70,16,4); r(c,0xFF363847,119,72,14,6);
            linea(c,0xFFD2BA93,122,54,128,61,120,66);
        } else {
            r(c,mesa==3?0xFFD0DFE5:0xFF6C849D,109,59,44,4);
            r(c,0xFF41556F,112,63,4,15); r(c,0xFF41556F,146,63,4,15);
            if(z==1) { r(c,0xFF24313E,119,46,23,13); r(c,acento,121,48,19,8); }
            if(z==2) { r(c,0xFFB3BCC4,125,48,12,11); r(c,acento,127,51,3,3); r(c,acento,133,51,3,3); }
            if(z==3) { r(c,0xFF93B7BB,124,43,15,16); r(c,acento,128,45,7,12); }
            if(z==4) { r(c,0xFFDA9DC5,122,48,18,11); r(c,0xFFEDD6A8,128,43,5,7); }
            if(mesa>=2) r(c,acento,110,64,42,2);
            if(mesa==3) r(c,0xFFDBEAF1,120,70,23,7);
        }
        if(e.restos(z)==0) {
            int[] posiciones={8,37,112,140};
            for(int s=0;s<4;s++) {
                int x=posiciones[s]; r(c,0xFF687E95,x,89,17,3); texto(c,""+(s+1),x+7,97,0xFFB9CFDE);
                int invento=e.inventoEn(z,s); if(invento>=0) invento(c,invento,x,69,acento);
            }
        }
    }
    private void poster(Canvas c,int nivel,int acento) {
        r(c,0xFF171D2B,65,8,28,21);
        r(c,nivel==0?0xFF857D77:0xFFE5DFC9,67,10,24,17);
        if(nivel==0) { r(c,0xFF393640,78,17,13,10); linea(c,0xFF262534,77,10,73,15,80,19); }
        else {
            r(c,acento,72,17,14,2); r(c,acento,78,12,2,12);
            r(c,0xFFDC8B52,77,16,4,4);
            if(nivel>=2) { r(c,acento,65,8,28,1); r(c,acento,65,28,28,1); }
            if(nivel==3) { r(c,0xFFF4D28C,65,8,1,21); r(c,0xFFF4D28C,92,8,1,21); }
        }
    }
    public void invento(Canvas c,int i,int x,int y,int acento) {
        final int metal=0xFFC0D6E3, oscuro=0xFF172535;
        switch(i) {
            case 0: // Robot con antena.
                r(c,metal,x+3,y+2,11,7); r(c,acento,x+5,y+4,2,2); r(c,acento,x+10,y+4,2,2);
                r(c,0xFF74899F,x+4,y+10,9,7); r(c,metal,x+4,y+17,3,3); r(c,metal,x+10,y+17,3,3); r(c,acento,x+8,y,1,2); break;
            case 1: // Traje mecánico.
                r(c,metal,x+5,y,7,6); r(c,acento,x+6,y+2,5,2); r(c,0xFF7F83AC,x+3,y+6,11,10);
                r(c,metal,x,y+7,3,9); r(c,metal,x+14,y+7,3,9); r(c,metal,x+3,y+16,4,4); r(c,metal,x+10,y+16,4,4); break;
            case 2: // Máquina del tiempo, esfera y reloj.
                r(c,0xFFB29CCC,x+2,y+2,13,15); r(c,oscuro,x+4,y+4,9,9); r(c,0xFFECE0AD,x+7,y+5,2,6); r(c,0xFFECE0AD,x+8,y+9,4,2); r(c,metal,x,y+17,17,3); break;
            case 3: // Portal.
                r(c,metal,x+1,y,15,3); r(c,metal,x+1,y,3,20); r(c,metal,x+13,y,3,20); r(c,0xFF668AC0,x+4,y+3,9,16); r(c,acento,x+7,y+4,3,14); break;
            case 4: // Computadora.
                r(c,metal,x+1,y+1,15,12); r(c,oscuro,x+3,y+3,11,8); r(c,acento,x+4,y+5,7,1); r(c,acento,x+4,y+8,4,1); r(c,metal,x+7,y+13,3,4); r(c,metal,x,y+17,17,3); break;
            case 5: // Rayo sobre soporte.
                r(c,metal,x+3,y+4,10,7); r(c,acento,x+12,y+5,5,5); r(c,0xFF9B80B2,x+5,y+11,4,6); r(c,metal,x+1,y+18,15,2); break;
        }
    }
}
