package com.actividad.proyectojuego;

// Reúne el progreso, monedas, inventario y estado del juego.

public class Partida {
    public final DefensaCiudad defensa=new DefensaCiudad();
    public final ProyectosRobot proyectos=new ProyectosRobot();
    final InventoEspecial protocore=new InventoEspecial();
    public final InventoEspecial dream=new InventoEspecial(true), clone=new InventoEspecial(false);
    public final Barbatron barbatron=new Barbatron();
    public final DexoTransformer dexo=new DexoTransformer();
    public final Personaje personaje = new Personaje();
    public final Inventario inventario = new Inventario();
    public final Historia historia = new Historia();
    public final Reconstruccion reconstruccion = new Reconstruccion();
    public final Vestuario vestuario = new Vestuario();
    public final Quimica quimica = new Quimica();
    public final Carrito carrito = new Carrito();
    boolean construido(int id) {
        switch(id) {
            case 0: return barbatron.construido();
            case 1: return dexo.construido();
            case 2: return dream.construido();
            case 3: return clone.construido();
            case 4: return protocore.construido();
            default: return proyectos.construido(id);
        }
    }
    boolean instalado(int id) {
        switch(id) {
            case 0: return barbatron.colocado();
            case 1: return dexo.colocado();
            case 2: return dream.colocado();
            case 3: return clone.colocado();
            case 4: return protocore.colocado();
            default: return proyectos.colocado(id);
        }
    }
    String[] componentesDe(int invento) {
        switch (invento) {
            case 0: return Barbatron.PIEZAS;
            case 1: return DexoTransformer.PIEZAS;
            case 2: return dream.piezas();
            case 3: return clone.piezas();
            case 4: return protocore.piezas();
            default: return ProyectosRobot.PIEZAS[invento - 5];
        }
    }

