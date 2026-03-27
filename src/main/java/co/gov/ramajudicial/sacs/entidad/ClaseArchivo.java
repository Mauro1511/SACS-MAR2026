package co.gov.ramajudicial.sacs.entidad;

/**
 * Clase entidad que representa una clase de archivo en el sistema S.A.C.S
 * Mapea la tabla 'clases_archivo' de la base de datos
 * 
 * @author Sistema S.A.C.S
 * @version 1.0
 */
public class ClaseArchivo {
    
    private Integer idClase;
    private String codigoClase;
    private String descripcion;
    private Boolean activa;
    
    /**
     * Constructor por defecto
     */
    public ClaseArchivo() {
        this.activa = true;
    }
    
    /**
     * Constructor con parámetros básicos
     * 
     * @param codigoClase código de la clase
     * @param descripcion descripción de la clase
     */
    public ClaseArchivo(String codigoClase, String descripcion) {
        this();
        this.codigoClase = codigoClase;
        this.descripcion = descripcion;
    }
    
    // Getters y Setters
    
    public Integer getIdClase() {
        return idClase;
    }
    
    public void setIdClase(Integer idClase) {
        this.idClase = idClase;
    }
    
    public String getCodigoClase() {
        return codigoClase;
    }
    
    public void setCodigoClase(String codigoClase) {
        this.codigoClase = codigoClase;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public Boolean getActiva() {
        return activa;
    }
    
    public void setActiva(Boolean activa) {
        this.activa = activa;
    }
    
    /**
     * Verifica si la clase está activa
     * 
     * @return true si está activa, false en caso contrario
     */
    public boolean estaActiva() {
        return activa != null && activa;
    }
    
    @Override
    public String toString() {
        return "ClaseArchivo{" +
                "idClase=" + idClase +
                ", codigoClase='" + codigoClase + '\'' +
                ", descripcion='" + descripcion + '\'' +
                ", activa=" + activa +
                '}';
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        ClaseArchivo that = (ClaseArchivo) obj;
        return idClase != null ? idClase.equals(that.idClase) : that.idClase == null;
    }
    
    @Override
    public int hashCode() {
        return idClase != null ? idClase.hashCode() : 0;
    }
}
