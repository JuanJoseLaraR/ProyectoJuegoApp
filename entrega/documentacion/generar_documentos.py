import sys,pathlib,re,textwrap,json,hashlib
HERE=pathlib.Path(__file__).resolve().parent
sys.path.insert(0,str(HERE/'.deps'))
from docx import Document
from docx.shared import Inches,Pt,RGBColor
from reportlab.platypus import SimpleDocTemplate,Paragraph,Spacer,PageBreak,Table,TableStyle,Image,Preformatted,KeepTogether
from reportlab.lib.styles import getSampleStyleSheet,ParagraphStyle
from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from PIL import Image as PILImage,ImageDraw,ImageFont
from xml.sax.saxutils import escape
ROOT=HERE.parent.parent
SRC=ROOT/'app/src/main/java/com/actividad/proyectojuego'
DATE='27 de noviembre de 2026'
AUTHOR='Juan José Lara Rodríguez'
PROF='Victor Ricardo Vargas Avila'
REPO='https://github.com/JuanJoseLaraR/ProyectoJuegoApp'
for name,f in [('Arial','arial.ttf'),('ArialBold','arialbd.ttf'),('Code','consola.ttf')]:
    pdfmetrics.registerFont(TTFont(name,'C:/Windows/Fonts/'+f))
styles=getSampleStyleSheet()
styles.add(ParagraphStyle(name='BodyX',fontName='Arial',fontSize=10,leading=14,spaceAfter=8))
styles.add(ParagraphStyle(name='SmallX',fontName='Arial',fontSize=8,leading=10,spaceAfter=6))
styles.add(ParagraphStyle(name='CellX',fontName='Arial',fontSize=8,leading=10))
styles.add(ParagraphStyle(name='TitleX',fontName='ArialBold',fontSize=26,leading=31,textColor=colors.HexColor('#493260'),spaceAfter=22))
styles.add(ParagraphStyle(name='HeadingX',fontName='ArialBold',fontSize=16,leading=20,textColor=colors.HexColor('#493260'),spaceBefore=12,spaceAfter=10))
styles.add(ParagraphStyle(name='SubX',fontName='ArialBold',fontSize=12,leading=16,spaceBefore=8,spaceAfter=7))
def source(cls):return (SRC/(cls+'.java')).read_text(encoding='utf-8-sig')
def method(cls,name):
    s=source(cls)
    match=re.search(r'(?m)^\s*(?:(?:public|private|protected|static|final|synchronized)\s+)*[\w<>\[\],?]+\s+'+re.escape(name)+r'\s*\([^)]*\)\s*\{',s)
    if not match:raise ValueError((cls,name))
    start=match.start();a=s.index('{',match.start());level=1;i=a+1;quote=None;slash=False
    while level:
        c=s[i]
        if quote:
            if slash:slash=False
            elif c=='\\':slash=True
            elif c==quote:quote=None
        elif c in '\"\'':quote=c
        elif c=='{':level+=1
        elif c=='}':level-=1
        i+=1
    return textwrap.dedent(s[start:i]).strip(),s[:start].count('\n')+1
class Report:
    def __init__(self,title,subtitle,stem):
        self.stem=stem;self.story=[];self.doc=Document()
        sec=self.doc.sections[0];sec.top_margin=Inches(.7);sec.bottom_margin=Inches(.65)
        self.doc.styles['Normal'].font.name='Calibri';self.doc.styles['Normal'].font.size=Pt(10)
        sec.header.paragraphs[0].text='PROYECTOJUEGO  /  LABORATORIO DE DEXTER'
        sec.footer.paragraphs[0].text=AUTHOR+' · '+DATE
        self.story += [Spacer(1,65),Paragraph('PROYECTOJUEGO',styles['SubX']),Paragraph(escape(title),styles['TitleX']),Paragraph(escape(subtitle),styles['BodyX']),Spacer(1,35)]
        self.doc.add_heading(title,0);self.doc.add_paragraph(subtitle)
        self.p('Alumno: '+AUTHOR);self.p('Profesor: '+PROF);self.p('Fecha: '+DATE)
        self.p('Aplicación Android: Laboratorio de Dexter — El Juego. Paquete: com.actividad.proyectojuego.')
        self.p('Versión documentada: código local y aplicación instalada revisados en esta fecha. Las limitaciones detectadas se señalan expresamente.')
        self.page()
    def p(self,s,small=False):
        self.story.append(Paragraph(escape(s).replace('\n','<br/>'),styles['SmallX' if small else 'BodyX']));self.doc.add_paragraph(s)
    def h(self,s,level=1):
        self.story.append(Paragraph(escape(s),styles['HeadingX' if level==1 else 'SubX']));self.doc.add_heading(s,level)
    def page(self):self.story.append(PageBreak());self.doc.add_page_break()
    def table(self,headers,rows,widths=None):
        data=[[Paragraph(escape(str(v)),styles['CellX']) for v in r] for r in [headers]+rows]
        tab=Table(data,colWidths=widths or [487/len(headers)]*len(headers),repeatRows=1,hAlign='LEFT')
        tab.setStyle(TableStyle([('BACKGROUND',(0,0),(-1,0),colors.HexColor('#E5DBEF')),('VALIGN',(0,0),(-1,-1),'TOP'),('GRID',(0,0),(-1,-1),.4,colors.HexColor('#B8AEC2')),('LEFTPADDING',(0,0),(-1,-1),6),('RIGHTPADDING',(0,0),(-1,-1),6),('TOPPADDING',(0,0),(-1,-1),6),('BOTTOMPADDING',(0,0),(-1,-1),6)]))
        self.story.extend([tab,Spacer(1,10)])
        t=self.doc.add_table(rows=1,cols=len(headers));t.style='Light Shading Accent 1'
        for c,v in zip(t.rows[0].cells,headers):c.text=str(v)
        for r in rows:
            for c,v in zip(t.add_row().cells,r):c.text=str(v)
    def code(self,s):
        wrapped='\n'.join('\n'.join(textwrap.wrap(l,width=98,replace_whitespace=False,drop_whitespace=False)) if len(l)>98 else l for l in s.splitlines())
        self.story.append(Preformatted(wrapped,ParagraphStyle('code',fontName='Code',fontSize=7.3,leading=9,spaceAfter=10)))
        p=self.doc.add_paragraph();r=p.add_run(s);r.font.name='Consolas';r.font.size=Pt(8)
    def fig(self,file,caption):
        path=HERE/'evidencias'/file
        if not path.exists():self.p('Evidencia pendiente: '+caption);return
        with PILImage.open(path) as im:w,h=im.size
        scale=min(487/w,400/h)
        self.story.append(Image(str(path),width=w*scale,height=h*scale));self.p(caption,True)
        self.doc.add_picture(str(path),width=Inches(min(6.6,w/h*5.2)));self.doc.add_paragraph(caption,'Caption')
    def finish(self):
        def footer(c,d):
            c.setFont('Arial',8);c.setFillColor(colors.HexColor('#665B70'));c.drawString(54,27,'ProyectoJuego · '+DATE);c.drawRightString(541,27,str(d.page))
        SimpleDocTemplate(str(HERE/(self.stem+'.pdf')),pagesize=(595,842),leftMargin=54,rightMargin=54,topMargin=45,bottomMargin=45).build(self.story,onFirstPage=footer,onLaterPages=footer)
        self.doc.save(HERE/(self.stem+'.docx'))

