package com.gestorAhorros.rest;

import com.gestorAhorros.dao.CategoryDAO;
import com.gestorAhorros.util.TokenUtil;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Map;

/**
 * Recurso REST de categorías.
 *
 * GET /api/categories           — Todas las categorías
 * GET /api/categories?tipo=GASTO — Filtradas por tipo (INGRESO o GASTO)
 *
 * Requiere: Authorization: Bearer <token>
 */
@Path("categories")
@Produces(MediaType.APPLICATION_JSON)
public class CategoryResource {

    private final CategoryDAO categoryDAO = new CategoryDAO();

    @GET
    public Response getCategories(
            @HeaderParam("Authorization") String authHeader,
            @QueryParam("tipo") String tipo) {

        if (autenticar(authHeader) < 0) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(Map.of("error", "No autenticado. Proporciona un token Bearer válido."))
                    .build();
        }

        if (tipo != null && !tipo.isBlank()) {
            return Response.ok(categoryDAO.obtenerPorTipo(tipo)).build();
        }
        return Response.ok(categoryDAO.obtenerTodas()).build();
    }

    private int autenticar(String authHeader) {
        return TokenUtil.validarToken(TokenUtil.extraerToken(authHeader));
    }
}
