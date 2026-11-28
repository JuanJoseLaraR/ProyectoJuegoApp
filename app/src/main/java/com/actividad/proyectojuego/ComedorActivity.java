package com.actividad.proyectojuego;

// Permite elegir alimentos y dar de comer a Dexter.

import android.content.Intent;
import android.graphics.Color;
import android.os.*;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public final class ComedorActivity extends InterfazActivity {
    private PanelNecesidades hud;
    private RepositorioPartida repo;private ComedorView vista;private TextView estado;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Runnable reloj=new Runnable(){public void run(){actualizar();handler.postDelayed(this,500);}};
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    // Prepara la pantalla o los recursos al abrirse.
    @Override public void onCreate(Bundle saved){
        super.onCreate(saved);long usuario=getSharedPreferences("sesion",MODE_PRIVATE).getLong("usuario",0);repo=new RepositorioPartida(this,usuario);
        if(!repo.usuarioExiste(usuario)||!repo.existePartida()){startActivity(new Intent(this,InicioActivity.class));finish();return;}
        if(!NavegacionCasa.preparar(this,repo,2))return;
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(0xFF090F1E);LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(dp(16),dp(12),dp(16),dp(24));scroll.addView(panel);setContentView(scroll);
        ViewCompat.setOnApplyWindowInsetsListener(scroll,(v,i)->{Insets b=i.getInsets(WindowInsetsCompat.Type.systemBars());v.setPadding(b.left,b.top,b.right,b.bottom);return i;});
        TextView titulo=new TextView(this);titulo.setText("La cocina");titulo.setTextSize(27);titulo.setTextColor(Color.WHITE);panel.addView(titulo);
        hud=new PanelNecesidades(this);panel.addView(hud,new LinearLayout.LayoutParams(-1,dp(108)));
        NavegacionCasa.agregar(this,panel,2,this::viajar);
        vista=new ComedorView(this,this::elegir);panel.addView(vista,new LinearLayout.LayoutParams(-1,dp(290)));
        estado=new TextView(this);estado.setTextColor(0xFFB8C7E0);estado.setTextSize(16);estado.setPadding(0,dp(12),0,dp(12));panel.addView(estado);
        getOnBackPressedDispatcher().addCallback(this,new androidx.activity.OnBackPressedCallback(true){public void handleOnBackPressed(){viajar(0);}});actualizar();
    }
    private boolean ocupado(){if(repo.cargar().ocupado(System.currentTimeMillis())){Toast.makeText(this,"Espera a que Dexter termine.",Toast.LENGTH_SHORT).show();return true;}return false;}
    private void viajar(int z){if(!ocupado())NavegacionCasa.confirmar(this,z,()->NavegacionCasa.mover(this,repo,z));}
    private void actualizar(){if(vista==null||isFinishing())return;Partida p=repo.cargar();hud.mostrar(p);vista.mostrar(p);estado.setText("Alimentación "+Math.round(p.personaje.necesidades.alimentacion)+" / 100\n"+(p.comerHasta>System.currentTimeMillis()?"Dexter está comiendo…":"Toca la mesa para servir lo que compraste en la PC.")+"\nSándwiches: "+p.inventario.cantidad("sandwich")+" · Batidos: "+p.inventario.cantidad("batido"));}
    private void elegir(){
        if(ocupado())return;Partida p=repo.cargar();
        LinearLayout lista=new LinearLayout(this);lista.setOrientation(LinearLayout.VERTICAL);lista.setPadding(dp(16),dp(8),dp(16),dp(8));
        AlertDialog dialogo=new AlertDialog.Builder(this).setTitle("¿Qué quieres servir?").setView(lista).setNeutralButton("Comprar comida",(d,w)->comprar()).setNegativeButton("Cerrar",null).create();
        boolean hay=false;
        for(Articulo a:Tienda.catalogo())if(a.tipo==Articulo.Tipo.ALIMENTO && p.inventario.cantidad(a.id)>0){
            hay=true;LinearLayout fila=new LinearLayout(this);lista.addView(fila);
            fila.addView(new SpriteSuministros(this,a.id),new LinearLayout.LayoutParams(dp(68),dp(72)));
            Button servir=new Button(this);servir.setAllCaps(false);servir.setText(a.nombre+" × "+p.inventario.cantidad(a.id));fila.addView(servir,new LinearLayout.LayoutParams(0,-2,1));
            servir.setOnClickListener(v->{dialogo.dismiss();new AlertDialog.Builder(this).setTitle("¿Servir "+a.nombre.toLowerCase(java.util.Locale.ROOT)+"?").setMessage("Se usará una unidad de tu inventario.\n"+a.descripcion).setPositiveButton("Comer",(d,w)->{
                try{repo.modificarInventario(RepositorioPartida.Operacion.USAR,a.id);actualizar();}catch(IllegalStateException e){Toast.makeText(this,e.getMessage(),Toast.LENGTH_LONG).show();}
            }).setNegativeButton("Cancelar",null).show();});
        }
        if(!hay){TextView vacio=new TextView(this);vacio.setText("No queda comida. Compra suministros en DexterShop y aparecerán aquí.");lista.addView(vacio);}dialogo.show();
    }
    private void comprar(){if(ocupado())return;startActivity(new Intent(this,PcActivity.class).putExtra("comprar_comida",true));finish();}
    // Retoma las tareas al volver a esta pantalla.
    @Override protected void onResume(){super.onResume();if(vista!=null)handler.post(reloj);}
    @Override protected void onPause(){handler.removeCallbacks(reloj);super.onPause();}
    // Libera los recursos al cerrar esta pantalla.
    @Override protected void onDestroy(){handler.removeCallbacks(reloj);if(repo!=null)repo.close();super.onDestroy();}
}