def uml(filename,boxes,edges,title):
    im=PILImage.new('RGB',(1500,1120),'white');d=ImageDraw.Draw(im)
    f=ImageFont.truetype('C:/Windows/Fonts/consola.ttf',21);b=ImageFont.truetype('C:/Windows/Fonts/arialbd.ttf',26)
    d.text((25,15),title,font=b,fill='#493260')
    positions={}
    for key,x,y,w,h,attrs,methods in boxes:
        positions[key]=(x,y,w,h)
        d.rectangle((x,y,x+w,y+h),fill='#FAF8FC',outline='#493260',width=3)
        d.rectangle((x,y,x+w,y+48),fill='#E5DBEF',outline='#493260',width=2)
        d.text((x+12,y+9),key,font=b,fill='#26212C')
        yy=y+60
        for s in attrs:d.text((x+10,yy),s,font=f,fill='#26212C');yy+=27
        d.line((x,yy+3,x+w,yy+3),fill='#493260',width=2);yy+=14
        for s in methods:d.text((x+10,yy),s,font=f,fill='#26212C');yy+=27
    for a,z,label in edges:
        x,y,w,h=positions[a];xx,yy,ww,hh=positions[z]
        start=(x+w/2,y+h);end=(xx+ww/2,yy)
        inheritance='extiende' in label
        if inheritance:
            start=(xx+ww/2,yy);end=(x+w/2,y+h)
        if yy<y+h:start=(x+w,y+h/2);end=(xx,yy+hh/2)
        mid=(start[1]+end[1])/2
        pts=[start,(start[0],mid),(end[0],mid),end]
        d.line(pts,fill='#77529C',width=3)
        if inheritance:
            d.polygon([end,(end[0]-12,end[1]+20),(end[0]+12,end[1]+20)],fill='white',outline='#77529C',width=3)
        else:
            d.line([(end[0]-8,end[1]-14),end,(end[0]+8,end[1]-14)],fill='#77529C',width=3)
            if 'contiene' in label:
                sx,sy=start;d.polygon([(sx,sy),(sx-7,sy+12),(sx,sy+24),(sx+7,sy+12)],fill='#77529C')
        d.text((min(start[0],end[0])+12,mid-26),'hereda' if inheritance else label,font=f,fill='#493260')
    d.text((25,1080),'+ público   - privado   ~ paquete  |  selección de miembros reales; no se muestran todos',font=f,fill='#555555')
    im.save(HERE/'evidencias'/filename)

uml('uml_nucleo.png',[
('Partida',420,65,650,330,['+ personaje: Personaje {final}','+ inventario: Inventario {final}','+ monedas: int = 100','+ experiencia: int = 0','+ ultimaActualizacion: long'],['+ actualizar(ahora: long): void','+ actuar(accion: int, ahora: long): String','+ nivel(): int']),
('Personaje',30,555,640,220,['+ nombre: String = "Dexter"','+ necesidades: Necesidades {final}'],['+ estado(dormido: boolean): String']),
('Inventario',820,555,650,270,['- cantidades: Map<String,Integer>','- zona: int = 1'],['+ cantidad(id: String): int','+ agregar(id: String, cantidad: int): void','+ equipar(id: String): void']),
('Necesidades',30,850,760,210,['+ alimentacion, felicidad, energia: double','+ higiene, salud: double'],['+ cambiar(a,f,e,h,s: double): void','+ transcurrir(horas: double, duerme: boolean): void'])
],[('Partida','Personaje','1 contiene 1'),('Partida','Inventario','1 contiene 1'),('Personaje','Necesidades','1 contiene 1')],'UML 1 · Estado de la partida (asociaciones dirigidas)')
uml('uml_tienda.png',[
('Tienda',30,65,700,300,['- CATALOGO: List<Articulo> {static final}'],['+ catalogo(): List<Articulo> {static}','+ articulo(id: String): Articulo {static}','+ comprar(p: Partida, id: String): String','+ usar(p: Partida, id: String,','  ahora: long): String']),
('Articulo',820,65,650,300,['+ id, nombre, descripcion: String','+ tipo: Tipo','+ precio, nivel: int','+ lugar: Lugar'],['+ decoracion(): boolean']),
('Inventario',30,580,700,250,['- cantidades: Map<String,Integer>','- zonas: Map<Integer,EnumMap<Lugar,String>>'],['+ consumir(id: String): void','+ equipar(id: String): void','+ retirar(lugar: Articulo.Lugar): void']),
('RondaMinijuego',820,580,650,330,['+ tipo: int {final}','+ token: String {final}','+ secuencia: ArrayList<Integer>','+ puntos, rondas, paso: int','+ terminada, victoria: boolean'],['+ pulsarMemoria(boton: int): void','+ pulsarPieza(boton: int): void','+ agotarTiempo(): void'])
],[('Tienda','Articulo','catálogo: 0..*'),('Tienda','Inventario','usa por Partida')],'UML 2 · Tienda, inventario y minijuegos')
uml('uml_persistencia.png',[
('SQLiteOpenHelper',30,65,680,175,[],['+ getWritableDatabase(): SQLiteDatabase','+ close(): void']),
('RepositorioPartida',30,460,680,340,['- usuario: long {final}','- espacio: int {final}'],['+ cargar(): Partida','+ guardar(p: Partida): void','+ registrar(nombre: String,','  clave: String): long','+ autenticar(nombre: String,','  clave: String): long']),
('DefensaCiudad',790,65,680,340,['- blindaje, armas: int[4]','- repararHasta: long[4]','+ fase, vidaRobot, vidaMonstruo: int','+ revision: int'],['+ iniciar(p: Partida, id: int,','  monstruo: int, ahora: long): void','+ golpear(p: Partida, ahora: long): void','+ guardar(): String']),
('NotificacionesJuego',790,580,680,270,['+ CANAL_ROBOTS: String {static final}','+ CANAL_NECESIDADES: String {static final}'],['+ crearCanales(c: Context): void','+ permitido(c: Context): boolean','+ revisar(contexto: Context): void'])
],[('SQLiteOpenHelper','RepositorioPartida','RepositorioPartida extiende al superior')],'UML 3 · Persistencia y servicios (herencia indicada por texto)')

