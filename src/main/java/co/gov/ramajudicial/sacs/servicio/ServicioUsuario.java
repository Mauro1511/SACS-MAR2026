package co.gov.ramajudicial.sacs.servicio;

import co.gov.ramajudicial.sacs.dao.UsuarioDao;
import co.gov.ramajudicial.sacs.entidad.Usuario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Clase de servicio para la gestión de usuarios del sistema S.A.C.S
 * Implementa la lógica de negocio para operaciones de usuarios
 * 
 * @author Sistema S.A.C.S
 * @version 1.0
 */
public class ServicioUsuario {
    
    private static final Logger logger = LoggerFactory.getLogger(ServicioUsuario.class);
    private final UsuarioDao usuarioDao;
    
    // Patrones de validación
    private static final Pattern PATRON_EMAIL = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    
    private static final Pattern PATRON_IDENTIFICACION = Pattern.compile("^[0-9]{6,20}$");
    
    /**
     * Constructor que inicializa el DAO de usuarios
     */
    public ServicioUsuario() {
        this.usuarioDao = new UsuarioDao();
    }
    
    /**
     * Registra un nuevo usuario en el sistema
     * 
     * @param usuario objeto Usuario a registrar
     * @return true si se registró correctamente, false en caso contrario
     * @throws IllegalArgumentException si los datos del usuario no son válidos
     */
    public boolean registrarUsuario(Usuario usuario) {
        logger.info("Iniciando registro de usuario: " + usuario.getIdentificacion());
        
        // Validar datos del usuario
        validarDatosUsuario(usuario);
        
        // Verificar que no exista un usuario con la misma identificación
        if (usuarioDao.consultarPorIdentificacion(usuario.getIdentificacion()) != null) {
            logger.warn("Ya existe un usuario con la identificación: " + usuario.getIdentificacion());
            throw new IllegalArgumentException("Ya existe un usuario con esta identificación");
        }
        
        // Verificar que no exista un usuario con el mismo email
        if (usuarioDao.consultarPorEmail(usuario.getEmail()) != null) {
            logger.warn("Ya existe un usuario con el email: " + usuario.getEmail());
            throw new IllegalArgumentException("Ya existe un usuario con este email");
        }
        
        // Encriptar contraseña (implementación básica - en producción usar BCrypt)
        String contrasenaEncriptada = encriptarContrasena(usuario.getContrasena());
        usuario.setContrasena(contrasenaEncriptada);
        
        // Crear el usuario
        boolean resultado = usuarioDao.crearUsuario(usuario);
        
        if (resultado) {
            logger.info("Usuario registrado exitosamente: " + usuario.getIdentificacion());
        } else {
            logger.error("Error al registrar usuario: " + usuario.getIdentificacion());
        }
        
        return resultado;
    }
    
    /**
     * Autentica un usuario en el sistema
     * 
     * @param identificacionOEmail identificación o email del usuario
     * @param contrasena contraseña del usuario
     * @return objeto Usuario si la autenticación es exitosa, null en caso contrario
     */
    public Usuario autenticarUsuario(String identificacionOEmail, String contrasena) {
        logger.info("Iniciando autenticación para: " + identificacionOEmail);
        
        if (identificacionOEmail == null || identificacionOEmail.trim().isEmpty()) {
            logger.warn("Identificación o email vacío");
            return null;
        }
        
        if (contrasena == null || contrasena.trim().isEmpty()) {
            logger.warn("Contraseña vacía");
            return null;
        }
        
        // Encriptar la contraseña para comparar
        String contrasenaEncriptada = encriptarContrasena(contrasena);
        
        // Intentar autenticar
        Usuario usuario = usuarioDao.autenticarUsuario(identificacionOEmail, contrasenaEncriptada);
        
        if (usuario != null) {
            logger.info("Autenticación exitosa para: " + identificacionOEmail);
        } else {
            logger.warn("Fallo en autenticación para: " + identificacionOEmail);
        }
        
        return usuario;
    }
    
    /**
     * Obtiene un usuario por su ID
     * 
     * @param idUsuario ID del usuario
     * @return objeto Usuario o null si no se encuentra
     */
    public Usuario obtenerUsuarioPorId(Integer idUsuario) {
        if (idUsuario == null || idUsuario <= 0) {
            logger.warn("ID de usuario inválido: " + idUsuario);
            return null;
        }
        
        return usuarioDao.consultarPorId(idUsuario);
    }
    
    /**
     * Obtiene un usuario por su identificación
     * 
     * @param identificacion identificación del usuario
     * @return objeto Usuario o null si no se encuentra
     */
    public Usuario obtenerUsuarioPorIdentificacion(String identificacion) {
        if (identificacion == null || identificacion.trim().isEmpty()) {
            logger.warn("Identificación vacía");
            return null;
        }
        
        return usuarioDao.consultarPorIdentificacion(identificacion);
    }
    
    /**
     * Obtiene todos los usuarios activos del sistema
     * 
     * @return lista de usuarios activos
     */
    public List<Usuario> obtenerTodosLosUsuarios() {
        return usuarioDao.consultarTodos();
    }
    
