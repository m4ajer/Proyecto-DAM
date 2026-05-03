package com.gestorAhorros.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Gestor de conexiones a la base de datos MySQL.
 * Implementa un patrón Singleton sencillo para reutilizar la configuración.
 *
 * En producción se recomienda sustituir por un pool JNDI (Tomcat DBCP).
 */
public class DatabaseManager {

    private static final Logger LOGGER = Logger.getLogger(DatabaseManager.class.getName());
    private static DatabaseManager instance;

    private String url;
    private String username;
    private String password;
    private String driver;

    private DatabaseManager() {
        cargarPropiedades();
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /**
     * Carga la configuración desde el archivo db.properties en el classpath.
     */
    private void cargarPropiedades() {
        Properties props = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (is == null) {
                throw new RuntimeException("No se encontró el archivo db.properties en el classpath");
            }
            props.load(is);
            this.url      = props.getProperty("db.url");
            this.username = props.getProperty("db.username");
            this.password = props.getProperty("db.password");
            this.driver   = props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");

            Class.forName(this.driver);
            LOGGER.info("Driver JDBC cargado correctamente: " + this.driver);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error leyendo db.properties", e);
            throw new RuntimeException("Error de configuración de base de datos", e);
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "Driver JDBC no encontrado: " + this.driver, e);
            throw new RuntimeException("Driver JDBC no disponible", e);
        }
    }

    /**
     * Obtiene una nueva conexión a la base de datos.
     *
     * @return Connection abierta (el llamador es responsable de cerrarla).
     * @throws SQLException si no se puede establecer la conexión.
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * Cierra de forma segura una conexión sin propagar excepciones.
     */
    public static void cerrarConexion(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Error al cerrar la conexión JDBC", e);
            }
        }
    }
}