tech=Report('Documentación técnica','Arquitectura, modelo de datos, lógica y mantenimiento','Documentacion_tecnica_ProyectoJuego')
tech.h('Contenido')
for s in ['1. Introducción y alcance','2. Tecnologías utilizadas','3. Estructura real del proyecto','4. Diagramas de clases UML','5. Modelo de datos','6. Código fuente y métodos','7. Persistencia y recuperación','8. Problemas encontrados y soluciones','9. Guía de modificaciones y requisitos pendientes','10. Repositorio y referencias internas']:tech.p(s)
tech.h('1. Introducción y alcance')
tech.p('Laboratorio de Dexter es una aplicación nativa de cuidado de personaje, exploración y reconstrucción de escenarios. El jugador mantiene alimentación, felicidad, energía, higiene y salud; administra monedas y objetos; participa en minijuegos y construye inventos inspirados en el personaje. La presentación utiliza escenarios y sprites en pixel art, animaciones y sonido.')
tech.p('El desarrollo se organizó alrededor de clases de dominio Java y pantallas Android. Primero se establecieron las necesidades y acciones del personaje; después se incorporaron cuentas locales, guardado por espacios, tienda, personalización y reconstrucción. Los inventos, compañeros animados, combate y avisos amplían esa base. Esta descripción corresponde a la estructura y evolución observables en el código y sus migraciones, no a una bitácora de fechas de implementación.')
tech.p('Se aplican programación orientada a objetos, encapsulamiento, composición, herencia, colecciones, excepciones, estructuras condicionales, ciclos, aritmética de tiempo, persistencia SQL, transacciones, eventos de interfaz y pruebas unitarias. Las funciones centrales no necesitan un servidor: las cuentas y partidas son locales al dispositivo.')
tech.p('Límite actual: existen personalización, niveles, avisos e inventos, pero no se localizaron clases, tablas ni flujos de misiones diarias/permanentes o evolución final por decisiones. Los cambios de barba, cara y vestuario son cosméticos; no equivalen a las dos evoluciones alternativas solicitadas. Esos requisitos se documentan como pendientes y no como funciones terminadas.')
tech.h('2. Tecnologías utilizadas')
tech.table(['Tecnología / versión','Finalidad en el proyecto'],[
['Android Studio','IDE utilizado para organizar el módulo app, editar Java/XML y visualizar el Samsung conectado en Running Devices.'],
['Java 11 (compatibilidad de fuente y destino)','Lenguaje principal. Las clases de dominio separan reglas de negocio de Canvas y Activities.'],
['Android SDK 36.1; targetSdk 36; minSdk 29','Compilación y API objetivo configuradas en app/build.gradle.kts. Instalación mínima: Android 10 (API 29).'],
['Android Gradle Plugin 9.3.3 y Gradle 9.5.0','Construcción del APK, resolución de recursos y dependencias. Versiones declaradas en TOML y wrapper.'],
['AppCompat 1.8.0; Activity KTX 1.13.0','Compatibilidad de Activities y bibliotecas AndroidX. La dependencia KTX no convierte las clases del juego en Kotlin.'],
['Material 1.14.0; ConstraintLayout 2.2.2','Componentes de interfaz y soporte de layouts. Varias pantallas se construyen programáticamente en Java.'],
['SQLite / SQLiteOpenHelper, esquema 16','Cuentas, partidas, inventario y decoraciones. Migraciones incrementales y transacciones.'],
['SharedPreferences','Sesión, espacio seleccionado, preferencias de audio y control de notificaciones ya emitidas.'],
['Canvas, Bitmap, Paint, Rect y RectF','Dibujo de escenas, recorte de atlas de sprites, escalado, animaciones e interacción sobre objetos.'],
['MediaPlayer y SoundPool','Música de ambiente y efectos cortos, gestionados por AudioJuego.'],
['AlarmManager, NotificationChannel y BroadcastReceiver','Avisos de necesidades bajas y reconstrucción de robots, con permiso POST_NOTIFICATIONS.'],
['JUnit 4.13.2; AndroidX Test 1.3.0; Espresso 3.7.0','Pruebas unitarias y dependencias de pruebas instrumentadas. No se confunde su presencia con ejecución en teléfono.'],
['ADB y PowerShell','Conexión del dispositivo, navegación de prueba, compilación Java auxiliar y verificación de migraciones.']],[160,327])
tech.p('Equipo usado en las evidencias: Samsung SM-A356E, Android 16; Android Studio lo muestra como API 36.1. La fecha visible en el escritorio y la fecha del reporte corresponden al 27 de noviembre de 2026.')
tech.h('3. Estructura real del proyecto')
tech.fig('08_studio_habitacion.png','Figura 1a. Android Studio: módulo app, manifiestos, código Java, assets y dispositivo conectado. Captura real de la sesión.')
tech.fig('09_studio_dormir_confirmacion.png','Figura 1b. Recursos res: drawable, layout, mipmap y values; junto al código de MainActivity y la confirmación de descanso.')
tech.table(['Ruta / componente','Función'],[
['app/src/main/java/com/actividad/proyectojuego/','Clases del juego, Activities, vistas, reglas y repositorio. Es el paquete principal.'],
['Activities','PortadaActivity presenta el juego; InicioActivity gestiona cuentas y espacios; CargaActivity recupera datos; MainActivity coordina el laboratorio; HabitacionActivity, BanoActivity y ComedorActivity cubren cuidados. TiendaActivity/PcActivity muestran compras; MinijuegosActivity y DefensaCiudadActivity gestionan retos.'],
['Clases Java de dominio','Partida, Personaje, Necesidades, Inventario, Tienda, RondaMinijuego, Reconstruccion, Barbatron, ProyectosRobot y DefensaCiudad conservan y transforman el estado.'],
['Vistas Java','PanoramaLaboratorio, HabitacionView, BanoView, ComedorView, CiudadCombateView y clases Sprite dibujan escenarios y personajes.'],
['app/src/main/res/layout/','Layouts XML. La existencia de activity_main.xml no significa que toda la interfaz se defina allí: hay creación programática de vistas.'],
['res/values/, values-night/','Cadenas, temas, colores e identificadores.'],
['res/drawable*, mipmap*/','Fondos y formas XML, iconos y recursos gráficos empaquetados. Los mipmap definen el icono de inicio.'],
['app/src/main/assets/','Sprites PNG, escenarios, atlas de estados, inventos y archivos de audio. Se leen mediante AssetManager.'],
['AndroidManifest.xml','Registra Activities, Application AudioJuego, AvisosReceiver, iconos, tema y permisos. PortadaActivity es MAIN/LAUNCHER y exportada; las pantallas internas no lo son.'],
['build.gradle.kts y app/build.gradle.kts','Plugins y configuración del módulo, SDK, versión de app, Java y dependencias.'],
['gradle/libs.versions.toml','Catálogo de versiones y alias de bibliotecas.'],
['settings.gradle.kts, gradle.properties, wrapper/','Módulos/repositorios, propiedades de compilación y distribución de Gradle.'],
['local.properties','Ruta local del SDK; debe ajustarse en otra computadora y no publicarse como configuración universal.'],
['app/src/test/ y app/src/androidTest/','Pruebas JVM y pruebas que requieren Android, respectivamente.'],
['tools/ y GUIA_DEL_PROYECTO.md','Verificadores auxiliares y guía simple de archivos. entrega/ contiene artefactos; sus respaldos privados no se deben publicar.']],[175,312])
tech.p('Flujo de una acción: la Activity recibe el toque, llama al modelo o al repositorio, valida restricciones, cambia la Partida y guarda en una transacción; después actualiza los indicadores y el dibujo. Las excepciones de dominio comunican acciones no permitidas sin aplicar una compra o consumo parcial.')
tech.h('4. Diagramas de clases UML')
tech.p('Los diagramas presentan una selección de clases y miembros reales del código. Las flechas representan relaciones dirigidas rotuladas; la herencia de SQLiteOpenHelper se indica expresamente. No se añaden Mision o Evolucion porque no existen en la versión inspeccionada. Los métodos estáticos de Tienda y NotificacionesJuego se detallan en el catálogo de métodos.')
for f,cap in [('uml_nucleo.png','Figura 2. Partida compone Personaje e Inventario; Personaje compone Necesidades.'),('uml_tienda.png','Figura 3. Catálogo de artículos, inventario y estado de una ronda.'),('uml_persistencia.png','Figura 4. Persistencia, estado del combate y notificaciones.')]:tech.fig(f,cap)
tech.table(['Relación real','Cardinalidad / significado'],[['Partida → Personaje, Inventario, DefensaCiudad','Una instancia de cada componente por partida; atributos final creados en Partida.'],['Personaje → Necesidades','Una instancia de Necesidades por personaje.'],['Tienda → Articulo','Catálogo estático de múltiples artículos; referencias por id.'],['Inventario → Articulo.Lugar','EnumMap por zona. Un artículo equipado por lugar dentro de cada zona.'],['RepositorioPartida → SQLiteOpenHelper','Herencia; implementa onCreate/onUpgrade y administra la conexión.'],['RepositorioPartida → Partida','cargar construye y devuelve una partida; guardar recibe y persiste una.'],['MainActivity → InterfazActivity → AppCompatActivity','Herencia para estilo compartido y ciclo de vida Android.'],['NotificacionesJuego → AvisosJuego / RepositorioPartida','Usa las reglas de aviso y lee el estado guardado.']])
tech.h('5. Modelo de datos')
tech.p('Valores iniciales extraídos de constructores y declaraciones. Una partida existente puede mostrar otros valores por recompensas, compras, entregas de objetos y tiempo transcurrido. Nivel es un valor calculado, no un segundo contador independiente.')
tech.table(['Dato','Tipo / inicial','Función'],[
['personaje.nombre','String / "Dexter"','Nombre mostrado; persistido como TEXT.'],['alimentacion','double / 80','Comida disponible, rango 0–100.'],['felicidad','double / 80','Ánimo y diversión, rango 0–100.'],['energia','double / 85','Acciones y descanso, rango 0–100.'],['higiene','double / 90','Limpieza del personaje, rango 0–100.'],['salud','double / 100','Condición de salud, rango 0–100.'],['monedas','int / 100','Saldo para artículos, obras y mejoras.'],['experiencia','int / 0','Progreso obtenido por cuidados y retos.'],['nivel()','int calculado / 1','min(5, 1 + experiencia / 100).'],['ultimaActualizacion','long / argumento ahora','Milisegundos de la última aplicación del deterioro.'],['descansoHasta','long / 0','0 despierto; Long.MAX_VALUE mientras el descanso manual continúa.'],['ultimaAccion, ultimoGuardado','long / 0','Espera entre acciones y fecha del guardado.'],['estancia','int / 0','0 habitación, 1 ducha, 2 comedor.'],['banoHasta, comerHasta','long / 0','Fin de acciones temporizadas.'],['comidaActiva','String / ""','Artículo usado en la animación del comedor.'],['inventario.cantidades','Map<String,Integer> / vacío','Unidades por id; máximo 99 consumibles y 1 decoración.'],['inventario.zonas','Map<Integer,EnumMap<Lugar,String>> / vacío','Decoración equipada por zona y lugar.'],['recordMemoria, recordPiezas','int / 0','Mejor puntuación registrada por minijuego.'],['victoriasMemoria, victoriasPiezas, partidasJugadas','int / 0','Conteo de resultados.'],['rondaActiva, tipoRonda','String "", int 0','Token y tipo para evitar recompensas duplicadas.'],['historia / reconstruccion / vestuario','Objetos nuevos','Escenas vistas, salas restauradas y atuendo seleccionado.'],['barbatron / dexo / dream / clone / protocore / proyectos','Objetos nuevos','Construcción, instalación y activación de inventos.'],['defensa','DefensaCiudad nueva','Vida, turnos, mejoras y plazos de reparación.'],['usuarios.sal / usuarios.hash','BLOB generado al registrar','Protección de contraseña con sal aleatoria y derivación.'],['Misiones','No implementado; sin valor inicial','Faltan definiciones, progreso diario/permanente y control de cobro.'],['Estado de evolución','No implementado; sin valor inicial','Faltan rutas finales, regla por decisiones y persistencia.']],[147,140,200])
tech.h('6. Código fuente y métodos')
tech.p('Los siguientes fragmentos se extraen directamente de los archivos del proyecto. Los saltos de línea pueden ajustarse al ancho de página. Cada ficha identifica parámetros, retorno, variables, operaciones y resultado; los métodos largos se señalan cuando se muestra un extracto.')
METHODS=[
('Necesidades','cambiar','Sistema de necesidades','a, f, e, h, s: double; cambios a aplicar','void','Suma cada parámetro al indicador correspondiente y llama a limitar. La función privada usa Math.max y Math.min para conservar 0–100. Resultado: cinco necesidades actualizadas sin desbordar el rango.'),
('Necesidades','transcurrir','Deterioro con el tiempo','horas: double; duerme: boolean','void','malasHoras estima el tiempo después de que alimentación cae por debajo de 20. Comida pierde 4/h; felicidad 2/h; higiene 2/h. Energía pierde 3/h despierto o recupera 20/h dormido. Salud pierde 5 por cada hora crítica calculada. Usa el operador ternario y cambiar para limitar resultados.'),
('Personaje','estado','Estado lógico del personaje','dormido: boolean','String','Prioriza Dormido; luego Enfermo con salud <40; Triste por felicidad <35, alimentación <25 o energía <20; Feliz por felicidad >=75 y alimentación >=60; en otro caso Normal. Las condiciones se evalúan en orden, por lo que pueden coexistir necesidades bajas pero se devuelve una etiqueta.'),
('Partida','actualizar','Tiempo fuera de la aplicación','ahora: long, milisegundos','void','Compara ahora con ultimaActualizacion. Divide el intervalo en sueño y vigilia usando min/max; convierte milisegundos a horas con 3600000.0 y aplica transcurrir a cada tramo. Si el reloj retrocede no concede recursos ni repite el intervalo.'),
('Partida','actuar','Interacciones con la mascota','accion: int; ahora: long','String','Despacha comida, baño y curación a Tienda.usar; dormir a dormir. Jugar consume 12 de energía y modifica tres indicadores más. Entrenar exige 15 de energía y 40 de salud, concede 10 monedas y 5 XP. Controla actividad ocupada, descanso y 3000 ms entre cuidados. Devuelve un mensaje para la interfaz.'),
('Partida','nivel','Niveles y experiencia','Sin parámetros','int','La división entera experiencia/100 añade un nivel por cada 100 XP. Math.min limita el resultado a cinco. La experiencia puede continuar creciendo, pero el nivel visible queda acotado.'),
('Partida','premiar','Monedas y recompensas','token: String; tipo y puntos: int; victoria: boolean','boolean','Rechaza tipos, tokens o puntuaciones inválidos. Suma puntos/2 monedas y puntos/5 XP, actualiza necesidades, récords y victorias. Vacía rondaActiva al terminar para impedir doble cobro. Devuelve true solo cuando aplicó la recompensa.'),
('Tienda','comprar','Compra de objetos','p: Partida; id: String','String (static)','Busca el Articulo; valida nivel, propiedad de decoraciones y saldo. Primero agrega al inventario, que valida su límite, y después resta precio: si no cabe, no se cobra. Devuelve el resumen de compra.'),
('Tienda','usar','Alimentar, bañar y curar','p: Partida; id: String; ahora: long','String (static)','Valida tipo de artículo, actividad, descanso, espera y existencias. El switch selecciona efectos; consumir resta una unidad. Jabón activa banoHasta, comida activa comerHasta y comidaActiva. Una acción válida concede 5 XP. Fórmula Total restaura las cinco necesidades.'),
('Inventario','equipar','Personalización de habitación','id: String','void','Comprueba que el artículo sea decoración, esté comprado y que su Lugar admita la zona. Lo retira de otras zonas y lo asigna al lugar actual. No consume el objeto ni cobra otra vez.'),
('Inventario','consumir','Control de existencias','id: String','void','Rechaza decoraciones o cantidades vacías. Si n es uno elimina la entrada; si es mayor guarda n−1. El mapa conserva únicamente objetos con unidades disponibles.'),
('RondaMinijuego','pulsarMemoria','Minijuego de memoria','boton: int','void','Ignora entradas mientras muestra la secuencia, después del final o en otro tipo. Compara el botón con secuencia[paso]. Un error pierde; acertar toda la secuencia suma ronda y 10 puntos. Cinco rondas terminan en victoria.'),
('RondaMinijuego','pulsarPieza','Minijuego recolector','boton: int','void','Un acierto suma 10 puntos y desactiva objetivo para no contarlo dos veces. Un fallo resta 5 sin bajar de cero y suma errores; cinco errores cierran la ronda.'),
('Barbatron','construir','Mecánica exclusiva: construir inventos','p: Partida; ahora: long','String','Verifica sala disponible, máquina no construida, energía >=10, salud >=40, 60 monedas y receta completa. Dos ciclos consumen las piezas requeridas; después descuenta monedas y necesidades y marca construido. No es una evolución final del personaje.'),
('DefensaCiudad','sortear','Mecánica exclusiva: combate de robots','mano, rival: int; ahora: long','void','Solo admite la fase SORTEO y manos 0–2. La diferencia modular decide quién empieza; empate conserva SORTEO. Programa el primer ataque a 900 ms e incrementa revision para controlar operaciones con estado antiguo.'),
('AvisosJuego','baja','Regla de alertas locales','necesidad: int; valor: double; duerme: boolean','boolean (static)','Compara valor con UMBRALES: 25 comida, 25 ánimo, 20 energía, 25 higiene y 40 salud. Mientras duerme suprime el aviso de energía porque se está recuperando. La emisión real se hace en NotificacionesJuego.'),
('NotificacionesJuego','crearCanales','Canales de notificación','c: Context','void (static)','Obtiene NotificationManager y crea robots_listos con importancia alta y necesidades_bajas con importancia normal. La creación repetida no duplica canales. POST_NOTIFICATIONS se solicita en tiempo de ejecución en Android 13 o superior.'),
('RepositorioPartida','autenticar','Acceso local','nombre y clave: String','long','Consulta parametrizada por nombre. ClaveLocal.verificar deriva y compara el hash con la sal guardada. Devuelve el id del usuario válido o −1. La contraseña no se almacena en texto claro.'),
('RepositorioPartida','guardar','Persistencia de la partida','p: Partida','void','Abre transacción, convierte propiedades en ContentValues y escribe partida. Reemplaza las filas de inventario y decoración del mismo usuario/espacio. Solo confirma al completar todas las operaciones; finalmente cierra la transacción. El método completo está en el archivo referido.'),
('RepositorioPartida','cargar','Recuperación del progreso','Sin parámetros','Partida','Crea el objeto, consulta por usuario/espacio, recupera indicadores y estados serializados y reconstruye inventario/decoración con cursores. Al final aplica actualizar con la hora actual. Se muestran el inicio y el cierre del método; las restauraciones intermedias se consultan en el archivo.')]
for idx,(cls,name,title,params,ret,desc) in enumerate(METHODS,1):
    tech.h(f'6.{idx}. {cls}.{name} — {title}',2)
    tech.p('Entrada: '+params+'. Retorno: '+ret+'.')
    tech.p(desc)
    code,line=method(cls,name)
    tech.p(f'Fuente: app/src/main/java/com/actividad/proyectojuego/{cls}.java, línea {line}.',True)
    if name in ('guardar','cargar'):
        ls=code.splitlines();code='\n'.join(ls[:16]+['// [Se omiten líneas intermedias en este extracto]']+ls[-12:])
    tech.code(code)
