# Guía simple de ProyectoJuego

Este proyecto es el juego de Dexter para Android. Los comentarios del código explican cada archivo y las funciones principales.

## Carpetas

| Carpeta | Para qué sirve |
| --- | --- |
| app | Contiene la aplicación Android. |
| app/src/main | Código y recursos que usa el juego. |
| app/src/main/java/com/actividad/proyectojuego | Clases Java del juego. Abajo se explica cada archivo. |
| app/src/main/assets | Imágenes de personajes, escenarios e inventos. |
| app/src/main/assets/audio | Música y efectos de sonido en WAV. |
| app/src/main/res | Recursos que Android reconoce por nombre. |
| res/drawable | Dibujos XML y fondos de los controles. |
| res/drawable-nodpi | Imágenes que no deben cambiar de tamaño por la densidad, como la cabeza del icono. |
| res/layout | Diseños XML. Muchas pantallas de este juego se crean desde Java. |
| res/mipmap-anydpi | Define el icono adaptable y el icono redondo de la app. |
| res/mipmap-mdpi, hdpi, xhdpi, xxhdpi y xxxhdpi | Versiones del icono para distintas densidades. El icono adaptable actual usa la cabeza de Dexter. |
| res/values | Nombre de la app, colores y tema general. |
| res/values-night | Tema usado cuando el teléfono está en modo oscuro. |
| res/xml | Reglas de copia de seguridad de Android. |
| app/src/test | Pruebas de lógica que se ejecutan en la computadora. |
| app/src/androidTest | Pruebas que necesitan Android, en teléfono o emulador. |
| gradle | Configuración de las herramientas y versiones de librerías. |
| gradle/wrapper | Archivos para ejecutar la versión de Gradle del proyecto. |
| tools | Scripts de audio, comprobaciones y trabajos de desarrollo. |
| tools/borradores_inventos | Borradores de imágenes; no son los recursos que carga el juego. |
| entrega | APK preparado para instalar y archivos de revisión. |
| entrega/recuperacion | Copias privadas para recuperar el acceso sin perder partidas. No forman parte del APK y no deben compartirse. |
| build y app/build | Resultados generados al compilar. No se editan a mano. |
| .gradle y otras carpetas .gradle-* | Cachés de compilación. No contienen el código del juego. |
| .idea | Ajustes de Android Studio. |

## Archivos de configuración

- `app/src/main/AndroidManifest.xml`: registra las pantallas, el icono y la pantalla que abre primero.
- `app/build.gradle.kts`: configura Android, Java y las librerías de la app.
- `build.gradle.kts`: declara las herramientas generales del proyecto.
- `settings.gradle.kts`: indica el nombre del proyecto, sus módulos y de dónde descargar librerías.
- `gradle/libs.versions.toml`: guarda las versiones de las librerías y herramientas.
- `gradle.properties`: opciones de compilación.
- `local.properties`: ruta del SDK de Android en esta computadora.
- `gradlew` y `gradlew.bat`: ejecutan Gradle sin instalarlo manualmente.

## Cómo se conecta el juego

La app abre `PortadaActivity`, luego `InicioActivity` permite iniciar sesión y elegir partida. `CargaActivity` lee los datos y abre `MainActivity`.

Las clases que terminan en `Activity` controlan pantallas. Las que terminan en `View` dibujan escenas. Las clases `Sprite` cargan y dibujan imágenes. `Partida` reúne el progreso y `RepositorioPartida` lo guarda en la base de datos del teléfono.

## Archivos Java

