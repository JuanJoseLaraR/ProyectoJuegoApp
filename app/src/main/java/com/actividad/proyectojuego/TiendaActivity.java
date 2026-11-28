package com.actividad.proyectojuego;

// Muestra los productos, categorías y compras de la tienda.

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class TiendaActivity extends InterfazActivity {
    private RepositorioPartida repositorio;
    private Partida partida;
    private LinearLayout panel;
    private ScrollView scroll;
    private String seccion="tienda", categoria="TODOS", mensaje="";
    private boolean error;
    private int dp(int n) { return Math.round(n*getResources().getDisplayMetrics().density); }
    // Prepara la pantalla o los recursos al abrirse.
    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved); EdgeToEdge.enable(this);
        long usuario=getSharedPreferences("sesion",MODE_PRIVATE).getLong("usuario",0);
        repositorio=new RepositorioPartida(this,usuario);
        if(!repositorio.usuarioExiste(usuario) || !repositorio.existePartida()) {
            startActivity(new Intent(this,InicioActivity.class)); finish(); return;
        }
        if(saved!=null) {
            seccion=saved.getString("seccion","tienda"); categoria=saved.getString("categoria","TODOS");
            mensaje=saved.getString("mensaje",""); error=saved.getBoolean("error");
        } else {
            String inicial=getIntent().getStringExtra("seccion"), filtro=getIntent().getStringExtra("categoria");
            if(inicial!=null) seccion=inicial; if(filtro!=null) categoria=filtro;
        }
        getOnBackPressedDispatcher().addCallback(this,new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { volver(); }
        });
        dibujar();
    }
    private TextView texto(LinearLayout padre,String s,int tamano,int color) {
        TextView t=new TextView(this); t.setText(s); t.setTextSize(tamano); t.setTextColor(color);
        t.setPadding(0,dp(6),0,dp(6)); padre.addView(t); return t;
    }
    private Button boton(LinearLayout padre,String s,Runnable accion) {
        Button b=new Button(this); b.setText(s); b.setTextSize(13); b.setAllCaps(false); b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(ColorStateList.valueOf(0xFF304163)); padre.addView(b,new LinearLayout.LayoutParams(-1,-2));
        b.setOnClickListener(v->accion.run()); return b;
    }
    private void opcion(LinearLayout fila,String nombre,boolean seleccionada,Runnable accion) {
        Button b=new Button(this); b.setText(nombre); b.setTextSize(12); b.setAllCaps(false); b.setTextColor(Color.WHITE);
        b.setSelected(seleccionada); b.setBackgroundTintList(ColorStateList.valueOf(seleccionada?0xFF237C68:0xFF304163));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1); lp.setMargins(dp(2),0,dp(2),0); fila.addView(b,lp); b.setOnClickListener(v->accion.run());
    }
    private LinearLayout tarjeta() {
        LinearLayout c=new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(12),dp(10),dp(12),dp(10));
        GradientDrawable fondo=new GradientDrawable(); fondo.setColor(0xFF1C2841); fondo.setCornerRadius(dp(10)); c.setBackground(fondo);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.setMargins(0,dp(8),0,dp(8)); panel.addView(c,lp); return c;
    }
    private void cambiar(String nueva) { seccion=nueva; categoria="TODOS"; mensaje=""; dibujar(); }
    private void dibujar() {
        partida=repositorio.cargar();
        scroll=new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(0xFF090F1E);
        panel=new LinearLayout(this); panel.setOrientation(LinearLayout.VERTICAL); panel.setPadding(dp(16),dp(16),dp(16),dp(24));
        scroll.addView(panel); setContentView(scroll);
        ViewCompat.setOnApplyWindowInsetsListener(scroll,(v,i)->{ Insets b=i.getInsets(WindowInsetsCompat.Type.systemBars()); v.setPadding(b.left,b.top,b.right,b.bottom); return i; });
        texto(panel,"RETROPET / SUMINISTROS",13,0xFF63E6C7);
        TextView titulo=texto(panel,seccion.equals("tienda")?"Tienda del laboratorio":seccion.equals("inventario")?"Tu inventario":"Decora el laboratorio",24,Color.WHITE);
        titulo.setTypeface(null,Typeface.BOLD);
        if(seccion.equals("ropa")) titulo.setText("Ropa para Dexter");
        texto(panel,partida.monedas+" monedas · Nivel "+partida.nivel()+" · "+partida.experiencia+" XP",16,0xFFFFD174);
        LinearLayout tabs=new LinearLayout(this); panel.addView(tabs);
        opcion(tabs,"Tienda",seccion.equals("tienda"),()->cambiar("tienda"));
        opcion(tabs,"Inventario",seccion.equals("inventario"),()->cambiar("inventario"));
        opcion(tabs,"Decorar",seccion.equals("decorar"),()->cambiar("decorar"));
        opcion(tabs,"Ropa",seccion.equals("ropa"),()->cambiar("ropa"));
        if(!mensaje.isEmpty()) {
            TextView aviso=texto(panel,mensaje,15,error?0xFFFFBD69:0xFF63E6C7);
            aviso.setAccessibilityLiveRegion(android.view.View.ACCESSIBILITY_LIVE_REGION_POLITE);
        }
        if(seccion.equals("inventario"))boton(panel,"Mis inventos construidos · Colocar y usar",()->startActivity(new Intent(this,CatalogoInventosActivity.class)));
        if(seccion.equals("ropa")) ropa(); else if(seccion.equals("decorar")) decoracion(); else listado();
        boton(panel,"Volver al laboratorio",this::volver);
    }
    private void listado() {
        boolean comprando=seccion.equals("tienda");
        texto(panel,comprando ? "Compra consumibles y decoraciones. Las compras se guardan en tu cuenta." : "Los consumibles gastan una unidad. Las decoraciones se pueden equipar y retirar sin perderlas.",14,0xFFB8C7E0);
        if(!comprando) {
            Necesidades n=partida.personaje.necesidades;
            texto(panel,"Alimentación "+(int)n.alimentacion+" · Energía "+(int)n.energia+"\nHigiene "+(int)n.higiene+" · Salud "+(int)n.salud,14,0xFFB8C7E0);
        }
        LinearLayout filtros=new LinearLayout(this); panel.addView(filtros);
        String[] nombres={"Todo","Comida","Cuidados","Deco"}, tipos={"TODOS","ALIMENTO","CUIDADO","DECORACION"};
        for(int i=0;i<nombres.length;i++) { final String filtro=tipos[i]; opcion(filtros,nombres[i],categoria.equals(filtro),()->{ categoria=filtro; mensaje=""; dibujar(); }); }
        int visibles=0;
        for(Articulo a:Tienda.catalogo()) {
            if(!categoria.equals("TODOS") && !categoria.equals(a.tipo.name())) continue;
            int cantidad=partida.inventario.cantidad(a.id);
            if(!comprando && cantidad==0) continue;
            visibles++; LinearLayout card=tarjeta();
            texto(card,a.nombre,19,Color.WHITE); texto(card,a.descripcion,14,0xFFB8C7E0);
            texto(card,(a.decoracion()?"Espacio: "+a.lugar.nombre:"Consumible")+" · Tienes: "+cantidad,13,0xFFB8C7E0);
            if(comprando) {
                texto(card,a.precio+" monedas · Nivel "+a.nivel,15,0xFFFFD174);
                String etiqueta="Comprar · "+a.precio+" monedas"; boolean permitido=true;
                if(a.nivel>partida.nivel()) { etiqueta="Se desbloquea en nivel "+a.nivel; permitido=false; }
                else if(a.decoracion() && cantidad>0) { etiqueta="Ya adquirido"; permitido=false; }
                else if(cantidad>=99) { etiqueta="Inventario lleno (99)"; permitido=false; }
                else if(partida.monedas<a.precio) { etiqueta="Faltan "+(a.precio-partida.monedas)+" monedas"; permitido=false; }
                Button b=boton(card,etiqueta,()->operar(RepositorioPartida.Operacion.COMPRAR,a.id)); b.setEnabled(permitido);
            } else if(a.decoracion() && !a.lugar.cabeEn(partida.inventario.zona())) {
                texto(card,"Se coloca desde el dormitorio.",14,0xFFFFBD69);
            } else if(a.decoracion()) {
                boolean equipado=a.id.equals(partida.inventario.equipado(a.lugar));
                boton(card,equipado?"Retirar de "+a.lugar.nombre:"Equipar en "+a.lugar.nombre,()->operar(equipado?RepositorioPartida.Operacion.RETIRAR:RepositorioPartida.Operacion.EQUIPAR,equipado?a.lugar.name():a.id));
            } else if(a.tipo!=Articulo.Tipo.INGREDIENTE) boton(card,"Usar una unidad",()->operar(RepositorioPartida.Operacion.USAR,a.id));
        }
        if(visibles==0) { texto(panel,"No tienes artículos en esta categoría.",17,Color.WHITE); boton(panel,"Ir a comprar",()->cambiar("tienda")); }
    }
    private void ropa() {
        texto(panel,"La bata y la pijama de rayas ya están en tu armario. Compra otros atuendos y cámbiate en el dormitorio. Son cosméticos.",14,0xFFB8C7E0);
        for(int i=0;i<Vestuario.NOMBRES.length;i++) {
            final int prenda=i; LinearLayout card=tarjeta(); texto(card,Vestuario.NOMBRES[i],19,Color.WHITE);
            final SpriteRopa sprite=new SpriteRopa(this); final int cuadro=new int[]{4,0,5,6,7}[i];
            android.view.View miniatura=new android.view.View(this) {
                private final android.graphics.RectF destino=new android.graphics.RectF();
                // Dibuja la escena en la pantalla.
                @Override protected void onDraw(android.graphics.Canvas c) {
                    super.onDraw(c); float lado=Math.min(getWidth(),getHeight()); destino.set((getWidth()-lado)/2,0,(getWidth()+lado)/2,lado); sprite.dibujar(c,cuadro,destino);
                }
            };
            miniatura.setContentDescription(Vestuario.NOMBRES[i]); card.addView(miniatura,new LinearLayout.LayoutParams(-1,dp(110)));
            if(partida.vestuario.tiene(i)) texto(card,"En tu armario"+(partida.vestuario.elegido()==i?" · Elegido":""),14,0xFF63E6C7);
            else boton(card,"Comprar · "+Vestuario.PRECIOS[i]+" monedas",()->{
                try { mensaje=repositorio.habitacion(RepositorioPartida.Habitacion.COMPRAR_ROPA,prenda); error=false; }
                catch(IllegalStateException e) { mensaje=e.getMessage(); error=true; }
                dibujar();
            }).setEnabled(partida.monedas>=Vestuario.PRECIOS[i]);
        }
        boton(panel,"Ir al armario del dormitorio",()->{
            repositorio.reconstruir(RepositorioPartida.Obra.VISITAR,0,0,0);
            startActivity(new Intent(this,HabitacionActivity.class).putExtra("armario",true)); finish();
        });
    }
    private void decoracion() {
        VistaPartida vista=new VistaPartida(this,partida);
        panel.addView(vista,new LinearLayout.LayoutParams(-1,dp(230)));
        texto(panel,"Coloca en la zona actual. Si estaba en otra habitación se moverá aquí. Retirar conserva el objeto comprado.",14,0xFFB8C7E0);
        for(Articulo.Lugar lugar:Articulo.Lugar.values()) {
            if(!lugar.cabeEn(partida.inventario.zona())) continue; // Techo, repisa y alfombra sólo en el dormitorio.
            LinearLayout card=tarjeta(); String actual=partida.inventario.equipado(lugar);
            texto(card,lugar.nombre,20,Color.WHITE);
            texto(card,actual==null?"Sin decoración":Tienda.articulo(actual).nombre,15,0xFF63E6C7);
            boolean hay=false;
            for(Articulo a:Tienda.catalogo()) if(a.lugar==lugar && partida.inventario.cantidad(a.id)>0) {
                hay=true; Button b=boton(card,a.id.equals(actual)?a.nombre+" · Equipado":"Colocar "+a.nombre,()->operar(RepositorioPartida.Operacion.EQUIPAR,a.id)); b.setEnabled(!a.id.equals(actual));
            }
            if(actual!=null) boton(card,"Retirar decoración",()->operar(RepositorioPartida.Operacion.RETIRAR,lugar.name()));
            if(!hay) { texto(card,"Todavía no tienes objetos para este espacio.",14,0xFFB8C7E0); boton(card,"Ver decoraciones en tienda",()->{seccion="tienda";categoria="DECORACION";mensaje="";dibujar();}); }
        }
    }
    private void operar(RepositorioPartida.Operacion op,String id) {
        if(op==RepositorioPartida.Operacion.USAR && "jabon".equals(id)){
            NavegacionCasa.confirmar(this,1,()->NavegacionCasa.mover(this,repositorio,1));return;
        }
        if(op==RepositorioPartida.Operacion.USAR && Tienda.articulo(id).tipo==Articulo.Tipo.ALIMENTO){
            NavegacionCasa.confirmar(this,2,()->NavegacionCasa.mover(this,repositorio,2));return;
        }
        int posicion=scroll.getScrollY();
        try { mensaje=repositorio.modificarInventario(op,id); error=false; }
        catch(IllegalStateException | IllegalArgumentException e) { mensaje=e.getMessage(); error=true; }
        dibujar();
        android.widget.Toast.makeText(this,mensaje,android.widget.Toast.LENGTH_SHORT).show();
        scroll.post(()->scroll.scrollTo(0,posicion));
    }
    private void volver() { startActivity(new Intent(this,MainActivity.class)); finish(); }
    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out); out.putString("seccion",seccion); out.putString("categoria",categoria); out.putString("mensaje",mensaje); out.putBoolean("error",error);
    }
    // Libera los recursos al cerrar esta pantalla.
    @Override protected void onDestroy() { if(repositorio!=null) repositorio.close(); super.onDestroy(); }
}
