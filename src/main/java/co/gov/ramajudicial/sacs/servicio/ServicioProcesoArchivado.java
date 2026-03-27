package co.gov.ramajudicial.sacs.servicio;

import co.gov.ramajudicial.sacs.dao.ProcesoArchivadoDao;
import co.gov.ramajudicial.sacs.entidad.ProcesoArchivado;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Clase de servicio para la gestión de procesos archivados del sistema S.A.C.S
 * Implementa la lógica de negocio para operaciones de procesos archivados
 * 
 * @author Sistema S.A.C.S
 * @version 1.0
 */
public class ServicioProcesoArchivado {
    
    private static final Logger logger = LoggerFactory.getLogger(ServicioProcesoArchivado.class);
    private final ProcesoArchivadoDao procesoArchivadoDao;
    
    /**
     * Constructor que inicializa el DAO de procesos archivados
     */
    public ServicioProcesoArchivado() {
        this.procesoArchivadoDao = new ProcesoArchivadoDao();
    }
    
    /**
     * Archiva un nuevo proceso en el sistema
     * 
     * @param proceso objeto ProcesoArchivado a archivar
     * @return true si se archivó correctamente, false en caso contrario
     * @throws IllegalArgumentException si los datos del proceso no son válidos
     */
    public boolean archivarProceso(ProcesoArchivado proceso) {
        logger.info("Iniciando archivo de proceso: " + proceso.getNumeroInterno());
        
        // Validar datos del proceso
        validarDatosProceso(proceso);
        
        // Verificar que no exista un proceso con el mismo número interno
        if (procesoArchivadoDao.consultarPorNumeroInterno(proceso.getNumeroInterno()) != null) {
            logger.warn("Ya existe un proceso con el número interno: " + proceso.getNumeroInterno());
            throw new IllegalArgumentException("Ya existe un proceso con este número interno");
        }
        
        // Establecer fecha de archivo si no está definida
        if (proceso.getFechaArchivo() == null) {
            proceso.setFechaArchivo(LocalDate.now());
        }
        
        // Crear el proceso archivado
        boolean resultado = procesoArchivadoDao.crearProceso(proceso);
        
        if (resultado) {
            logger.info("Proceso archivado exitosamente: " + proceso.getNumeroInterno());
        } else {
            logger.error("Error al archivar proceso: " + proceso.getNumeroInterno());
        }
        
        return resultado;
    }
    
    /**
     * Obtiene un proceso por su ID
     * 
     * @param idProceso ID del proceso
     * @return objeto ProcesoArchivado o null si no se encuentra
     */
    public ProcesoArchivado obtenerProcesoPorId(Integer idProceso) {
        if (idProceso == null || idProceso <= 0) {
            logger.warn("ID de proceso inválido: " + idProceso);
            return null;
        }
        
        return procesoArchivadoDao.consultarPorId(idProceso);
    }
    
    /**
     * Obtiene un proceso por su número interno
     * 
     * @param numeroInterno número interno del proceso
     * @return objeto ProcesoArchivado o null si no se encuentra
     */
    public ProcesoArchivado obtenerProcesoPorNumeroInterno(String numeroInterno) {
        if (numeroInterno == null || numeroInterno.trim().isEmpty()) {
            logger.warn("Número interno vacío");
            return null;
        }
        
        return procesoArchivadoDao.consultarPorNumeroInterno(numeroInterno);
    }
    
    /**
     * Obtiene todos los procesos archivados
     * 
     * @return lista de procesos archivados
     */
    public List<ProcesoArchivado> obtenerTodosLosProcesos() {
        return procesoArchivadoDao.consultarTodos();
    }
    
    /**
     * Obtiene procesos por clase de archivo
     * 
     * @param idClase ID de la clase de archivo
     * @return lista de procesos de la clase especificada
     */
    public List<ProcesoArchivado> obtenerProcesosPorClase(Integer idClase) {
        if (idClase == null || idClase <= 0) {
            logger.warn("ID de clase inválido: " + idClase);
            return List.of();
        }
        
        return procesoArchivadoDao.consultarPorClase(idClase);
    }
    