tech.h('6.21. Misiones y evolución por decisiones',2)
tech.p('No se incluye código ficticio: en la revisión no se encontraron implementaciones de misiones ni de evolución. No existen Mision.java, Evolucion.java, tablas equivalentes o pantallas de progreso y recompensa de esos sistemas. Por tanto, este apartado describe la brecha, no una función comprobada.')
tech.p('Para completar misiones se requiere definir tres diarias con reinicio por fecha y tres permanentes, contar eventos reales de cuidado/minijuegos/construcción y guardar progreso, finalización y cobro único por usuario/espacio. La recompensa debe aplicarse dentro de una transacción junto con la marca de cobro.')
tech.p('Para completar evolución se requiere acumular decisiones de cuidado, definir dos rutas finales con una regla medible, guardar la ruta elegida y aplicar su ventaja. La elección debe derivarse del historial, no del botón de vestuario. Harían falta clases, migración del esquema, recursos visuales y pruebas; son propuestas de implementación futura.')
tech.h('6.22. Elementos de programación identificados',2)
tech.table(['Elemento','Ejemplo real y finalidad'],[['Variables','monedas, experiencia y energia representan valores mutables.'],['Constantes','MEMORIA, PIEZAS y UMBRALES identifican reglas y tipos de reto.'],['Operadores','+= acumula recompensas; / calcula nivel y tiempo; % resuelve el sorteo; && y || combinan restricciones.'],['Condicionales','if impide compras sin saldo; switch de Tienda.usar aplica efectos por artículo.'],['Ciclos','for consume cantidades de receta y guarda mapas; while(cursor.moveToNext()) recupera filas.'],['Objetos y composición','Partida posee Personaje, Inventario y los estados de inventos.'],['Encapsulamiento','Mapas privados de Inventario; consultas devuelven vistas no modificables.'],['Herencia y sobrescritura','RepositorioPartida extiende SQLiteOpenHelper; Activities sobrescriben onCreate, onResume y onPause.'],['Excepciones','IllegalStateException expresa restricciones de juego; finally garantiza cierre de transacción.']])
tech.h('7. Persistencia y recuperación')
tech.p('La base retropet.db está en el almacenamiento privado de la aplicación. SQLiteOpenHelper usa versión 16. usuarios almacena identidad, sal y hash; partida conserva un registro por usuario/espacio; inventario registra cantidades; decoracion registra zona y lugar; regalos impide entregas repetidas. Hay tres espacios de guardado por cuenta.')
tech.p('Los estados de reconstrucción, vestuario, química, carrito, inventos y defensa se serializan como texto dentro de partida mediante guardar()/restaurar(). No se usa Room ni Firebase. Los objetos de colección de inventario y decoración se guardan como filas estructuradas, no únicamente dentro de un archivo JSON.')
tech.p('Momentos de guardado: operaciones transaccionales del repositorio, navegación y pausa de pantallas, guardado manual y el reloj de MainActivity cada 10 segundos. Al recuperar, cargar() filtra por usuario y espacio, repone objetos y llama a actualizar(System.currentTimeMillis()). De esta manera el deterioro considera el tiempo con la app cerrada; el descanso sigue activo hasta despertarlo.')
tech.p('Las migraciones onUpgrade aplican cambios por versión sin borrar deliberadamente todas las partidas. La verificación de migraciones v5–v16 pasó en esta sesión: aislamiento de cuentas/espacios, zonas, regalo único y rollback. La prueba auxiliar de compilación Java Android falló por classpath incompleto (R y CustomVersionedParcelable); eso no demuestra un fallo del APK instalado. Las 188 pruebas de lógica JVM sí pasaron por ejecución independiente.')
tech.p('SharedPreferences guarda sesión y espacio elegido; audio y avisos tienen preferencias propias. Las notificaciones leen progreso guardado, usan AlarmManager.setAndAllowWhileIdle y pueden retrasarse por políticas de batería. El aviso de robot se emite una vez por reparación y el de necesidades se habilita otra vez tras superar el umbral más un margen de 10.')
tech.h('8. Problemas encontrados y soluciones')
tech.table(['Problema y causa','Alternativas y solución presente','Resultado / límite'],[
['Barbas separadas del rostro al cambiar tamaño o posición; composición visual desalineada reportada durante desarrollo.','Se consideró mantener capas; se integraron sprites completos para estilos de barba y lógica de transformación.','Existen recursos y renderizado específicos. La alineación de todos los atuendos requiere revisión visual completa.'],
['Doble recompensa por repetir la entrega del resultado de un minijuego.','Confiar solo en el botón sería insuficiente; se valida token/tipo/puntos y se vacía rondaActiva al cobrar.','MinijuegosTest verifica premio proporcional y rechazo del segundo cobro; prueba automática exitosa.'],
['Pérdida o mezcla de progreso al introducir varias cuentas y espacios.','Una fila global no permite aislamiento; se incorporan filtros usuario/espacio y migraciones que conservan filas.','Verificador SQL confirma aislamiento y rollback para v5–v16.'],
['Compra parcial o descuento cuando el inventario está lleno.','Descontar primero podría dejar saldo incorrecto; agregar valida capacidad antes de restar monedas.','TiendaTest.limiteInventarioNoDescuentaMonedas pasa.'],
['Cambiar el reloj hacia atrás podría otorgar energía o repetir intervalos.','Usar solo diferencias sin validación sería incorrecto; actualizar retorna cuando ahora <= ultimaActualizacion.','PartidaTest.relojAtrasNoRegalaEnergia pasa.'],
['Avisos repetidos de necesidades o reparaciones antiguas.','Un aviso en cada revisión saturaría al usuario; se guardan marcas y se usa margen de recuperación/antigüedad.','AvisosJuegoTest forma parte de las 188 pruebas aprobadas; las capturas aportadas por el alumno acreditan avisos de necesidades y robot reparado (PF-13/PF-14).'],
['Verificador Java auxiliar sin clases Android generadas/transitivas en su classpath.','Se separó la ejecución JVM y las migraciones para medir sus resultados; queda pendiente corregir el classpath o usar Gradle completo.','Lógica: 188 pruebas exitosas. Verificador Android auxiliar: fallido, sin afirmar una compilación Gradle nueva.']],[155,180,152])
tech.h('9. Guía de modificaciones y requisitos pendientes')
tech.p('Para agregar un artículo, extender Tienda.CATALOGO con id único, tipo, precio, nivel y lugar; añadir su efecto en usar si es consumible y un icono apropiado. Probar saldo insuficiente, capacidad, uso y persistencia. Para variar deterioro, modificar Necesidades.transcurrir y revisar PERDIDA_POR_HORA de AvisosJuego para mantener coherencia.')
tech.p('Para un invento, revisar CatalogoInventos, ProyectosRobot o la clase especializada, sus recetas, ubicación en el laboratorio, renderizador y serialización. Para un sprite, conservar la distribución del atlas que espera SpriteRopa/SpritesInventos y probar escala, recortes y estados. No reemplazar archivos sin comprobar la correspondencia de cuadros.')
tech.p('Antes de cambiar la base, aumentar la versión y escribir una migración incremental con prueba sobre datos antiguos. Las cuentas y partidas no deben reiniciarse para resolver una actualización. Nunca publicar contraseñas, respaldos de usuarios, local.properties ni claves privadas.')
tech.table(['Desafío avanzado','Estado real'],[['Personalización de habitación','Implementado: 18 decoraciones, seis tipos de lugar, colocación por zona y guardado. Incluye pruebas automáticas.'],['Misiones diarias y permanentes','Pendiente: faltan sistema, persistencia, pantalla y evidencia funcional.'],['Evolución por decisiones','Pendiente: faltan rutas alternativas, historial, ventajas y evidencia funcional.']])
tech.h('10. Repositorio y referencias internas')
tech.p(REPO)
tech.p('Verificación del 27/11/2026: el repositorio tiene visibilidad pública. La consulta de contenidos respondió “This repository is empty”. El docente puede abrir el enlace, pero todavía no encontrar el código. Es necesario subir el proyecto antes de considerar cumplido este entregable; esta documentación no realizó una publicación automática.')
tech.p('Fuentes primarias: código local del paquete com.actividad.proyectojuego; app/build.gradle.kts; gradle/libs.versions.toml; AndroidManifest.xml; pruebas en app/src/test; migraciones en RepositorioPartida; capturas reales de Android Studio. El segundo documento contiene la bitácora y evidencias de funcionamiento.')
tech.finish()

