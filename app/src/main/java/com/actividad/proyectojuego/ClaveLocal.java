package com.actividad.proyectojuego;

// Protege las contraseñas y comprueba si la clave escrita coincide.

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class ClaveLocal {
    private ClaveLocal() { }
    // Crea datos aleatorios para proteger cada contraseña de forma distinta.
    public static byte[] nuevaSal() {
        byte[] sal = new byte[16]; new SecureRandom().nextBytes(sal); return sal;
    }
    // Convierte la contraseña en un valor protegido; no guarda el texto original.
    public static byte[] derivar(String clave, byte[] sal) {
        PBEKeySpec spec = new PBEKeySpec(clave.toCharArray(), sal, 120000, 256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (GeneralSecurityException e) { throw new IllegalStateException("No se pudo proteger la cuenta", e); }
        finally { spec.clearPassword(); }
    }
    public static boolean verificar(String clave, byte[] sal, byte[] hash) {
        return MessageDigest.isEqual(derivar(clave, sal), hash);
    }
}