    /**
     * Obtiene procesos por anaquel
     * 
     * @param idAnaquel ID del anaquel
     * @return lista de procesos del anaquel especificado
     */
    public List<ProcesoArchivado> obtenerProcesosPorAnaquel(Integer idAnaquel) {
        if (idAnaquel == null || idAnaquel <= 0) {
            logger.warn("ID de anaquel inválido: " + idAnaquel);
            return List.of();
        }
        
        return procesoArchivadoDao.consultarPorAnaquel(idAnaquel);
    }
    
    /**
     * Obtiene procesos por estado
     * 
     * @param estado estado del proceso
     * @return lista de procesos con el estado especificado
     */
    public List<ProcesoArchivado> obtenerProcesosPorEstado(ProcesoArchivado.EstadoProceso estado) {
        if (estado == null) {
            logger.warn("Estado de proceso nulo");
            return List.of();
        }
        
        return procesoArchivadoDao.consultarPorEstado(estado);
    }
    
    /**
     * Busca procesos por nombre del procesado
     * 
     * @param nombre nombre o parte del nombre del procesado
     * @return lista de procesos que coinciden con el nombre
     */
    public List<ProcesoArchivado> buscarProcesosPorNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            logger.warn("Nombre de búsqueda vacío");
            return List.of();
        }
        
        return procesoArchivadoDao.buscarPorNombre(nombre.trim());
    }
    
    /**
     * Actualiza un proceso archivado
     * 
     * @param proceso objeto ProcesoArchivado con los datos actualizados
     * @return true si se actualizó correctamente, false en caso contrario
     * @throws IllegalArgumentException si los datos del proceso no son válidos
     */
    public boolean actualizarProceso(ProcesoArchivado proceso) {
        logger.info("Iniciando actualización de proceso: " + proceso.getNumeroInterno());
        
        // Validar datos del proceso
        validarDatosProceso(proceso);
        
        // Verificar que el proceso exista
        ProcesoArchivado procesoExistente = procesoArchivadoDao.consultarPorId(proceso.getIdProceso());
        if (procesoExistente == null) {
            logger.warn("Proceso no encontrado para actualizar: " + proceso.getIdProceso());
            throw new IllegalArgumentException("Proceso no encontrado");
        }
        
        // Verificar que no exista otro proceso con el mismo número interno
        ProcesoArchivado procesoConMismoNumero = procesoArchivadoDao.consultarPorNumeroInterno(proceso.getNumeroInterno());
        if (procesoConMismoNumero != null && 
            !procesoConMismoNumero.getIdProceso().equals(proceso.getIdProceso())) {
            logger.warn("Ya existe otro proceso con el número interno: " + proceso.getNumeroInterno());
            throw new IllegalArgumentException("Ya existe otro proceso con este número interno");
        }
        
        boolean resultado = procesoArchivadoDao.actualizarProceso(proceso);
        
        if (resultado) {
            logger.info("Proceso actualizado exitosamente: " + proceso.getNumeroInterno());
        } else {
            logger.error("Error al actualizar proceso: " + proceso.getNumeroInterno());
        }
        
        return resultado;
    }
    
    /**
     * Cambia el estado de un proceso
     * 
     * @param idProceso ID del proceso
     * @param nuevoEstado nuevo estado del proceso
     * @return true si se cambió correctamente, false en caso contrario
     */
    public boolean cambiarEstadoProceso(Integer idProceso, ProcesoArchivado.EstadoProceso nuevoEstado) {
        logger.info("Iniciando cambio de estado del proceso: " + idProceso + " a " + nuevoEstado.getDescripcion());
        
        if (idProceso == null || idProceso <= 0) {
            logger.warn("ID de proceso inválido: " + idProceso);
            return false;
        }
        
        
        // Obtener el proceso existente
        ProcesoArchivado proceso = procesoArchivadoDao.consultarPorId(idProceso);
        if (proceso == null) {
            logger.warn("Proceso no encontrado: " + idProceso);
            return false;
        }
        
        // Cambiar el estado
        proceso.setEstado(nuevoEstado);
        
        boolean resultado = procesoArchivadoDao.actualizarProceso(proceso);
        
        if (resultado) {
            logger.info("Estado del proceso cambiado exitosamente: " + idProceso);
        } else {
            logger.error("Error al cambiar estado del proceso: " + idProceso);
        }
        
        return resultado;
    }
    
    /**
     * Elimina un proceso archivado
     * 
     * @param idProceso ID del proceso a eliminar
     * @return true si se eliminó correctamente, false en caso contrario
     */
    public boolean eliminarProceso(Integer idProceso) {
        logger.info("Iniciando eliminación de proceso: " + idProceso);
        
        if (idProceso == null || idProceso <= 0) {
            logger.warn("ID de proceso inválido: " + idProceso);
            return false;
        }
        
        boolean resultado = procesoArchivadoDao.eliminarProceso(idProceso);
        
        if (resultado) {
            logger.info("Proceso eliminado exitosamente: " + idProceso);
        } else {
            logger.error("Error al eliminar proceso: " + idProceso);
        }
        
        return resultado;
    }
    
    /**
     * Obtiene estadísticas de procesos por estado
     * 
     * @return mapa con el conteo de procesos por estado
     */
    public Map<String, Integer> obtenerEstadisticasPorEstado() {
        return procesoArchivadoDao.obtenerEstadisticasPorEstado();
    }
    
    /**
     * Valida los datos de un proceso archivado
     * 
     * @param proceso objeto ProcesoArchivado a validar
     * @throws IllegalArgumentException si los datos no son válidos
     */
    private void validarDatosProceso(ProcesoArchivado proceso) {
        if (proceso == null) {
            throw new IllegalArgumentException("El proceso no puede ser nulo");
        }
        
        if (proceso.getNumeroInterno() == null || proceso.getNumeroInterno().trim().isEmpty()) {
            throw new IllegalArgumentException("El número interno es obligatorio");
        }
        
        if (proceso.getNumeroInterno().trim().length() < 3) {
            throw new IllegalArgumentException("El número interno debe tener al menos 3 caracteres");
        }
        
        if (proceso.getNombreProcesado() == null || proceso.getNombreProcesado().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del procesado es obligatorio");
        }
        
        if (proceso.getNombreProcesado().trim().length() < 2) {
            throw new IllegalArgumentException("El nombre del procesado debe tener al menos 2 caracteres");
        }
        
        if (proceso.getIdClase() == null || proceso.getIdClase() <= 0) {
            throw new IllegalArgumentException("La clase de archivo es obligatoria");
        }
        
        if (proceso.getIdAnaquel() == null || proceso.getIdAnaquel() <= 0) {
            throw new IllegalArgumentException("El anaquel es obligatorio");
        }
        
        if (proceso.getEstado() == null) {
            throw new IllegalArgumentException("El estado del proceso es obligatorio");
        }
        
        if (proceso.getUsuarioRegistro() == null || proceso.getUsuarioRegistro() <= 0) {
            throw new IllegalArgumentException("El usuario de registro es obligatorio");
        }
    }
    
    /**
     * Verifica si un proceso está en caja
     * 
     * @param proceso objeto ProcesoArchivado a verificar
     * @return true si está en caja, false en caso contrario
     */
    public boolean estaEnCaja(ProcesoArchivado proceso) {
        return proceso != null && proceso.estaEnCaja();
    }
    
    /**
     * Verifica si un proceso está prestado
     * 
     * @param proceso objeto ProcesoArchivado a verificar
     * @return true si está prestado, false en caso contrario
     */
    public boolean estaPrestado(ProcesoArchivado proceso) {
        return proceso != null && proceso.estaPrestado();
    }
}