| Archivo | Para qué sirve |
| --- | --- |
| AnimacionComida.java | Calcula los movimientos de Dexter al comer y beber. |
| AnimacionDexter.java | Elige el cuadro de animación según el estado de Dexter. |
| AnimacionInventos.java | Dibuja los movimientos de las máquinas cuando se usan. |
| Articulo.java | Define el nombre, precio, tipo y efecto de un objeto de la tienda. |
| AudioJuego.java | Reproduce la música y los sonidos y guarda sus volúmenes. |
| AvisosJuego.java | Decide cuándo avisar de un robot reparado o de una necesidad baja, sin depender de Android. |
| AvisosReceiver.java | Recibe la alarma de avisos y el reinicio del teléfono para volver a revisar la partida. |
| AyudaNecesidades.java | Ofrece ayuda cuando una necesidad impide realizar una acción. |
| BanoActivity.java | Controla la pantalla del baño y el uso del jabón. |
| BanoView.java | Dibuja el baño y la animación de la ducha. |
| Barbatron.java | Controla la construcción de la máquina y los estilos de barba. |
| BarbatronActivity.java | Muestra las opciones de la máquina de barbas. |
| BarbatronArte.java | Dibuja formas de la máquina de barbas y sus accesorios. |
| Bebidas.java | Guarda las recetas y prepara bebidas con los ingredientes disponibles. |
| CargaActivity.java | Carga la partida y muestra un consejo mientras esperas. |
| Carrito.java | Reúne los productos elegidos y calcula el pago de la compra. |
| CatalogoInventos.java | Guarda los nombres y datos básicos de los inventos. |
| CatalogoInventosActivity.java | Muestra los inventos que tienes y las opciones para construirlos. |
| CiudadCombateView.java | Dibuja la ciudad, los ataques, el robot destruido y el rescate de Monkey. |
| ClaveLocal.java | Protege las contraseñas y comprueba si la clave escrita coincide. |
| ComedorActivity.java | Permite elegir alimentos y dar de comer a Dexter. |
| ComedorView.java | Dibuja el comedor y a Dexter comiendo o bebiendo. |
| ComicObra.java | Muestra las viñetas de Dexter construyendo un invento. |
| DefensaCiudad.java | Controla los turnos, daños, mejoras y reparación de los robots. |
| DefensaCiudadActivity.java | Muestra la selección de robots y los controles del combate. |
| DexoArte.java | Dibuja las piezas y formas del Dexo-transformer. |
| DexoTransformer.java | Controla la construcción, colocación y uso del Dexo-transformer. |
| DexoTransformerActivity.java | Muestra las acciones disponibles para el Dexo-transformer. |
| DialogoLoro.java | Elige las frases que dice el loro robot. |
| EntregaInventos.java | Entrega los inventos construidos sin quitar los recursos existentes. |
| EscenaHistoriaView.java | Dibuja los escenarios de la introducción del juego. |
| EscenarioReconstruccion.java | Dibuja las zonas del laboratorio durante su reconstrucción. |
| EspaciosPartida.java | Valida los espacios donde se guardan las partidas. |
| EspecialArte.java | Dibuja las máquinas especiales del laboratorio. |
| EstadoVisualDexter.java | Elige la expresión de Dexter según su necesidad más baja. |
| ExhibidoresLaboratorio.java | Dibuja las bases y espacios donde se presentan los inventos. |
| ExposicionActivity.java | Muestra un invento y permite usarlo o guardarlo. |
| FondoPortada.java | Dibuja el fondo azul de la portada y la pantalla de carga. |
| GloboDialogo.java | Dibuja los cuadros de diálogo sobre las escenas. |
| HabitacionActivity.java | Controla la cama, el librero y el armario de la habitación. |
| HabitacionView.java | Dibuja la habitación, su decoración y lámparas, y detecta los objetos que tocas. |
| Historia.java | Guarda las escenas y diálogos de la introducción. |
| HistoriaActivity.java | Permite avanzar por la historia inicial. |
| IconoArticulo.java | Dibuja la imagen de un artículo de la tienda. |
| IconosPiezas.java | Dibuja los iconos de las piezas para construir inventos. |
| InicioActivity.java | Permite registrarse, iniciar sesión, elegir una partida y borrarla manteniéndola presionada. |
| InterfazActivity.java | Aplica los colores, letras y botones comunes de los menús. |
| Inventario.java | Guarda los objetos del jugador y la cantidad de cada uno. |
| InventoEspecial.java | Controla Dream Machine, Clone-o-matic y Neurotomic Protocore. |
| InventoEspecialActivity.java | Muestra las opciones de las máquinas especiales. |
| LaboratorioView.java | Dibuja una escena del laboratorio y sus objetos interactivos. |
| MainActivity.java | Abre la partida y coordina las opciones principales del juego. |
| MenuObjeto.java | Muestra las acciones disponibles al tocar un objeto. |
| MinijuegosActivity.java | Muestra los minijuegos, sus controles y resultados. |
| MomentoDia.java | Decide si la ventana del dormitorio muestra día, atardecer o noche. |
| NavegacionCasa.java | Controla el cambio entre habitación, baño y comedor. |
| Necesidades.java | Calcula la comida, ánimo, energía, higiene y salud de Dexter. |
| NotificacionesJuego.java | Crea los canales, pide el permiso y envía las notificaciones del juego. |
| PanelNecesidades.java | Dibuja las barras y números de las necesidades. |
| PanoramaLaboratorio.java | Dibuja el laboratorio completo con inventos y espacios de construcción. |
| PantallaPortada.java | Coloca el título y los controles sobre el fondo de portada. |
| Partida.java | Reúne el progreso, monedas, inventario y estado del juego. |
| PcActivity.java | Muestra las opciones de la computadora del laboratorio. |
| Personaje.java | Guarda el nombre, las necesidades y el estado de Dexter. |
| PlanoInventos.java | Define el lugar y tamaño de cada invento en el laboratorio. |
| PortadaActivity.java | Muestra la portada y el botón para entrar al juego. |
| ProductoPixel.java | Dibuja productos con formas de estilo pixel art. |
| ProtocoreArte.java | Dibuja el núcleo y los detalles del Neurotomic Protocore. |
| ProyectosRobot.java | Controla los proyectos, su construcción y sus efectos. |
| Quimica.java | Controla reactivos, mezclas, pociones y sus efectos. |
| QuimicaActivity.java | Muestra la mesa de química y las opciones para mezclar. |
| Reconstruccion.java | Guarda la limpieza, mejoras y materiales de las zonas. |
| ReconstruccionActivity.java | Muestra las opciones para limpiar y mejorar el laboratorio. |
| Recuperacion.java | Elige y usa objetos que ayudan a recuperar necesidades. |
| RepositorioPartida.java | Lee y guarda cuentas y partidas en la base de datos del teléfono. |
| RondaMinijuego.java | Controla preguntas, respuestas, tiempo y puntos de una ronda. |
| SecuenciaBano.java | Calcula los pasos y tiempos de la animación del baño. |
| SecuenciaCompaneros.java | Elige las poses animadas de Timmy y Monkey. |
| SecuenciaInvento.java | Calcula cuánto dura un invento activo y en qué fase va. |
| SecuenciaLibrero.java | Comprueba la secuencia de colores para abrir el acceso al laboratorio. |
| SpriteDexter.java | Carga y dibuja los cuadros del sprite de Dexter. |
| SpriteDucha.java | Dibuja los cuadros de Dexter durante la ducha. |
| SpriteHistoria.java | Dibuja los personajes animados de la historia. |
| SpriteObra.java | Dibuja las poses de Dexter trabajando en la construcción. |
| SpriteRopa.java | Dibuja a Dexter con su ropa, expresión, barba o cara elegida. |
| SpriteSuministros.java | Dibuja los suministros que aparecen en el juego. |
| SpritesCompaneros.java | Carga y dibuja las imágenes de los compañeros del laboratorio. |
| SpritesDefensa.java | Dibuja monstruos, Monkey y robots dañados durante el combate. |
| SpritesInventos.java | Carga y dibuja los inventos, incluidos sus estados de reparación. |
| Tienda.java | Define los productos y aplica las compras y el uso de objetos. |
| TiendaActivity.java | Muestra los productos, categorías y compras de la tienda. |
| TimmyLupaView.java | Muestra a Timmy ampliado y sus movimientos al tocarlo. |
| Vestuario.java | Guarda la ropa comprada, el atuendo elegido y los temas de habitación. |
| VistaPartida.java | Muestra una vista previa de la partida sin activar sus objetos. |
| ZoomLaboratorio.java | Calcula el tamaño y la posición del laboratorio al usar el zoom. |

