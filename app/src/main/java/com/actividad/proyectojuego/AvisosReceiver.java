package com.actividad.proyectojuego;

// Recibe la alarma de avisos y el reinicio del teléfono para volver a revisar la partida.

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public final class AvisosReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c,Intent intent) {
        String accion=intent.getAction();
        if(NotificacionesJuego.ACCION_REVISAR.equals(accion) || Intent.ACTION_BOOT_COMPLETED.equals(accion) || Intent.ACTION_MY_PACKAGE_REPLACED.equals(accion)) {
            PendingResult pendiente=goAsync();
            new Thread(()->{ try { NotificacionesJuego.revisar(c); } finally { pendiente.finish(); } },"avisos-juego").start();
        }
    }
}
