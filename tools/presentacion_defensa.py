# Script usado para preparar la presentación del combate.
from pathlib import Path
j=Path(__file__).resolve().parents[1]/'app/src/main/java/com/actividad/proyectojuego'
p=j/'DefensaCiudadActivity.java';s=p.read_text(encoding='utf-8');a=s.index('    private void hangar(){');b=s.index('    private void actualizarContadores()',a)
s=s[:a]+'''    private void hangar(){
        texto("CENTRAL DE EMERGENCIAS / SECTOR URBANO",12,0xFF86EBD5);
        texto("Elige la amenaza",21,0xFFEAF5FF);
        LinearLayout amenazas=new LinearLayout(this);panel.addView(amenazas);
        for(int i=0;i<3;i++){
            final int n=i;LinearLayout tarjeta=new LinearLayout(this);tarjeta.setOrientation(LinearLayout.VERTICAL);tarjeta.setPadding(dp(5),dp(5),dp(5),dp(5));tarjeta.setBackgroundColor(alerta==i?0xFF375777:0xFF1B3049);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(3),0,dp(3),0);amenazas.addView(tarjeta,lp);
            View retrato=new View(this){final SpritesDefensa sprites=new SpritesDefensa(DefensaCiudadActivity.this);protected void onDraw(Canvas c){sprites.monstruo(c,n,new RectF(0,0,getWidth(),getHeight()));}};tarjeta.addView(retrato,new LinearLayout.LayoutParams(-1,dp(88)));
            TextView t=new TextView(this);t.setText((alerta==i?"✓ ":"")+DefensaCiudad.MONSTRUOS[i]+"\\n"+new int[]{100,160,230}[i]+" PV · "+new int[]{24,32,42}[i]+" ATQ");t.setTextSize(12);t.setTextColor(0xFFF0E8CF);tarjeta.addView(t);tarjeta.setOnClickListener(v->{alerta=n;AudioJuego.efecto("seleccion");mostrar();});tarjeta.setContentDescription("Elegir "+DefensaCiudad.MONSTRUOS[i]);
        }
        texto("Hangar de despliegue",21,0xFFEAF5FF);
        HorizontalScrollView scroll=new HorizontalScrollView(this);LinearLayout lista=new LinearLayout(this);scroll.addView(lista);panel.addView(scroll);
        for(int id:DefensaCiudad.ROBOTS){Button b=new Button(this);b.setText((id==elegido?"✓ ":"")+CatalogoInventos.NOMBRES[id]);b.setTextSize(12);b.setAllCaps(false);b.setTextColor(0xFFEAF5FF);b.setBackgroundTintList(ColorStateList.valueOf(id==elegido?0xFF326E73:0xFF243B56));lista.addView(b,new LinearLayout.LayoutParams(dp(145),dp(56)));b.setOnClickListener(v->{elegido=id;AudioJuego.efecto("seleccion");mostrar();});}
        int id=elegido;DefensaCiudad d=partida.defensa;
        View retrato=new View(this){final SpritesInventos sprites=new SpritesInventos(DefensaCiudadActivity.this);final Paint tinta=new Paint();protected void onDraw(Canvas c){
            c.drawColor(0xFF172C46);tinta.setColor(0xFF284460);tinta.setStrokeWidth(dp(1));for(int x=0;x<getWidth();x+=dp(24))c.drawLine(x,0,x,getHeight(),tinta);for(int y=0;y<getHeight();y+=dp(24))c.drawLine(0,y,getWidth(),y,tinta);
            tinta.setColor(0xFF568193);c.drawRect(getWidth()*.18f,getHeight()-dp(14),getWidth()*.82f,getHeight()-dp(6),tinta);
            sprites.dibujar(c,id,new RectF(0,0,getWidth(),getHeight()-dp(8)),partida,System.currentTimeMillis());
        }};retrato.setContentDescription(CatalogoInventos.NOMBRES[id]);panel.addView(retrato,new LinearLayout.LayoutParams(-1,dp(220)));
        texto(CatalogoInventos.NOMBRES[id],22,0xFFEAF5FF);
        texto("VIDA "+d.vida(id)+"     ATAQUE "+d.ataque(id),20,0xFF86EBD5);
        texto("Blindaje "+d.nivel(id,false)+"/5 · Armas "+d.nivel(id,true)+"/5",13,0xFFB8CBE0);
        if(partida.construido(id)){
            for(boolean ataque:new boolean[]{false,true})if(d.nivel(id,ataque)<5)boton("Mejorar "+(ataque?"ataque +7":"vida +30")+" · "+d.coste(id,ataque)+" monedas + "+d.piezas(id,ataque)+" "+(ataque?"servos":"placas"),()->accion(1,id,ataque?1:0));
            boton("DESPLEGAR ROBOT · 8 energía",()->accion(0,id,alerta));
        }else boton("Construir en Inventos",()->startActivity(new Intent(this,CatalogoInventosActivity.class)));
        texto("Piedra, papel o tijera decide quién inicia. Después los ataques se alternan. Salir conserva el combate.",14,0xFFB8CBE0);
        texto("COMPUTADORA / RECONSTRUCCIÓN",17,0xFF86EBD5);
        for(int r:DefensaCiudad.ROBOTS)if(partida.construido(r))reparaciones.put(r,texto("",14,0xFFFFD166));
        texto("Reparación automática incluso con la app cerrada. Dexo: 10 min · 2000: 15 min · 3000: 20 min · Cowboy: 8 min. Conservan sus mejoras.",13,0xFFB8CBE0);
        boton("Piezas y suministros",()->startActivity(new Intent(this,PcActivity.class)));
        boton("Música y efectos",()->AudioJuego.ajustes(this));actualizarContadores();
    }
''' +s[b:]
s=s.replace('e.getValue().setText(partida.defensa.reparando(id,ahora)?','e.getValue().setText(CatalogoInventos.NOMBRES[id]+" · "+(partida.defensa.reparando(id,ahora)?').replace(':"Sin construir");}',':"Sin construir"));}')
p.write_text(s,encoding='utf-8')
p=j/'CiudadCombateView.java';s=p.read_text(encoding='utf-8');s=s.replace('private Partida partida;', 'private static Bitmap fondo;private Partida partida;')
s=s.replace('super(c);robots=', '''super(c);if(fondo==null)try(java.io.InputStream in=c.getAssets().open("ciudad_defensa.png")){fondo=BitmapFactory.decodeStream(in);}catch(java.io.IOException e){throw new IllegalStateException("Falta la ciudad pixel art",e);}robots=''')
a=s.index('rect(c,0,0,400,260,0xFF142344)');b=s.index('        boolean derrota',a)
s=s[:a]+'''c.drawBitmap(fondo,null,new RectF(0,0,400,260),p);
        rect(c,0,0,400,30,0xCC142344);
''' +s[b:];p.write_text(s,encoding='utf-8')
