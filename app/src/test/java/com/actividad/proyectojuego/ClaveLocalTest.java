package com.actividad.proyectojuego;

// Pruebas que revisan clave local.

import org.junit.Test;
import java.util.Arrays;
import static org.junit.Assert.*;

public class ClaveLocalTest {
    @Test public void aceptaSoloLaClaveCorrecta() {
        byte[] sal=ClaveLocal.nuevaSal(); byte[] hash=ClaveLocal.derivar("MiLaboratorio2026",sal);
        assertTrue(ClaveLocal.verificar("MiLaboratorio2026",sal,hash));
        assertFalse(ClaveLocal.verificar("otraContraseña",sal,hash));
    }
    @Test public void laSalCambiaElResultado() {
        byte[] primera=ClaveLocal.nuevaSal(), segunda=ClaveLocal.nuevaSal();
        assertFalse(Arrays.equals(primera,segunda));
        assertFalse(Arrays.equals(ClaveLocal.derivar("MiLaboratorio2026",primera),ClaveLocal.derivar("MiLaboratorio2026",segunda)));
    }
}
