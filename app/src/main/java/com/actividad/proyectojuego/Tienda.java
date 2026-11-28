package com.actividad.proyectojuego;

// Define los productos y aplica las compras y el uso de objetos.

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class Tienda {
    private Tienda() { }
    private static final List<Articulo> CATALOGO=Collections.unmodifiableList(Arrays.asList(
        new Articulo("sandwich","Sándwich","+22 alimentación, +4 felicidad, −3 higiene",Articulo.Tipo.ALIMENTO,8,1,null),
        new Articulo("batido","Batido energético","+30 alimentación, +8 energía, −2 higiene",Articulo.Tipo.ALIMENTO,14,1,null),
        new Articulo("chispa","Chispa cítrica","+55 energía. Para recuperar el sueño.",Articulo.Tipo.ALIMENTO,35,1,null),
        new Articulo("nutribatido","Nutribatido","+65 alimentación y +10 felicidad.",Articulo.Tipo.ALIMENTO,30,1,null),
        new Articulo("total","Fórmula Total","Restaura todas las necesidades a 100.",Articulo.Tipo.ALIMENTO,120,1,null),
        new Articulo("terrario_timmy","Hábitat y lupa de Timmy","Componente para construir inventos y hábitats.",Articulo.Tipo.INGREDIENTE,35,1,null),
        new Articulo("madera","Madera para hábitats","Componente para construir inventos y hábitats.",Articulo.Tipo.INGREDIENTE,5,1,null),
        new Articulo("carroceria_oso","Carrocería de oso","Componente para construir inventos y hábitats.",Articulo.Tipo.INGREDIENTE,70,1,null),
        new Articulo("alas_nave","Ala mecánica dorada","Componente para construir inventos y hábitats.",Articulo.Tipo.INGREDIENTE,40,1,null),
        new Articulo("arnes_ave","Arnés de vuelo","Componente para construir inventos y hábitats.",Articulo.Tipo.INGREDIENTE,35,1,null),
        new Articulo("pico_loro","Pico y módulo de voz","Componente para construir inventos y hábitats.",Articulo.Tipo.INGREDIENTE,30,1,null),
        new Articulo("sombrero_robot","Cabina vaquera","Componente para construir inventos y hábitats.",Articulo.Tipo.INGREDIENTE,50,1,null),
        new Articulo("mano_robot","Mano articulada","Componente para construir inventos y hábitats.",Articulo.Tipo.INGREDIENTE,60,1,null),
        new Articulo("casco_facial","Casco mutador","Componente para construir inventos y hábitats.",Articulo.Tipo.INGREDIENTE,65,1,null),
        new Articulo("cojin_monkey","Cojín de Monkey","Componente para construir inventos y hábitats.",Articulo.Tipo.INGREDIENTE,20,1,null),
        new Articulo("casco_2000","Casco Robo Dexo 2000","Casco, visor y ventilación del Robo Dexo 2000.",Articulo.Tipo.INGREDIENTE,100,1,null),
        new Articulo("nucleo_3000","Núcleo azul Robo Dexo 3000","Núcleo y estabilizador del robot gigante.",Articulo.Tipo.INGREDIENTE,150,1,null),
        new Articulo("reloj_temporal","Reloj temporal","Mecanismo de la máquina del tiempo.",Articulo.Tipo.INGREDIENTE,90,1,null),
        new Articulo("anillo_proto","Anillo orbital","Neurotomic Protocore: necesitas 3.",Articulo.Tipo.INGREDIENTE,30,1,null),
        new Articulo("estabilizador_proto","Estabilizador neurotómico","Neurotomic Protocore: necesitas 1.",Articulo.Tipo.INGREDIENTE,90,1,null),
        new Articulo("celda_proto","Celda neurotómica","Protocore: 3 al construir y 1 por activación.",Articulo.Tipo.INGREDIENTE,15,1,null),
        new Articulo("proyector_dream","Proyector onírico","Dream Machine: necesitas 1.",Articulo.Tipo.INGREDIENTE,55,1,null),
        new Articulo("cupula_dream","Cúpula luminosa","Dream Machine: necesitas 1.",Articulo.Tipo.INGREDIENTE,45,1,null),
        new Articulo("cristal_dream","Cristal de sueños","Dream Machine: 3 al construir y 1 por sueño.",Articulo.Tipo.INGREDIENTE,12,1,null),
        new Articulo("camara_clone","Cámara molecular","Clone-o-matic: necesitas 1.",Articulo.Tipo.INGREDIENTE,75,1,null),
        new Articulo("bobina_clone","Bobina duplicadora","Clone-o-matic: necesitas 2.",Articulo.Tipo.INGREDIENTE,35,1,null),
        new Articulo("gel_clone","Gel holográfico","Clone-o-matic: 3 al construir y 1 por activación.",Articulo.Tipo.INGREDIENTE,10,1,null),
        new Articulo("servo_dexo","Servomotor pesado","Dexo-transformer: necesitas 4.",Articulo.Tipo.INGREDIENTE,35,1,null),
        new Articulo("placa_dexo","Placa de aleación","Dexo-transformer: necesitas 6.",Articulo.Tipo.INGREDIENTE,20,1,null),
        new Articulo("nucleo_dexo","Núcleo de pilotaje","Dexo-transformer: necesitas 1.",Articulo.Tipo.INGREDIENTE,90,1,null),
        new Articulo("motor_barba","Motor de precisión","Pieza del Barba-a-tron: necesitas 1.",Articulo.Tipo.INGREDIENTE,40,1,null),
        new Articulo("espejo_barba","Espejo ovalado","Pieza del Barba-a-tron: necesitas 4.",Articulo.Tipo.INGREDIENTE,12,1,null),
        new Articulo("cartucho_barba","Cartucho capilar","Pieza ficticia del Barba-a-tron: necesitas 1. No se consume al cambiar de estilo.",Articulo.Tipo.INGREDIENTE,30,1,null),
        new Articulo("fruta","Fruta concentrada","Ingrediente para bebidas del laboratorio.",Articulo.Tipo.INGREDIENTE,8,1,null),
        new Articulo("esencia","Esencia de chispa","Ingrediente ficticio para bebidas energéticas.",Articulo.Tipo.INGREDIENTE,12,1,null),
        new Articulo("vitaminas","Cristales vitales","Ingrediente ficticio para Fórmula Total.",Articulo.Tipo.INGREDIENTE,18,1,null),
        new Articulo("jabon","Jabón de laboratorio","+25 higiene, +3 felicidad, −3 energía",Articulo.Tipo.CUIDADO,6,1,null),
        new Articulo("botiquin","Botiquín","+25 salud, +3 felicidad, −2 energía",Articulo.Tipo.CUIDADO,15,1,null),
        new Articulo("poster","Póster del átomo","Un átomo luminoso para la pared.",Articulo.Tipo.DECORACION,25,1,Articulo.Lugar.PARED),
        new Articulo("pantalla","Pantalla de datos","Una pantalla científica para la pared.",Articulo.Tipo.DECORACION,60,3,Articulo.Lugar.PARED),
        new Articulo("matraces","Juego de matraces","Frascos de colores para la mesa.",Articulo.Tipo.DECORACION,30,1,Articulo.Lugar.MESA),
        new Articulo("microscopio","Microscopio","Equipo de precisión para la mesa.",Articulo.Tipo.DECORACION,50,2,Articulo.Lugar.MESA),
        new Articulo("robot","Robot asistente","Un pequeño ayudante junto a Dexter.",Articulo.Tipo.DECORACION,80,4,Articulo.Lugar.SUELO),
        new Articulo("reactor","Minirreactor","La pieza estrella de tu laboratorio.",Articulo.Tipo.DECORACION,100,5,Articulo.Lugar.SUELO),
        new Articulo("poster_planetas","Póster del sistema solar","Planetas en órbita para la pared.",Articulo.Tipo.DECORACION,35,1,Articulo.Lugar.PARED),
        new Articulo("pizarra","Pizarrón de fórmulas","Ecuaciones a medio resolver para la pared.",Articulo.Tipo.DECORACION,45,2,Articulo.Lugar.PARED),
        new Articulo("lampara_lava","Lámpara de lava","Burbujas de colores que suben y bajan.",Articulo.Tipo.DECORACION,40,1,Articulo.Lugar.MESA),
        new Articulo("maqueta_cohete","Maqueta de cohete","Un cohete a escala sobre su base.",Articulo.Tipo.DECORACION,55,2,Articulo.Lugar.MESA),
        new Articulo("puf","Puf espacial","Un asiento suave con estrellas.",Articulo.Tipo.DECORACION,45,1,Articulo.Lugar.SUELO),
        new Articulo("telescopio","Telescopio","Para observar el cielo desde casa.",Articulo.Tipo.DECORACION,70,2,Articulo.Lugar.SUELO),
        new Articulo("movil_planetas","Móvil de planetas","Planetas que se mecen colgados del techo.",Articulo.Tipo.DECORACION,40,1,Articulo.Lugar.TECHO),
        new Articulo("avion_colgante","Avión colgante","Un avión de juguete suspendido en pleno vuelo.",Articulo.Tipo.DECORACION,35,1,Articulo.Lugar.TECHO),
        new Articulo("hormiguero","Granja de hormigas","Hormigas trabajando sin descanso en su repisa.",Articulo.Tipo.DECORACION,45,1,Articulo.Lugar.REPISA),
        new Articulo("trofeo","Trofeo de ciencias","Primer lugar en la feria de ciencias.",Articulo.Tipo.DECORACION,50,2,Articulo.Lugar.REPISA),
        new Articulo("alfombra_atomo","Alfombra de átomo","Una alfombra azul con un átomo bordado.",Articulo.Tipo.DECORACION,40,1,Articulo.Lugar.ALFOMBRA),
        new Articulo("alfombra_galaxia","Alfombra galáctica","Una galaxia en espiral a los pies de la cama.",Articulo.Tipo.DECORACION,60,3,Articulo.Lugar.ALFOMBRA)
    ));
    public static List<Articulo> catalogo() { return CATALOGO; }
    public static Articulo articulo(String id) {
        for(Articulo a:CATALOGO) if(a.id.equals(id)) return a;
        throw new IllegalArgumentException("Artículo desconocido.");
    }
    public static String comprar(Partida p,String id) {
        Articulo a=articulo(id);
        if(p.nivel()<a.nivel) throw new IllegalStateException("Se desbloquea en el nivel "+a.nivel+".");
        if(a.decoracion() && p.inventario.cantidad(id)>0) throw new IllegalStateException("Ya tienes esta decoración.");
        if(p.monedas<a.precio) throw new IllegalStateException("No tienes suficientes monedas.");
        p.inventario.agregar(id,1); p.monedas-=a.precio;
        return a.nombre+" añadido al inventario. −"+a.precio+" monedas.";
    }
    public static String usar(Partida p,String id,long ahora) {
        Articulo a=articulo(id);
        if(a.tipo==Articulo.Tipo.INGREDIENTE) throw new IllegalStateException("Utiliza los ingredientes en su receta de química o construcción.");
        if(a.decoracion()) throw new IllegalStateException("Usa Equipar para colocar esta decoración.");
        p.actualizar(ahora);
        if(p.ocupado(ahora)) throw new IllegalStateException("Espera a que Dexter termine de ducharse o comer.");
        if(p.dormido(ahora)) throw new IllegalStateException("Espera a que termine el descanso.");
        if(ahora-p.ultimaAccion<3000) throw new IllegalStateException("Espera unos segundos entre cuidados.");
        if(p.inventario.cantidad(id)<1) throw new IllegalStateException("No tienes "+a.nombre+". Cómpralo en la tienda.");
        Necesidades n=p.personaje.necesidades;
        if(a.tipo==Articulo.Tipo.ALIMENTO && !id.equals("chispa") && !id.equals("total") && n.alimentacion>=95) throw new IllegalStateException("Dexter ya está satisfecho.");
        switch(id) {
            case "chispa":
                if(n.energia>=100)throw new IllegalStateException("La energía ya está completa.");
                p.inventario.consumir(id);n.cambiar(0,0,55,0,0);break;
            case "nutribatido":p.inventario.consumir(id);n.cambiar(65,10,0,0,0);break;
            case "total":
                if(n.alimentacion>=100 && n.felicidad>=100 && n.energia>=100 && n.higiene>=100 && n.salud>=100)throw new IllegalStateException("Todas las necesidades están completas.");
                p.inventario.consumir(id);n.cambiar(100,100,100,100,100);break;
            case "sandwich": p.inventario.consumir(id); n.cambiar(22,4,0,-3,0); break;
            case "batido": p.inventario.consumir(id); n.cambiar(30,0,8,-2,0); break;
            case "jabon":
                if(n.higiene>=95) throw new IllegalStateException("Dexter ya está limpio.");
                if(n.energia<3) throw new IllegalStateException("Necesita 3 de energía para bañarse.");
                p.inventario.consumir(id); n.cambiar(0,3,-3,25,0); p.banoHasta=ahora+SecuenciaBano.DURACION; p.estancia=1; break;
            case "botiquin":
                if(n.salud>=95) throw new IllegalStateException("Dexter está saludable; guarda el botiquín para después.");
                if(n.energia<2) throw new IllegalStateException("Necesita 2 de energía para recibir atención.");
                p.inventario.consumir(id); n.cambiar(0,3,-2,0,25); break;
            default: throw new IllegalArgumentException("Este artículo no se puede usar.");
        }
        if(a.tipo==Articulo.Tipo.ALIMENTO){p.comerHasta=ahora+4000;p.comidaActiva=id;p.estancia=2;}
        p.experiencia+=5; p.ultimaAccion=ahora;
        return "Usaste "+a.nombre+". +5 XP";
    }
}
