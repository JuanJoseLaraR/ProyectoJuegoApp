package com.actividad.proyectojuego;

// Guarda los objetos del jugador y la cantidad de cada uno.

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public final class Inventario {
    private final Map<String,Integer> cantidades=new HashMap<>();
    private final Map<Integer,EnumMap<Articulo.Lugar,String>> zonas=new HashMap<>();
    private int zona=1;
    public void zona(int z){if(z<0||z>5)throw new IllegalArgumentException("Zona inválida");zona=z;}
    private EnumMap<Articulo.Lugar,String> actuales(){return zonas.computeIfAbsent(zona,k->new EnumMap<>(Articulo.Lugar.class));}
    public Map<Integer,EnumMap<Articulo.Lugar,String>> todas(){return Collections.unmodifiableMap(zonas);}
    public int cantidad(String id) { return cantidades.getOrDefault(id,0); }
    public Map<String,Integer> cantidades() { return Collections.unmodifiableMap(cantidades); }
    public Map<Articulo.Lugar,String> decoraciones() { return Collections.unmodifiableMap(actuales()); }
    public String equipado(Articulo.Lugar lugar) { return actuales().get(lugar); }
    // Añade unidades de un objeto al inventario.
    public void agregar(String id, int cantidad) {
        Articulo a=Tienda.articulo(id);
        int limite=a.decoracion() ? 1 : 99;
        if(cantidad<=0 || cantidad>limite-cantidad(id)) throw new IllegalStateException("No cabe más de este artículo en el inventario.");
        cantidades.put(id,cantidad(id)+cantidad);
    }
    // Descuenta las unidades usadas de un objeto.
    public void consumir(String id) {
        if(Tienda.articulo(id).decoracion()) throw new IllegalStateException("Las decoraciones no se consumen.");
        int n=cantidad(id); if(n<1) throw new IllegalStateException("No tienes ese artículo. Cómpralo en la tienda.");
        if(n==1) cantidades.remove(id); else cantidades.put(id,n-1);
    }
    // Coloca una decoración en la zona elegida.
    public void equipar(String id) {
        Articulo a=Tienda.articulo(id);
        if(!a.decoracion()) throw new IllegalStateException("Este artículo no es una decoración.");
        if(cantidad(id)<1) throw new IllegalStateException("Primero compra esta decoración.");
        if(!a.lugar.cabeEn(zona)) throw new IllegalStateException("Esta decoración sólo cabe en el dormitorio.");
        for(EnumMap<Articulo.Lugar,String> m:zonas.values())m.values().remove(id);
        actuales().put(a.lugar,id);
    }
    // Quita una decoración colocada.
    public void retirar(Articulo.Lugar lugar) { actuales().remove(lugar); }
    /** Zona en la que se colocan y retiran las decoraciones ahora. */
    public int zona() { return zona; }
}