## Imágenes y audio

- `dexter_sprites.png`: cuadros originales de Dexter.
- `dexter_ropa.png`: Dexter con los distintos atuendos.
- `necesidades_*.png`: expresiones cuando tiene necesidades bajas.
- Las imágenes de barbas y bigotes dibujan a Dexter completo para que no queden separadas de la cara.
- `portada_laboratorio.png`: fondo azul de portada y carga.
- `ciudad_defensa.png`: escenario del combate.
- `defensa_personajes.png`: monstruos y Monkey para los combates.
- `robots_averiados.png`: robots destruidos mientras se reparan.
- `res/drawable-nodpi/dexter_icono.png`: cabeza de Dexter para el icono de la app.
- `audio/laboratorio.wav` y `audio/batalla.wav`: música ambiental y del combate.
- Los demás WAV son efectos de acciones, como comer, beber, golpes y máquinas.

## Decoración del dormitorio

- La tienda vende decoraciones para pared, mesa y suelo, que sirven en el dormitorio y en el laboratorio.
- El techo, la repisa y la alfombra son espacios sólo del dormitorio; sus objetos se colocan estando ahí.
- La ventana muestra el cielo según la hora del teléfono: atardecer de 18:00 a 18:59 y noche de 19:00 a 6:59. Mientras Dexter duerme siempre es de noche.
- De noche, con las lámparas apagadas y Dexter despierto, la habitación se oscurece y brillan las estrellas de la pared.

## Notificaciones

- Canal **Robots listos**: avisa cuando la computadora termina de reconstruir un robot de defensa.
- Canal **Cuidados de Dexter**: avisa una vez cuando la comida, el ánimo o la higiene bajan de 25, la energía de 20 o la salud de 40. Vuelve a avisar cuando la necesidad se recupera 10 puntos y baja otra vez.
- La revisión usa una alarma de Android que funciona con la app cerrada; el sistema puede retrasarla unos minutos para ahorrar batería.
- En Android 13 o superior el juego pide el permiso de notificaciones la primera vez que entras a la casa o al laboratorio.

## Scripts

- `tools/crear_audio.py`: genera la música y los efectos de sonido.
- `tools/verify_java.ps1`: comprueba que Java compile y ejecuta las pruebas de lógica.
- `tools/verify_save_slots.ps1`: comprueba las migraciones y separación de partidas.
- Los scripts `integrar_*` y `presentacion_defensa.py` se usaron para aplicar cambios durante el desarrollo. No hace falta ejecutarlos para jugar ni compilar.

Los archivos generados, las imágenes y el audio no llevan comentarios dentro. Se explican aquí para no dañarlos ni modificar la compilación.
