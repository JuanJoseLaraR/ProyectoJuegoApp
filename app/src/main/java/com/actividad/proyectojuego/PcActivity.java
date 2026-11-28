package com.actividad.proyectojuego;

// Muestra las opciones de la computadora del laboratorio.

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/** PC local del juego: todos los pagos usan únicamente monedas de la partida. */
public final class PcActivity extends InterfazActivity {
    private RepositorioPartida repo;
    private LinearLayout panel;
    private String pagina="escritorio", filtro="Todos";
    private boolean volverBano;
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private TextView texto(LinearLayout l,String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setPadding(dp(8),dp(8),dp(8),dp(8));l.addView(t);return t;}
    private Button boton(LinearLayout l,String s,Runnable accion){Button b=new Button(this);b.setText(s);b.setAllCaps(false);l.addView(b);b.setOnClickListener(v->accion.run());return b;}
    // Prepara la pantalla o los recursos al abrirse.
    @Override public void onCreate(Bundle saved){
        super.onCreate(saved);long usuario=getSharedPreferences("sesion",MODE_PRIVATE).getLong("usuario",0);repo=new RepositorioPartida(this,usuario);
        if(!repo.usuarioExiste(usuario)||!repo.existePartida()){startActivity(new Intent(this,InicioActivity.class));finish();return;}
        volverBano=getIntent().getBooleanExtra("volver_bano",false);
        if(saved!=null){pagina=saved.getString("pagina","escritorio");filtro=saved.getString("filtro","Todos");}
        else if(getIntent().getBooleanExtra("piezas_inventos",false)){pagina="tienda";filtro="Ingredientes";}
        else if(volverBano){pagina="tienda";filtro="Higiene y salud";}
        else if(getIntent().getBooleanExtra("comprar_comida",false)){pagina="tienda";filtro="Comida";}
        getOnBackPressedDispatcher().addCallback(this,new androidx.activity.OnBackPressedCallback(true){@Override public void handleOnBackPressed(){if(!pagina.equals("escritorio")){pagina="escritorio";dibujar();}else salir();}});
        dibujar();
    }
    private void dibujar(){
        Partida p=repo.cargar();ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(0xFF091729);scroll.setFillViewport(true);
        panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(dp(16),dp(12),dp(16),dp(24));scroll.addView(panel);setContentView(scroll);
        ViewCompat.setOnApplyWindowInsetsListener(scroll,(v,i)->{Insets b=i.getInsets(WindowInsetsCompat.Type.systemBars());v.setPadding(b.left,b.top,b.right,b.bottom);return i;});
        texto(panel,"DEX OS  •  PC PERSONAL",13,0xFF63E6C7);
        texto(panel,pagina.equals("escritorio")?"Hola, Dexter.":pagina.equals("carrito")?"Tu carrito":"DexterShop",28,Color.WHITE);
        texto(panel,p.monedas+" monedas  ·  Espacio "+repo.espacio(),15,0xFFFFD174);
        if(pagina.equals("escritorio")){
            texto(panel,"Toca una aplicación",16,Color.WHITE);
            boton(panel,"DexterShop  ·  Comida, higiene y salud",()->{pagina="tienda";dibujar();});
            boton(panel,"Armario online  ·  Comprar ropa",()->abrir(TiendaActivity.class,"ropa"));
            boton(panel,"Laboratorio  ·  Decoraciones",()->abrir(TiendaActivity.class,"tienda"));
            boton(panel,"Mis suministros  ·  Inventario",()->abrir(TiendaActivity.class,"inventario"));
            boton(panel,"Carrito guardado  ·  "+p.carrito.unidades()+" artículos",()->{pagina="carrito";dibujar();});
        }else if(pagina.equals("tienda")){
            texto(panel,"Monedas del juego · Entrega inmediata al inventario",13,0xFFB8C7E0);
            boton(panel,"Ver carrito ("+p.carrito.unidades()+")  ·  "+p.carrito.total()+" monedas",()->{pagina="carrito";dibujar();});
            boton(panel,"Categoría: "+filtro,()->new AlertDialog.Builder(this).setTitle("Suministros").setItems(new String[]{"Todos","Comida","Higiene y salud","Ingredientes"},(d,n)->{filtro=new String[]{"Todos","Comida","Higiene y salud","Ingredientes"}[n];dibujar();}).show());
            for(Articulo a:Tienda.catalogo()){
                if(filtro.equals("Ingredientes") && a.tipo!=Articulo.Tipo.INGREDIENTE)continue;
                if(a.decoracion() || filtro.equals("Comida")&&a.tipo!=Articulo.Tipo.ALIMENTO || filtro.equals("Higiene y salud")&&a.tipo!=Articulo.Tipo.CUIDADO)continue;
                LinearLayout card=tarjeta(); SpriteSuministros icono=new SpriteSuministros(this,a.id);card.addView(icono,new LinearLayout.LayoutParams(-1,dp(100)));
                texto(card,a.nombre+"  ·  "+a.precio+" monedas",19,Color.WHITE);texto(card,a.descripcion,14,0xFFB8C7E0);
                texto(card,"En inventario: "+p.inventario.cantidad(a.id)+"  ·  En carrito: "+p.carrito.cantidad(a.id),13,0xFF63E6C7);
                boton(card,"Agregar al carrito",()->operar(()->repo.pedido(RepositorioPartida.Pedido.AGREGAR,a.id)));
                boton(card,"Comprar 1 ahora",()->new AlertDialog.Builder(this).setTitle(a.nombre).setMessage("Comprar una unidad por "+a.precio+" monedas del juego.").setPositiveButton("Comprar",(d,w)->operar(()->repo.modificarInventario(RepositorioPartida.Operacion.COMPRAR,a.id))).setNegativeButton("Cancelar",null).show());
            }
        }else{
            if(p.carrito.unidades()==0)texto(panel,"Tu carrito está vacío. Añade suministros desde DexterShop.",17,Color.WHITE);
            for(java.util.Map.Entry<String,Integer> e:p.carrito.lineas().entrySet()){
                Articulo a=Tienda.articulo(e.getKey());LinearLayout card=tarjeta();
                card.addView(new SpriteSuministros(this,a.id),new LinearLayout.LayoutParams(-1,dp(72)));
                texto(card,a.nombre+" × "+e.getValue()+"  =  "+(a.precio*e.getValue())+" monedas",17,Color.WHITE);
                LinearLayout fila=new LinearLayout(this);card.addView(fila);
                boton(fila,"− Quitar 1",()->operar(()->repo.pedido(RepositorioPartida.Pedido.QUITAR,a.id)));
                boton(fila,"+ Agregar 1",()->operar(()->repo.pedido(RepositorioPartida.Pedido.AGREGAR,a.id)));
            }
            texto(panel,"Total: "+p.carrito.total()+" monedas",23,0xFFFFD174);
            if(p.carrito.unidades()>0){
                boton(panel,"Pagar todo",()->new AlertDialog.Builder(this).setTitle("Confirmar pedido").setMessage(p.carrito.unidades()+" artículos por "+p.carrito.total()+" monedas del juego. Se entregarán juntos al inventario.").setPositiveButton("Pagar",(d,w)->operar(()->repo.pedido(RepositorioPartida.Pedido.PAGAR,null))).setNegativeButton("Seguir revisando",null).show());
                boton(panel,"Vaciar carrito",()->new AlertDialog.Builder(this).setTitle("¿Vaciar el carrito?").setPositiveButton("Vaciar",(d,w)->operar(()->repo.pedido(RepositorioPartida.Pedido.VACIAR,null))).setNegativeButton("Cancelar",null).show());
            }
            boton(panel,"Seguir comprando",()->{pagina="tienda";dibujar();});
        }
        if(!pagina.equals("escritorio"))boton(panel,"← Escritorio",()->{pagina="escritorio";dibujar();});
        boton(panel,volverBano?"Cerrar PC · Volver al baño":"Apagar pantalla · Volver al juego",this::salir);
    }
    private LinearLayout tarjeta(){LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);c.setBackgroundColor(0xFF1C2B45);c.setPadding(dp(10),dp(8),dp(10),dp(8));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(10),0,dp(10));panel.addView(c,lp);return c;}
    private interface Operacion{String ejecutar();}
    private void operar(Operacion op){try{String m=op.ejecutar();dibujar();Toast.makeText(this,m,Toast.LENGTH_LONG).show();}catch(IllegalStateException e){new AlertDialog.Builder(this).setTitle("Pedido pendiente").setMessage(e.getMessage()).setPositiveButton("Entendido",null).show();}}
    private void abrir(Class<?> c,String seccion){startActivity(new Intent(this,c).putExtra("seccion",seccion));finish();}
    private void salir(){startActivity(new Intent(this,volverBano?BanoActivity.class:MainActivity.class));finish();}
    @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putString("pagina",pagina);b.putString("filtro",filtro);}
    // Libera los recursos al cerrar esta pantalla.
    @Override protected void onDestroy(){if(repo!=null)repo.close();super.onDestroy();}
}
