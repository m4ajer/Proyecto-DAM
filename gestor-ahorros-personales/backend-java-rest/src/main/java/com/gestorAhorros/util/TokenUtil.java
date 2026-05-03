package com.gestorAhorros.util;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

/**
 * Gestión simple de tokens de sesión en memoria.
 *
 * Genera tokens seguros aleatorios de 32 bytes (256 bits) y los almacena
 * en un mapa en memoria asociados al userId.
 *
 * NOTA: Esta implementación es adecuada para desarrollo y proyectos educativos.
 * En producción se recomienda usar JWT (e.g. con la librería JJWT) o almacenar
 * tokens en base de datos con caducidad controlada.
 */
public class TokenUtil {

    private static final Logger LOGGER = Logger.getLogger(TokenUtil.class.getName());
    private static final int TOKEN_BYTES = 32;

    // Mapa token -> userId (en producción: almacenar en BD o Redis)
    private static final Map<String, Integer> tokenStore = new ConcurrentHashMap<>();

    // Mapa token -> timestamp de creación (para expiración)
    private static final Map<String, Long> tokenTimestamps = new ConcurrentHashMap<>();

    // Expiración del token: 24 horas en milisegundos
    private static final long TOKEN_EXPIRY_MS = 24 * 60 * 60 * 1000L;

    private TokenUtil() {}

    /**
     * Genera un nuevo token seguro y lo asocia al userId dado.
     *
     * @param userId ID del usuario autenticado.
     * @return Token en formato Base64 URL-safe.
     */
    public static String generarToken(int userId) {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[TOKEN_BYTES];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        tokenStore.put(token, userId);
        tokenTimestamps.put(token, System.currentTimeMillis());
        LOGGER.info("Token generado para userId=" + userId);
        return token;
    }

    /**
     * Valida el token y devuelve el userId asociado, o -1 si no es válido o expiró.
     */
    public static int validarToken(String token) {
        if (token == null || !tokenStore.containsKey(token)) return -1;

        long creado = tokenTimestamps.getOrDefault(token, 0L);
        if (System.currentTimeMillis() - creado > TOKEN_EXPIRY_MS) {
            // Token expirado
            tokenStore.remove(token);
            tokenTimestamps.remove(token);
            return -1;
        }
        return tokenStore.get(token);
    }

    /**
     * Invalida (cierra sesión) el token dado.
     */
    public static void invalidarToken(String token) {
        tokenStore.remove(token);
        tokenTimestamps.remove(token);
    }

    /**
     * Extrae el token de la cabecera Authorization (formato: "Bearer <token>").
     *
     * @param authHeader Valor completo de la cabecera Authorization.
     * @return El token sin el prefijo "Bearer ", o null si no tiene el formato esperado.
     */
    public static String extraerToken(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7).trim();
        }
        return null;
    }
}