    void buscarComponente(int invento, String pieza, long ahora) {
        if (!java.util.Arrays.asList(componentesDe(invento)).contains(pieza))
            throw new IllegalArgumentException("Pieza ajena a la receta.");
        if (ocupado(ahora) || descansoHasta > ahora)
            throw new IllegalStateException("Espera a que Dexter termine su actividad.");
        if (personaje.necesidades.energia < 5)
            throw new IllegalStateException("Necesitas 5 de energía para explorar.");
        inventario.agregar(pieza, 1);
        personaje.necesidades.cambiar(0, 0, -5, 0, 0);
    }
    public long ultimaActualizacion, descansoHasta, ultimaAccion;
    public long ultimoGuardado;
    public long banoHasta;
    public long comerHasta;
    public String comidaActiva="";
    public int estancia; // 0: habitación, 1: ducha, 2: comedor.
    // Comprueba si Dexter está haciendo otra actividad.
    public boolean ocupado(long ahora){return defensa.enCombate() || banoHasta>ahora || comerHasta>ahora || dream.activo(ahora);}
    public void irCasa(int destino,long ahora){
        if(destino<0 || destino>2)throw new IllegalArgumentException("Zona desconocida.");
        if(ocupado(ahora))throw new IllegalStateException("Espera a que Dexter termine su actividad.");
        if(dormido(ahora)&&destino!=0)throw new IllegalStateException("Primero despierta a Dexter en la cama.");
        reconstruccion.visitar(0);estancia=destino;
    }
    public int monedas = 100, experiencia;
    public int recordMemoria, recordPiezas, victoriasMemoria, victoriasPiezas, partidasJugadas;
    public String rondaActiva = "";
    public int tipoRonda;
    public String impedimentoMinijuego(long ahora) {
        actualizar(ahora);
        if(ocupado(ahora))return "Espera a que Dexter termine su actividad.";
        if (dormido(ahora)) return "Espera a que Dexter termine de descansar.";
        if (personaje.necesidades.salud < 40) return "Necesitas al menos 40 de salud.";
        if (personaje.necesidades.energia < 12) return "Necesitas al menos 12 de energía.";
        return null;
    }
    // Suma la recompensa obtenida en el minijuego.
    public boolean premiar(String token, int tipo, int puntos, boolean victoria) {
        if (!RondaMinijuego.valido(tipo)) return false;
        if (token == null || token.isEmpty() || !token.equals(rondaActiva) || tipo != tipoRonda) return false;
        int limite = tipo == RondaMinijuego.MEMORIA ? 50 : tipo == RondaMinijuego.PIEZAS ? 360 : 160;
        if (puntos < 0 || puntos > limite) return false;
        if (victoria && puntos < (tipo == RondaMinijuego.MEMORIA ? 50 : 100)) return false;
        monedas += puntos / 2; experiencia += puntos / 5;
        personaje.necesidades.cambiar(-2, puntos > 0 ? 8 : -2, 0, -3, 0);
        if (tipo == RondaMinijuego.MEMORIA) { recordMemoria = Math.max(recordMemoria, puntos); if(victoria) victoriasMemoria++; }
        else if(tipo == RondaMinijuego.PIEZAS) {
            recordPiezas = Math.max(recordPiezas, puntos); if(victoria) victoriasPiezas++;
            reconstruccion.agregarMaterial(0,puntos/30);
            reconstruccion.agregarMaterial(1,puntos/50);
            reconstruccion.agregarMaterial(2,puntos/100);
        }
        partidasJugadas++; rondaActiva = ""; tipoRonda = 0; return true;
    }
    public Partida(long ahora) { ultimaActualizacion = ahora; }
    public int nivel() { return Math.min(5, 1 + experiencia / 100); }
    public boolean dormido(long ahora) { return descansoHasta > ahora; }
    // Inicia el descanso de Dexter.
    public String dormir(long ahora) {
        actualizar(ahora);
        if(ocupado(ahora)) throw new IllegalStateException("Espera a que termine su actividad.");
        if(dormido(ahora)) throw new IllegalStateException("Dexter ya está dormido.");
        if(reconstruccion.zona()!=0 || estancia!=0) throw new IllegalStateException("Vuelve al dormitorio y toca la cama.");
        descansoHasta=Long.MAX_VALUE;
        return "Dexter se puso la pijama. Recuperará energía mientras duerme, incluso con la app cerrada. Toca la cama para despertarlo.";
    }
    // Termina el descanso.
    public String despertar(long ahora) {
        actualizar(ahora);
        if(!dormido(ahora)) throw new IllegalStateException("Dexter ya está despierto.");
        descansoHasta=0;
        return "¡Arriba, Dexter! El cambiador prepara su "+Vestuario.NOMBRES[vestuario.elegido()].toLowerCase(java.util.Locale.ROOT)+".";
    }
    // Aplica el tiempo que pasó y actualiza las necesidades.
    public void actualizar(long ahora) {
        if (ahora <= ultimaActualizacion) return;
        long finSueno = Math.min(ahora, descansoHasta);
        if (finSueno > ultimaActualizacion)
            personaje.necesidades.transcurrir((finSueno - ultimaActualizacion) / 3600000.0, true);
        long inicioDespierto = Math.max(ultimaActualizacion, finSueno);
        if (ahora > inicioDespierto)
            personaje.necesidades.transcurrir((ahora - inicioDespierto) / 3600000.0, false);
        ultimaActualizacion = ahora;
    }
    // Aplica una acción del jugador a la partida.
    public String actuar(int accion, long ahora) {
        if(ocupado(ahora))return "Espera a que Dexter termine su actividad.";
        if(accion==2) { try { return dormir(ahora); } catch(IllegalStateException e) { return e.getMessage(); } }
        if(accion==0 || accion==3 || accion==4) {
            String id=accion==0 ? "sandwich" : accion==3 ? "jabon" : "botiquin";
            try { return Tienda.usar(this,id,ahora); }
            catch(IllegalStateException e) { return e.getMessage(); }
        }
        actualizar(ahora);
        if (dormido(ahora)) return "Dexter está descansando. Espera a que termine.";
        if (ahora - ultimaAccion < 3000) return "Espera unos segundos entre cuidados.";
        Necesidades n = personaje.necesidades;
        String mensaje;
        switch (accion) {
            case 1:
                if (n.energia < 12) return "Necesitas al menos 12 de energía para jugar.";
                n.cambiar(-3, 15, -12, -4, 0); mensaje = "Un descanso divertido entre experimentos."; break;
            case 5:
                if (n.energia < 15 || n.salud < 40) return "Para entrenar necesitas 15 de energía y 40 de salud.";
                n.cambiar(-5, 5, -15, -5, 0); monedas += 10;
                mensaje = "¡Prueba científica completada! +10 monedas."; break;
            default: return "Acción desconocida.";
        }
        experiencia += 5; ultimaAccion = ahora;
        return mensaje + " +5 XP";
    }
}
