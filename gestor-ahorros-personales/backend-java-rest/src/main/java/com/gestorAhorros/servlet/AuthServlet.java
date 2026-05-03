package com.gestorAhorros.servlet;

import com.gestorAhorros.dao.UserDAO;
import com.gestorAhorros.model.User;
import com.gestorAhorros.util.JsonUtil;
import com.gestorAhorros.util.PasswordUtil;
import com.gestorAhorros.util.TokenUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Servlet de autenticación.
 *
 * Rutas:
 *   POST /api/auth/register  → Registro de nuevo usuario
 *   POST /api/auth/login     → Login y obtención de token
 *   POST /api/auth/logout    → Cierre de sesión (invalidar token)
 */
public class AuthServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(AuthServlet.class.getName());
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String pathInfo = req.getPathInfo(); // "/register", "/login", "/logout"

        if (pathInfo == null || pathInfo.equals("/")) {
            JsonUtil.enviarError(resp, HttpServletResponse.SC_BAD_REQUEST, "Ruta no especificada");
            return;
        }

        switch (pathInfo) {
            case "/register" -> manejarRegistro(req, resp);
            case "/login"    -> manejarLogin(req, resp);
            case "/logout"   -> manejarLogout(req, resp);
            default          -> JsonUtil.enviarError(resp, HttpServletResponse.SC_NOT_FOUND, "Ruta no encontrada");
        }
    }

    // =====================================================================
    // POST /api/auth/register
    // Body: { "nombre": "Ana", "apellidos": "García", "email": "ana@mail.com", "password": "1234" }
    // =====================================================================
    private void manejarRegistro(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        RegisterRequest body;
        try {
            body = JsonUtil.GSON.fromJson(
                    new InputStreamReader(req.getInputStream(), StandardCharsets.UTF_8),
                    RegisterRequest.class
            );
        } catch (Exception e) {
            JsonUtil.enviarError(resp, HttpServletResponse.SC_BAD_REQUEST, "JSON inválido");
            return;
        }

        // Validaciones básicas
        if (body == null || body.email() == null || body.password() == null
                || body.nombre() == null || body.email().isBlank() || body.password().length() < 6) {
            JsonUtil.enviarError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Nombre, email y contraseña (mínimo 6 caracteres) son obligatorios");
            return;
        }

        if (userDAO.existeEmail(body.email())) {
            JsonUtil.enviarError(resp, HttpServletResponse.SC_CONFLICT,
                    "El email ya está registrado");
            return;
        }

        String salt = PasswordUtil.generarSalt();
        String hash = PasswordUtil.hashPassword(body.password(), salt);

        User nuevoUsuario = new User();
        nuevoUsuario.setNombre(body.nombre());
        nuevoUsuario.setApellidos(body.apellidos() != null ? body.apellidos() : "");
        nuevoUsuario.setEmail(body.email());
        nuevoUsuario.setPasswordHash(hash);
        nuevoUsuario.setSalt(salt);

        int newId = userDAO.registrar(nuevoUsuario);
        if (newId == -1) {
            JsonUtil.enviarError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Error al registrar el usuario");
            return;
        }

        String token = TokenUtil.generarToken(newId);
        JsonUtil.enviarRespuesta(resp, HttpServletResponse.SC_CREATED,
                new AuthResponse(newId, body.nombre(), body.email(), token));
    }

    // =====================================================================
    // POST /api/auth/login
    // Body: { "email": "ana@mail.com", "password": "1234" }
    // =====================================================================
    private void manejarLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        LoginRequest body;
        try {
            body = JsonUtil.GSON.fromJson(
                    new InputStreamReader(req.getInputStream(), StandardCharsets.UTF_8),
                    LoginRequest.class
            );
        } catch (Exception e) {
            JsonUtil.enviarError(resp, HttpServletResponse.SC_BAD_REQUEST, "JSON inválido");
            return;
        }

        if (body == null || body.email() == null || body.password() == null) {
            JsonUtil.enviarError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Email y contraseña son obligatorios");
            return;
        }

        Optional<User> usuario = userDAO.buscarPorEmail(body.email());
        if (usuario.isEmpty()) {
            JsonUtil.enviarError(resp, HttpServletResponse.SC_UNAUTHORIZED,
                    "Credenciales incorrectas");
            return;
        }

        User u = usuario.get();
        if (!PasswordUtil.verificarPassword(body.password(), u.getSalt(), u.getPasswordHash())) {
            JsonUtil.enviarError(resp, HttpServletResponse.SC_UNAUTHORIZED,
                    "Credenciales incorrectas");
            return;
        }

        String token = TokenUtil.generarToken(u.getId());
        JsonUtil.enviarRespuesta(resp, new AuthResponse(u.getId(), u.getNombre(), u.getEmail(), token));
    }

    // =====================================================================
    // POST /api/auth/logout
    // Header: Authorization: Bearer <token>
    // =====================================================================
    private void manejarLogout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String token = TokenUtil.extraerToken(req.getHeader("Authorization"));
        if (token != null) {
            TokenUtil.invalidarToken(token);
        }
        JsonUtil.enviarRespuesta(resp, new JsonUtil.MensajeResponse("Sesión cerrada correctamente"));
    }

    // --- DTOs internos (records Java 16+) ---
    private record RegisterRequest(String nombre, String apellidos, String email, String password) {}
    private record LoginRequest(String email, String password) {}
    private record AuthResponse(int userId, String nombre, String email, String token) {}
}
