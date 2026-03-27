package co.gov.ramajudicial.sacs.dao;

import co.gov.ramajudicial.sacs.config.ConexionBaseDatos;
import co.gov.ramajudicial.sacs.entidad.Usuario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase DAO para gestionar las operaciones CRUD de usuarios en el sistema S.A.C.S
 * Implementa el patrón Data Access Object
 * 
 * @author Sistema S.A.C.S
 * @version 1.0
 */
public class UsuarioDao {
    
    private static final Logger logger = LoggerFactory.getLogger(UsuarioDao.class);
    private final ConexionBaseDatos conexionBD;
    
    // Consultas SQL
    private static final String INSERTAR_USUARIO = 
        "INSERT INTO usuarios (identificacion, nombre_completo, email, contrasena, perfil, fecha_registro, activo) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?)";
    
    private static final String CONSULTAR_POR_ID = 
        "SELECT * FROM usuarios WHERE id_usuario = ?";
    
    private static final String CONSULTAR_POR_IDENTIFICACION = 
        "SELECT * FROM usuarios WHERE identificacion = ?";
    
    private static final String CONSULTAR_POR_EMAIL = 
        "SELECT * FROM usuarios WHERE email = ?";
    
    private static final String CONSULTAR_TODOS = 
        "SELECT * FROM usuarios WHERE activo = true ORDER BY nombre_completo";
    
    private static final String ACTUALIZAR_USUARIO = 
        "UPDATE usuarios SET identificacion = ?, nombre_completo = ?, email = ?, " +
        "contrasena = ?, perfil = ?, activo = ? WHERE id_usuario = ?";
    
    private static final String ELIMINAR_USUARIO = 
        "UPDATE usuarios SET activo = false WHERE id_usuario = ?";
    
    private static final String ELIMINAR_DEFINITIVO = 
        "DELETE FROM usuarios WHERE id_usuario = ?";
    
    private static final String AUTENTICAR_USUARIO = 
        "SELECT * FROM usuarios WHERE (identificacion = ? OR email = ?) AND contrasena = ? AND activo = true";
    
    /**
     * Constructor que inicializa la conexión a la base de datos
     */
    public UsuarioDao() {
        this.conexionBD = ConexionBaseDatos.obtenerInstancia();
    }
    
