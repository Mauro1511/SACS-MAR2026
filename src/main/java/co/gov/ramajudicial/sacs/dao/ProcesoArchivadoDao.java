package co.gov.ramajudicial.sacs.dao;

import co.gov.ramajudicial.sacs.config.ConexionBaseDatos;
import co.gov.ramajudicial.sacs.entidad.ProcesoArchivado;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase DAO para gestionar las operaciones CRUD de procesos archivados en el sistema S.A.C.S
 * Implementa el patrón Data Access Object
 * 
 * @author Sistema S.A.C.S
 * @version 1.0
 */
public class ProcesoArchivadoDao {
    
    private static final Logger logger = LoggerFactory.getLogger(ProcesoArchivadoDao.class);
    private final ConexionBaseDatos conexionBD;
    
    // Consultas SQL
    private static final String INSERTAR_PROCESO = 
        "INSERT INTO procesos_archivados (numero_interno, nombre_procesado, id_clase, id_anaquel, " +
        "estado, observacion, fecha_archivo, usuario_registro) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String CONSULTAR_POR_ID = 
        "SELECT * FROM procesos_archivados WHERE id_proceso = ?";
    
    private static final String CONSULTAR_POR_NUMERO_INTERNO = 
        "SELECT * FROM procesos_archivados WHERE numero_interno = ?";
    
    private static final String CONSULTAR_TODOS = 
        "SELECT * FROM procesos_archivados ORDER BY fecha_archivo DESC";
    
    private static final String CONSULTAR_POR_CLASE = 
        "SELECT * FROM procesos_archivados WHERE id_clase = ? ORDER BY numero_interno";
    
    private static final String CONSULTAR_POR_ANAQUEL = 
        "SELECT * FROM procesos_archivados WHERE id_anaquel = ? ORDER BY numero_interno";
    
    private static final String CONSULTAR_POR_ESTADO = 
        "SELECT * FROM procesos_archivados WHERE estado = ? ORDER BY numero_interno";
    
    private static final String CONSULTAR_POR_NOMBRE = 
        "SELECT * FROM procesos_archivados WHERE nombre_procesado LIKE ? ORDER BY nombre_procesado";
    
    private static final String ACTUALIZAR_PROCESO = 
        "UPDATE procesos_archivados SET numero_interno = ?, nombre_procesado = ?, id_clase = ?, " +
        "id_anaquel = ?, estado = ?, observacion = ?, fecha_archivo = ? WHERE id_proceso = ?";
    
    private static final String ELIMINAR_PROCESO = 
        "DELETE FROM procesos_archivados WHERE id_proceso = ?";
    
    private static final String CONTAR_POR_ESTADO = 
        "SELECT estado, COUNT(*) as cantidad FROM procesos_archivados GROUP BY estado";
    
    /**
     * Constructor que inicializa la conexión a la base de datos
     */
    public ProcesoArchivadoDao() {
        this.conexionBD = ConexionBaseDatos.obtenerInstancia();
    }
    
