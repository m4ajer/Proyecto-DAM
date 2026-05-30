package com.gestorAhorros.rest;

import com.gestorAhorros.dao.UserDAO;
import com.gestorAhorros.model.User;
import com.gestorAhorros.util.PasswordUtil;
import com.gestorAhorros.util.TokenUtil;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Map;
import java.util.Optional;

/**
 * Recurso REST de autenticación.
 *
 * POST /api/auth/register  — Registro de nuevo usuario
 * POST /api/auth/login     — Login y obtención de token
 * POST /api/auth/logout    — Cierre de sesión (invalida el token)
 */
@Path("auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    private final UserDAO userDAO = new UserDAO();

    @POST
    @Path("register")
    public Response register(RegisterRequest body) {
        if (body == null || body.email() == null || body.password() == null
                || body.nombre() == null || body.email().isBlank() || body.password().length() < 6) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Nombre, email y contraseña (mínimo 6 caracteres) son obligatorios"))
                    .build();
        }

        if (userDAO.existeEmail(body.email())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(Map.of("error", "El email ya está registrado"))
                    .build();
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
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", "Error al registrar el usuario"))
                    .build();
        }

        String token = TokenUtil.generarToken(newId);
        return Response.status(Response.Status.CREATED)
                .entity(new AuthResponse(newId, body.nombre(), body.email(), token))
                .build();
    }

    @POST
    @Path("login")
    public Response login(LoginRequest body) {
        if (body == null || body.email() == null || body.password() == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Email y contraseña son obligatorios"))
                    .build();
        }

        Optional<User> usuario = userDAO.buscarPorEmail(body.email());
        if (usuario.isEmpty()) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(Map.of("error", "Credenciales incorrectas"))
                    .build();
        }

        User u = usuario.get();
        if (!PasswordUtil.verificarPassword(body.password(), u.getSalt(), u.getPasswordHash())) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(Map.of("error", "Credenciales incorrectas"))
                    .build();
        }

        String token = TokenUtil.generarToken(u.getId());
        return Response.ok(new AuthResponse(u.getId(), u.getNombre(), u.getEmail(), token)).build();
    }

    @POST
    @Path("logout")
    public Response logout(@HeaderParam("Authorization") String authHeader) {
        String token = TokenUtil.extraerToken(authHeader);
        if (token != null) {
            TokenUtil.invalidarToken(token);
        }
        return Response.ok(Map.of("mensaje", "Sesión cerrada correctamente")).build();
    }

    public record RegisterRequest(String nombre, String apellidos, String email, String password) {}
    public record LoginRequest(String email, String password) {}
    public record AuthResponse(int userId, String nombre, String email, String token) {}
}
