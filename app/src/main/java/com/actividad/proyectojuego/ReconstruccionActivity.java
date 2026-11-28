package com.actividad.proyectojuego;

// Muestra las opciones para limpiar y mejorar el laboratorio.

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
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/** Obra, catálogo y fabricación comparten el mismo estado transaccional. */
public class ReconstruccionActivity extends InterfazActivity {
    private RepositorioPartida repo;
    private Partida partida;
    private LinearLayout panel;
    private ScrollView scroll;
    private int pestana;
    private String mensaje="";
    private int dp(int n) { return Math.round(n*getResources().getDisplayMetrics().density); }
    // Prepara la pantalla o los recursos al abrirse.
    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        long usuario=getSharedPreferences("sesion",MODE_PRIVATE).getLong("usuario",0);
        repo=new RepositorioPartida(this,usuario);
        getOnBackPressedDispatcher().addCallback(this,new androidx.activity.OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { startActivity(new Intent(ReconstruccionActivity.this,MainActivity.class)); finish(); }
        });
        if(!repo.usuarioExiste(usuario) || !repo.existePartida()) { startActivity(new Intent(this,InicioActivity.class)); finish(); return; }
        if(saved!=null) { pestana=saved.getInt("pestana"); mensaje=saved.getString("mensaje",""); }
        scroll=new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(0xFF090F1E);
        panel=new LinearLayout(this); panel.setOrientation(LinearLayout.VERTICAL); panel.setPadding(dp(16),dp(12),dp(16),dp(24)); scroll.addView(panel); setContentView(scroll);
        ViewCompat.setOnApplyWindowInsetsListener(scroll,(v,insets)->{ Insets b=insets.getInsets(WindowInsetsCompat.Type.systemBars()); v.setPadding(b.left,b.top,b.right,b.bottom); return insets; });
        dibujar();
    }
    private TextView texto(LinearLayout padre,String s,int tam,int color) {
        TextView t=new TextView(this); t.setText(s); t.setTextSize(tam); t.setTextColor(color); t.setPadding(0,dp(5),0,dp(5)); padre.addView(t); return t;
    }
    private Button boton(LinearLayout padre,String s,Runnable accion) {
        Button b=new Button(this); b.setText(s); b.setAllCaps(false); b.setTextColor(Color.WHITE); b.setBackgroundTintList(ColorStateList.valueOf(0xFF304163));
        padre.addView(b,new LinearLayout.LayoutParams(-1,-2)); b.setOnClickListener(v->accion.run()); return b;
    }
    private LinearLayout tarjeta() {
        LinearLayout card=new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL); card.setPadding(dp(12),dp(10),dp(12),dp(10));
        GradientDrawable f=new GradientDrawable(); f.setColor(0xFF19263B); f.setCornerRadius(dp(12)); card.setBackground(f);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.setMargins(0,dp(8),0,dp(8)); panel.addView(card,lp); return card;
    }
    private void dibujar() {
        partida=repo.cargar(); Reconstruccion r=partida.reconstruccion; int zona=r.zona(); panel.removeAllViews();
        texto(panel,"RECONSTRUCCIÓN / ESPACIO "+repo.espacio(),12,0xFF63E6C7);
        texto(panel,Reconstruccion.ZONAS[zona],24,Color.WHITE).setTypeface(null,Typeface.BOLD);
        texto(panel,partida.monedas+" monedas  ·  Energía "+Math.round(partida.personaje.necesidades.energia)+"  ·  Higiene "+Math.round(partida.personaje.necesidades.higiene),14,0xFFFFD174);
        if(zona==0) {
            HabitacionView dormitorio=new HabitacionView(this,new HabitacionView.Acciones() {
                private void abrir() { startActivity(new Intent(ReconstruccionActivity.this,HabitacionActivity.class)); finish(); }
                public void cama(){abrir();} public void librero(){abrir();} public void armario(){abrir();}
            });
            dormitorio.mostrar(partida,false); panel.addView(dormitorio,new LinearLayout.LayoutParams(-1,dp(260)));
        } else {
            PanoramaLaboratorio vista=new PanoramaLaboratorio(this,null);vista.mostrar(partida);
            android.widget.HorizontalScrollView recorrido=new android.widget.HorizontalScrollView(this);
            recorrido.addView(vista,new android.widget.HorizontalScrollView.LayoutParams(dp(1438),dp(230)));
            panel.addView(recorrido,new LinearLayout.LayoutParams(-1,dp(230)));
        }
        if(zona>0)boton(panel,"Volver a la habitación",()->{try{repo.irCasa(0);startActivity(new Intent(this,HabitacionActivity.class));finish();}catch(IllegalStateException e){AyudaNecesidades.mostrar(this,repo,e.getMessage(),this::dibujar);}});
        texto(panel,r.siguientePaso(),15,0xFFB9E8DE);
        if(!mensaje.isEmpty()) { TextView m=texto(panel,mensaje,14,Color.WHITE); m.setAccessibilityLiveRegion(android.view.View.ACCESSIBILITY_LIVE_REGION_POLITE); }
        boton(panel,"Cambiar habitación / abrir librero",this::elegirZona);
        if(zona==3)boton(panel,"Mesa de química · Pociones",()->{startActivity(new Intent(this,QuimicaActivity.class));finish();});
        LinearLayout tabs=new LinearLayout(this); panel.addView(tabs);
        String[] nombres={"Muebles","Materiales","Inventos"};
        for(int i=0;i<3;i++) {
            final int t=i; Button b=new Button(this); b.setText(nombres[i]); b.setAllCaps(false); b.setTextSize(11); b.setTextColor(Color.WHITE);
            b.setBackgroundTintList(ColorStateList.valueOf(pestana==i?0xFF426D7C:0xFF27344D)); tabs.addView(b,new LinearLayout.LayoutParams(0,dp(64),1));
            b.setOnClickListener(v->{pestana=t; dibujar();});
        }
        if(pestana==0) obras(); else if(pestana==1) materiales(); else inventos();
        boton(panel,"Guardar partida",()->{ repo.guardar(repo.cargar()); mensaje="Partida guardada en el espacio "+repo.espacio()+"."; dibujar(); Toast.makeText(this,mensaje,Toast.LENGTH_SHORT).show(); });
        texto(panel,"Las obras y compras también se guardan automáticamente.",12,0xFFA4B3C8);
        boton(panel,"Volver a cuidar a Dexter",()->{startActivity(new Intent(this,MainActivity.class)); finish();});
    }
    private void elegirZona() {
        Reconstruccion r=partida.reconstruccion; String[] opciones=new String[Reconstruccion.ZONAS.length];
        for(int z=0;z<Reconstruccion.ZONAS.length;z++) opciones[z]=Reconstruccion.ZONAS[z]+(z>0 && !r.accesoLaboratorio()?" · Librero bloqueado":r.restos(z)>0?" · Escombros "+r.restos(z)+"/3":" · Sin escombros");
        new AlertDialog.Builder(this).setTitle("Dormitorio y acceso secreto").setItems(opciones,(d,z)->operar(RepositorioPartida.Obra.VISITAR,z,0,0)).setNegativeButton("Cancelar",null).show();
    }
    private boolean puede(int monedas,int energia) {
        return partida.monedas>=monedas && partida.personaje.necesidades.energia>=energia && partida.personaje.necesidades.salud>=40 && !partida.dormido(System.currentTimeMillis());
    }
    private void obras() {
        Reconstruccion r=partida.reconstruccion;int z=r.zona();
        texto(panel,"Elige un objeto para ver sus mejoras y costos.",14,0xFFB8C7E0);
        for(int e=0;e<6;e++){final int objeto=e;boton(panel,r.elemento(z,e)+" · "+Reconstruccion.CALIDADES[r.mejora(z,e)],()->MenuObjeto.abrir(this,repo,z,objeto,this::dibujar));}
        boton(panel,"Colocar / guardar decoraciones compradas",()->{startActivity(new Intent(this,TiendaActivity.class).putExtra("seccion","decorar"));finish();});
    }
    private void materiales() {
        Reconstruccion r=partida.reconstruccion;
        texto(panel,"Recupera materiales al limpiar y al jugar a recoger piezas. También puedes comprarlos aquí.",14,0xFFBDCBDD);
        texto(panel,"Minijuego de piezas: +1 chatarra cada 30 puntos, +1 tuerca cada 50 y +1 circuito cada 100.",13,0xFFBDCBDD);
        for(int m=0;m<3;m++) {
            final int material=m; int cantidad=m==2?3:5, precio=new int[]{10,15,24}[m]; LinearLayout c=tarjeta();
            texto(c,Reconstruccion.MATERIALES[m]+" · "+r.material(m)+" / 999",20,Color.WHITE);
            boton(c,"Comprar "+cantidad+" por "+precio+" monedas",()->operar(RepositorioPartida.Obra.MATERIAL,0,material,0)).setEnabled(partida.monedas>=precio && r.material(m)+cantidad<=999);
        }
    }
    private void inventos() {
        texto(panel,"Construye los inventos originales y consulta sus funciones y recetas.",16,0xFFBDCBDD);
        boton(panel,"Abrir catálogo de inventos",()->startActivity(new Intent(this,CatalogoInventosActivity.class)));
    }
    private void elegirLugar(int invento) {
        java.util.ArrayList<String> nombres=new java.util.ArrayList<>(); java.util.ArrayList<Integer> lugares=new java.util.ArrayList<>(); Reconstruccion r=partida.reconstruccion;
        for(int z=0;z<Reconstruccion.ZONAS.length;z++) if((z==0 || r.zona()>0 && r.accesoLaboratorio()) && r.restos(z)==0) for(int s=0;s<4;s++) {
            int actual=r.inventoEn(z,s); lugares.add(Reconstruccion.sitio(z,s));
            nombres.add(Reconstruccion.ZONAS[z]+" / "+(s+1)+(actual<0?" · Libre":" · "+Reconstruccion.INVENTOS[actual]));
        }
        if(nombres.isEmpty()) { Toast.makeText(this,"Limpia una zona del laboratorio primero.",Toast.LENGTH_LONG).show(); return; }
        new AlertDialog.Builder(this).setTitle("Elegir espacio de exposición").setItems(nombres.toArray(new String[0]),(d,n)->{
            int sitio=lugares.get(n); int z=Reconstruccion.zonaDeSitio(sitio),s=sitio%4; int anterior=r.inventoEn(z,s);
            if(anterior>=0 && anterior!=invento) new AlertDialog.Builder(this).setMessage("El invento anterior se guardará en tu colección. ¿Cambiarlo?").setPositiveButton("Colocar",(dialog,which)->operar(RepositorioPartida.Obra.COLOCAR,z,invento,s)).setNegativeButton("Cancelar",null).show();
            else operar(RepositorioPartida.Obra.COLOCAR,z,invento,s);
        }).setNegativeButton("Cancelar",null).show();
    }
    private void operar(RepositorioPartida.Obra obra,int zona,int elemento,int nivel) {
        int y=scroll.getScrollY();
        try { mensaje=repo.reconstruir(obra,zona,elemento,nivel); }
        catch(IllegalArgumentException | IllegalStateException e) { mensaje=e.getMessage(); AyudaNecesidades.mostrar(this,repo,mensaje,this::dibujar); }
        dibujar(); Toast.makeText(this,mensaje,Toast.LENGTH_LONG).show();
        if(obra!=RepositorioPartida.Obra.VISITAR) scroll.post(()->scroll.scrollTo(0,y));
    }
    @Override protected void onSaveInstanceState(Bundle out) { super.onSaveInstanceState(out); out.putInt("pestana",pestana); out.putString("mensaje",mensaje); }
    // Libera los recursos al cerrar esta pantalla.
    @Override protected void onDestroy() { if(repo!=null) repo.close(); super.onDestroy(); }
}
