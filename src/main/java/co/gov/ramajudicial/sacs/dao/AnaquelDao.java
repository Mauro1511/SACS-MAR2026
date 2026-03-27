package co.gov.ramajudicial.sacs.dao;

import co.gov.ramajudicial.sacs.config.ConexionBaseDatos;
import co.gov.ramajudicial.sacs.entidad.Anaquel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase DAO para gestionar las operaciones CRUD de anaqueles en el sistema S.A.C.S
 * 
 * @author Sistema S.A.C.S
 * @version 1.0
 */
public class AnaquelDao {
    
    private static final Logger logger = LoggerFactory.getLogger(AnaquelDao.class);
    private final ConexionBaseDatos conexionBD;
    
    // Consultas SQL
    private static final String INSERTAR_ANAQUEL = 
        "INSERT INTO anaqueles (numero_anaquel, descripcion, activo) VALUES (?, ?, ?)";
    
    private static final String CONSULTAR_POR_ID = 
        "SELECT * FROM anaqueles WHERE id_anaquel = ?";
    
    private static final String CONSULTAR_POR_NUMERO = 
        "SELECT * FROM anaqueles WHERE numero_anaquel = ?";
    
    private static final String CONSULTAR_TODOS = 
        "SELECT * FROM anaqueles WHERE activo = true ORDER BY numero_anaquel";
    
    private static final String ACTUALIZAR_ANAQUEL = 
        "UPDATE anaqueles SET numero_anaquel = ?, descripcion = ?, activo = ? WHERE id_anaquel = ?";
    
    private static final String ELIMINAR_ANAQUEL = 
        "UPDATE anaqueles SET activo = false WHERE id_anaquel = ?";
    
    /**
     * Constructor que inicializa la conexión a la base de datos
     */
    public AnaquelDao() {
        this.conexionBD = ConexionBaseDatos.obtenerInstancia();
    }
    
    /**
     * Crea un nuevo anaquel
     */
    public boolean crearAnaquel(Anaquel anaquel) {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(INSERTAR_ANAQUEL, Statement.RETURN_GENERATED_KEYS)) {
            
            statement.setInt(1, anaquel.getNumeroAnaquel());
            statement.setString(2, anaquel.getDescripcion());
            statement.setBoolean(3, anaquel.getActivo());
            
            int filasAfectadas = statement.executeUpdate();
            
            if (filasAfectadas > 0) {
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        anaquel.setIdAnaquel(generatedKeys.getInt(1));
                    }
                }
                logger.info("Anaquel creado exitosamente: " + anaquel.getNumeroAnaquel());
                return true;
            }
            
        } catch (SQLException e) {
            logger.error("Error al crear anaquel: " + anaquel.getNumeroAnaquel(), e);
        }
        
        return false;
    }
    
    /**
     * Consulta un anaquel por su ID
     */
    public Anaquel consultarPorId(Integer idAnaquel) {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(CONSULTAR_POR_ID)) {
            
            statement.setInt(1, idAnaquel);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapearResultSetAAnaquel(resultSet);
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error al consultar anaquel por ID: " + idAnaquel, e);
        }
        
        return null;
    }
    
    /**
     * Consulta un anaquel por su número
     */
    public Anaquel consultarPorNumero(Integer numeroAnaquel) {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(CONSULTAR_POR_NUMERO)) {
            
            statement.setInt(1, numeroAnaquel);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapearResultSetAAnaquel(resultSet);
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error al consultar anaquel por número: " + numeroAnaquel, e);
        }
        
        return null;
    }
    
    /**
     * Consulta todos los anaqueles activos
     */
    public List<Anaquel> consultarTodos() {
        List<Anaquel> anaqueles = new ArrayList<>();
        
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(CONSULTAR_TODOS);
             ResultSet resultSet = statement.executeQuery()) {
            
            while (resultSet.next()) {
                anaqueles.add(mapearResultSetAAnaquel(resultSet));
            }
            
            logger.info("Consultados " + anaqueles.size() + " anaqueles");
            
        } catch (SQLException e) {
            logger.error("Error al consultar todos los anaqueles", e);
        }
        
        return anaqueles;
    }
    
    /**
     * Actualiza un anaquel
     */
    public boolean actualizarAnaquel(Anaquel anaquel) {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(ACTUALIZAR_ANAQUEL)) {
            
            statement.setInt(1, anaquel.getNumeroAnaquel());
            statement.setString(2, anaquel.getDescripcion());
            statement.setBoolean(3, anaquel.getActivo());
            statement.setInt(4, anaquel.getIdAnaquel());
            
            int filasAfectadas = statement.executeUpdate();
            
            if (filasAfectadas > 0) {
                logger.info("Anaquel actualizado exitosamente: " + anaquel.getNumeroAnaquel());
                return true;
            }
            
        } catch (SQLException e) {
            logger.error("Error al actualizar anaquel: " + anaquel.getNumeroAnaquel(), e);
        }
        
        return false;
    }
    
    /**
     * Elimina un anaquel (eliminación lógica)
     */
    public boolean eliminarAnaquel(Integer idAnaquel) {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(ELIMINAR_ANAQUEL)) {
            
            statement.setInt(1, idAnaquel);
            
            int filasAfectadas = statement.executeUpdate();
            
            if (filasAfectadas > 0) {
                logger.info("Anaquel eliminado exitosamente (ID: " + idAnaquel + ")");
                return true;
            }
            
        } catch (SQLException e) {
            logger.error("Error al eliminar anaquel (ID: " + idAnaquel + ")", e);
        }
        
        return false;
    }
    
    /**
     * Mapea un ResultSet a un objeto Anaquel
     */
    private Anaquel mapearResultSetAAnaquel(ResultSet resultSet) throws SQLException {
        Anaquel anaquel = new Anaquel();
        
        anaquel.setIdAnaquel(resultSet.getInt("id_anaquel"));
        anaquel.setNumeroAnaquel(resultSet.getInt("numero_anaquel"));
        anaquel.setDescripcion(resultSet.getString("descripcion"));
        anaquel.setActivo(resultSet.getBoolean("activo"));
        
        return anaquel;
    }
}
