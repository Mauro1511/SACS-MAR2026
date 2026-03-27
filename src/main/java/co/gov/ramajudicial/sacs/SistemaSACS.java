package co.gov.ramajudicial.sacs;

import co.gov.ramajudicial.sacs.config.InicializadorBaseDatos;
import co.gov.ramajudicial.sacs.entidad.Usuario;
import co.gov.ramajudicial.sacs.entidad.ProcesoArchivado;
import co.gov.ramajudicial.sacs.servicio.ServicioUsuario;
import co.gov.ramajudicial.sacs.servicio.ServicioProcesoArchivado;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

/**
 * Clase principal del Sistema de Archivo Centro de Servicios (S.A.C.S)
 * Demuestra el funcionamiento del sistema con operaciones CRUD completas
 * 
 * @author Sistema S.A.C.S
 * @version 1.0
 */
public class SistemaSACS {
    
    private static final Logger logger = LoggerFactory.getLogger(SistemaSACS.class);
    
    public static void main(String[] args) {
        logger.info("=== INICIANDO SISTEMA S.A.C.S ===");
        logger.info("Sistema de Archivo Centro de Servicios");
        logger.info("Rama Judicial de Colombia");
        
        try {
            // Inicializar la base de datos
            if (!InicializadorBaseDatos.inicializarBaseDatos()) {
                logger.error("Error al inicializar la base de datos");
                return;
            }
            
            logger.info("Base de datos inicializada correctamente");
            
            // Demostrar funcionalidades del sistema
            demostrarFuncionalidades();
            
        } catch (Exception e) {
            logger.error("Error en el sistema S.A.C.S", e);
        }
        
        logger.info("=== SISTEMA S.A.C.S FINALIZADO ===");
    }
    
    /**
     * Demuestra las funcionalidades principales del sistema
     */
    private static void demostrarFuncionalidades() {
        logger.info("\n--- DEMOSTRACIÓN DE FUNCIONALIDADES ---");
        
        // Servicios del sistema
        ServicioUsuario servicioUsuario = new ServicioUsuario();
        ServicioProcesoArchivado servicioProceso = new ServicioProcesoArchivado();
        
        // 1. Demostrar gestión de usuarios
        demostrarGestionUsuarios(servicioUsuario);
        
        // 2. Demostrar gestión de procesos archivados
        demostrarGestionProcesos(servicioProceso);
        
        // 3. Demostrar autenticación
        demostrarAutenticacion(servicioUsuario);
        
        // 4. Demostrar estadísticas
        demostrarEstadisticas(servicioProceso);
    }
    
    /**
     * Demuestra la gestión de usuarios
     */
    private static void demostrarGestionUsuarios(ServicioUsuario servicioUsuario) {
        logger.info("\n--- GESTIÓN DE USUARIOS ---");
        
        try {
            // Crear un nuevo usuario
            Usuario nuevoUsuario = new Usuario(
                "87654321",
                "María García López",
                "maria.garcia@sacs.gov.co",
                "password123",
                Usuario.TipoPerfil.USUARIO
            );
            
            boolean creado = servicioUsuario.registrarUsuario(nuevoUsuario);
            if (creado) {
                logger.info("✓ Usuario creado: " + nuevoUsuario.getNombreCompleto());
            }
            
            // Consultar todos los usuarios
            List<Usuario> usuarios = servicioUsuario.obtenerTodosLosUsuarios();
            logger.info("✓ Total de usuarios en el sistema: " + usuarios.size());
            
            // Actualizar un usuario
            if (!usuarios.isEmpty()) {
                Usuario usuario = usuarios.get(0);
                usuario.setNombreCompleto("Nombre Actualizado");
                boolean actualizado = servicioUsuario.actualizarUsuario(usuario);
                if (actualizado) {
                    logger.info("✓ Usuario actualizado: " + usuario.getIdentificacion());
                }
            }
            
        } catch (Exception e) {
            logger.error("Error en gestión de usuarios", e);
        }
    }
    
