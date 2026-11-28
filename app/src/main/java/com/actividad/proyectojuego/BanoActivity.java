package com.actividad.proyectojuego;

// Controla la pantalla del baño y el uso del jabón.

import android.content.Intent;
import android.graphics.Color;
import android.os.*;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public final class BanoActivity extends InterfazActivity {
    private PanelNecesidades hud;
    private RepositorioPartida repo;
    private BanoView vista;
    private TextView estado;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Runnable reloj=new Runnable(){public void run(){actualizar();handler.postDelayed(this,250);}};
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    // Prepara la pantalla o los recursos al abrirse.
    @Override public void onCreate(Bundle saved){
        super.onCreate(saved);long usuario=getSharedPreferences("sesion",MODE_PRIVATE).getLong("usuario",0);repo=new RepositorioPartida(this,usuario);
        if(!repo.usuarioExiste(usuario)||!repo.existePartida()){startActivity(new Intent(this,InicioActivity.class));finish();return;}
        if(!NavegacionCasa.preparar(this,repo,1))return;
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(0xFF090F1E);
        LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(dp(16),dp(12),dp(16),dp(24));scroll.addView(panel);setContentView(scroll);
        ViewCompat.setOnApplyWindowInsetsListener(scroll,(v,i)->{Insets b=i.getInsets(WindowInsetsCompat.Type.systemBars());v.setPadding(b.left,b.top,b.right,b.bottom);return i;});
        TextView titulo=new TextView(this);titulo.setText("El baño de Dexter");titulo.setTextColor(Color.WHITE);titulo.setTextSize(27);panel.addView(titulo);
        hud=new PanelNecesidades(this);panel.addView(hud,new LinearLayout.LayoutParams(-1,dp(108)));
        NavegacionCasa.agregar(this,panel,1,this::viajar);
        vista=new BanoView(this,this::banar);panel.addView(vista,new LinearLayout.LayoutParams(-1,dp(300)));
        estado=new TextView(this);estado.setTextColor(0xFFB8C7E0);estado.setTextSize(16);estado.setPadding(0,dp(12),0,dp(12));panel.addView(estado);
        estado.setAccessibilityLiveRegion(android.view.View.ACCESSIBILITY_LIVE_REGION_POLITE);
        getOnBackPressedDispatcher().addCallback(this,new androidx.activity.OnBackPressedCallback(true){@Override public void handleOnBackPressed(){volver();}});
        actualizar();
    }
    private boolean ocupado(){if(repo.cargar().ocupado(System.currentTimeMillis())){Toast.makeText(this,"Dexter está terminando su baño.",Toast.LENGTH_SHORT).show();return true;}return false;}
    private void actualizar(){if(vista==null||isFinishing())return;Partida p=repo.cargar();hud.mostrar(p);boolean activo=p.banoHasta>System.currentTimeMillis();vista.mostrar(p);estado.setText("Higiene "+Math.round(p.personaje.necesidades.higiene)+" / 100  ·  Jabones: "+p.inventario.cantidad("jabon")+"\n"+(activo?SecuenciaBano.mensaje(p.banoHasta,System.currentTimeMillis()):"Toca la bañera: entrar, ducharse, secarse y vestirse. Usa 1 jabón y 3 de energía; recupera 25 de higiene y 3 de felicidad."));}
    private void banar(){
        if(ocupado())return;Partida p=repo.cargar();
        if(p.dormido(System.currentTimeMillis())){Toast.makeText(this,"Primero despierta a Dexter tocando la cama.",Toast.LENGTH_LONG).show();return;}
        if(p.inventario.cantidad("jabon")==0){new AlertDialog.Builder(this).setTitle("Falta jabón").setMessage("Puedes comprarlo en DexterShop por 6 monedas.").setPositiveButton("Abrir PC",(d,w)->comprar()).setNegativeButton("Cancelar",null).show();return;}
        new AlertDialog.Builder(this).setTitle("¿Bañar a Dexter?").setMessage("1 jabón · −3 energía · +25 higiene · +3 felicidad").setPositiveButton("Bañarse",(d,w)->{
            try{repo.modificarInventario(RepositorioPartida.Operacion.USAR,"jabon");actualizar();}
            catch(IllegalStateException e){AyudaNecesidades.mostrar(this,repo,e.getMessage(),this::actualizar);}
        }).setNegativeButton("Cancelar",null).show();
    }
    private void comprar(){if(ocupado())return;startActivity(new Intent(this,PcActivity.class).putExtra("volver_bano",true));finish();}
    private void volver(){viajar(0);}
    private void viajar(int z){if(!ocupado())NavegacionCasa.confirmar(this,z,()->NavegacionCasa.mover(this,repo,z));}
    // Retoma las tareas al volver a esta pantalla.
    @Override protected void onResume(){super.onResume();if(vista!=null)handler.post(reloj);}
    @Override protected void onPause(){handler.removeCallbacks(reloj);super.onPause();}
    // Libera los recursos al cerrar esta pantalla.
    @Override protected void onDestroy(){handler.removeCallbacks(reloj);if(repo!=null)repo.close();super.onDestroy();}
}
