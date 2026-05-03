package com.gestorAhorros.dao;

import com.gestorAhorros.model.Category;
import com.gestorAhorros.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DAO para la entidad Category.
 */
public class CategoryDAO {

    private static final Logger LOGGER = Logger.getLogger(CategoryDAO.class.getName());

    /**
     * Devuelve todas las categorías disponibles.
     */
    public List<Category> obtenerTodas() {
        String sql = "SELECT id, nombre, tipo, icono, color_hex FROM categories ORDER BY tipo, nombre";
        List<Category> categorias = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DatabaseManager.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                categorias.add(mapearCategory(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error obteniendo categorías", e);
        } finally {
            DatabaseManager.cerrarConexion(conn);
        }
        return categorias;
    }

    /**
     * Devuelve las categorías filtradas por tipo ("INGRESO" o "GASTO").
     */
    public List<Category> obtenerPorTipo(String tipo) {
        String sql = "SELECT id, nombre, tipo, icono, color_hex FROM categories WHERE tipo = ? ORDER BY nombre";
        List<Category> categorias = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DatabaseManager.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, tipo.toUpperCase());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                categorias.add(mapearCategory(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error obteniendo categorías por tipo: " + tipo, e);
        } finally {
            DatabaseManager.cerrarConexion(conn);
        }
        return categorias;
    }

    /**
     * Verifica si existe una categoría con el id dado.
     */
    public boolean existe(int id) {
        String sql = "SELECT COUNT(*) FROM categories WHERE id = ?";
        Connection conn = null;
        try {
            conn = DatabaseManager.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error verificando categoría id=" + id, e);
        } finally {
            DatabaseManager.cerrarConexion(conn);
        }
        return false;
    }

    private Category mapearCategory(ResultSet rs) throws SQLException {
        return new Category(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("tipo"),
                rs.getString("icono"),
                rs.getString("color_hex")
        );
    }
}