# La bitácora se completa únicamente con acciones y capturas verificadas.
tests=Report('Pruebas de funcionamiento','Casos ejecutados, evidencias y evaluación de requisitos','Pruebas_funcionamiento_ProyectoJuego')
tests.h('1. Objetivo y ambiente')
tests.p('Comprobar funciones visibles y reglas internas del juego, registrar resultados reales y distinguir fallos de requisitos de aspectos no ejecutados. Se usan capturas tomadas desde Android Studio con el teléfono en Running Devices y nueve capturas adicionales proporcionadas por el alumno en esta conversación. Cada pie de imagen indica su procedencia.')
tests.p('Dispositivo: Samsung SM-A356E; Android 16, API 36.1 mostrada por el IDE. Aplicación: com.actividad.proyectojuego. Código local revisado el '+DATE+'. Se usa la partida existente; las acciones de cuidado y navegación son operaciones normales del juego. No se restablecieron cuentas ni se borraron partidas.')
tests.p('Alcance: una captura de una pantalla no acredita por sí sola todas las funciones del módulo. Los casos indican exactamente qué se observó o qué aserción se ejecutó. No se afirman misiones ni evoluciones funcionales porque faltan en la implementación.')
cases_path=HERE/'casos.json'
cases=json.loads(cases_path.read_text(encoding='utf-8')) if cases_path.exists() else []
tests.h('2. Resumen de casos')
tests.table(['ID','Funcionalidad','Estado'],[[c['id'],c['nombre'],c['estado']] for c in cases] or [['—','Pendiente de registrar pruebas visuales','No ejecutada']],[50,337,100])
for c in cases:
    tests.page();tests.h(c['id']+' · '+c['nombre'])
    for label,key in [('Condiciones iniciales','inicial'),('Procedimiento','pasos'),('Resultado esperado','esperado'),('Resultado obtenido','obtenido'),('Estado','estado')]:tests.h(label,2);tests.p(c[key])
    tests.fig(c['imagen'],'Evidencia '+c['id']+'. '+c.get('leyenda',c['nombre']))