    /**
     * Demuestra la gestión de procesos archivados
     */
    private static void demostrarGestionProcesos(ServicioProcesoArchivado servicioProceso) {
        logger.info("\n--- GESTIÓN DE PROCESOS ARCHIVADOS ---");
        
        try {
            // Crear un nuevo proceso
            ProcesoArchivado nuevoProceso = new ProcesoArchivado(
                "004",
                "Ana María Torres",
                1, // Clase 2008
                1  // Anaquel 1
            );
            nuevoProceso.setObservacion("Proceso de prueba del sistema");
            nuevoProceso.setUsuarioRegistro(1); // Usuario administrador
            
            boolean archivado = servicioProceso.archivarProceso(nuevoProceso);
            if (archivado) {
                logger.info("✓ Proceso archivado: " + nuevoProceso.getNumeroInterno());
            }
            
            // Consultar todos los procesos
            List<ProcesoArchivado> procesos = servicioProceso.obtenerTodosLosProcesos();
            logger.info("✓ Total de procesos archivados: " + procesos.size());
            
            // Buscar procesos por nombre
            List<ProcesoArchivado> procesosEncontrados = servicioProceso.buscarProcesosPorNombre("Carlos");
            logger.info("✓ Procesos encontrados para 'Carlos': " + procesosEncontrados.size());
            
            // Cambiar estado de un proceso
            if (!procesos.isEmpty()) {
                ProcesoArchivado proceso = procesos.get(0);
                boolean estadoCambiado = servicioProceso.cambiarEstadoProceso(
                    proceso.getIdProceso(), 
                    ProcesoArchivado.EstadoProceso.PRESTADO
                );
                if (estadoCambiado) {
                    logger.info("✓ Estado del proceso cambiado: " + proceso.getNumeroInterno());
                }
            }
            
        } catch (Exception e) {
            logger.error("Error en gestión de procesos", e);
        }
    }
    
    /**
     * Demuestra la autenticación de usuarios
     */
    private static void demostrarAutenticacion(ServicioUsuario servicioUsuario) {
        logger.info("\n--- AUTENTICACIÓN DE USUARIOS ---");
        
        try {
            // Intentar autenticar con el usuario administrador por defecto
            Usuario usuarioAutenticado = servicioUsuario.autenticarUsuario("12345678", "admin123");
            if (usuarioAutenticado != null) {
                logger.info("✓ Autenticación exitosa: " + usuarioAutenticado.getNombreCompleto());
                logger.info("  - Perfil: " + usuarioAutenticado.getPerfil().getValor());
                logger.info("  - Email: " + usuarioAutenticado.getEmail());
            } else {
                logger.warn("✗ Fallo en autenticación");
            }
            
            // Intentar autenticar con credenciales incorrectas
            Usuario usuarioIncorrecto = servicioUsuario.autenticarUsuario("12345678", "password_incorrecto");
            if (usuarioIncorrecto == null) {
                logger.info("✓ Autenticación fallida correctamente con credenciales incorrectas");
            }
            
        } catch (Exception e) {
            logger.error("Error en autenticación", e);
        }
    }
    
    /**
     * Demuestra las estadísticas del sistema
     */
    private static void demostrarEstadisticas(ServicioProcesoArchivado servicioProceso) {
        logger.info("\n--- ESTADÍSTICAS DEL SISTEMA ---");
        
        try {
            // Obtener estadísticas por estado
            Map<String, Integer> estadisticas = servicioProceso.obtenerEstadisticasPorEstado();
            
            logger.info("✓ Estadísticas por estado:");
            for (Map.Entry<String, Integer> entry : estadisticas.entrySet()) {
                logger.info("  - " + entry.getKey() + ": " + entry.getValue() + " procesos");
            }
            
            // Obtener procesos por estado específico
            List<ProcesoArchivado> procesosEnCaja = servicioProceso.obtenerProcesosPorEstado(
                ProcesoArchivado.EstadoProceso.EN_CAJA
            );
            logger.info("✓ Procesos en caja: " + procesosEnCaja.size());
            
            List<ProcesoArchivado> procesosPrestados = servicioProceso.obtenerProcesosPorEstado(
                ProcesoArchivado.EstadoProceso.PRESTADO
            );
            logger.info("✓ Procesos prestados: " + procesosPrestados.size());
            
        } catch (Exception e) {
            logger.error("Error al obtener estadísticas", e);
        }
    }
}
