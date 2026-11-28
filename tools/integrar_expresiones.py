# Script usado para integrar expresiones; no hace falta ejecutarlo otra vez.
from pathlib import Path
j=Path(__file__).resolve().parents[1]/'app/src/main/java/com/actividad/proyectojuego'
replacements={
'PanoramaLaboratorio.java':('dexter.dibujar(c,partida.vestuario.cuadro(false),new RectF(111,194+respirar,211,294+respirar),partida.barbatron.estilo(),partida.proyectos.caraTransformada());','dexter.dibujarEstado(c,new RectF(111,194+respirar,211,294+respirar),partida,ahora);'),
'HabitacionView.java':('sprite.dibujar(c,partida.vestuario.cuadro(false),destino,partida.barbatron.estilo(),partida.proyectos.caraTransformada());','sprite.dibujarEstado(c,destino,partida,System.currentTimeMillis());'),
'ComedorView.java':('ropa.dibujar(c,partida.vestuario.cuadro(false),new RectF(91,49+rebote,167,125+rebote),partida.barbatron.estilo(),partida.proyectos.caraTransformada());','ropa.dibujarEstado(c,new RectF(91,49+rebote,167,125+rebote),partida,System.currentTimeMillis());')}
for file,(old,new) in replacements.items():
 p=j/file;s=p.read_text(encoding='utf-8');assert old in s,file;p.write_text(s.replace(old,new),encoding='utf-8')
for file in ['MinijuegosActivity.java','HabitacionActivity.java','ExposicionActivity.java']:
 p=j/file;s=p.read_text(encoding='utf-8');s=s.replace('b.setOnClickListener(v->accion.run());','b.setOnClickListener(v->{AudioJuego.efecto("seleccion");accion.run();});');p.write_text(s,encoding='utf-8')
p=j/'MinijuegosActivity.java';s=p.read_text(encoding='utf-8');s=s.replace('repositorio.finalizarMinijuego(ronda.token,ronda.tipo,ronda.puntos,ronda.victoria); resultado();','repositorio.finalizarMinijuego(ronda.token,ronda.tipo,ronda.puntos,ronda.victoria); AudioJuego.efecto(ronda.victoria?"victoria":"alerta"); resultado();');p.write_text(s,encoding='utf-8')