    /**
     * Crea un nuevo usuario en la base de datos
     * 
     * @param usuario objeto Usuario a insertar
     * @return true si se insertó correctamente, false en caso contrario
     */
    public boolean crearUsuario(Usuario usuario) {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(INSERTAR_USUARIO, Statement.RETURN_GENERATED_KEYS)) {
            
            statement.setString(1, usuario.getIdentificacion());
            statement.setString(2, usuario.getNombreCompleto());
            statement.setString(3, usuario.getEmail());
            statement.setString(4, usuario.getContrasena());
            statement.setString(5, usuario.getPerfil().getValor());
            statement.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            statement.setBoolean(7, usuario.getActivo());
            
            int filasAfectadas = statement.executeUpdate();
            
            if (filasAfectadas > 0) {
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        usuario.setIdUsuario(generatedKeys.getInt(1));
                    }
                }
                logger.info("Usuario creado exitosamente: " + usuario.getIdentificacion());
                return true;
            }
            
        } catch (SQLException e) {
            logger.error("Error al crear usuario: " + usuario.getIdentificacion(), e);
        }
        
        return false;
    }
    
    /**
     * Consulta un usuario por su ID
     * 
     * @param idUsuario ID del usuario a consultar
     * @return objeto Usuario o null si no se encuentra
     */
    public Usuario consultarPorId(Integer idUsuario) {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(CONSULTAR_POR_ID)) {
            
            statement.setInt(1, idUsuario);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapearResultSetAUsuario(resultSet);
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error al consultar usuario por ID: " + idUsuario, e);
        }
        
        return null;
    }
    
    /**
     * Consulta un usuario por su identificación
     * 
     * @param identificacion identificación del usuario
     * @return objeto Usuario o null si no se encuentra
     */
    public Usuario consultarPorIdentificacion(String identificacion) {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(CONSULTAR_POR_IDENTIFICACION)) {
            
            statement.setString(1, identificacion);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapearResultSetAUsuario(resultSet);
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error al consultar usuario por identificación: " + identificacion, e);
        }
        
        return null;
    }
    
    /**
     * Consulta un usuario por su email
     * 
     * @param email email del usuario
     * @return objeto Usuario o null si no se encuentra
     */
    public Usuario consultarPorEmail(String email) {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(CONSULTAR_POR_EMAIL)) {
            
            statement.setString(1, email);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapearResultSetAUsuario(resultSet);
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error al consultar usuario por email: " + email, e);
        }
        
        return null;
    }
    
    /**
     * Consulta todos los usuarios activos
     * 
     * @return lista de usuarios activos
     */
    public List<Usuario> consultarTodos() {
        List<Usuario> usuarios = new ArrayList<>();
        
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(CONSULTAR_TODOS);
             ResultSet resultSet = statement.executeQuery()) {
            
            while (resultSet.next()) {
                usuarios.add(mapearResultSetAUsuario(resultSet));
            }
            
            logger.info("Consultados " + usuarios.size() + " usuarios");
            
        } catch (SQLException e) {
            logger.error("Error al consultar todos los usuarios", e);
        }
        
        return usuarios;
    }
    
    /**
     * Actualiza un usuario existente
     * 
     * @param usuario objeto Usuario con los datos actualizados
     * @return true si se actualizó correctamente, false en caso contrario
     */
    public boolean actualizarUsuario(Usuario usuario) {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(ACTUALIZAR_USUARIO)) {
            
            statement.setString(1, usuario.getIdentificacion());
            statement.setString(2, usuario.getNombreCompleto());
            statement.setString(3, usuario.getEmail());
            statement.setString(4, usuario.getContrasena());
            statement.setString(5, usuario.getPerfil().getValor());
            statement.setBoolean(6, usuario.getActivo());
            statement.setInt(7, usuario.getIdUsuario());
            
            int filasAfectadas = statement.executeUpdate();
            
            if (filasAfectadas > 0) {
                logger.info("Usuario actualizado exitosamente: " + usuario.getIdentificacion());
                return true;
            }
            
        } catch (SQLException e) {
            logger.error("Error al actualizar usuario: " + usuario.getIdentificacion(), e);
        }
        
        return false;
    }
    
    /**
     * Elimina un usuario (eliminación lógica)
     * 
     * @param idUsuario ID del usuario a eliminar
     * @return true si se eliminó correctamente, false en caso contrario
     */
    public boolean eliminarUsuario(Integer idUsuario) {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(ELIMINAR_USUARIO)) {
            
            statement.setInt(1, idUsuario);
            
            int filasAfectadas = statement.executeUpdate();
            
            if (filasAfectadas > 0) {
                logger.info("Usuario eliminado exitosamente (ID: " + idUsuario + ")");
                return true;
            }
            
        } catch (SQLException e) {
            logger.error("Error al eliminar usuario (ID: " + idUsuario + ")", e);
        }
        
        return false;
    }
    
    /**
     * Elimina un usuario definitivamente de la base de datos
     * 
     * @param idUsuario ID del usuario a eliminar
     * @return true si se eliminó correctamente, false en caso contrario
     */
    public boolean eliminarUsuarioDefinitivo(Integer idUsuario) {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(ELIMINAR_DEFINITIVO)) {
            
            statement.setInt(1, idUsuario);
            
            int filasAfectadas = statement.executeUpdate();
            
            if (filasAfectadas > 0) {
                logger.info("Usuario eliminado definitivamente (ID: " + idUsuario + ")");
                return true;
            }
            
        } catch (SQLException e) {
            logger.error("Error al eliminar usuario definitivamente (ID: " + idUsuario + ")", e);
        }
        
        return false;
    }
    
    /**
     * Autentica un usuario por identificación/email y contraseña
     * 
     * @param identificacionOEmail identificación o email del usuario
     * @param contrasena contraseña del usuario
     * @return objeto Usuario si la autenticación es exitosa, null en caso contrario
     */
    public Usuario autenticarUsuario(String identificacionOEmail, String contrasena) {
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(AUTENTICAR_USUARIO)) {
            
            statement.setString(1, identificacionOEmail);
            statement.setString(2, identificacionOEmail);
            statement.setString(3, contrasena);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    logger.info("Usuario autenticado exitosamente: " + identificacionOEmail);
                    return mapearResultSetAUsuario(resultSet);
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error al autenticar usuario: " + identificacionOEmail, e);
        }
        
        logger.warn("Fallo en autenticación para: " + identificacionOEmail);
        return null;
    }
    
    /**
     * Mapea un ResultSet a un objeto Usuario
     * 
     * @param resultSet ResultSet con los datos del usuario
     * @return objeto Usuario mapeado
     * @throws SQLException si ocurre un error al acceder a los datos
     */
    private Usuario mapearResultSetAUsuario(ResultSet resultSet) throws SQLException {
        Usuario usuario = new Usuario();
        
        usuario.setIdUsuario(resultSet.getInt("id_usuario"));
        usuario.setIdentificacion(resultSet.getString("identificacion"));
        usuario.setNombreCompleto(resultSet.getString("nombre_completo"));
        usuario.setEmail(resultSet.getString("email"));
        usuario.setContrasena(resultSet.getString("contrasena"));
        usuario.setPerfil(Usuario.TipoPerfil.fromString(resultSet.getString("perfil")));
        
        Timestamp fechaRegistro = resultSet.getTimestamp("fecha_registro");
        if (fechaRegistro != null) {
            usuario.setFechaRegistro(fechaRegistro.toLocalDateTime());
        }
        
        usuario.setActivo(resultSet.getBoolean("activo"));
        
        return usuario;
    }
}
