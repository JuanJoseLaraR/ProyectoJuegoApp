package com.actividad.proyectojuego;

// Entrega los inventos construidos sin quitar los recursos existentes.
/** Regalo solicitado: sólo completa la colección, conserva ubicación, modos y recursos. */
public final class EntregaInventos {
 private EntregaInventos(){}
 public static void aplicar(Partida p){p.barbatron.recibirConstruido();p.dexo.recibirConstruido();p.dream.recibirConstruido();p.clone.recibirConstruido();p.protocore.recibirConstruido();p.proyectos.recibirTodos();}
}