    /**
     * Actualiza los datos de un usuario
     * 
     * @param usuario objeto Usuario con los datos actualizados
     * @return true si se actualizó correctamente, false en caso contrario
     * @throws IllegalArgumentException si los datos del usuario no son válidos
     */
    public boolean actualizarUsuario(Usuario usuario) {
        logger.info("Iniciando actualización de usuario: " + usuario.getIdentificacion());
        
        // Validar datos del usuario
        validarDatosUsuario(usuario);
        
        // Verificar que el usuario exista
        Usuario usuarioExistente = usuarioDao.consultarPorId(usuario.getIdUsuario());
        if (usuarioExistente == null) {
            logger.warn("Usuario no encontrado para actualizar: " + usuario.getIdUsuario());
            throw new IllegalArgumentException("Usuario no encontrado");
        }
        
        // Verificar que no exista otro usuario con la misma identificación
        Usuario usuarioConMismaIdentificacion = usuarioDao.consultarPorIdentificacion(usuario.getIdentificacion());
        if (usuarioConMismaIdentificacion != null && 
            !usuarioConMismaIdentificacion.getIdUsuario().equals(usuario.getIdUsuario())) {
            logger.warn("Ya existe otro usuario con la identificación: " + usuario.getIdentificacion());
            throw new IllegalArgumentException("Ya existe otro usuario con esta identificación");
        }
        
        // Verificar que no exista otro usuario con el mismo email
        Usuario usuarioConMismoEmail = usuarioDao.consultarPorEmail(usuario.getEmail());
        if (usuarioConMismoEmail != null && 
            !usuarioConMismoEmail.getIdUsuario().equals(usuario.getIdUsuario())) {
            logger.warn("Ya existe otro usuario con el email: " + usuario.getEmail());
            throw new IllegalArgumentException("Ya existe otro usuario con este email");
        }
        
        // Si la contraseña cambió, encriptarla
        if (usuario.getContrasena() != null && !usuario.getContrasena().equals(usuarioExistente.getContrasena())) {
            String contrasenaEncriptada = encriptarContrasena(usuario.getContrasena());
            usuario.setContrasena(contrasenaEncriptada);
        } else {
            // Mantener la contraseña existente
            usuario.setContrasena(usuarioExistente.getContrasena());
        }
        
        boolean resultado = usuarioDao.actualizarUsuario(usuario);
        
        if (resultado) {
            logger.info("Usuario actualizado exitosamente: " + usuario.getIdentificacion());
        } else {
            logger.error("Error al actualizar usuario: " + usuario.getIdentificacion());
        }
        
        return resultado;
    }
    
    /**
     * Desactiva un usuario (eliminación lógica)
     * 
     * @param idUsuario ID del usuario a desactivar
     * @return true si se desactivó correctamente, false en caso contrario
     */
    public boolean desactivarUsuario(Integer idUsuario) {
        logger.info("Iniciando desactivación de usuario: " + idUsuario);
        
        if (idUsuario == null || idUsuario <= 0) {
            logger.warn("ID de usuario inválido: " + idUsuario);
            return false;
        }
        
        boolean resultado = usuarioDao.eliminarUsuario(idUsuario);
        
        if (resultado) {
            logger.info("Usuario desactivado exitosamente: " + idUsuario);
        } else {
            logger.error("Error al desactivar usuario: " + idUsuario);
        }
        
        return resultado;
    }
    
    /**
     * Valida los datos de un usuario
     * 
     * @param usuario objeto Usuario a validar
     * @throws IllegalArgumentException si los datos no son válidos
     */
    private void validarDatosUsuario(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario no puede ser nulo");
        }
        
        if (usuario.getIdentificacion() == null || usuario.getIdentificacion().trim().isEmpty()) {
            throw new IllegalArgumentException("La identificación es obligatoria");
        }
        
        if (!PATRON_IDENTIFICACION.matcher(usuario.getIdentificacion()).matches()) {
            throw new IllegalArgumentException("La identificación debe contener entre 6 y 20 dígitos");
        }
        
        if (usuario.getNombreCompleto() == null || usuario.getNombreCompleto().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo es obligatorio");
        }
        
        if (usuario.getNombreCompleto().trim().length() < 2) {
            throw new IllegalArgumentException("El nombre completo debe tener al menos 2 caracteres");
        }
        
        if (usuario.getEmail() == null || usuario.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("El email es obligatorio");
        }
        
        if (!PATRON_EMAIL.matcher(usuario.getEmail()).matches()) {
            throw new IllegalArgumentException("El formato del email no es válido");
        }
        
        if (usuario.getContrasena() == null || usuario.getContrasena().trim().isEmpty()) {
            throw new IllegalArgumentException("La contraseña es obligatoria");
        }
        
        if (usuario.getContrasena().length() < 6) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres");
        }
        
        if (usuario.getPerfil() == null) {
            throw new IllegalArgumentException("El perfil es obligatorio");
        }
    }
    
    /**
     * Encripta una contraseña (implementación básica)
     * En producción se debe usar BCrypt o similar
     * 
     * @param contrasena contraseña en texto plano
     * @return contraseña encriptada
     */
    private String encriptarContrasena(String contrasena) {
        // Implementación básica - en producción usar BCrypt
        return "encrypted_" + contrasena.hashCode();
    }
    
    /**
     * Verifica si un usuario es administrador
     * 
     * @param usuario objeto Usuario a verificar
     * @return true si es administrador, false en caso contrario
     */
    public boolean esAdministrador(Usuario usuario) {
        return usuario != null && usuario.esAdministrador();
    }
    
    /**
     * Verifica si un usuario está activo
     * 
     * @param usuario objeto Usuario a verificar
     * @return true si está activo, false en caso contrario
     */
    public boolean estaActivo(Usuario usuario) {
        return usuario != null && usuario.estaActivo();
    }
}
