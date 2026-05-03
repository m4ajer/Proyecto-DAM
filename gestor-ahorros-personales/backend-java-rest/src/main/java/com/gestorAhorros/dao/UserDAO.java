package com.gestorAhorros.dao;

import com.gestorAhorros.model.User;
import com.gestorAhorros.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DAO (Data Access Object) para la entidad User.
 * Gestiona todas las operaciones de base de datos relacionadas con usuarios.
 */
public class UserDAO {

    private static final Logger LOGGER = Logger.getLogger(UserDAO.class.getName());

    /**
     * Registra un nuevo usuario en la base de datos.
     *
     * @param user Objeto User con passwordHash y salt ya calculados.
     * @return El ID asignado al nuevo usuario, o -1 si falló.
     */
    public int registrar(User user) {
        String sql = "INSERT INTO users (nombre, apellidos, email, password_hash, salt, fecha_registro, activo) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = DatabaseManager.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getNombre());
            ps.setString(2, user.getApellidos());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPasswordHash());
            ps.setString(5, user.getSalt());
            ps.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            ps.setBoolean(7, true);

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al registrar usuario: " + user.getEmail(), e);
        } finally {
            DatabaseManager.cerrarConexion(conn);
        }
        return -1;
    }

    /**
     * Busca un usuario por su dirección de email.
     *
     * @param email Email del usuario a buscar.
     * @return Optional con el User si existe, vacío si no.
     */
    public Optional<User> buscarPorEmail(String email) {
        String sql = "SELECT id, nombre, apellidos, email, password_hash, salt, fecha_registro, activo "
                   + "FROM users WHERE email = ? AND activo = 1";
        Connection conn = null;
        try {
            conn = DatabaseManager.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapearUser(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error buscando usuario por email: " + email, e);
        } finally {
            DatabaseManager.cerrarConexion(conn);
        }
        return Optional.empty();
    }

    /**
     * Comprueba si un email ya está registrado en el sistema.
     */
    public boolean existeEmail(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        Connection conn = null;
        try {
            conn = DatabaseManager.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error comprobando existencia de email: " + email, e);
        } finally {
            DatabaseManager.cerrarConexion(conn);
        }
        return false;
    }

    /**
     * Mapea una fila del ResultSet a un objeto User.
     */
    private User mapearUser(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setNombre(rs.getString("nombre"));
        u.setApellidos(rs.getString("apellidos"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setSalt(rs.getString("salt"));
        Timestamp ts = rs.getTimestamp("fecha_registro");
        if (ts != null) u.setFechaRegistro(ts.toLocalDateTime());
        u.setActivo(rs.getBoolean("activo"));
        return u;
    }
}
