# Compila Java y ejecuta las pruebas de lógica del juego.
$ErrorActionPreference='Stop'
$raiz=Split-Path $PSScriptRoot -Parent
Push-Location $raiz
try {
    $jdk=Join-Path $env:ProgramFiles 'Android\Android Studio\jbr\bin'
    $cache=Join-Path $env:USERPROFILE '.gradle\caches\modules-2\files-2.1'
    $salida=Join-Path $raiz 'app\build\compile-check'
    $sdkLinea=Get-Content local.properties | Where-Object { $_ -like 'sdk.dir=*' } | Select-Object -First 1
    $sdk=$sdkLinea.Substring(8).Replace('\:',':').Replace('\\','\')
    $androidJar=Join-Path $sdk 'platforms\android-36.1\android.jar'
    if(-not (Test-Path -LiteralPath $androidJar)) { throw 'No se encontró el SDK indicado por local.properties' }
    $cp=@($androidJar)
    $cp+=Get-ChildItem $salida -Filter '*.jar' | Select-Object -ExpandProperty FullName
    foreach($grupo in @('androidx.lifecycle','androidx.annotation','androidx.savedstate','org.jetbrains.kotlin','androidx.navigationevent')) {
        $cp+=Get-ChildItem (Join-Path $cache $grupo) -Recurse -File -Filter '*.jar' | Where-Object {$_.Name -notmatch '(sources|javadoc)'} | Select-Object -ExpandProperty FullName
    }
    $fuentes=Get-ChildItem app\src\main\java\com\actividad\proyectojuego -Filter '*.java' | Select-Object -ExpandProperty FullName
    & "$jdk\javac.exe" -encoding UTF-8 -cp ($cp -join ';') -d $salida $fuentes
    if($LASTEXITCODE -ne 0){throw 'Fallo al compilar Java Android'}
    $junit=Get-ChildItem "$cache\junit\junit\4.13.2" -Recurse -Filter 'junit-4.13.2.jar' | Select-Object -First 1 -ExpandProperty FullName
    $hamcrest=Get-ChildItem "$cache\org.hamcrest\hamcrest-core\1.3" -Recurse -Filter 'hamcrest-core-1.3.jar' | Select-Object -First 1 -ExpandProperty FullName
    $salida=Join-Path $raiz 'app\build\logic-tests'
    $fuentes=@('Necesidades','Personaje','Partida','ClaveLocal','RondaMinijuego','Articulo','Inventario','Tienda','AnimacionDexter','Historia','EspaciosPartida','Reconstruccion','Vestuario','SecuenciaLibrero','Quimica','Carrito','SecuenciaBano','Bebidas','AnimacionComida','Recuperacion','ZoomLaboratorio','Barbatron','DexoTransformer','InventoEspecial','CatalogoInventos','ProyectosRobot','PlanoInventos','SecuenciaInvento','SecuenciaCompaneros','IconosPiezas','EntregaInventos','DefensaCiudad','EstadoVisualDexter','AvisosJuego','MomentoDia') | ForEach-Object {"app\src\main\java\com\actividad\proyectojuego\$_.java"}
    $pruebas=Get-ChildItem app\src\test\java\com\actividad\proyectojuego -Filter '*Test.java'
    $fuentes+=$pruebas | Select-Object -ExpandProperty FullName
    & "$jdk\javac.exe" -encoding UTF-8 -cp "$junit;$hamcrest" -d $salida $fuentes
    if($LASTEXITCODE -ne 0){throw 'Fallo al compilar pruebas'}
    $tests=$pruebas | ForEach-Object {"com.actividad.proyectojuego.$($_.BaseName)"}
    & "$jdk\java.exe" -cp "$salida;$junit;$hamcrest" org.junit.runner.JUnitCore $tests
    if($LASTEXITCODE -ne 0){throw 'Fallaron pruebas'}
    & "$PSScriptRoot\verify_save_slots.ps1"
} finally { Pop-Location }
