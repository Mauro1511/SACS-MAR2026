package co.gov.ramajudicial.sacs.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Clase para gestionar la conexión a la base de datos del sistema S.A.C.S
 * Implementa el patrón Singleton para asegurar una única instancia
 * 
 * @author Sistema S.A.C.S
 * @version 1.0
 */
public class ConexionBaseDatos {
    
    private static final Logger logger = LoggerFactory.getLogger(ConexionBaseDatos.class);
    private static ConexionBaseDatos instancia;
    private static Properties propiedades;
    private static String urlConexion;
    private static String usuario;
    private static String contrasena;
    private static String driver;
    
    /**
     * Constructor privado para implementar Singleton
     */
    private ConexionBaseDatos() {
        cargarPropiedades();
    }
    
    /**
     * Obtiene la instancia única de la clase (Singleton)
     * 
     * @return instancia de ConexionBaseDatos
     */
    public static synchronized ConexionBaseDatos obtenerInstancia() {
        if (instancia == null) {
            instancia = new ConexionBaseDatos();
        }
        return instancia;
    }
    
    /**
     * Carga las propiedades de configuración desde el archivo database.properties
     */
    private void cargarPropiedades() {
        propiedades = new Properties();
        try (InputStream inputStream = getClass().getClassLoader()
                .getResourceAsStream("database.properties")) {
            
            if (inputStream == null) {
                logger.error("No se pudo encontrar el archivo database.properties");
                throw new RuntimeException("Archivo de configuración no encontrado");
            }
            
            propiedades.load(inputStream);
            
            // Cargar propiedades de conexión
            driver = propiedades.getProperty("db.driver");
            urlConexion = propiedades.getProperty("db.url");
            usuario = propiedades.getProperty("db.username");
            contrasena = propiedades.getProperty("db.password");
            
            logger.info("Propiedades de base de datos cargadas correctamente");
            
        } catch (IOException e) {
            logger.error("Error al cargar las propiedades de la base de datos", e);
            throw new RuntimeException("Error en configuración de base de datos", e);
        }
    }
    
    /**
     * Establece una nueva conexión a la base de datos
     * 
     * @return Connection objeto de conexión JDBC
     * @throws SQLException si ocurre un error en la conexión
     */
    public Connection obtenerConexion() throws SQLException {
        try {
            // Cargar el driver JDBC
            Class.forName(driver);
            
            // Establecer conexión
            Connection conexion = DriverManager.getConnection(urlConexion, usuario, contrasena);
            
            logger.debug("Conexión establecida exitosamente a la base de datos");
            return conexion;
            
        } catch (ClassNotFoundException e) {
            logger.error("Driver JDBC no encontrado: " + driver, e);
            throw new SQLException("Driver de base de datos no encontrado", e);
        } catch (SQLException e) {
            logger.error("Error al establecer conexión con la base de datos", e);
            throw e;
        }
    }
    
    /**
     * Cierra una conexión de forma segura
     * 
     * @param conexion conexión a cerrar
     */
    public static void cerrarConexion(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
                logger.debug("Conexión cerrada correctamente");
            } catch (SQLException e) {
                logger.error("Error al cerrar la conexión", e);
            }
        }
    }
    
    /**
     * Verifica si la conexión a la base de datos está disponible
     * 
     * @return true si la conexión es válida, false en caso contrario
     */
    public boolean verificarConexion() {
        try (Connection conexion = obtenerConexion()) {
            return conexion != null && !conexion.isClosed();
        } catch (SQLException e) {
            logger.error("Error al verificar la conexión", e);
            return false;
        }
    }
    
    /**
     * Obtiene la URL de conexión configurada
     * 
     * @return URL de conexión
     */
    public String obtenerUrlConexion() {
        return urlConexion;
    }
    
    /**
     * Obtiene el nombre del driver configurado
     * 
     * @return nombre del driver
     */
    public String obtenerDriver() {
        return driver;
    }
}
