package com.actividad.proyectojuego;

// Reproduce la música y los sonidos y guarda sus volúmenes.

import android.app.*;
import android.content.*;
import android.content.res.AssetFileDescriptor;
import android.media.*;
import android.os.*;
import android.widget.*;
import java.util.*;

/** Un reproductor para toda la app, con pausa en segundo plano y control de foco. */
public final class AudioJuego extends Application implements Application.ActivityLifecycleCallbacks {
    private static AudioJuego instancia;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Map<String,Integer> efectos=new HashMap<>();private final Set<Integer> listos=new HashSet<>();
    private SoundPool pool;private MediaPlayer musica;private AudioManager audio;private AudioFocusRequest solicitud;
    private SharedPreferences preferencias;private Activity actividad;private String tema="laboratorio";private boolean foco;
    private final Runnable pausa=()->{if(actividad==null){detener();if(pool!=null)pool.autoPause();if(solicitud!=null)audio.abandonAudioFocusRequest(solicitud);foco=false;}};
    // Prepara la pantalla o los recursos al abrirse.
    @Override public void onCreate(){super.onCreate();instancia=this;NotificacionesJuego.crearCanales(this);preferencias=getSharedPreferences("audio_juego",MODE_PRIVATE);audio=(AudioManager)getSystemService(AUDIO_SERVICE);
        AudioAttributes atributos=new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build();
        pool=new SoundPool.Builder().setMaxStreams(5).setAudioAttributes(atributos).build();pool.setOnLoadCompleteListener((p,id,status)->{if(status==0)listos.add(id);});
        for(String n:new String[]{"comer","beber","ducha","dormir","construir","maquina","golpe","impacto","derrota","victoria","monkey","comprar","seleccion","alerta","curar","loro","monkey_saludo","timmy","barba","vuelo","reloj"})try(AssetFileDescriptor fd=getAssets().openFd("audio/"+n+".wav")){efectos.put(n,pool.load(fd,1));}catch(Exception e){android.util.Log.e("AudioJuego","No se pudo cargar "+n,e);}
        solicitud=new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN).setAudioAttributes(atributos).setOnAudioFocusChangeListener(change->{foco=change==AudioManager.AUDIOFOCUS_GAIN;if(foco&&actividad!=null){pool.autoResume();reproducir();}else{if(musica!=null)musica.pause();pool.autoPause();}}).build();registerActivityLifecycleCallbacks(this);
    }
    private void detener(){if(musica!=null){musica.release();musica=null;}}
    private float volumen(String clave,int inicial){return preferencias.getInt(clave,inicial)/100f;}
    private void reproducir(){if(actividad==null||!foco||volumen("musica",35)==0){detener();return;}try{if(musica==null){musica=new MediaPlayer();try(AssetFileDescriptor fd=getAssets().openFd("audio/"+tema+".wav")){musica.setDataSource(fd.getFileDescriptor(),fd.getStartOffset(),fd.getLength());}musica.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());musica.setLooping(true);musica.prepare();}musica.setVolume(volumen("musica",35),volumen("musica",35));musica.start();}catch(Exception e){detener();android.util.Log.e("AudioJuego","No se pudo iniciar música",e);}}
    // Reproduce un sonido corto si el audio está disponible.
    public static void efecto(String nombre){AudioJuego a=instancia;if(a==null||a.actividad==null||!a.foco)return;Integer id=a.efectos.get(nombre);if(id!=null&&a.listos.contains(id)){float v=a.volumen("efectos",70);a.pool.play(id,v,v,1,0,1);}}
    // Cambia entre la música del laboratorio y la batalla.
    public static void tema(String nombre){AudioJuego a=instancia;if(a==null||nombre.equals(a.tema))return;a.tema=nombre;a.detener();a.reproducir();}
    public static void invento(int id){efecto(id==0?"barba":id==2?"dormir":id==7?"reloj":id==8?"timmy":id==10||id==11?"vuelo":id==12?"loro":id==16?"monkey_saludo":"maquina");}
    // Abre los controles de volumen de música y efectos.
    public static void ajustes(Activity contexto){AudioJuego a=instancia;if(a==null)return;LinearLayout l=new LinearLayout(contexto);l.setOrientation(LinearLayout.VERTICAL);int margen=(int)(24*contexto.getResources().getDisplayMetrics().density);l.setPadding(margen,margen,margen,margen);
        for(String clave:new String[]{"musica","efectos"}){TextView t=new TextView(contexto);l.addView(t);SeekBar s=new SeekBar(contexto);s.setMax(100);s.setProgress(a.preferencias.getInt(clave,clave.equals("musica")?35:70));t.setText((clave.equals("musica")?"Música":"Efectos")+": "+s.getProgress()+"%");l.addView(s);s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){efecto("seleccion");}public void onProgressChanged(SeekBar b,int v,boolean usuario){if(!usuario)return;a.preferencias.edit().putInt(clave,v).apply();t.setText((clave.equals("musica")?"Música":"Efectos")+": "+v+"%");a.reproducir();}});}
        new androidx.appcompat.app.AlertDialog.Builder(contexto).setTitle("Sonido del juego").setView(l).setPositiveButton("Listo",null).show();
    }
    public void onActivityResumed(Activity a){actividad=a;handler.removeCallbacks(pausa);a.setVolumeControlStream(AudioManager.STREAM_MUSIC);foco=audio.requestAudioFocus(solicitud)==AudioManager.AUDIOFOCUS_REQUEST_GRANTED;String nuevo=a instanceof DefensaCiudadActivity?tema:"laboratorio";if(!nuevo.equals(tema)){tema=nuevo;detener();}if(foco){pool.autoResume();reproducir();}}
    public void onActivityPaused(Activity a){if(actividad==a)actividad=null;handler.postDelayed(pausa,250);}
    public void onActivityCreated(Activity a,Bundle b){}public void onActivityStarted(Activity a){}public void onActivityStopped(Activity a){}public void onActivitySaveInstanceState(Activity a,Bundle b){}public void onActivityDestroyed(Activity a){}
}
