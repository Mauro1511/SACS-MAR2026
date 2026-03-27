package co.gov.ramajudicial.sacs.dao;

import co.gov.ramajudicial.sacs.config.ConexionBaseDatos;
import co.gov.ramajudicial.sacs.entidad.ClaseArchivo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase DAO para gestionar las operaciones CRUD de clases de archivo en el sistema S.A.C.S
 * 
 * @author Sistema S.A.C.S
 * @version 1.0
 */
public class ClaseArchivoDao {
    
    private static final Logger logger = LoggerFactory.getLogger(ClaseArchivoDao.class);
    private final ConexionBaseDatos conexionBD;
    
    // Consultas SQL
    private static final String INSERTAR_CLASE = 
        "INSERT INTO clases_archivo (codigo_clase, descripcion, activa) VALUES (?, ?, ?)";
    
    private static final String CONSULTAR_POR_ID = 
        "SELECT * FROM clases_archivo WHERE id_clase = ?";
    
    private static final String CONSULTAR_POR_CODIGO = 
        "SELECT * FROM clases_archivo WHERE codigo_clase = ?";
    
    private static final String CONSULTAR_TODAS = 
        "SELECT * FROM clases_archivo WHERE activa = true ORDER BY codigo_clase";
    
    private static final String ACTUALIZAR_CLASE = 
        "UPDATE clases_archivo SET codigo_clase = ?, descripcion = ?, activa = ? WHERE id_clase = ?";
    
    private static final String ELIMINAR_CLASE = 
        "UPDATE clases_archivo SET activa = false WHERE id_clase = ?";
    
    /**
     * Constructor que inicializa la conexión a la base de datos
     */
    public ClaseArchivoDao() {
        this.conexionBD = ConexionBaseDatos.obtenerInstancia();
    }
    
    /**
     * Crea una nueva clase de archivo
     */
    public boolean crearClase(ClaseArchivo clase) {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(INSERTAR_CLASE, Statement.RETURN_GENERATED_KEYS)) {
            
            statement.setString(1, clase.getCodigoClase());
            statement.setString(2, clase.getDescripcion());
            statement.setBoolean(3, clase.getActiva());
            
            int filasAfectadas = statement.executeUpdate();
            
            if (filasAfectadas > 0) {
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        clase.setIdClase(generatedKeys.getInt(1));
                    }
                }
                logger.info("Clase de archivo creada exitosamente: " + clase.getCodigoClase());
                return true;
            }
            
        } catch (SQLException e) {
            logger.error("Error al crear clase de archivo: " + clase.getCodigoClase(), e);
        }
        
        return false;
    }
    
    /**
     * Consulta una clase por su ID
     */
    public ClaseArchivo consultarPorId(Integer idClase) {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(CONSULTAR_POR_ID)) {
            
            statement.setInt(1, idClase);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapearResultSetAClase(resultSet);
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error al consultar clase por ID: " + idClase, e);
        }
        
        return null;
    }
    
    /**
     * Consulta una clase por su código
     */
    public ClaseArchivo consultarPorCodigo(String codigoClase) {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(CONSULTAR_POR_CODIGO)) {
            
            statement.setString(1, codigoClase);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapearResultSetAClase(resultSet);
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error al consultar clase por código: " + codigoClase, e);
        }
        
        return null;
    }
    
    /**
     * Consulta todas las clases activas
     */
    public List<ClaseArchivo> consultarTodas() {
        List<ClaseArchivo> clases = new ArrayList<>();
        
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(CONSULTAR_TODAS);
             ResultSet resultSet = statement.executeQuery()) {
            
            while (resultSet.next()) {
                clases.add(mapearResultSetAClase(resultSet));
            }
            
            logger.info("Consultadas " + clases.size() + " clases de archivo");
            
        } catch (SQLException e) {
            logger.error("Error al consultar todas las clases de archivo", e);
        }
        
        return clases;
    }
    
    /**
     * Actualiza una clase de archivo
     */
    public boolean actualizarClase(ClaseArchivo clase) {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(ACTUALIZAR_CLASE)) {
            
            statement.setString(1, clase.getCodigoClase());
            statement.setString(2, clase.getDescripcion());
            statement.setBoolean(3, clase.getActiva());
            statement.setInt(4, clase.getIdClase());
            
            int filasAfectadas = statement.executeUpdate();
            
            if (filasAfectadas > 0) {
                logger.info("Clase de archivo actualizada exitosamente: " + clase.getCodigoClase());
                return true;
            }
            
        } catch (SQLException e) {
            logger.error("Error al actualizar clase de archivo: " + clase.getCodigoClase(), e);
        }
        
        return false;
    }
    
    /**
     * Elimina una clase de archivo (eliminación lógica)
     */
    public boolean eliminarClase(Integer idClase) {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(ELIMINAR_CLASE)) {
            
            statement.setInt(1, idClase);
            
            int filasAfectadas = statement.executeUpdate();
            
            if (filasAfectadas > 0) {
                logger.info("Clase de archivo eliminada exitosamente (ID: " + idClase + ")");
                return true;
            }
            
        } catch (SQLException e) {
            logger.error("Error al eliminar clase de archivo (ID: " + idClase + ")", e);
        }
        
        return false;
    }
    
    /**
     * Mapea un ResultSet a un objeto ClaseArchivo
     */
    private ClaseArchivo mapearResultSetAClase(ResultSet resultSet) throws SQLException {
        ClaseArchivo clase = new ClaseArchivo();
        
        clase.setIdClase(resultSet.getInt("id_clase"));
        clase.setCodigoClase(resultSet.getString("codigo_clase"));
        clase.setDescripcion(resultSet.getString("descripcion"));
        clase.setActiva(resultSet.getBoolean("activa"));
        
        return clase;
    }
}
