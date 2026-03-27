package co.gov.ramajudicial.sacs.entidad;

import java.time.LocalDateTime;

/**
 * Clase entidad que representa un usuario del sistema S.A.C.S
 * Mapea la tabla 'usuarios' de la base de datos
 * 
 * @author Sistema S.A.C.S
 * @version 1.0
 */
public class Usuario {
    
    private Integer idUsuario;
    private String identificacion;
    private String nombreCompleto;
    private String email;
    private String contrasena;
    private TipoPerfil perfil;
    private LocalDateTime fechaRegistro;
    private Boolean activo;
    
    /**
     * Enum para los tipos de perfil de usuario
     */
    public enum TipoPerfil {
        ADMINISTRADOR("ADMINISTRADOR"),
        USUARIO("USUARIO"),
        ASISTENTE("ASISTENTE");
        
        private final String valor;
        
        TipoPerfil(String valor) {
            this.valor = valor;
        }
        
        public String getValor() {
            return valor;
        }
        
        public static TipoPerfil fromString(String valor) {
            for (TipoPerfil perfil : TipoPerfil.values()) {
                if (perfil.valor.equalsIgnoreCase(valor)) {
                    return perfil;
                }
            }
            throw new IllegalArgumentException("Tipo de perfil no válido: " + valor);
        }
    }
    
    /**
     * Constructor por defecto
     */
    public Usuario() {
        this.activo = true;
    }
    
    /**
     * Constructor con parámetros básicos
     * 
     * @param identificacion identificación del usuario
     * @param nombreCompleto nombre completo del usuario
     * @param email correo electrónico
     * @param contrasena contraseña encriptada
     * @param perfil tipo de perfil del usuario
     */
    public Usuario(String identificacion, String nombreCompleto, String email, 
                   String contrasena, TipoPerfil perfil) {
        this();
        this.identificacion = identificacion;
        this.nombreCompleto = nombreCompleto;
        this.email = email;
        this.contrasena = contrasena;
        this.perfil = perfil;
    }
    
    // Getters y Setters
    
    public Integer getIdUsuario() {
        return idUsuario;
    }
    
    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }
    
    public String getIdentificacion() {
        return identificacion;
    }
    
    public void setIdentificacion(String identificacion) {
        this.identificacion = identificacion;
    }
    
    public String getNombreCompleto() {
        return nombreCompleto;
    }
    
    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getContrasena() {
        return contrasena;
    }
    
    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }
    
    public TipoPerfil getPerfil() {
        return perfil;
    }
    
    public void setPerfil(TipoPerfil perfil) {
        this.perfil = perfil;
    }
    
    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }
    
    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
    
    public Boolean getActivo() {
        return activo;
    }
    
    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
    
    /**
     * Verifica si el usuario es administrador
     * 
     * @return true si es administrador, false en caso contrario
     */
    public boolean esAdministrador() {
        return TipoPerfil.ADMINISTRADOR.equals(this.perfil);
    }
    
    /**
     * Verifica si el usuario está activo
     * 
     * @return true si está activo, false en caso contrario
     */
    public boolean estaActivo() {
        return activo != null && activo;
    }
    
    @Override
    public String toString() {
        return "Usuario{" +
                "idUsuario=" + idUsuario +
                ", identificacion='" + identificacion + '\'' +
                ", nombreCompleto='" + nombreCompleto + '\'' +
                ", email='" + email + '\'' +
                ", perfil=" + perfil +
                ", fechaRegistro=" + fechaRegistro +
                ", activo=" + activo +
                '}';
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Usuario usuario = (Usuario) obj;
        return idUsuario != null ? idUsuario.equals(usuario.idUsuario) : usuario.idUsuario == null;
    }
    
    @Override
    public int hashCode() {
        return idUsuario != null ? idUsuario.hashCode() : 0;
    }
}