tests.page();tests.h('3. Pruebas automáticas de apoyo')
tests.p('Se compilaron y ejecutaron las clases de lógica con JUnit 4.13.2: OK (188 tests), tiempo del runner 0.912 s. Se ejecutó por separado tools/verify_save_slots.ps1: migraciones v5–v16 aprobadas; zonas, partidas y cuentas aisladas; regalo único y rollback. Los archivos de salida se conservan junto a esta documentación.')
tests.table(['Caso automático','Procedimiento / aserción','Resultado'],[
['PA-01 Deterioro','PartidaTest.deterioraAlReabrirSinPulsarBotones: avanzar una hora desde valores iniciales; alimentación 76 y energía 82.','Exitosa, incluida en JUnit.'],
['PA-02 Sueño','PartidaTest.separaTiempoDormidoYDespierto: energía 40 → 60 durante una hora dormido → 58.5 tras media hora despierto.','Exitosa.'],
['PA-03 Compra','TiendaTest.comprarDescuentaYAcumulaUnidades: comprar dos sándwiches; saldo 84, cantidad 2.','Exitosa.'],
['PA-04 Sin saldo','TiendaTest.compraSinSaldoNoModificaNada: saldo 7; excepción y ninguna modificación.','Exitosa.'],
['PA-05 Consumo','TiendaTest.usarConsumeUnaUnidadSinVolverACobrar: alimentación 40→62, ánimo 50→54, cantidad 0 y saldo 92.','Exitosa.'],
['PA-06 Decoración','TiendaTest.tresEspaciosCambianYRetiranSinConsumir: equipar, sustituir y retirar, conservando propiedad.','Exitosa.'],
['PA-07 Memoria','MinijuegosTest.memoriaExigeRepetirCincoSecuencias: completar cinco rondas; victoria y 50 puntos.','Exitosa.'],
['PA-08 Recompensas','MinijuegosTest.premiosSonProporcionalesYNoSeDuplican: rechazar token ajeno y segundo cobro; primer premio 25 monedas y 10 XP.','Exitosa.'],
['PA-09 Nivel','TiendaTest.nivelBloqueaYDesbloqueaDecoraciones: microscopio bloqueado en nivel 1; XP 100 permite compra.','Exitosa.'],
['PA-10 Límites','PartidaTest.limitaNecesidadesTrasAusenciaLarga: avanzar 1000 horas; todos los valores permanecen entre 0 y 100.','Exitosa.'],
['PA-11 Reloj','PartidaTest.relojAtrasNoRegalaEnergia: ahora menor que ultimaActualizacion no cambia energía ni marca de tiempo.','Exitosa.'],
['PA-12 Migraciones','verify_save_slots.ps1 ejecuta comprobaciones SQL sobre migraciones y aislamiento de datos.','Exitosa.']],[113,284,90])
tests.p('Limitación de ejecución: tools/verify_java.ps1 falló en su fase Android por ausencia de R y CustomVersionedParcelable en el classpath auxiliar. Se separaron las pruebas puras para obtener el resultado anterior. No se reporta que todo el script ni una nueva compilación Gradle hayan pasado.')
tests.h('4. Desafíos avanzados y pruebas fallidas')
tests.table(['ID / desafío','Condición y procedimiento','Esperado','Obtenido / estado'],[
['PR-01 Personalización','Inspeccionar Tienda/Inventario y ejecutar pruebas de colocar/cambiar/retirar.','Propiedad, posición y persistencia.','Implementado y probado en lógica; evidencia visual según caso correspondiente.'],
['PR-02 Misiones','Buscar modelo, tablas, pantalla, reinicio diario y cobro de recompensa.','3 misiones diarias y 3 permanentes, progreso real y cobro único.','No se encontró implementación. Fallida por ausencia funcional; no existe pantalla que pueda capturarse como misión ejecutada.'],
['PR-03 Evolución','Buscar historial de decisiones, dos rutas, evento y ventaja persistente.','Dos evoluciones finales determinadas por cuidado.','No se encontró implementación. Fallida por ausencia funcional. Barbas y atuendos no satisfacen este requisito.'],
['PR-04 Repositorio','Consultar visibilidad y contenidos del enlace indicado.','Código accesible públicamente para el docente.','Visibilidad pública, pero repositorio vacío. Fallida para entrega de código.']],[110,137,110,130])
tests.p('Estas ausencias impiden afirmar cumplimiento total del proyecto final. Las imágenes de la personalización no se reutilizan para simular evidencia de misiones o evolución. Deben implementarse y después repetirse las pruebas correspondientes.')
tests.h('5. Incidencias y correcciones verificadas')
tests.p('La documentación técnica contiene siete problemas con causa, alternativas, solución y resultado: alineación de barbas, doble recompensa, aislamiento de partidas, compra con inventario lleno, reloj atrasado, avisos repetidos y classpath del verificador. Las pruebas unitarias respaldan las correcciones de lógica; la fidelidad de sprites y el audio necesitan comprobación perceptual específica y no se dan por validados solo por compilar.')
tests.h('6. Conclusión y pendientes')
tests.p('El juego cuenta con una base funcional de cuidados, objetos, escenarios, inventos y minijuegos. Se obtuvieron evidencias reales de los casos registrados y pasaron 188 pruebas de lógica más el verificador SQL. Sigue pendiente completar misiones, evolución por decisiones y subir código al repositorio público; también debe resolverse el verificador Android auxiliar y realizar una ejecución completa de compilación/pruebas instrumentadas cuando se prepare la entrega final.')
tests.p('Repositorio: '+REPO+'. Alumno: '+AUTHOR+'. Profesor: '+PROF+'. Fecha: '+DATE+'.')
tests.finish()
print('Documentos generados: 2 PDF y 2 DOCX.')
