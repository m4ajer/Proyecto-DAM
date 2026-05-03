package com.gestorAhorros.servlet;

import com.gestorAhorros.dao.CategoryDAO;
import com.gestorAhorros.util.JsonUtil;
import com.gestorAhorros.util.TokenUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.logging.Logger;

/**
 * Servlet de categorías.
 *
 * Rutas:
 *   GET /api/categories            → Todas las categorías
 *   GET /api/categories?tipo=GASTO → Filtrar por tipo (INGRESO o GASTO)
 *
 * Requiere: Authorization: Bearer <token>
 */
public class CategoryServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(CategoryServlet.class.getName());
    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Verificar autenticación
        String token  = TokenUtil.extraerToken(req.getHeader("Authorization"));
        int    userId = TokenUtil.validarToken(token);
        if (userId < 0) {
            JsonUtil.enviarError(resp, HttpServletResponse.SC_UNAUTHORIZED,
                    "No autenticado. Proporciona un token Bearer válido.");
            return;
        }

        String tipo = req.getParameter("tipo");
        if (tipo != null && !tipo.isBlank()) {
            JsonUtil.enviarRespuesta(resp, categoryDAO.obtenerPorTipo(tipo));
        } else {
            JsonUtil.enviarRespuesta(resp, categoryDAO.obtenerTodas());
        }
    }
}
