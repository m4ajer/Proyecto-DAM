package com.gestorAhorros.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import java.util.logging.Logger;

/**
 * Utilidad para el hash seguro de contraseñas usando PBKDF2 con HMAC-SHA256.
 *
 * Parámetros de seguridad:
 *  - Algoritmo: PBKDF2WithHmacSHA256
 *  - Iteraciones: 310.000 (recomendación OWASP 2023)
 *  - Longitud del hash: 256 bits
 *  - Salt: 128 bits aleatorio por usuario
 */
public class PasswordUtil {

    private static final Logger LOGGER = Logger.getLogger(PasswordUtil.class.getName());

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACIONES   = 310_000;
    private static final int LONGITUD_BITS = 256;
    private static final int BYTES_SALT    = 16;   // 128 bits

    private PasswordUtil() {}

    /**
     * Genera un salt aleatorio criptográficamente seguro.
     *
     * @return Salt codificado en Base64.
     */
    public static String generarSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[BYTES_SALT];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /**
     * Calcula el hash PBKDF2 de la contraseña con el salt indicado.
     *
     * @param password Contraseña en texto plano.
     * @param saltBase64 Salt en Base64 (generado con {@link #generarSalt()}).
     * @return Hash de la contraseña codificado en Base64.
     * @throws RuntimeException si el algoritmo no está disponible (no debería ocurrir en JDK estándar).
     */
    public static String hashPassword(String password, String saltBase64) {
        try {
            byte[] salt = Base64.getDecoder().decode(saltBase64);
            PBEKeySpec spec = new PBEKeySpec(
                    password.toCharArray(),
                    salt,
                    ITERACIONES,
                    LONGITUD_BITS
            );
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITMO);
            byte[] hash = factory.generateSecret(spec).getEncoded();
            spec.clearPassword();
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            LOGGER.severe("Error al calcular hash de contraseña: " + e.getMessage());
            throw new RuntimeException("Error en el hash de contraseña", e);
        }
    }

    /**
     * Verifica si la contraseña en texto plano coincide con el hash almacenado.
     *
     * @param password      Contraseña proporcionada por el usuario.
     * @param saltBase64    Salt almacenado en la base de datos.
     * @param hashAlmacenado Hash almacenado en la base de datos.
     * @return true si la contraseña es correcta, false en caso contrario.
     */
    public static boolean verificarPassword(String password, String saltBase64, String hashAlmacenado) {
        String hashCalculado = hashPassword(password, saltBase64);
        // Comparación de tiempo constante para evitar timing attacks
        return constantTimeEquals(hashCalculado, hashAlmacenado);
    }

    /**
     * Comparación de strings en tiempo constante (resistente a timing attacks).
     */
    private static boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) return false;
        int resultado = 0;
        for (int i = 0; i < a.length(); i++) {
            resultado |= a.charAt(i) ^ b.charAt(i);
        }
        return resultado == 0;
    }
}
