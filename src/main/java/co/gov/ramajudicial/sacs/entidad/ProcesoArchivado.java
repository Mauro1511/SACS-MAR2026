package co.gov.ramajudicial.sacs.entidad;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Clase entidad que representa un proceso archivado en el sistema S.A.C.S
 * Mapea la tabla 'procesos_archivados' de la base de datos
 * 
 * @author Sistema S.A.C.S
 * @version 1.0
 */
public class ProcesoArchivado {
    
    private Integer idProceso;
    private String numeroInterno;
    private String nombreProcesado;
    private Integer idClase;
    private Integer idAnaquel;
    private EstadoProceso estado;
    private String observacion;
    private LocalDate fechaArchivo;
    private LocalDateTime fechaActualizacion;
    private Integer usuarioRegistro;
    
    // Referencias a entidades relacionadas
    private ClaseArchivo claseArchivo;
    private Anaquel anaquel;
    private Usuario usuario;
    
    /**
     * Enum para los estados del proceso
     */
    public enum EstadoProceso {
        EN_CAJA("EN_CAJA", "En caja"),
        PRESTADO("PRESTADO", "Prestado"),
        PERDIDO("PERDIDO", "Perdido"),
        OTRO("OTRO", "Otro");
        
        private final String codigo;
        private final String descripcion;
        
        EstadoProceso(String codigo, String descripcion) {
            this.codigo = codigo;
            this.descripcion = descripcion;
        }
        
        public String getCodigo() {
            return codigo;
        }
        
        public String getDescripcion() {
            return descripcion;
        }
        
        public static EstadoProceso fromString(String codigo) {
            for (EstadoProceso estado : EstadoProceso.values()) {
                if (estado.codigo.equalsIgnoreCase(codigo)) {
                    return estado;
                }
            }
            throw new IllegalArgumentException("Estado de proceso no válido: " + codigo);
        }
    }
    
    /**
     * Constructor por defecto
     */
    public ProcesoArchivado() {
        this.estado = EstadoProceso.EN_CAJA;
    }
    
    /**
     * Constructor con parámetros básicos
     * 
     * @param numeroInterno número interno del proceso
     * @param nombreProcesado nombre del procesado
     * @param idClase ID de la clase de archivo
     * @param idAnaquel ID del anaquel
     */
    public ProcesoArchivado(String numeroInterno, String nombreProcesado, 
                           Integer idClase, Integer idAnaquel) {
        this();
        this.numeroInterno = numeroInterno;
        this.nombreProcesado = nombreProcesado;
        this.idClase = idClase;
        this.idAnaquel = idAnaquel;
    }
    
    // Getters y Setters
    
    public Integer getIdProceso() {
        return idProceso;
    }
    
    public void setIdProceso(Integer idProceso) {
        this.idProceso = idProceso;
    }
    
    public String getNumeroInterno() {
        return numeroInterno;
    }
    
    public void setNumeroInterno(String numeroInterno) {
        this.numeroInterno = numeroInterno;
    }
    
    public String getNombreProcesado() {
        return nombreProcesado;
    }
    
    public void setNombreProcesado(String nombreProcesado) {
        this.nombreProcesado = nombreProcesado;
    }
    
    public Integer getIdClase() {
        return idClase;
    }
    
    public void setIdClase(Integer idClase) {
        this.idClase = idClase;
    }
    
    public Integer getIdAnaquel() {
        return idAnaquel;
    }
    
    public void setIdAnaquel(Integer idAnaquel) {
        this.idAnaquel = idAnaquel;
    }
    
    public EstadoProceso getEstado() {
        return estado;
    }
    
    public void setEstado(EstadoProceso estado) {
        this.estado = estado;
    }
    
    public String getObservacion() {
        return observacion;
    }
    
    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }
    
    public LocalDate getFechaArchivo() {
        return fechaArchivo;
    }
    
    public void setFechaArchivo(LocalDate fechaArchivo) {
        this.fechaArchivo = fechaArchivo;
    }
    
    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }
    
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }
    
    public Integer getUsuarioRegistro() {
        return usuarioRegistro;
    }
    
    public void setUsuarioRegistro(Integer usuarioRegistro) {
        this.usuarioRegistro = usuarioRegistro;
    }
    
    // Getters y Setters para entidades relacionadas
    
    public ClaseArchivo getClaseArchivo() {
        return claseArchivo;
    }
    
    public void setClaseArchivo(ClaseArchivo claseArchivo) {
        this.claseArchivo = claseArchivo;
    }
    
    public Anaquel getAnaquel() {
        return anaquel;
    }
    
    public void setAnaquel(Anaquel anaquel) {
        this.anaquel = anaquel;
    }
    
    public Usuario getUsuario() {
        return usuario;
    }
    
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
    
    /**
     * Verifica si el proceso está en caja
     * 
     * @return true si está en caja, false en caso contrario
     */
    public boolean estaEnCaja() {
        return EstadoProceso.EN_CAJA.equals(this.estado);
    }
    
    /**
     * Verifica si el proceso está prestado
     * 
     * @return true si está prestado, false en caso contrario
     */
    public boolean estaPrestado() {
        return EstadoProceso.PRESTADO.equals(this.estado);
    }
    
    /**
     * Obtiene la descripción del estado actual
     * 
     * @return descripción del estado
     */
    public String obtenerDescripcionEstado() {
        return estado != null ? estado.getDescripcion() : "No definido";
    }
    
    @Override
    public String toString() {
        return "ProcesoArchivado{" +
                "idProceso=" + idProceso +
                ", numeroInterno='" + numeroInterno + '\'' +
                ", nombreProcesado='" + nombreProcesado + '\'' +
                ", estado=" + estado +
                ", fechaArchivo=" + fechaArchivo +
                '}';
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        ProcesoArchivado that = (ProcesoArchivado) obj;
        return idProceso != null ? idProceso.equals(that.idProceso) : that.idProceso == null;
    }
    
    @Override
    public int hashCode() {
        return idProceso != null ? idProceso.hashCode() : 0;
    }
}
