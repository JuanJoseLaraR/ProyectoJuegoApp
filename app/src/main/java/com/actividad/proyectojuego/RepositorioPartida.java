package com.actividad.proyectojuego;

// Lee y guarda cuentas y partidas en la base de datos del teléfono.

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class RepositorioPartida extends SQLiteOpenHelper {
    private final long usuario;
    private final int espacio;
    public RepositorioPartida(Context c) { this(c, 0); }
    public RepositorioPartida(Context c, long usuario) { this(c, usuario, c.getSharedPreferences("espacios",Context.MODE_PRIVATE).getInt("usuario_"+usuario,1), "retropet.db"); }
    public RepositorioPartida(Context c,long usuario,int espacio) { this(c,usuario,espacio,"retropet.db"); }
    RepositorioPartida(Context c,long usuario,String archivo) { this(c,usuario,1,archivo); }
    RepositorioPartida(Context c,long usuario,int espacio,String archivo) {
        super(c, archivo, null, 16); this.usuario=usuario; this.espacio=EspaciosPartida.validar(espacio);
    }
    public int espacio() { return espacio; }
    // Elige qué espacio de partida se va a usar.
    public static void seleccionarEspacio(Context c,long usuario,int espacio) {
        c.getSharedPreferences("espacios",Context.MODE_PRIVATE).edit().putInt("usuario_"+usuario,EspaciosPartida.validar(espacio)).apply();
    }
    private String[] filtro() { return new String[]{Long.toString(usuario),Integer.toString(espacio)}; }
    // Prepara la pantalla o los recursos al abrirse.
    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE partida (id INTEGER PRIMARY KEY, nombre TEXT, alimentacion REAL, felicidad REAL, energia REAL, higiene REAL, salud REAL, monedas INTEGER, experiencia INTEGER, actualizado INTEGER, descanso INTEGER, accion INTEGER)");
        crearCuentas(db);
        crearMinijuegos(db);
        crearInventario(db);
        crearHistoria(db);
        crearEspacios(db);
        crearReconstruccion(db);
        crearVestuario(db);
        crearQuimica(db);
        crearCarrito(db);
        crearCasa(db);
        crearRegalos(db);
        crearDecorZonas(db);
        crearBarbatron(db);
        crearProyectos(db);
        crearDefensa(db);
    }
    private void crearCuentas(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE usuarios (id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT NOT NULL UNIQUE, sal BLOB NOT NULL, hash BLOB NOT NULL)");
        db.execSQL("ALTER TABLE partida ADD COLUMN usuario INTEGER NOT NULL DEFAULT 0");
        db.execSQL("CREATE UNIQUE INDEX partida_usuario ON partida(usuario)");
    }
    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) crearCuentas(db);
        if (oldVersion < 3) crearMinijuegos(db);
        if (oldVersion < 4) crearInventario(db);
        if (oldVersion < 5) crearHistoria(db);
        if (oldVersion < 6) crearEspacios(db);
        if (oldVersion < 7) crearReconstruccion(db);
        if (oldVersion < 8) crearVestuario(db);
        if (oldVersion < 9) crearQuimica(db);
        if (oldVersion < 10) crearCarrito(db);
        if (oldVersion < 11) crearCasa(db);
        if (oldVersion < 12) crearRegalos(db);
        if (oldVersion < 13) crearDecorZonas(db);
        if (oldVersion < 14) crearBarbatron(db);
        if (oldVersion < 15) crearProyectos(db);
        if (oldVersion < 16) crearDefensa(db);
    }
    // Añade a la base de datos el estado de los combates.
    private void crearDefensa(SQLiteDatabase db) {
        db.execSQL("ALTER TABLE partida ADD COLUMN defensa TEXT NOT NULL DEFAULT ''");
    }
    /** Una sola transacción por turno: evita premios dobles y actualizaciones con estado viejo. */
    public void operarDefensa(int accion,int id,int parametro,int revision) {
        SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
        try {
            if(usuario<=0||!existePartida())throw new IllegalStateException("Abre una partida.");
            Partida p=cargar();DefensaCiudad d=p.defensa;long ahora=System.currentTimeMillis();
            if(d.revision!=revision)throw new IllegalStateException("El combate se actualizó. Revisa el turno actual.");
            if(accion==0)d.iniciar(p,id,parametro,ahora);
            else if(accion==1)d.mejorar(p,id,parametro==1,ahora);
            else if(accion==2)d.sortear(parametro,new java.security.SecureRandom().nextInt(3),ahora);
            else if(accion==3)d.golpear(p,ahora);
            else if(accion==4)d.cerrar();
            else throw new IllegalArgumentException("Acción desconocida.");
            guardar(p);db.setTransactionSuccessful();
        }finally{db.endTransaction();}
    }
    private void crearProyectos(SQLiteDatabase db) {
        db.execSQL("ALTER TABLE partida ADD COLUMN proyectos TEXT NOT NULL DEFAULT ''");
    }
    public void buscarComponente(int invento, String pieza) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            if (usuario <= 0 || !existePartida()) throw new IllegalStateException("Abre una partida.");
            Partida actual = cargar();
            actual.buscarComponente(invento, pieza, System.currentTimeMillis());
            guardar(actual);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }
    public String operarProyecto(int id,int accion) {
        SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
        try {
            if(usuario<=0||!existePartida())throw new IllegalStateException("Abre una partida.");
            Partida p=cargar();String m=p.proyectos.operar(p,id,accion,System.currentTimeMillis());guardar(p);db.setTransactionSuccessful();if(accion==3||accion==5)AudioJuego.invento(id);else AudioJuego.efecto(accion==0?"construir":"seleccion");return m;
        }finally{db.endTransaction();}
    }
    private void crearBarbatron(SQLiteDatabase db) {
        db.execSQL("ALTER TABLE partida ADD COLUMN barbatron TEXT NOT NULL DEFAULT ''");
        db.execSQL("ALTER TABLE partida ADD COLUMN dexo TEXT NOT NULL DEFAULT ''");
        db.execSQL("ALTER TABLE partida ADD COLUMN dream TEXT NOT NULL DEFAULT ''");
        db.execSQL("ALTER TABLE partida ADD COLUMN clonadora TEXT NOT NULL DEFAULT ''");
        db.execSQL("ALTER TABLE partida ADD COLUMN protocore TEXT NOT NULL DEFAULT ''");
    }
    // Empieza la construcción del invento elegido.
    public void iniciarObra(int id){
        SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
        try{
            if(usuario<=0||!existePartida())throw new IllegalStateException("Abre una partida.");
            Partida p=cargar();int zona=CatalogoInventos.ZONAS[id];
            if(p.construido(id)||p.reconstruccion.zona()!=zona||p.reconstruccion.restos(zona)>0)
                throw new IllegalStateException("Visita la sala limpia del proyecto.");
            p.proyectos.marcarObra(id,true);guardar(p);db.setTransactionSuccessful();
        }finally{db.endTransaction();}
    }
    public String operarBarbatron(int accion,int estilo){
        SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
        try{
            if(usuario<=0||!existePartida())throw new IllegalStateException("Abre una partida.");
            Partida p=cargar();long ahora=System.currentTimeMillis();String m;
            if(accion==0){m=p.barbatron.construir(p,ahora);if(p.proyectos.enObra(0)){p.barbatron.colocar(p,true,ahora);p.proyectos.marcarObra(0,false);}}
            else if(accion==1||accion==2)m=p.barbatron.colocar(p,accion==1,ahora);
            else if(accion==3)m=p.barbatron.usar(p,estilo,ahora);
            else throw new IllegalArgumentException("Acción desconocida.");
            guardar(p);db.setTransactionSuccessful();AudioJuego.efecto(accion==0?"construir":"barba");return m;
        }finally{db.endTransaction();}
    }
    public String operarDexoTransformer(int accion,int estilo){
        SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
        try{
            if(usuario<=0||!existePartida())throw new IllegalStateException("Abre una partida.");
            Partida p=cargar();long ahora=System.currentTimeMillis();String m;
            if(accion==0){m=p.dexo.construir(p,ahora);if(p.proyectos.enObra(1)){p.dexo.colocar(p,true,ahora);p.proyectos.marcarObra(1,false);}}
            else if(accion==1||accion==2)m=p.dexo.colocar(p,accion==1,ahora);
            else if(accion==3)m=p.dexo.usar(p,estilo,ahora);
            else throw new IllegalArgumentException("Acción desconocida.");
            guardar(p);db.setTransactionSuccessful();AudioJuego.efecto(accion==0?"construir":"maquina");return m;
        }finally{db.endTransaction();}
    }
    public String operarEspecial(int tipo,int accion){
        SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
        try{if(usuario<=0||!existePartida())throw new IllegalStateException("Abre una partida.");
            Partida p=cargar();InventoEspecial maquina=tipo==2?p.protocore:tipo==1?p.dream:p.clone;
            int id=tipo==2?4:tipo==1?2:3;long ahora=System.currentTimeMillis();
            String m=maquina.operar(p,accion,ahora);
            if(accion==0 && p.proyectos.enObra(id)){maquina.operar(p,1,ahora);p.proyectos.marcarObra(id,false);}
            guardar(p);db.setTransactionSuccessful();AudioJuego.efecto(accion==0?"construir":"maquina");return m;
        }finally{db.endTransaction();}
    }
    private void crearDecorZonas(SQLiteDatabase db) {
        db.execSQL("ALTER TABLE decoracion RENAME TO decoracion_anterior");
        db.execSQL("CREATE TABLE decoracion (usuario INTEGER NOT NULL, espacio INTEGER NOT NULL, zona INTEGER NOT NULL DEFAULT 1, lugar TEXT NOT NULL, articulo TEXT NOT NULL, PRIMARY KEY(usuario,espacio,zona,lugar))");
        db.execSQL("INSERT INTO decoracion (usuario,espacio,zona,lugar,articulo) SELECT usuario,espacio,1,lugar,articulo FROM decoracion_anterior");
        db.execSQL("DROP TABLE decoracion_anterior");
    }
    private void crearRegalos(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE regalos (usuario INTEGER NOT NULL, clave TEXT NOT NULL, espacio INTEGER NOT NULL, PRIMARY KEY(usuario,clave))");
    }
    /** Una entrega por cuenta, al espacio que estaba activo al actualizar. */
    // Entrega la colección una sola vez por partida.
    public boolean entregarColeccionSolicitada(){
        SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
        try{
            if(usuario<=0||!existePartida())return false;
            String clave="coleccion_inventos_solicitada_20261120";
            // Una entrega en toda esta instalación, a la primera partida activa que abra la actualización.
            try(Cursor c=db.rawQuery("SELECT 1 FROM regalos WHERE clave=? LIMIT 1",new String[]{clave})){if(c.moveToFirst())return false;}
            Partida p=cargar();EntregaInventos.aplicar(p);guardar(p);
            ContentValues v=new ContentValues();v.put("usuario",usuario);v.put("espacio",espacio);v.put("clave",clave);
            if(db.insertOrThrow("regalos",null,v)<0)throw new IllegalStateException("No se pudo registrar la entrega.");
            db.setTransactionSuccessful();return true;
        }finally{db.endTransaction();}
    }
    public boolean regaloPruebas(){
        SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
        try {
            if(usuario<=0 || !existePartida())return false;
            ContentValues v=new ContentValues();v.put("usuario",usuario);v.put("clave","redisenio_5000");v.put("espacio",espacio);
            if(db.insertWithOnConflict("regalos",null,v,SQLiteDatabase.CONFLICT_IGNORE)==-1)return false;
            Partida p=cargar();p.monedas=Math.addExact(p.monedas,5000);guardar(p);db.setTransactionSuccessful();return true;
        } finally {db.endTransaction();}
    }
    public boolean ayudaAmpliacion(){
        SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
        try{if(usuario<=0||!existePartida())return false;ContentValues v=new ContentValues();v.put("usuario",usuario);v.put("clave","ampliacion_50000_restaurada");v.put("espacio",espacio);
            if(db.insertWithOnConflict("regalos",null,v,SQLiteDatabase.CONFLICT_IGNORE)==-1)return false;
            Partida p=cargar();p.monedas=Math.addExact(p.monedas,50000);p.reconstruccion.restaurarParaPruebas();p.personaje.necesidades.cambiar(100,100,100,100,100);guardar(p);db.setTransactionSuccessful();return true;
        }finally{db.endTransaction();}
    }
    public String recuperarNecesidad(String id,String motivo){SQLiteDatabase db=getWritableDatabase();db.beginTransaction();try{if(usuario<=0||!existePartida())throw new IllegalStateException("Abre una partida.");Partida p=cargar();String m=Recuperacion.usar(p,id,motivo,System.currentTimeMillis());guardar(p);db.setTransactionSuccessful();return m;}finally{db.endTransaction();}}
    public String prepararBebida(int receta){
        SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
        try{if(usuario<=0||!existePartida())throw new IllegalStateException("Abre una partida.");Partida p=cargar();String m=Bebidas.preparar(p,receta,System.currentTimeMillis());guardar(p);db.setTransactionSuccessful();AudioJuego.efecto("maquina");return m;}finally{db.endTransaction();}
    }
    private void crearCasa(SQLiteDatabase db) {
        db.execSQL("ALTER TABLE partida ADD COLUMN estancia INTEGER NOT NULL DEFAULT 0 CHECK(estancia BETWEEN 0 AND 2)");
        db.execSQL("ALTER TABLE partida ADD COLUMN comer_hasta INTEGER NOT NULL DEFAULT 0");
        db.execSQL("ALTER TABLE partida ADD COLUMN comida_activa TEXT NOT NULL DEFAULT ''");
    }
    // Guarda a qué habitación se mueve Dexter.
    public void irCasa(int destino){
        SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
        try{
            if(usuario<=0 || !existePartida())throw new IllegalStateException("Primero inicia una partida.");
            Partida p=cargar();p.irCasa(destino,System.currentTimeMillis());guardar(p);db.setTransactionSuccessful();
        }finally{db.endTransaction();}
    }
    private void crearCarrito(SQLiteDatabase db) {
        db.execSQL("ALTER TABLE partida ADD COLUMN carrito TEXT NOT NULL DEFAULT ''");
        db.execSQL("ALTER TABLE partida ADD COLUMN bano_hasta INTEGER NOT NULL DEFAULT 0");
    }
    public enum Pedido { AGREGAR, QUITAR, VACIAR, PAGAR }
    public String pedido(Pedido accion,String id) {
        SQLiteDatabase db=getWritableDatabase(); db.beginTransaction();
        try {
            if(usuario<=0 || !existePartida())throw new IllegalStateException("Primero inicia una partida.");
            Partida p=cargar(); String mensaje="Carrito actualizado.";
            switch(accion) {
                case AGREGAR: p.carrito.agregar(p,id); break;
                case QUITAR: p.carrito.quitar(id); break;
                case VACIAR: p.carrito.vaciar(); break;
                case PAGAR: mensaje=p.carrito.pagar(p); break;
            }
            guardar(p); db.setTransactionSuccessful();AudioJuego.efecto("comprar"); return mensaje;
        } finally { db.endTransaction(); }
    }
    private void crearQuimica(SQLiteDatabase db) {
        db.execSQL("ALTER TABLE partida ADD COLUMN quimica TEXT NOT NULL DEFAULT ''");
    }
    public enum Mezcla { INSTALAR, COMPRAR, PREPARAR, BEBER }
    public String quimica(Mezcla operacion,int a,int b) {
        SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
        try {
            if(usuario<=0 || !existePartida())throw new IllegalStateException("Primero inicia una partida.");
            Partida p=cargar();String mensaje;long ahora=System.currentTimeMillis();
            switch(operacion){
                case INSTALAR:mensaje=p.quimica.instalar(p,ahora);break;
                case COMPRAR:mensaje=p.quimica.comprar(p,a);break;
                case PREPARAR:mensaje=p.quimica.mezclar(p,a,b,ahora);break;
                case BEBER:mensaje=p.quimica.beber(p,a,ahora);break;
                default:throw new IllegalArgumentException("Mezcla desconocida.");
            }
            guardar(p);db.setTransactionSuccessful();AudioJuego.efecto(operacion==Mezcla.BEBER?"beber":"maquina");return mensaje;
        }finally{db.endTransaction();}
    }
    private void crearVestuario(SQLiteDatabase db) {
        db.execSQL("ALTER TABLE partida ADD COLUMN vestuario TEXT NOT NULL DEFAULT ''");
    }
    public enum Habitacion { DORMIR, DESPERTAR, COMPRAR_ROPA, VESTIR, DISENO }
    public String habitacion(Habitacion accion,int seleccion) {
        SQLiteDatabase db=getWritableDatabase(); db.beginTransaction();
        try {
            if(usuario<=0 || !existePartida()) throw new IllegalStateException("Primero inicia una partida.");
            Partida p=cargar(); String mensaje; long ahora=System.currentTimeMillis();
            switch(accion) {
                case DORMIR: mensaje=p.dormir(ahora); break;
                case DESPERTAR: mensaje=p.despertar(ahora); break;
                case COMPRAR_ROPA: mensaje=p.vestuario.comprar(p,seleccion); break;
                case VESTIR: mensaje=p.vestuario.vestir(p,seleccion,ahora); break;
                case DISENO: mensaje=p.vestuario.decorar(p,seleccion); break;
                default: throw new IllegalArgumentException("Acción desconocida.");
            }
            guardar(p); db.setTransactionSuccessful();AudioJuego.efecto(accion==Habitacion.DORMIR?"dormir":accion==Habitacion.COMPRAR_ROPA?"comprar":"seleccion"); return mensaje;
        } finally { db.endTransaction(); }
    }
    public void entrarLaboratorio(SecuenciaLibrero reto) {
        SQLiteDatabase db=getWritableDatabase(); db.beginTransaction();
        try {
            if(usuario<=0 || !existePartida()) throw new IllegalStateException("Primero inicia una partida.");
            Partida p=cargar();
            if(reto==null || !reto.completa()) throw new IllegalStateException("Completa la secuencia de colores para entrar.");
            if(p.ocupado(System.currentTimeMillis()))throw new IllegalStateException("Espera a que Dexter termine de ducharse o comer.");
            if(p.dormido(System.currentTimeMillis())) throw new IllegalStateException("Despierta a Dexter antes de entrar.");
            p.reconstruccion.visitar(1); guardar(p); reto.consumir(); db.setTransactionSuccessful();
        } finally { db.endTransaction(); }
    }
    private void crearReconstruccion(SQLiteDatabase db) {
        db.execSQL("ALTER TABLE partida ADD COLUMN reconstruccion TEXT NOT NULL DEFAULT ''");
    }
    public enum Obra { VISITAR, LIMPIAR, MEJORAR, MATERIAL, FABRICAR, COLOCAR, RETIRAR }
    public String reconstruir(Obra obra,int zona,int elemento,int nivel) {
        SQLiteDatabase db=getWritableDatabase(); db.beginTransaction();
        try {
            if(usuario<=0 || !existePartida()) throw new IllegalStateException("Primero inicia una partida.");
            Partida p=cargar(); Reconstruccion r=p.reconstruccion; String mensaje;
            long ahora=System.currentTimeMillis();
            if(zona>0 && r.zona()==0 && (obra==Obra.LIMPIAR || obra==Obra.MEJORAR || obra==Obra.FABRICAR || obra==Obra.COLOCAR))
                throw new IllegalStateException("Primero entra al laboratorio por el librero y su secuencia de colores.");
            switch(obra) {
                case VISITAR:
                    if(zona>0 && r.zona()==0) throw new IllegalStateException("Entra por el librero del dormitorio y completa la secuencia de colores.");
                    if(zona>0 && p.dormido(ahora)) throw new IllegalStateException("Despierta a Dexter antes de entrar.");
                    r.visitar(zona); mensaje="Entraste a "+Reconstruccion.ZONAS[zona]+"."; break;
                case LIMPIAR: mensaje=r.limpiar(p,zona,ahora); break;
                case MEJORAR: mensaje=r.mejorar(p,zona,elemento,nivel,ahora); break;
                case MATERIAL: mensaje=r.comprarMaterial(p,elemento); break;
                case FABRICAR: mensaje=r.fabricar(p,elemento,ahora); break;
                case COLOCAR: mensaje=r.colocar(elemento,zona,nivel); break;
                case RETIRAR: mensaje=r.retirar(elemento); break;
                default: throw new IllegalArgumentException("Obra desconocida.");
            }
            guardar(p); db.setTransactionSuccessful();AudioJuego.efecto(obra==Obra.VISITAR?"seleccion":"construir"); return mensaje;
        } finally { db.endTransaction(); }
    }
    private void crearEspacios(SQLiteDatabase db) {
        db.execSQL("ALTER TABLE partida ADD COLUMN espacio INTEGER NOT NULL DEFAULT 1 CHECK(espacio BETWEEN 1 AND 3)");
        db.execSQL("ALTER TABLE partida ADD COLUMN guardado INTEGER NOT NULL DEFAULT 0");
        db.execSQL("UPDATE partida SET guardado=actualizado");
        db.execSQL("DROP INDEX partida_usuario");
        db.execSQL("CREATE UNIQUE INDEX partida_usuario_espacio ON partida(usuario,espacio)");
        db.execSQL("ALTER TABLE inventario RENAME TO inventario_v5");
        db.execSQL("CREATE TABLE inventario (usuario INTEGER NOT NULL, espacio INTEGER NOT NULL CHECK(espacio BETWEEN 1 AND 3), articulo TEXT NOT NULL, cantidad INTEGER NOT NULL CHECK(cantidad>0 AND cantidad<=99), PRIMARY KEY(usuario,espacio,articulo))");
        db.execSQL("INSERT INTO inventario SELECT usuario,1,articulo,cantidad FROM inventario_v5");
        db.execSQL("DROP TABLE inventario_v5");
        db.execSQL("ALTER TABLE decoracion RENAME TO decoracion_v5");
        db.execSQL("CREATE TABLE decoracion (usuario INTEGER NOT NULL, espacio INTEGER NOT NULL CHECK(espacio BETWEEN 1 AND 3), lugar TEXT NOT NULL, articulo TEXT NOT NULL, PRIMARY KEY(usuario,espacio,lugar))");
        db.execSQL("INSERT INTO decoracion SELECT usuario,1,lugar,articulo FROM decoracion_v5");
        db.execSQL("DROP TABLE decoracion_v5");
    }
    private void crearHistoria(SQLiteDatabase db) {
        // Las partidas existentes no se interrumpen; pueden reproducir la historia desde el hogar.
        db.execSQL("ALTER TABLE partida ADD COLUMN intro_vista INTEGER NOT NULL DEFAULT 1");
        db.execSQL("ALTER TABLE partida ADD COLUMN intro_escena INTEGER NOT NULL DEFAULT 0");
    }
    private void crearInventario(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE inventario (usuario INTEGER NOT NULL, articulo TEXT NOT NULL, cantidad INTEGER NOT NULL CHECK(cantidad>0 AND cantidad<=99), PRIMARY KEY(usuario,articulo))");
        db.execSQL("CREATE TABLE decoracion (usuario INTEGER NOT NULL, lugar TEXT NOT NULL, articulo TEXT NOT NULL, PRIMARY KEY(usuario,lugar))");
    }
    public enum Operacion { COMPRAR, USAR, EQUIPAR, RETIRAR }
    // Guarda la compra o el uso de un objeto.
    public String modificarInventario(Operacion operacion,String id) {
        SQLiteDatabase db=getWritableDatabase(); db.beginTransaction();
        try {
            if(usuario<=0 || !existePartida()) throw new IllegalStateException("Inicia una partida antes de continuar.");
            Partida p=cargar(); String mensaje;
            switch(operacion) {
                case COMPRAR: mensaje=Tienda.comprar(p,id); break;
                case USAR:
                    if("jabon".equals(id) && (p.estancia!=1 || p.reconstruccion.zona()!=0))throw new IllegalStateException("Ve a la ducha para usar el jabón.");
                    if(Tienda.articulo(id).tipo==Articulo.Tipo.ALIMENTO && (p.estancia!=2 || p.reconstruccion.zona()!=0))throw new IllegalStateException("Ve al comedor para servir tu comida.");
                    mensaje=Tienda.usar(p,id,System.currentTimeMillis()); break;
                case EQUIPAR:
                    if(p.reconstruccion.restos(p.reconstruccion.zona())>0) throw new IllegalStateException("Primero limpia esta zona.");
                    p.inventario.equipar(id); mensaje=Tienda.articulo(id).nombre+" colocado en "+Reconstruccion.ZONAS[p.reconstruccion.zona()]+"."; break;
                case RETIRAR:
                    Articulo.Lugar lugar=Articulo.Lugar.valueOf(id); p.inventario.retirar(lugar);
                    mensaje="Decoración retirada de "+lugar.nombre+". Sigue en tu inventario."; break;
                default: throw new IllegalArgumentException("Operación desconocida.");
            }
            guardar(p); db.setTransactionSuccessful();AudioJuego.efecto(operacion==Operacion.COMPRAR?"comprar":operacion==Operacion.USAR?(id.equals("jabon")?"ducha":Tienda.articulo(id).tipo==Articulo.Tipo.ALIMENTO?(id.equals("sandwich")?"comer":"beber"):"curar"):"seleccion"); return mensaje;
        } finally { db.endTransaction(); }
    }
    private void crearMinijuegos(SQLiteDatabase db) {
        for(String campo : new String[]{"record_memoria","record_piezas","victorias_memoria","victorias_piezas","partidas_jugadas","tipo_ronda"})
            db.execSQL("ALTER TABLE partida ADD COLUMN " + campo + " INTEGER NOT NULL DEFAULT 0");
        db.execSQL("ALTER TABLE partida ADD COLUMN ronda_activa TEXT NOT NULL DEFAULT ''");
    }
    // Prepara una ronda y guarda su estado.
    public String iniciarMinijuego(int tipo) {
        if(!RondaMinijuego.valido(tipo)) throw new IllegalArgumentException("Juego desconocido");
        SQLiteDatabase db=getWritableDatabase(); db.beginTransaction();
        try {
            if(!existePartida()) throw new IllegalStateException("Primero crea una partida.");
            Partida p=cargar(); String problema=p.impedimentoMinijuego(System.currentTimeMillis());
            if(problema!=null) throw new IllegalStateException(problema);
            p.personaje.necesidades.cambiar(0,0,-12,0,0);
            p.rondaActiva=java.util.UUID.randomUUID().toString(); p.tipoRonda=tipo;
            guardar(p); db.setTransactionSuccessful(); return p.rondaActiva;
        } finally { db.endTransaction(); }
    }
    // Aplica el resultado de la ronda y guarda la partida.
    public boolean finalizarMinijuego(String token,int tipo,int puntos,boolean victoria) {
        SQLiteDatabase db=getWritableDatabase(); db.beginTransaction();
        try {
            Partida p=cargar(); boolean aplicado=p.premiar(token,tipo,puntos,victoria);
            if(aplicado) guardar(p); db.setTransactionSuccessful(); return aplicado;
        } finally { db.endTransaction(); }
    }
    // Crea una cuenta con la contraseña protegida.
    public long registrar(String nombre, String clave) {
        byte[] sal = ClaveLocal.nuevaSal();
        ContentValues v = new ContentValues(); v.put("nombre", nombre); v.put("sal", sal); v.put("hash", ClaveLocal.derivar(clave, sal));
        return getWritableDatabase().insertWithOnConflict("usuarios", null, v, SQLiteDatabase.CONFLICT_IGNORE);
    }
    // Comprueba el usuario y la contraseña para iniciar sesión.
    public long autenticar(String nombre, String clave) {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT id,sal,hash FROM usuarios WHERE nombre=?", new String[]{nombre})) {
            if (c.moveToFirst() && ClaveLocal.verificar(clave, c.getBlob(1), c.getBlob(2))) return c.getLong(0);
        }
        return -1;
    }
    public boolean usuarioExiste(long id) {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT id FROM usuarios WHERE id=?", new String[]{Long.toString(id)})) { return id > 0 && c.moveToFirst(); }
    }
    public boolean existePartida() { return existePartida(usuario); }
    public boolean existePartida(long id) {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT id FROM partida WHERE usuario=? AND espacio=?", new String[]{Long.toString(id),Integer.toString(id==0?1:espacio)})) { return c.moveToFirst(); }
    }
    // Intenta recuperar los datos de una partida anterior.
    public boolean recuperarAnterior() {
        SQLiteDatabase db=getWritableDatabase(); db.beginTransaction();
        try {
            if(usuario<=0 || existePartida()) return false;
            ContentValues v=new ContentValues(); v.put("usuario",usuario); v.put("espacio",espacio);
            boolean recuperada=db.update("partida",v,"usuario=0 AND espacio=1",null)==1;
            if(recuperada) { db.update("inventario",v,"usuario=0 AND espacio=1",null); db.update("decoracion",v,"usuario=0 AND espacio=1",null); }
            db.setTransactionSuccessful(); return recuperada;
        } finally { db.endTransaction(); }
    }
    /** Borra sólo la partida de este espacio, con su inventario y decoración. Los otros espacios no cambian. */
    public void borrarPartida() {
        if(usuario<=0) throw new IllegalStateException("Inicia sesión antes de borrar una partida.");
        SQLiteDatabase db=getWritableDatabase(); db.beginTransaction();
        try {
            String[] args=filtro();
            db.delete("partida","usuario=? AND espacio=?",args);
            db.delete("inventario","usuario=? AND espacio=?",args);
            db.delete("decoracion","usuario=? AND espacio=?",args);
            db.setTransactionSuccessful();
        } finally { db.endTransaction(); }
    }
    // Lee la partida del usuario y espacio seleccionados.
    public Partida cargar() {
        Partida p = new Partida(System.currentTimeMillis());
        try (Cursor c = getReadableDatabase().rawQuery("SELECT * FROM partida WHERE usuario=? AND espacio=?", filtro())) {
            if (c.moveToFirst()) {
                p.personaje.nombre = c.getString(1);
                Necesidades n = p.personaje.necesidades;
                n.alimentacion = c.getDouble(2); n.felicidad = c.getDouble(3); n.energia = c.getDouble(4);
                n.higiene = c.getDouble(5); n.salud = c.getDouble(6);
                p.monedas = c.getInt(7); p.experiencia = c.getInt(8); p.ultimaActualizacion = c.getLong(9);
                p.descansoHasta = c.getLong(10); p.ultimaAccion = c.getLong(11);
                p.recordMemoria=c.getInt(c.getColumnIndexOrThrow("record_memoria"));
                p.recordPiezas=c.getInt(c.getColumnIndexOrThrow("record_piezas"));
                p.victoriasMemoria=c.getInt(c.getColumnIndexOrThrow("victorias_memoria"));
                p.victoriasPiezas=c.getInt(c.getColumnIndexOrThrow("victorias_piezas"));
                p.partidasJugadas=c.getInt(c.getColumnIndexOrThrow("partidas_jugadas"));
                p.tipoRonda=c.getInt(c.getColumnIndexOrThrow("tipo_ronda"));
                p.rondaActiva=c.getString(c.getColumnIndexOrThrow("ronda_activa"));
                p.historia.restaurar(c.getInt(c.getColumnIndexOrThrow("intro_vista"))==1,c.getInt(c.getColumnIndexOrThrow("intro_escena")));
                p.ultimoGuardado=c.getLong(c.getColumnIndexOrThrow("guardado"));
                p.reconstruccion.restaurar(c.getString(c.getColumnIndexOrThrow("reconstruccion")));
                p.vestuario.restaurar(c.getString(c.getColumnIndexOrThrow("vestuario")));
                p.barbatron.restaurar(c.getString(c.getColumnIndexOrThrow("barbatron")));
                p.dexo.restaurar(c.getString(c.getColumnIndexOrThrow("dexo")));
                p.dream.restaurar(c.getString(c.getColumnIndexOrThrow("dream")));
                p.clone.restaurar(c.getString(c.getColumnIndexOrThrow("clonadora")));
                p.protocore.restaurar(c.getString(c.getColumnIndexOrThrow("protocore")));
                p.defensa.restaurar(c.getString(c.getColumnIndexOrThrow("defensa")));
                p.proyectos.restaurar(c.getString(c.getColumnIndexOrThrow("proyectos")));
                p.quimica.restaurar(c.getString(c.getColumnIndexOrThrow("quimica")));
                p.carrito.restaurar(c.getString(c.getColumnIndexOrThrow("carrito")));
                p.banoHasta=c.getLong(c.getColumnIndexOrThrow("bano_hasta"));
                p.estancia=c.getInt(c.getColumnIndexOrThrow("estancia"));
                p.comerHasta=c.getLong(c.getColumnIndexOrThrow("comer_hasta"));
                p.comidaActiva=c.getString(c.getColumnIndexOrThrow("comida_activa"));
                // Los descansos activos de versiones anteriores pasan al nuevo sueño manual.
                if(p.descansoHasta>System.currentTimeMillis()) p.descansoHasta=Long.MAX_VALUE;
            }
        }
        try(Cursor c=getReadableDatabase().rawQuery("SELECT articulo,cantidad FROM inventario WHERE usuario=? AND espacio=?",filtro())) {
            while(c.moveToNext()) p.inventario.agregar(c.getString(0),c.getInt(1));
        }
        try(Cursor c=getReadableDatabase().rawQuery("SELECT articulo,zona FROM decoracion WHERE usuario=? AND espacio=?",filtro())) {
            while(c.moveToNext()){p.inventario.zona(c.getInt(1));p.inventario.equipar(c.getString(0));}
        }
        p.inventario.zona(p.reconstruccion.zona());p.actualizar(System.currentTimeMillis()); return p;
    }
    // Guarda el progreso actual en la base de datos.
    public void guardar(Partida p) {
        if (usuario <= 0) throw new IllegalStateException("Inicia sesión antes de guardar");
        SQLiteDatabase db=getWritableDatabase(); db.beginTransaction();
        try {
        ContentValues v = new ContentValues(); v.put("usuario", usuario); v.put("nombre", p.personaje.nombre);
        long guardado=System.currentTimeMillis(); v.put("espacio",espacio); v.put("guardado",guardado);
        double[] valores = p.personaje.necesidades.valores();
        String[] campos = {"alimentacion", "felicidad", "energia", "higiene", "salud"};
        for (int i=0; i<5; i++) v.put(campos[i], valores[i]);
        v.put("monedas", p.monedas); v.put("experiencia", p.experiencia); v.put("actualizado", p.ultimaActualizacion);
        v.put("descanso", p.descansoHasta); v.put("accion", p.ultimaAccion);
        v.put("record_memoria",p.recordMemoria); v.put("record_piezas",p.recordPiezas);
        v.put("victorias_memoria",p.victoriasMemoria); v.put("victorias_piezas",p.victoriasPiezas);
        v.put("partidas_jugadas",p.partidasJugadas); v.put("tipo_ronda",p.tipoRonda); v.put("ronda_activa",p.rondaActiva);
        v.put("intro_vista",p.historia.introduccionVista?1:0); v.put("intro_escena",p.historia.escena);
        v.put("reconstruccion",p.reconstruccion.guardar());
        v.put("vestuario",p.vestuario.guardar());
        v.put("proyectos",p.proyectos.guardar());
        v.put("defensa",p.defensa.guardar());
        v.put("barbatron",p.barbatron.guardar());
        v.put("dexo",p.dexo.guardar());
        v.put("dream",p.dream.guardar());v.put("clonadora",p.clone.guardar());v.put("protocore",p.protocore.guardar());
        v.put("quimica",p.quimica.guardar());
        v.put("carrito",p.carrito.guardar());
        v.put("bano_hasta",p.banoHasta);
        v.put("estancia",p.estancia);v.put("comer_hasta",p.comerHasta);v.put("comida_activa",p.comidaActiva);
        if(db.insertWithOnConflict("partida", null, v, SQLiteDatabase.CONFLICT_REPLACE)<0)
            throw new IllegalStateException("No se pudo guardar la partida.");
        String[] args=filtro();
        db.delete("inventario","usuario=? AND espacio=?",args); db.delete("decoracion","usuario=? AND espacio=?",args);
        for(java.util.Map.Entry<String,Integer> entrada:p.inventario.cantidades().entrySet()) {
            ContentValues item=new ContentValues(); item.put("usuario",usuario); item.put("articulo",entrada.getKey()); item.put("cantidad",entrada.getValue());
            item.put("espacio",espacio);
            db.insertOrThrow("inventario",null,item);
        }
        for(java.util.Map.Entry<Integer,java.util.EnumMap<Articulo.Lugar,String>> zona:p.inventario.todas().entrySet()) for(java.util.Map.Entry<Articulo.Lugar,String> entrada:zona.getValue().entrySet()) {
            ContentValues item=new ContentValues(); item.put("usuario",usuario); item.put("zona",zona.getKey());item.put("lugar",entrada.getKey().name()); item.put("articulo",entrada.getValue());
            item.put("espacio",espacio);
            db.insertOrThrow("decoracion",null,item);
        }
        db.setTransactionSuccessful();
        p.ultimoGuardado=guardado;
        } finally { db.endTransaction(); }
    }
}
