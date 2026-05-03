package com.gestorAhorros.servlet;

import com.gestorAhorros.dao.MovementDAO;
import com.gestorAhorros.model.Movement;
import com.gestorAhorros.util.JsonUtil;
import com.gestorAhorros.util.TokenUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Servlet de gestión de movimientos.
 *
 * Rutas:
 *   GET    /api/movements?userId=&categoryId=&from=yyyy-MM-dd&to=yyyy-MM-dd
 *   POST   /api/movements
 *   PUT    /api/movements/{id}
 *   DELETE /api/movements/{id}
 *
 * Todos los endpoints requieren la cabecera: Authorization: Bearer <token>
 */
public class MovementServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(MovementServlet.class.getName());
    private final MovementDAO movementDAO = new MovementDAO();

    // =====================================================================
    // GET /api/movements
    // =====================================================================
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int userId = autenticar(req, resp);
        if (userId < 0) return;

        // Parámetros de filtro opcionales
        int categoryId = parseIntParam(req.getParameter("categoryId"), 0);
        LocalDate from = parseDateParam(req.getParameter("from"));
        LocalDate to   = parseDateParam(req.getParameter("to"));

        List<Movement> movimientos = movementDAO.buscar(userId, categoryId, from, to);
        JsonUtil.enviarRespuesta(resp, movimientos);
    }

    // =====================================================================
    // POST /api/movements
    // Body: { "categoryId": 3, "descripcion": "Supermercado", "importe": 45.50, "tipo": "GASTO", "fecha": "2024-05-10", "notas": "" }
    // =====================================================================
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int userId = autenticar(req, resp);
        if (userId < 0) return;

        MovementRequest body = parsearBody(req, resp);
        if (body == null) return;

        String error = validarMovimiento(body);
        if (error != null) {
            JsonUtil.enviarError(resp, HttpServletResponse.SC_BAD_REQUEST, error);
            return;
        }

        Movement m = construirMovimiento(body, userId, 0);
        int newId = movementDAO.crear(m);
        if (newId < 0) {
            JsonUtil.enviarError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Error al crear el movimiento");
            return;
        }

        // Devolver el movimiento creado con su ID
        Optional<Movement> creado = movementDAO.buscarPorId(newId, userId);
        JsonUtil.enviarRespuesta(resp, HttpServletResponse.SC_CREATED,
                creado.orElse(m));
    }

    // =====================================================================
    // PUT /api/movements/{id}
    // =====================================================================
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int userId = autenticar(req, resp);
        if (userId < 0) return;

        int movId = extraerIdDelPath(req, resp);
        if (movId < 0) return;

        // Verificar que el movimiento existe y pertenece al usuario
        Optional<Movement> existente = movementDAO.buscarPorId(movId, userId);
        if (existente.isEmpty()) {
            JsonUtil.enviarError(resp, HttpServletResponse.SC_NOT_FOUND,
                    "Movimiento no encontrado");
            return;
        }

        MovementRequest body = parsearBody(req, resp);
        if (body == null) return;

        String error = validarMovimiento(body);
        if (error != null) {
            JsonUtil.enviarError(resp, HttpServletResponse.SC_BAD_REQUEST, error);
            return;
        }

        Movement m = construirMovimiento(body, userId, movId);
        boolean ok = movementDAO.actualizar(m);
        if (!ok) {
            JsonUtil.enviarError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Error al actualizar el movimiento");
            return;
        }

        Optional<Movement> actualizado = movementDAO.buscarPorId(movId, userId);
        JsonUtil.enviarRespuesta(resp, actualizado.orElse(m));
    }

    // =====================================================================
    // DELETE /api/movements/{id}
    // =====================================================================
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int userId = autenticar(req, resp);
        if (userId < 0) return;

        int movId = extraerIdDelPath(req, resp);
        if (movId < 0) return;

        if (movementDAO.buscarPorId(movId, userId).isEmpty()) {
            JsonUtil.enviarError(resp, HttpServletResponse.SC_NOT_FOUND,
                    "Movimiento no encontrado");
            return;
        }

        boolean eliminado = movementDAO.eliminar(movId, userId);
        if (eliminado) {
            JsonUtil.enviarRespuesta(resp, new JsonUtil.MensajeResponse("Movimiento eliminado correctamente"));
        } else {
            JsonUtil.enviarError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Error al eliminar el movimiento");
        }
    }

    // ===== Métodos auxiliares =====

    /** Valida el token y devuelve el userId; si falla escribe el error y devuelve -1. */
    private int autenticar(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String token = TokenUtil.extraerToken(req.getHeader("Authorization"));
        int userId = TokenUtil.validarToken(token);
        if (userId < 0) {
            JsonUtil.enviarError(resp, HttpServletResponse.SC_UNAUTHORIZED,
                    "No autenticado. Proporciona un token Bearer válido.");
        }
        return userId;
    }

    /** Extrae el id numérico del path /api/movements/{id}. */
    private int extraerIdDelPath(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            JsonUtil.enviarError(resp, HttpServletResponse.SC_BAD_REQUEST, "ID de movimiento no indicado");
            return -1;
        }
        try {
            return Integer.parseInt(pathInfo.substring(1));
        } catch (NumberFormatException e) {
            JsonUtil.enviarError(resp, HttpServletResponse.SC_BAD_REQUEST, "ID de movimiento inválido");
            return -1;
        }
    }

    private MovementRequest parsearBody(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            return JsonUtil.GSON.fromJson(
                    new InputStreamReader(req.getInputStream(), StandardCharsets.UTF_8),
                    MovementRequest.class
            );
        } catch (Exception e) {
            JsonUtil.enviarError(resp, HttpServletResponse.SC_BAD_REQUEST, "JSON inválido");
            return null;
        }
    }

    private String validarMovimiento(MovementRequest r) {
        if (r == null) return "Cuerpo de la petición vacío";
        if (r.descripcion() == null || r.descripcion().isBlank()) return "La descripción es obligatoria";
        if (r.importe() == null || r.importe().compareTo(BigDecimal.ZERO) <= 0) return "El importe debe ser mayor que 0";
        if (r.tipo() == null || (!r.tipo().equals("INGRESO") && !r.tipo().equals("GASTO"))) return "El tipo debe ser INGRESO o GASTO";
        if (r.fecha() == null || r.fecha().isBlank()) return "La fecha es obligatoria (formato yyyy-MM-dd)";
        try { LocalDate.parse(r.fecha()); } catch (DateTimeParseException e) { return "Formato de fecha inválido (usa yyyy-MM-dd)"; }
        if (r.categoryId() <= 0) return "El categoryId es obligatorio y debe ser mayor que 0";
        return null;
    }

    private Movement construirMovimiento(MovementRequest r, int userId, int id) {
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

    private int parseIntParam(String s, int defaultVal) {
        if (s == null || s.isBlank()) return defaultVal;
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return defaultVal; }
    }

    private LocalDate parseDateParam(String s) {
        if (s == null || s.isBlank()) return null;
        try { return LocalDate.parse(s); } catch (DateTimeParseException e) { return null; }
    }

    // DTO de entrada para crear/actualizar movimiento
    private record MovementRequest(
            int categoryId,
            String descripcion,
            BigDecimal importe,
            String tipo,
            String fecha,
            String notas
    ) {}
}
