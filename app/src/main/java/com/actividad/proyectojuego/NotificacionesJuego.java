package com.actividad.proyectojuego;

// Envía las notificaciones del juego y programa la siguiente revisión, incluso con la app cerrada.

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

/** Avisos de robots listos para defender la ciudad y de necesidades bajas de Dexter. */
public final class NotificacionesJuego {
    private NotificacionesJuego() { }
    public static final String CANAL_ROBOTS="robots_listos", CANAL_NECESIDADES="necesidades_bajas";
    public static final String ACCION_REVISAR="com.actividad.proyectojuego.REVISAR_AVISOS";
    private static final int PEDIR_PERMISO=7301, ID_ROBOT=1000, ID_NECESIDAD=2000;
    private static boolean permisoSolicitado;

    /** Crea los dos canales; Android permite llamarlo varias veces sin duplicarlos. */
    public static void crearCanales(Context c) {
        NotificationManager gestor=c.getSystemService(NotificationManager.class);
        if(gestor==null) return;
        NotificationChannel robots=new NotificationChannel(CANAL_ROBOTS,"Robots listos",NotificationManager.IMPORTANCE_HIGH);
        robots.setDescription("Avisa cuando la computadora termina de reconstruir un robot de defensa.");
        NotificationChannel necesidades=new NotificationChannel(CANAL_NECESIDADES,"Cuidados de Dexter",NotificationManager.IMPORTANCE_DEFAULT);
        necesidades.setDescription("Avisa cuando la comida, el ánimo, la energía, la higiene o la salud de Dexter están bajas.");
        gestor.createNotificationChannel(robots); gestor.createNotificationChannel(necesidades);
    }

    public static boolean permitido(Context c) {
        if(Build.VERSION.SDK_INT>=33 && ContextCompat.checkSelfPermission(c,Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED) return false;
        return NotificationManagerCompat.from(c).areNotificationsEnabled();
    }

    /** En Android 13 o superior pide el permiso una vez por sesión de la app. */
    public static void pedirPermiso(Activity a) {
        if(Build.VERSION.SDK_INT<33 || permisoSolicitado) return;
        if(ContextCompat.checkSelfPermission(a,Manifest.permission.POST_NOTIFICATIONS)==PackageManager.PERMISSION_GRANTED) return;
        permisoSolicitado=true;
        a.requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},PEDIR_PERMISO);
    }

    /** Revisa la partida abierta, envía los avisos pendientes y programa la siguiente revisión. */
    public static void revisar(Context contexto) {
        Context c=contexto.getApplicationContext();
        long usuario=c.getSharedPreferences("sesion",Context.MODE_PRIVATE).getLong("usuario",0);
        if(usuario<=0) { cancelar(c); return; }
        RepositorioPartida repo=new RepositorioPartida(c,usuario);
        long ahora=System.currentTimeMillis();
        try {
            if(!repo.usuarioExiste(usuario) || !repo.existePartida()) { cancelar(c); return; }
            Partida p=repo.cargar();
            String clave=usuario+"_"+repo.espacio();
            SharedPreferences avisos=c.getSharedPreferences("avisos_juego",Context.MODE_PRIVATE);
            SharedPreferences.Editor cambios=avisos.edit();
            // Robots: un aviso por cada reparación terminada.
            long[] avisado=new long[DefensaCiudad.ROBOTS.length];
            for(int i=0;i<avisado.length;i++) avisado[i]=avisos.getLong("robot_"+clave+"_"+DefensaCiudad.ROBOTS[i],0);
            for(int id:AvisosJuego.robotsListos(p,avisado,ahora)) {
                if(!AvisosJuego.avisoVencido(p,id,ahora))
                    mostrar(c,CANAL_ROBOTS,ID_ROBOT+id,AvisosJuego.tituloRobot(id),AvisosJuego.mensajeRobot(),DefensaCiudadActivity.class);
                cambios.putLong("robot_"+clave+"_"+id,p.defensa.finReparacion(id));
            }
            // Necesidades: avisa una vez al bajar y vuelve a avisar sólo después de recuperarse.
            double[] valores=p.personaje.necesidades.valores();
            boolean duerme=p.dormido(ahora);
            boolean[] yaAvisadas=new boolean[valores.length];
            for(int i=0;i<valores.length;i++) {
                String k="baja_"+clave+"_"+i;
                boolean avisada=avisos.getBoolean(k,false);
                if(avisada && AvisosJuego.recuperada(i,valores[i])) { avisada=false; cambios.putBoolean(k,false); cancelarAviso(c,ID_NECESIDAD+i); }
                if(!avisada && AvisosJuego.baja(i,valores[i],duerme)) {
                    mostrar(c,CANAL_NECESIDADES,ID_NECESIDAD+i,AvisosJuego.TITULOS[i],AvisosJuego.mensajeNecesidad(i,valores[i]),PortadaActivity.class);
                    avisada=true; cambios.putBoolean(k,true);
                }
                yaAvisadas[i]=avisada;
            }
            cambios.apply();
            programar(c,AvisosJuego.proximaRevision(p,yaAvisadas,ahora));
        } catch(RuntimeException e) {
            android.util.Log.e("NotificacionesJuego","No se pudo revisar la partida",e);
            programar(c,ahora+AvisosJuego.REVISION_MAXIMA);
        } finally { repo.close(); }
    }

    private static void mostrar(Context c,String canal,int id,String titulo,String texto,Class<?> destino) {
        if(!permitido(c)) return;
        Intent abrir=new Intent(c,destino).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent alTocar=PendingIntent.getActivity(c,id,abrir,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        NotificationCompat.Builder aviso=new NotificationCompat.Builder(c,canal)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setColor(0xFF63E6C7)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(new NotificationCompat.BigTextStyle().bigText(texto))
            .setPriority(CANAL_ROBOTS.equals(canal)?NotificationCompat.PRIORITY_HIGH:NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(CANAL_ROBOTS.equals(canal)?NotificationCompat.CATEGORY_EVENT:NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(alTocar)
            .setAutoCancel(true);
        try { NotificationManagerCompat.from(c).notify(id,aviso.build()); }
        catch(SecurityException e) { android.util.Log.w("NotificacionesJuego","Permiso de notificaciones retirado",e); }
    }

    private static void cancelarAviso(Context c,int id) { NotificationManagerCompat.from(c).cancel(id); }

    private static PendingIntent alarma(Context c) {
        Intent intent=new Intent(c,AvisosReceiver.class).setAction(ACCION_REVISAR);
        return PendingIntent.getBroadcast(c,0,intent,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    }
    /** Alarma que funciona con el teléfono en reposo; Android puede retrasarla unos minutos para ahorrar batería. */
    private static void programar(Context c,long cuando) {
        AlarmManager alarmas=c.getSystemService(AlarmManager.class);
        if(alarmas!=null) alarmas.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,cuando,alarma(c));
    }
    private static void cancelar(Context c) {
        AlarmManager alarmas=c.getSystemService(AlarmManager.class);
        if(alarmas!=null) alarmas.cancel(alarma(c));
    }
}
