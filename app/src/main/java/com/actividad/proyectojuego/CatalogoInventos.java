package com.actividad.proyectojuego;

// Guarda los nombres y datos básicos de los inventos.

/** Identidades estables: los índices se conservan en las partidas. */
public final class CatalogoInventos {
 private CatalogoInventos(){}
 public static final String[] NOMBRES={"Barba-a-tron","Dexo-transformer","Dream Machine","Clone-o-matic","Neurotomic Protocore","Robo Dexo 2000","Robo Dexo 3000","Máquina del tiempo","Timmy Termite","Oso amigable del bosque","Bird ship","Bird suit","Robot-parrot","Cowboy-robot","Robotic arm","Mutador facial","Monkey"};
 public static final int[] ZONAS={2,5,4,3,1,5,5,3,4,4,5,2,1,2,2,2,1};
 public static final String[] RESUMEN={
  "Cambia entre bigote de herradura, perilla con patillas, barba completa y aspecto normal.",
  "Armadura de pilotaje con modos de puños, cañón y saludo.",
  "Proyecta sueños y recupera energía y ánimo con cristales oníricos.",
  "Activa una proyección temporal de clones de Dexter.",
  "Estabiliza energía en un núcleo verde con órbitas atómicas.",
  "Robot pesado: activa una demostración de pisadas y puños durante 12 segundos.",
  "Robot gigante: activa su núcleo azul y una demostración de movimiento durante 12 segundos.",
  "Reloj experimental: proyecta un portal temporal durante 12 segundos; conserva tu progreso.",
  "Termita diminuta. Su hábitat tiene una lupa para observarla de cerca.",
  "Vehículo mecánico con forma de oso y cabina para Dexter.",
  "Nave roja y dorada con forma de ave para el hangar.",
  "Traje de vuelo con alas mecánicas y casco morado.",
  "Loro robótico verde. Reproduce un mensaje de la computadora y da +4 ánimo; espera de 30 segundos.",
  "Robot vaquero de largas piernas, sombrero blanco y cabina transparente.",
  "Brazo mecánico gigante: recupera 1 chatarra por 3 energía, con espera de 30 segundos.",
  "Transforma la cara de Dexter y permite recuperar su aspecto normal.",
  "Mascota del centro de mando. Prepara su jaula y dale fruta: +6 ánimo, espera de 30 segundos."
 };
 public static void validar(int id){if(id<0||id>=NOMBRES.length)throw new IllegalArgumentException("Invento desconocido.");}
 public static boolean disponible(int id){validar(id);return true;}
}
