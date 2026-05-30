package com.gestorAhorros.rest;

import com.gestorAhorros.dao.MovementDAO;
import com.gestorAhorros.model.Movement;
import com.gestorAhorros.util.TokenUtil;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.Optional;

/**
 * Recurso REST de movimientos.
 *
 * GET    /api/movements?userId=&categoryId=&from=yyyy-MM-dd&to=yyyy-MM-dd
 * POST   /api/movements
 * PUT    /api/movements/{id}
 * DELETE /api/movements/{id}
 *
 * Todos los endpoints requieren: Authorization: Bearer <token>
 */
@Path("movements")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MovementResource {

    private final MovementDAO movementDAO = new MovementDAO();

    @GET
    public Response getMovements(
            @HeaderParam("Authorization") String authHeader,
            @QueryParam("userId") int userId,
            @QueryParam("categoryId") Integer categoryId,
            @QueryParam("from") String from,
            @QueryParam("to") String to) {

        if (autenticar(authHeader) < 0) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(Map.of("error", "No autenticado. Proporciona un token Bearer válido."))
                    .build();
        }

        int catId = categoryId != null ? categoryId : 0;
        return Response.ok(movementDAO.buscar(userId, catId, parseFecha(from), parseFecha(to))).build();
    }

    @POST
    public Response createMovement(
            @HeaderParam("Authorization") String authHeader,
            MovementRequest body) {

        int userId = autenticar(authHeader);
        if (userId < 0) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(Map.of("error", "No autenticado. Proporciona un token Bearer válido."))
                    .build();
        }

        String error = validar(body);
        if (error != null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", error))
                    .build();
        }

        Movement m = construir(body, userId, 0);
        int newId = movementDAO.crear(m);
        if (newId < 0) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", "Error al crear el movimiento"))
                    .build();
        }

        Optional<Movement> creado = movementDAO.buscarPorId(newId, userId);
        return Response.status(Response.Status.CREATED)
                .entity(creado.orElse(m))
                .build();
    }

    @PUT
    @Path("{id}")
    public Response updateMovement(
            @HeaderParam("Authorization") String authHeader,
            @PathParam("id") int id,
            MovementRequest body) {

        int userId = autenticar(authHeader);
        if (userId < 0) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(Map.of("error", "No autenticado. Proporciona un token Bearer válido."))
                    .build();
        }

        if (movementDAO.buscarPorId(id, userId).isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "Movimiento no encontrado"))
                    .build();
        }

        String error = validar(body);
        if (error != null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", error))
                    .build();
        }

        Movement m = construir(body, userId, id);
        if (!movementDAO.actualizar(m)) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", "Error al actualizar el movimiento"))
                    .build();
        }

        Optional<Movement> actualizado = movementDAO.buscarPorId(id, userId);
        return Response.ok(actualizado.orElse(m)).build();
    }

    @DELETE
    @Path("{id}")
    public Response deleteMovement(
            @HeaderParam("Authorization") String authHeader,
            @PathParam("id") int id) {

        int userId = autenticar(authHeader);
        if (userId < 0) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(Map.of("error", "No autenticado. Proporciona un token Bearer válido."))
                    .build();
        }

        if (movementDAO.buscarPorId(id, userId).isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "Movimiento no encontrado"))
                    .build();
        }

        if (movementDAO.eliminar(id, userId)) {
            return Response.ok(Map.of("mensaje", "Movimiento eliminado correctamente")).build();
        }
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of("error", "Error al eliminar el movimiento"))
                .build();
    }

    // ===== Auxiliares =====

    private int autenticar(String authHeader) {
        return TokenUtil.validarToken(TokenUtil.extraerToken(authHeader));
    }

    private String validar(MovementRequest r) {
        if (r == null) return "Cuerpo de la petición vacío";
        if (r.descripcion() == null || r.descripcion().isBlank()) return "La descripción es obligatoria";
        if (r.importe() == null || r.importe().compareTo(BigDecimal.ZERO) <= 0) return "El importe debe ser mayor que 0";
        if (r.tipo() == null || (!r.tipo().equals("INGRESO") && !r.tipo().equals("GASTO"))) return "El tipo debe ser INGRESO o GASTO";
        if (r.fecha() == null || r.fecha().isBlank()) return "La fecha es obligatoria (formato yyyy-MM-dd)";
        try { LocalDate.parse(r.fecha()); } catch (DateTimeParseException e) { return "Formato de fecha inválido (usa yyyy-MM-dd)"; }
        if (r.categoryId() <= 0) return "El categoryId es obligatorio y debe ser mayor que 0";
        return null;
    }

    private Movement construir(MovementRequest r, int userId, int id) {
        Movement m = new Movement();
        m.setId(id);
        m.setUserId(userId);
        m.setCategoryId(r.categoryId());
        m.setDescripcion(r.descripcion());
        m.setImporte(r.importe());
        m.setTipo(r.tipo());
        m.setFecha(LocalDate.parse(r.fecha()));
        m.setNotas(r.notas() != null ? r.notas() : "");
        return m;
    }

    private LocalDate parseFecha(String s) {
        if (s == null || s.isBlank()) return null;
        try { return LocalDate.parse(s); } catch (DateTimeParseException e) { return null; }
    }

    public record MovementRequest(
            int categoryId,
            String descripcion,
            BigDecimal importe,
            String tipo,
            String fecha,
            String notas
    ) {}
}
