package co.gov.ramajudicial.sacs.config;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Clase para inicializar la base de datos con el esquema y datos iniciales
 * del sistema S.A.C.S
 * 
 * @author Sistema S.A.C.S
 * @version 1.0
 */
public class InicializadorBaseDatos {
    
    private static final Logger logger = LoggerFactory.getLogger(InicializadorBaseDatos.class);
    private static final String ARCHIVO_SCHEMA = "schema.sql";
    
    /**
     * Inicializa la base de datos ejecutando el script de creación
     * 
     * @return true si la inicialización fue exitosa, false en caso contrario
     */
    public static boolean inicializarBaseDatos() {
        ConexionBaseDatos conexionBD = ConexionBaseDatos.obtenerInstancia();
        
        try (Connection conexion = conexionBD.obtenerConexion();
             Statement statement = conexion.createStatement()) {
            
            logger.info("Iniciando inicialización de la base de datos S.A.C.S");
            
            // Leer y ejecutar el script SQL
            String scriptSQL = leerScriptSQL();
            if (scriptSQL == null || scriptSQL.trim().isEmpty()) {
                logger.error("No se pudo leer el script de inicialización");
                return false;
            }
            
            // Dividir el script en comandos individuales
            String[] comandos = scriptSQL.split(";");
            
            for (String comando : comandos) {
                comando = comando.trim();
                if (!comando.isEmpty() && !comando.startsWith("--")) {
                    try {
                        statement.execute(comando);
                        logger.debug("Comando SQL ejecutado: " + comando.substring(0, Math.min(50, comando.length())) + "...");
                    } catch (SQLException e) {
                        // Ignorar errores de "tabla ya existe" en H2
                        if (!e.getMessage().contains("already exists")) {
                            logger.warn("Error al ejecutar comando SQL: " + e.getMessage());
                        }
                    }
                }
            }
            
            logger.info("Base de datos S.A.C.S inicializada correctamente");
            return true;
            
        } catch (SQLException e) {
            logger.error("Error al inicializar la base de datos", e);
            return false;
        }
    }
    
    /**
     * Lee el script SQL desde el archivo de recursos
     * 
     * @return contenido del script SQL como String
     */
    private static String leerScriptSQL() {
        StringBuilder script = new StringBuilder();
        
        try (InputStream inputStream = InicializadorBaseDatos.class
                .getClassLoader()
                .getResourceAsStream(ARCHIVO_SCHEMA);
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            
            String linea;
            while ((linea = reader.readLine()) != null) {
                script.append(linea).append("\n");
            }
            
            logger.debug("Script SQL leído correctamente desde " + ARCHIVO_SCHEMA);
            
        } catch (IOException e) {
            logger.error("Error al leer el script SQL", e);
            return null;
        }
        
        return script.toString();
    }
    
    /**
     * Verifica si la base de datos está inicializada correctamente
     * 
     * @return true si está inicializada, false en caso contrario
     */
    public static boolean verificarInicializacion() {
        ConexionBaseDatos conexionBD = ConexionBaseDatos.obtenerInstancia();
        
        try (Connection conexion = conexionBD.obtenerConexion();
             Statement statement = conexion.createStatement()) {
            
            // Verificar si las tablas principales existen
            String consulta = "SELECT COUNT(*) FROM usuarios";
            statement.executeQuery(consulta);
            
            logger.info("Base de datos verificada correctamente");
            return true;
            
        } catch (SQLException e) {
            logger.warn("Base de datos no inicializada o con errores: " + e.getMessage());
            return false;
        }
    }
}
