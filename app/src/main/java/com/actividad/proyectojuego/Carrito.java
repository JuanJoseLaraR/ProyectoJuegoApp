package com.actividad.proyectojuego;

// Reúne los productos elegidos y calcula el pago de la compra.

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Pedido pendiente: nunca descuenta monedas hasta validar todas sus líneas. */
public final class Carrito {
    private final Map<String,Integer> lineas=new LinkedHashMap<>();
    public Map<String,Integer> lineas() { return Collections.unmodifiableMap(lineas); }
    public int cantidad(String id) { return lineas.containsKey(id)?lineas.get(id):0; }
    public int unidades() { int n=0; for(int c:lineas.values()) n+=c; return n; }
    public int total() { int n=0; for(Map.Entry<String,Integer> e:lineas.entrySet()) n+=Tienda.articulo(e.getKey()).precio*e.getValue(); return n; }
    public void agregar(Partida p,String id) {
        Articulo a=Tienda.articulo(id); int n=cantidad(id)+1;
        if(p.nivel()<a.nivel) throw new IllegalStateException("Disponible en el nivel "+a.nivel+".");
        if(p.inventario.cantidad(id)+n>(a.decoracion()?1:99)) throw new IllegalStateException("No cabe otra unidad en tu inventario.");
        lineas.put(id,n);
    }
    public void quitar(String id) { int n=cantidad(id); if(n<=1)lineas.remove(id); else lineas.put(id,n-1); }
    public void vaciar() { lineas.clear(); }
    public String pagar(Partida p) {
        if(lineas.isEmpty()) throw new IllegalStateException("El carrito está vacío.");
        int coste=total(), unidades=unidades();
        if(p.monedas<coste) throw new IllegalStateException("Te faltan "+(coste-p.monedas)+" monedas. Tu carrito sigue guardado.");
        for(Map.Entry<String,Integer> e:lineas.entrySet()) {
            Articulo a=Tienda.articulo(e.getKey());
            if(p.nivel()<a.nivel || p.inventario.cantidad(a.id)+e.getValue()>(a.decoracion()?1:99))
                throw new IllegalStateException("Revisa la cantidad de "+a.nombre+". No se ha cobrado nada.");
        }
        for(Map.Entry<String,Integer> e:lineas.entrySet()) p.inventario.agregar(e.getKey(),e.getValue());
        p.monedas-=coste; lineas.clear();
        return "Pedido entregado: "+unidades+" artículos en tu inventario. -"+coste+" monedas.";
    }
    public String guardar() {
        StringBuilder s=new StringBuilder("1");
        for(Map.Entry<String,Integer> e:lineas.entrySet()) s.append(';').append(e.getKey()).append(':').append(e.getValue());
        return s.toString();
    }
    public void restaurar(String s) {
        lineas.clear(); if(s==null || s.isEmpty())return;
        String[] partes=s.split(";"); if(!"1".equals(partes[0]))return;
        for(int i=1;i<partes.length;i++) try {
            String[] par=partes[i].split(":"); if(par.length!=2)continue;
            Articulo a=Tienda.articulo(par[0]); int n=Integer.parseInt(par[1]);
            if(n>0 && n<=(a.decoracion()?1:99))lineas.put(a.id,n);
        } catch(IllegalArgumentException ignored) { }
    }
}
