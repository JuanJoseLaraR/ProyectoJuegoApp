# Comprueba migraciones y que las cuentas y partidas no se mezclen.
$ErrorActionPreference = 'Stop'
# Ejecuta el SQL real de migración en una base temporal en memoria de Windows.
if (-not ('SlotSql' -as [type])) {
    Add-Type -TypeDefinition @'
using System;
using System.Collections.Generic;
using System.Runtime.InteropServices;
public static class SlotSql {
    [UnmanagedFunctionPointer(CallingConvention.Cdecl)] public delegate int Row(IntPtr p,int count,IntPtr values,IntPtr names);
    [DllImport("winsqlite3.dll",CallingConvention=CallingConvention.Cdecl)] static extern int sqlite3_open16([MarshalAs(UnmanagedType.LPWStr)] string path,out IntPtr db);
    [DllImport("winsqlite3.dll",CallingConvention=CallingConvention.Cdecl)] static extern int sqlite3_exec(IntPtr db,[MarshalAs(UnmanagedType.LPUTF8Str)] string sql,Row row,IntPtr arg,out IntPtr error);
    [DllImport("winsqlite3.dll",CallingConvention=CallingConvention.Cdecl)] public static extern int sqlite3_close(IntPtr db);
    [DllImport("winsqlite3.dll",CallingConvention=CallingConvention.Cdecl)] static extern void sqlite3_free(IntPtr p);
    public static IntPtr Open() { IntPtr db; if(sqlite3_open16(":memory:",out db)!=0) throw new Exception("No se pudo abrir SQLite"); return db; }
    public static string[] Run(IntPtr db,string sql) {
        var rows=new List<string>();
        Row callback=(p,n,values,names)=>{
            var cells=new string[n];
            for(int i=0;i<n;i++) cells[i]=Marshal.PtrToStringAnsi(Marshal.ReadIntPtr(values,i*IntPtr.Size))??"NULL";
            rows.Add(String.Join("|",cells)); return 0;
        };
        IntPtr error; int status=sqlite3_exec(db,sql,callback,IntPtr.Zero,out error);
        if(status!=0) { string message=Marshal.PtrToStringAnsi(error); sqlite3_free(error); throw new Exception(message); }
        GC.KeepAlive(callback); return rows.ToArray();
    }
}
'@
}
$source = [IO.File]::ReadAllText((Join-Path $PSScriptRoot '..\app\src\main\java\com\actividad\proyectojuego\RepositorioPartida.java'))
function Body([string]$method) {
    $match = [regex]::Match($source, '(?s)(?:public|private) void '+$method+'\(SQLiteDatabase db\) \{(.*?)\r?\n    \}')
    if (-not $match.Success) { throw "No se encontró $method" }
    return $match.Groups[1].Value
}
function Execute-Literals([string]$body) {
    foreach ($m in [regex]::Matches($body,'db\.execSQL\("([^"\r\n]*)"\);')) { [void][SlotSql]::Run($db,$m.Groups[1].Value) }
}
function Assert-Query([string]$sql,[string]$expected) {
    $actual = [SlotSql]::Run($db,$sql) -join ';'
    if ($actual -ne $expected) { throw "Esperado '$expected'; recibido '$actual'" }
}
$db = [SlotSql]::Open()
try {
    $base = [regex]::Match((Body 'onCreate'),'db\.execSQL\("([^"\r\n]*)"\);').Groups[1].Value
    [void][SlotSql]::Run($db,$base)
    Execute-Literals (Body 'crearCuentas')
    $juegos = Body 'crearMinijuegos'
    $campos = [regex]::Match($juegos,'new String\[\]\{([^}]+)\}').Groups[1].Value
    foreach($campo in [regex]::Matches($campos,'"([^"]+)"')) {
        [void][SlotSql]::Run($db,'ALTER TABLE partida ADD COLUMN '+$campo.Groups[1].Value+' INTEGER NOT NULL DEFAULT 0')
    }
    Execute-Literals $juegos
    Execute-Literals (Body 'crearInventario')
    Execute-Literals (Body 'crearHistoria')
    [void][SlotSql]::Run($db,"INSERT INTO partida(id,usuario,nombre,monedas,actualizado) VALUES(1,7,'Original',321,1000),(2,8,'Otra cuenta',777,2000)")
    [void][SlotSql]::Run($db,"INSERT INTO inventario VALUES(7,'sandwich',2),(7,'poster',1),(8,'sandwich',5)")
    [void][SlotSql]::Run($db,"INSERT INTO decoracion VALUES(7,'PARED','poster')")
    Execute-Literals (Body 'crearEspacios')
    Execute-Literals (Body 'crearReconstruccion')
    Execute-Literals (Body 'crearVestuario')
    Execute-Literals (Body 'crearQuimica')
    Execute-Literals (Body 'crearCarrito')
    Execute-Literals (Body 'crearCasa')
    Assert-Query 'SELECT usuario,estancia,comer_hasta,length(comida_activa) FROM partida ORDER BY usuario' '7|0|0|0;8|0|0|0'
    Assert-Query 'SELECT usuario,length(carrito),bano_hasta FROM partida ORDER BY usuario' '7|0|0;8|0|0'
    Assert-Query 'SELECT usuario,length(quimica) FROM partida ORDER BY usuario' '7|0;8|0'
    Assert-Query 'SELECT usuario,length(vestuario) FROM partida ORDER BY usuario' '7|0;8|0'
    Assert-Query 'SELECT usuario,length(reconstruccion) FROM partida ORDER BY usuario' '7|0;8|0'
    Assert-Query 'SELECT usuario,espacio,monedas,guardado FROM partida ORDER BY usuario' '7|1|321|1000;8|1|777|2000'
    Assert-Query 'SELECT usuario,espacio,articulo,cantidad FROM inventario ORDER BY usuario,articulo' '7|1|poster|1;7|1|sandwich|2;8|1|sandwich|5'
    Assert-Query 'SELECT usuario,espacio,lugar,articulo FROM decoracion' '7|1|PARED|poster'
    [void][SlotSql]::Run($db,"INSERT INTO partida(usuario,espacio,nombre,monedas) VALUES(7,2,'Segunda',222),(7,3,'Tercera',333)")
    [void][SlotSql]::Run($db,"INSERT INTO inventario VALUES(7,2,'sandwich',8),(7,3,'sandwich',9)")
    [void][SlotSql]::Run($db,"INSERT OR REPLACE INTO partida(usuario,espacio,nombre,monedas) VALUES(7,2,'Reinicio',100)")
    [void][SlotSql]::Run($db,'DELETE FROM inventario WHERE usuario=7 AND espacio=2')
    Assert-Query 'SELECT espacio,monedas FROM partida WHERE usuario=7 ORDER BY espacio' '1|321;2|100;3|333'
    Assert-Query "SELECT espacio,cantidad FROM inventario WHERE usuario=7 AND articulo='sandwich' ORDER BY espacio" '1|2;3|9'
    Assert-Query 'SELECT monedas FROM partida WHERE usuario=8' '777'
    [void][SlotSql]::Run($db,"UPDATE partida SET reconstruccion='estado-dormitorio' WHERE usuario=7 AND espacio=1")
    [void][SlotSql]::Run($db,"UPDATE partida SET reconstruccion='estado-robotica' WHERE usuario=7 AND espacio=3")
    Assert-Query 'SELECT espacio,reconstruccion FROM partida WHERE usuario=7 ORDER BY espacio' '1|estado-dormitorio;2|;3|estado-robotica'
    Assert-Query 'SELECT length(reconstruccion) FROM partida WHERE usuario=8' '0'
    [void][SlotSql]::Run($db,"UPDATE partida SET vestuario='1,7,2,0,1',descanso=9223372036854775807 WHERE usuario=7 AND espacio=1")
    Assert-Query 'SELECT espacio,vestuario FROM partida WHERE usuario=7 ORDER BY espacio' '1|1,7,2,0,1;2|;3|'
    Assert-Query 'SELECT descanso FROM partida WHERE usuario=7 AND espacio=1' '9223372036854775807'
    [void][SlotSql]::Run($db,"UPDATE partida SET quimica='1,1,3,2,1,1,0,0,0,3,1000000' WHERE usuario=7 AND espacio=1")
    Assert-Query 'SELECT espacio,length(quimica)>0 FROM partida WHERE usuario=7 ORDER BY espacio' '1|1;2|0;3|0'
    [void][SlotSql]::Run($db,"UPDATE partida SET carrito='1;sandwich:2;jabon:3',bano_hasta=6000 WHERE usuario=7 AND espacio=1")
    Assert-Query 'SELECT espacio,carrito,bano_hasta FROM partida WHERE usuario=7 ORDER BY espacio' '1|1;sandwich:2;jabon:3|6000;2||0;3||0'
    Assert-Query 'SELECT length(carrito),bano_hasta FROM partida WHERE usuario=8' '0|0'
    [void][SlotSql]::Run($db,"UPDATE partida SET estancia=2,comer_hasta=123456,comida_activa='batido' WHERE usuario=7 AND espacio=3")
    Assert-Query 'SELECT espacio,estancia,comer_hasta,comida_activa FROM partida WHERE usuario=7 ORDER BY espacio' '1|0|0|;2|0|0|;3|2|123456|batido'
    Assert-Query 'SELECT estancia,comer_hasta,length(comida_activa) FROM partida WHERE usuario=8' '0|0|0'
    $rechazado = $false
    try { [void][SlotSql]::Run($db,'INSERT INTO partida(usuario,espacio) VALUES(7,4)') } catch { $rechazado=$true }
    if(-not $rechazado) { throw 'Se aceptó un cuarto espacio' }
    [void][SlotSql]::Run($db,'BEGIN TRANSACTION')
    $cantidadRechazada = $false
    try {
        [void][SlotSql]::Run($db,'UPDATE partida SET monedas=monedas-8 WHERE usuario=7 AND espacio=1')
        [void][SlotSql]::Run($db,"INSERT INTO inventario VALUES(7,1,'batido',0)")
    } catch { $cantidadRechazada = $true }
    finally { [void][SlotSql]::Run($db,'ROLLBACK') }
    if(-not $cantidadRechazada) { throw 'Se aceptó una cantidad inválida' }
    Assert-Query 'SELECT monedas FROM partida WHERE usuario=7 AND espacio=1' '321'
    Execute-Literals (Body 'crearRegalos')
    Execute-Literals (Body 'crearDecorZonas')
    Execute-Literals (Body 'crearBarbatron')
    Execute-Literals (Body 'crearProyectos')
    Assert-Query "SELECT count(*) FROM partida WHERE proyectos != ''" '0'
    [void][SlotSql]::Run($db,"UPDATE partida SET proyectos='1,1,1,12000,0,0,0,0,0,0' WHERE usuario=7 AND espacio=2")
    Assert-Query "SELECT proyectos FROM partida WHERE usuario=7 AND espacio=2" '1,1,1,12000,0,0,0,0,0,0'
    Assert-Query "SELECT length(proyectos) FROM partida WHERE usuario=8" '0'
    Assert-Query "SELECT count(*) FROM partida WHERE barbatron IS NULL OR barbatron != ''" '0'
    [void][SlotSql]::Run($db,"UPDATE partida SET barbatron='1,1,1,3' WHERE usuario=7 AND espacio=1")
    Assert-Query 'SELECT espacio,barbatron FROM partida WHERE usuario=7 ORDER BY espacio' '1|1,1,1,3;2|;3|'
    Assert-Query 'SELECT length(barbatron) FROM partida WHERE usuario=8' '0'
    Assert-Query "SELECT count(*) FROM partida WHERE dexo != '' OR dream != '' OR clonadora != '' OR protocore != ''" '0'
    [void][SlotSql]::Run($db,"UPDATE partida SET dexo='1,1,1,2',dream='1,1,1,13000',clonadora='1,1,1,21000',protocore='1,1,1,31000' WHERE usuario=7 AND espacio=3")
    Assert-Query 'SELECT length(dexo),length(dream),length(clonadora),length(protocore) FROM partida WHERE usuario=8' '0|0|0|0'
    Assert-Query 'SELECT dexo,dream,clonadora,protocore FROM partida WHERE usuario=7 AND espacio=3' '1,1,1,2|1,1,1,13000|1,1,1,21000|1,1,1,31000'


    Assert-Query 'SELECT usuario,espacio,zona,lugar,articulo FROM decoracion' '7|1|1|PARED|poster'
    [void][SlotSql]::Run($db,"INSERT INTO decoracion VALUES(7,1,0,'PARED','pantalla')")
    Assert-Query 'SELECT zona,articulo FROM decoracion WHERE usuario=7 AND espacio=1 ORDER BY zona' '0|pantalla;1|poster'
    [void][SlotSql]::Run($db,"INSERT OR IGNORE INTO regalos VALUES(7,'redisenio_5000',1)")
    [void][SlotSql]::Run($db,"UPDATE partida SET monedas=monedas+5000 WHERE usuario=7 AND espacio=1 AND changes()=1")
    [void][SlotSql]::Run($db,"INSERT OR IGNORE INTO regalos VALUES(7,'redisenio_5000',3)")
    [void][SlotSql]::Run($db,"UPDATE partida SET monedas=monedas+5000 WHERE usuario=7 AND espacio=3 AND changes()=1")
    Assert-Query 'SELECT espacio,monedas FROM partida WHERE usuario=7 ORDER BY espacio' '1|5321;2|100;3|333'
    Assert-Query 'SELECT monedas FROM partida WHERE usuario=8' '777'
    Execute-Literals (Body 'crearDefensa')
    Assert-Query "SELECT count(*) FROM partida WHERE defensa != ''" '0'
    [void][SlotSql]::Run($db,"UPDATE partida SET defensa='combate-guardado' WHERE usuario=7 AND espacio=3")
    Assert-Query 'SELECT espacio,defensa FROM partida WHERE usuario=7 ORDER BY espacio' '1|;2|;3|combate-guardado'
    Assert-Query 'SELECT length(defensa) FROM partida WHERE usuario=8' '0'
    Write-Output 'OK: migraciones v5-v16; zonas, partidas y cuentas aisladas; regalo unico y rollback.'
} finally { [void][SlotSql]::sqlite3_close($db) }
