# Script usado para integrar el combate; no hace falta ejecutarlo otra vez.
from pathlib import Path
root=Path(__file__).resolve().parents[1]
java=root/'app/src/main/java/com/actividad/proyectojuego'
def edit(path,a,b):
    s=path.read_text(encoding='utf-8');assert a in s,(path,a);path.write_text(s.replace(a,b,1),encoding='utf-8')
edit(java/'Partida.java','public class Partida {','public class Partida {\n    public final DefensaCiudad defensa=new DefensaCiudad();')
edit(java/'Partida.java','return banoHasta>ahora','return defensa.enCombate() || banoHasta>ahora')
r=java/'RepositorioPartida.java'
edit(r,'super(c, archivo, null, 15)','super(c, archivo, null, 16)')
edit(r,'        crearProyectos(db);','        crearProyectos(db);\n        crearDefensa(db);')
edit(r,'        if (oldVersion < 15) crearProyectos(db);','        if (oldVersion < 15) crearProyectos(db);\n        if (oldVersion < 16) crearDefensa(db);')
edit(r,'    private void crearProyectos(SQLiteDatabase db) {','''    private void crearDefensa(SQLiteDatabase db) {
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
    private void crearProyectos(SQLiteDatabase db) {''')
edit(r,'                p.proyectos.restaurar(', '                p.defensa.restaurar(c.getString(c.getColumnIndexOrThrow("defensa")));\n                p.proyectos.restaurar(')
edit(r,'        v.put("proyectos",p.proyectos.guardar());','        v.put("proyectos",p.proyectos.guardar());\n        v.put("defensa",p.defensa.guardar());')
edit(java/'ProyectosRobot.java','  int i=indice(id);if(accion', '  if(accion==3&&DefensaCiudad.combatiente(id))p.defensa.disponible(id,ahora);\n  int i=indice(id);if(accion')
edit(java/'DexoTransformer.java',' public String usar(Partida p,int nuevo,long ahora){',' public String usar(Partida p,int nuevo,long ahora){\n  p.defensa.disponible(1,ahora);')
edit(java/'MinijuegosActivity.java','        texto("Memoria del laboratorio",20,Color.WHITE);','        boton("Alerta: monstruos en la ciudad",()->startActivity(new Intent(this,DefensaCiudadActivity.class)));\n        texto("Memoria del laboratorio",20,Color.WHITE);')
edit(root/'app/src/main/AndroidManifest.xml','        <activity android:name=".MinijuegosActivity"','        <activity android:name=".DefensaCiudadActivity" android:exported="false" />\n        <activity android:name=".MinijuegosActivity"')
edit(root/'tools/verify_java.ps1',"'EntregaInventos')","'EntregaInventos','DefensaCiudad')")
e=java/'ExposicionActivity.java'
s=e.read_text(encoding='utf-8');line=next(l for l in s.splitlines() if 'private void computadoraCentral()' in l)
edit(e,line,line.replace('"Saludar"}', '"Saludar","Defensa de la ciudad / reconstrucción de robots"}').replace('else saludo();','else if(i==2)saludo();else abrir(DefensaCiudadActivity.class);'))
edit(e,'boton(viajes,"Minijuegos",()->abrir(MinijuegosActivity.class));','boton(viajes,"Minijuegos",()->abrir(MinijuegosActivity.class));\n  boton(panel,"Alerta de ciudad · Robots y reparaciones",()->abrir(DefensaCiudadActivity.class));')
