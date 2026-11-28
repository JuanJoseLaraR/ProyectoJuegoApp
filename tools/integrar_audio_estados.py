# Script usado durante el desarrollo para integrar audio y estados; no se necesita al jugar.
from pathlib import Path
r=Path(__file__).resolve().parents[1];j=r/'app/src/main/java/com/actividad/proyectojuego'
def edit(p,a,b):
 s=p.read_text(encoding='utf-8');assert a in s,(p,a);p.write_text(s.replace(a,b,1),encoding='utf-8')
edit(r/'app/src/main/AndroidManifest.xml','    <application','    <application android:name=".AudioJuego"')
edit(j/'ExposicionActivity.java','boton(panel,"Alerta de ciudad','boton(panel,"Música y sonidos",()->AudioJuego.ajustes(this));\n  boton(panel,"Alerta de ciudad')
edit(j/'HabitacionActivity.java','boton(panel,"Perfil y partida",this::menu);','boton(panel,"Perfil y partida",this::menu);\n        boton(panel,"Música y sonidos",()->AudioJuego.ajustes(this));')
edit(j/'DefensaCiudadActivity.java','private void mostrar(){','private void mostrar(){\n        AudioJuego.tema(partida.defensa.enCombate()?"batalla":"laboratorio");')
edit(j/'DefensaCiudadActivity.java','repo.operarDefensa(a,id,valor,partida.defensa.revision);','''int antes=partida.defensa.fase;repo.operarDefensa(a,id,valor,partida.defensa.revision);
        DefensaCiudad despues=repo.cargar().defensa;
        AudioJuego.efecto(a==3?(despues.fase==DefensaCiudad.DERROTA?"derrota":despues.fase==DefensaCiudad.VICTORIA?"victoria":antes==DefensaCiudad.DEXTER?"golpe":"impacto"):a==1?"construir":a==0?"alerta":"seleccion");
        if(despues.fase==DefensaCiudad.DERROTA&&antes!=DefensaCiudad.DERROTA)reloj.postDelayed(()->AudioJuego.efecto("monkey"),1600);''')
# Add effects only after successful operations. No effects during reads, drawing or failed purchases.
p=j/'RepositorioPartida.java';s=p.read_text(encoding='utf-8')
methods={
'modificarInventario':'AudioJuego.efecto(operacion==Operacion.COMPRAR?"comprar":operacion==Operacion.USAR?(id.equals("jabon")?"ducha":Tienda.articulo(id).tipo==Articulo.Tipo.ALIMENTO?(id.equals("sandwich")?"comer":"beber"):"curar"):"seleccion");',
'quimica':'AudioJuego.efecto(operacion==Mezcla.BEBER?"beber":"maquina");',
'habitacion':'AudioJuego.efecto(accion==Habitacion.DORMIR?"dormir":accion==Habitacion.COMPRAR_ROPA?"comprar":"seleccion");',
'reconstruir':'AudioJuego.efecto(obra==Obra.VISITAR?"seleccion":"construir");',
'operarProyecto':'AudioJuego.efecto(accion==0?"construir":accion==3?"maquina":"seleccion");',
'operarDexoTransformer':'AudioJuego.efecto(accion==0?"construir":"maquina");',
'operarBarbatron':'AudioJuego.efecto(accion==0?"construir":"maquina");',
'operarEspecial':'AudioJuego.efecto(accion==0?"construir":"maquina");',
'prepararBebida':'AudioJuego.efecto("maquina");',
'pedido':'AudioJuego.efecto("comprar");'}
for method,effect in methods.items():
 start=s.index('public String '+method+'(');end=s.index('finally',start);chunk=s[start:end]
 if 'db.setTransactionSuccessful();' in chunk:chunk=chunk.replace('db.setTransactionSuccessful();','db.setTransactionSuccessful();'+effect,1);s=s[:start]+chunk+s[end:]
p.write_text(s,encoding='utf-8')
edit(r/'tools/verify_java.ps1',"'DefensaCiudad')","'DefensaCiudad','EstadoVisualDexter')")
edit(r/'tools/verify_save_slots.ps1',"    Write-Output 'OK: migraciones v5-v15;",'''    Execute-Literals (Body 'crearDefensa')
    Assert-Query 'SELECT count(*) FROM partida WHERE defensa != \'\'' '0'
    [void][SlotSql]::Run($db,"UPDATE partida SET defensa='combate-guardado' WHERE usuario=7 AND espacio=3")
    Assert-Query 'SELECT espacio,defensa FROM partida WHERE usuario=7 ORDER BY espacio' '1|;2|;3|combate-guardado'
    Assert-Query 'SELECT length(defensa) FROM partida WHERE usuario=8' '0'
    Write-Output 'OK: migraciones v5-v16;''')
