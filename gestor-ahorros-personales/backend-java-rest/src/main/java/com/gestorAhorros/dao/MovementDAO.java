package com.gestorAhorros.dao;

import com.gestorAhorros.model.Movement;
import com.gestorAhorros.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DAO para la entidad Movement.
 * Incluye filtros opcionales por categoría y rango de fechas.
 */
public class MovementDAO {

    private static final Logger LOGGER = Logger.getLogger(MovementDAO.class.getName());

    private static final String SELECT_BASE =
            "SELECT m.id, m.user_id, m.category_id, m.descripcion, m.importe, m.tipo, m.fecha, m.notas, "
          + "       c.nombre AS cat_nombre, c.icono AS cat_icono, c.color_hex AS cat_color "
          + "FROM movements m "
          + "LEFT JOIN categories c ON m.category_id = c.id ";

    /**
     * Obtiene movimientos de un usuario con filtros opcionales.
     *
     * @param userId     ID del usuario (obligatorio).
     * @param categoryId Filtrar por categoría (0 = sin filtro).
     * @param from       Fecha inicio (null = sin límite inferior).
     * @param to         Fecha fin (null = sin límite superior).
     * @return Lista de movimientos ordenados por fecha descendente.
     */
    public List<Movement> buscar(int userId, int categoryId, LocalDate from, LocalDate to) {
        StringBuilder sql = new StringBuilder(SELECT_BASE);
        sql.append("WHERE m.user_id = ? ");
        if (categoryId > 0)  sql.append("AND m.category_id = ? ");
        if (from != null)    sql.append("AND m.fecha >= ? ");
        if (to != null)      sql.append("AND m.fecha <= ? ");
        sql.append("ORDER BY m.fecha DESC, m.id DESC");

        List<Movement> movimientos = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DatabaseManager.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql.toString());
            int idx = 1;
            ps.setInt(idx++, userId);
            if (categoryId > 0) ps.setInt(idx++, categoryId);
            if (from != null)   ps.setDate(idx++, Date.valueOf(from));
            if (to != null)     ps.setDate(idx, Date.valueOf(to));

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                movimientos.add(mapear(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error buscando movimientos para userId=" + userId, e);
        } finally {
            DatabaseManager.cerrarConexion(conn);
        }
        return movimientos;
    }

    /**
     * Busca un movimiento por su ID y verifica que pertenece al usuario.
     */
    public Optional<Movement> buscarPorId(int id, int userId) {
        String sql = SELECT_BASE + "WHERE m.id = ? AND m.user_id = ?";
        Connection conn = null;
        try {
            conn = DatabaseManager.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ps.setInt(2, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapear(rs));
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error buscando movimiento id=" + id, e);
        } finally {
            DatabaseManager.cerrarConexion(conn);
        }
        return Optional.empty();
    }

    /**
     * Inserta un nuevo movimiento y devuelve el ID generado (-1 si falló).
     */
    public int crear(Movement m) {
        String sql = "INSERT INTO movements (user_id, category_id, descripcion, importe, tipo, fecha, notas) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = DatabaseManager.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, m.getUserId());
            ps.setInt(2, m.getCategoryId());
            ps.setString(3, m.getDescripcion());
            ps.setBigDecimal(4, m.getImporte());
            ps.setString(5, m.getTipo());
            ps.setDate(6, Date.valueOf(m.getFecha()));
            ps.setString(7, m.getNotas());

            if (ps.executeUpdate() > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error creando movimiento", e);
        } finally {
            DatabaseManager.cerrarConexion(conn);
        }
        return -1;
    }

    /**
     * Actualiza un movimiento existente.
     *
     * @return true si se actualizó correctamente.
     */
    public boolean actualizar(Movement m) {
        String sql = "UPDATE movements SET category_id=?, descripcion=?, importe=?, tipo=?, fecha=?, notas=? "
                   + "WHERE id=? AND user_id=?";
        Connection conn = null;
        try {
            conn = DatabaseManager.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, m.getCategoryId());
            ps.setString(2, m.getDescripcion());
            ps.setBigDecimal(3, m.getImporte());
            ps.setString(4, m.getTipo());
            ps.setDate(5, Date.valueOf(m.getFecha()));
            ps.setString(6, m.getNotas());
            ps.setInt(7, m.getId());
            ps.setInt(8, m.getUserId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error actualizando movimiento id=" + m.getId(), e);
        } finally {
            DatabaseManager.cerrarConexion(conn);
        }
        return false;
    }

    /**
     * Elimina un movimiento de la base de datos verificando que pertenece al usuario.
     *
     * @return true si se eliminó correctamente.
     */
    public boolean eliminar(int id, int userId) {
        String sql = "DELETE FROM movements WHERE id = ? AND user_id = ?";
        Connection conn = null;
        try {
            conn = DatabaseManager.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error eliminando movimiento id=" + id, e);
        } finally {
            DatabaseManager.cerrarConexion(conn);
        }
        return false;
    }

    private Movement mapear(ResultSet rs) throws SQLException {
        Movement m = new Movement();
        m.setId(rs.getInt("id"));
        m.setUserId(rs.getInt("user_id"));
        m.setCategoryId(rs.getInt("category_id"));
        m.setDescripcion(rs.getString("descripcion"));
        m.setImporte(rs.getBigDecimal("importe"));
        m.setTipo(rs.getString("tipo"));
        Date fecha = rs.getDate("fecha");
        if (fecha != null) m.setFecha(fecha.toLocalDate());
        m.setNotas(rs.getString("notas"));
        m.setCategoriaNombre(rs.getString("cat_nombre"));
        m.setCategoriaIcono(rs.getString("cat_icono"));
        m.setCategoriaColor(rs.getString("cat_color"));
        return m;
    }
}