    /**
     * Crea un nuevo proceso archivado en la base de datos
     * 
     * @param proceso objeto ProcesoArchivado a insertar
     * @return true si se insertó correctamente, false en caso contrario
     */
    public boolean crearProceso(ProcesoArchivado proceso) {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(INSERTAR_PROCESO, Statement.RETURN_GENERATED_KEYS)) {
            
            statement.setString(1, proceso.getNumeroInterno());
            statement.setString(2, proceso.getNombreProcesado());
            statement.setInt(3, proceso.getIdClase());
            statement.setInt(4, proceso.getIdAnaquel());
            statement.setString(5, proceso.getEstado().getCodigo());
            statement.setString(6, proceso.getObservacion());
            
            if (proceso.getFechaArchivo() != null) {
                statement.setDate(7, Date.valueOf(proceso.getFechaArchivo()));
            } else {
                statement.setDate(7, Date.valueOf(LocalDate.now()));
            }
            
            statement.setInt(8, proceso.getUsuarioRegistro());
            
            int filasAfectadas = statement.executeUpdate();
            
            if (filasAfectadas > 0) {
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        proceso.setIdProceso(generatedKeys.getInt(1));
                    }
                }
                logger.info("Proceso archivado creado exitosamente: " + proceso.getNumeroInterno());
                return true;
            }
            
        } catch (SQLException e) {
            logger.error("Error al crear proceso archivado: " + proceso.getNumeroInterno(), e);
        }
        
        return false;
    }
    
    /**
     * Consulta un proceso por su ID
     * 
     * @param idProceso ID del proceso a consultar
     * @return objeto ProcesoArchivado o null si no se encuentra
     */
    public ProcesoArchivado consultarPorId(Integer idProceso) {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(CONSULTAR_POR_ID)) {
            
            statement.setInt(1, idProceso);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapearResultSetAProceso(resultSet);
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error al consultar proceso por ID: " + idProceso, e);
        }
        
        return null;
    }
    
    /**
     * Consulta un proceso por su número interno
     * 
     * @param numeroInterno número interno del proceso
     * @return objeto ProcesoArchivado o null si no se encuentra
     */
    public ProcesoArchivado consultarPorNumeroInterno(String numeroInterno) {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(CONSULTAR_POR_NUMERO_INTERNO)) {
            
            statement.setString(1, numeroInterno);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapearResultSetAProceso(resultSet);
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error al consultar proceso por número interno: " + numeroInterno, e);
        }
        
        return null;
    }
    
    /**
     * Consulta todos los procesos archivados
     * 
     * @return lista de procesos archivados
     */
    public List<ProcesoArchivado> consultarTodos() {
        List<ProcesoArchivado> procesos = new ArrayList<>();
        
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(CONSULTAR_TODOS);
             ResultSet resultSet = statement.executeQuery()) {
            
            while (resultSet.next()) {
                procesos.add(mapearResultSetAProceso(resultSet));
            }
            
            logger.info("Consultados " + procesos.size() + " procesos archivados");
            
        } catch (SQLException e) {
            logger.error("Error al consultar todos los procesos archivados", e);
        }
        
        return procesos;
    }
    
    /**
     * Consulta procesos por clase de archivo
     * 
     * @param idClase ID de la clase de archivo
     * @return lista de procesos de la clase especificada
     */
    public List<ProcesoArchivado> consultarPorClase(Integer idClase) {
        List<ProcesoArchivado> procesos = new ArrayList<>();
        
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(CONSULTAR_POR_CLASE)) {
            
            statement.setInt(1, idClase);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    procesos.add(mapearResultSetAProceso(resultSet));
                }
            }
            
            logger.info("Consultados " + procesos.size() + " procesos para la clase: " + idClase);
            
        } catch (SQLException e) {
            logger.error("Error al consultar procesos por clase: " + idClase, e);
        }
        
        return procesos;
    }
    
    /**
     * Consulta procesos por anaquel
     * 
     * @param idAnaquel ID del anaquel
     * @return lista de procesos del anaquel especificado
     */
    public List<ProcesoArchivado> consultarPorAnaquel(Integer idAnaquel) {
        List<ProcesoArchivado> procesos = new ArrayList<>();
        
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(CONSULTAR_POR_ANAQUEL)) {
            
            statement.setInt(1, idAnaquel);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    procesos.add(mapearResultSetAProceso(resultSet));
                }
            }
            
            logger.info("Consultados " + procesos.size() + " procesos para el anaquel: " + idAnaquel);
            
        } catch (SQLException e) {
            logger.error("Error al consultar procesos por anaquel: " + idAnaquel, e);
        }
        
        return procesos;
    }
    
    /**
     * Consulta procesos por estado
     * 
     * @param estado estado del proceso
     * @return lista de procesos con el estado especificado
     */
    public List<ProcesoArchivado> consultarPorEstado(ProcesoArchivado.EstadoProceso estado) {
        List<ProcesoArchivado> procesos = new ArrayList<>();
        
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(CONSULTAR_POR_ESTADO)) {
            
            statement.setString(1, estado.getCodigo());
            
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    procesos.add(mapearResultSetAProceso(resultSet));
                }
            }
            
            logger.info("Consultados " + procesos.size() + " procesos con estado: " + estado.getDescripcion());
            
        } catch (SQLException e) {
            logger.error("Error al consultar procesos por estado: " + estado.getCodigo(), e);
        }
        
        return procesos;
    }
    
    /**
     * Busca procesos por nombre del procesado
     * 
     * @param nombre nombre o parte del nombre del procesado
     * @return lista de procesos que coinciden con el nombre
     */
    public List<ProcesoArchivado> buscarPorNombre(String nombre) {
        List<ProcesoArchivado> procesos = new ArrayList<>();
        
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(CONSULTAR_POR_NOMBRE)) {
            
            statement.setString(1, "%" + nombre + "%");
            
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    procesos.add(mapearResultSetAProceso(resultSet));
                }
            }
            
            logger.info("Encontrados " + procesos.size() + " procesos para el nombre: " + nombre);
            
        } catch (SQLException e) {
            logger.error("Error al buscar procesos por nombre: " + nombre, e);
        }
        
        return procesos;
    }
    
    /**
     * Actualiza un proceso archivado existente
     * 
     * @param proceso objeto ProcesoArchivado con los datos actualizados
     * @return true si se actualizó correctamente, false en caso contrario
     */
    public boolean actualizarProceso(ProcesoArchivado proceso) {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(ACTUALIZAR_PROCESO)) {
            
            statement.setString(1, proceso.getNumeroInterno());
            statement.setString(2, proceso.getNombreProcesado());
            statement.setInt(3, proceso.getIdClase());
            statement.setInt(4, proceso.getIdAnaquel());
            statement.setString(5, proceso.getEstado().getCodigo());
            statement.setString(6, proceso.getObservacion());
            
            if (proceso.getFechaArchivo() != null) {
                statement.setDate(7, Date.valueOf(proceso.getFechaArchivo()));
            } else {
                statement.setDate(7, Date.valueOf(LocalDate.now()));
            }
            
            statement.setInt(8, proceso.getIdProceso());
            
            int filasAfectadas = statement.executeUpdate();
            
            if (filasAfectadas > 0) {
                logger.info("Proceso archivado actualizado exitosamente: " + proceso.getNumeroInterno());
                return true;
            }
            
        } catch (SQLException e) {
            logger.error("Error al actualizar proceso archivado: " + proceso.getNumeroInterno(), e);
        }
        
        return false;
    }
    
    /**
     * Elimina un proceso archivado de la base de datos
     * 
     * @param idProceso ID del proceso a eliminar
     * @return true si se eliminó correctamente, false en caso contrario
     */
    public boolean eliminarProceso(Integer idProceso) {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(ELIMINAR_PROCESO)) {
            
            statement.setInt(1, idProceso);
            
            int filasAfectadas = statement.executeUpdate();
            
            if (filasAfectadas > 0) {
                logger.info("Proceso archivado eliminado exitosamente (ID: " + idProceso + ")");
                return true;
            }
            
        } catch (SQLException e) {
            logger.error("Error al eliminar proceso archivado (ID: " + idProceso + ")", e);
        }
        
        return false;
    }
    
    /**
     * Obtiene estadísticas de procesos por estado
     * 
     * @return mapa con el conteo de procesos por estado
     */
    public java.util.Map<String, Integer> obtenerEstadisticasPorEstado() {
        java.util.Map<String, Integer> estadisticas = new java.util.HashMap<>();
        
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(CONTAR_POR_ESTADO);
             ResultSet resultSet = statement.executeQuery()) {
            
            while (resultSet.next()) {
                String estado = resultSet.getString("estado");
                int cantidad = resultSet.getInt("cantidad");
                estadisticas.put(estado, cantidad);
            }
            
            logger.info("Estadísticas por estado obtenidas: " + estadisticas);
            
        } catch (SQLException e) {
            logger.error("Error al obtener estadísticas por estado", e);
        }
        
        return estadisticas;
    }
    
    /**
     * Mapea un ResultSet a un objeto ProcesoArchivado
     * 
     * @param resultSet ResultSet con los datos del proceso
     * @return objeto ProcesoArchivado mapeado
     * @throws SQLException si ocurre un error al acceder a los datos
     */
    private ProcesoArchivado mapearResultSetAProceso(ResultSet resultSet) throws SQLException {
        ProcesoArchivado proceso = new ProcesoArchivado();
        
        proceso.setIdProceso(resultSet.getInt("id_proceso"));
        proceso.setNumeroInterno(resultSet.getString("numero_interno"));
        proceso.setNombreProcesado(resultSet.getString("nombre_procesado"));
        proceso.setIdClase(resultSet.getInt("id_clase"));
        proceso.setIdAnaquel(resultSet.getInt("id_anaquel"));
        proceso.setEstado(ProcesoArchivado.EstadoProceso.fromString(resultSet.getString("estado")));
        proceso.setObservacion(resultSet.getString("observacion"));
        
        Date fechaArchivo = resultSet.getDate("fecha_archivo");
        if (fechaArchivo != null) {
            proceso.setFechaArchivo(fechaArchivo.toLocalDate());
        }
        
        Timestamp fechaActualizacion = resultSet.getTimestamp("fecha_actualizacion");
        if (fechaActualizacion != null) {
            proceso.setFechaActualizacion(fechaActualizacion.toLocalDateTime());
        }
        
        proceso.setUsuarioRegistro(resultSet.getInt("usuario_registro"));
        
        return proceso;
    }
}
