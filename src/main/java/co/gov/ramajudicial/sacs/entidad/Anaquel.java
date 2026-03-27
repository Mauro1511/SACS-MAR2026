package co.gov.ramajudicial.sacs.entidad;

/**
 * Clase entidad que representa un anaquel en el sistema S.A.C.S
 * Mapea la tabla 'anaqueles' de la base de datos
 * 
 * @author Sistema S.A.C.S
 * @version 1.0
 */
public class Anaquel {
    
    private Integer idAnaquel;
    private Integer numeroAnaquel;
    private String descripcion;
    private Boolean activo;
    
    /**
     * Constructor por defecto
     */
    public Anaquel() {
        this.activo = true;
    }
    
    /**
     * Constructor con parámetros básicos
     * 
     * @param numeroAnaquel número del anaquel
     * @param descripcion descripción del anaquel
     */
    public Anaquel(Integer numeroAnaquel, String descripcion) {
        this();
        this.numeroAnaquel = numeroAnaquel;
        this.descripcion = descripcion;
    }
    
    // Getters y Setters
    
    public Integer getIdAnaquel() {
        return idAnaquel;
    }
    
    public void setIdAnaquel(Integer idAnaquel) {
        this.idAnaquel = idAnaquel;
    }
    
    public Integer getNumeroAnaquel() {
        return numeroAnaquel;
    }
    
    public void setNumeroAnaquel(Integer numeroAnaquel) {
        this.numeroAnaquel = numeroAnaquel;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public Boolean getActivo() {
        return activo;
    }
    
    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
    
    /**
     * Verifica si el anaquel está activo
     * 
     * @return true si está activo, false en caso contrario
     */
    public boolean estaActivo() {
        return activo != null && activo;
    }
    
    @Override
    public String toString() {
        return "Anaquel{" +
                "idAnaquel=" + idAnaquel +
                ", numeroAnaquel=" + numeroAnaquel +
                ", descripcion='" + descripcion + '\'' +
                ", activo=" + activo +
                '}';
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Anaquel anaquel = (Anaquel) obj;
        return idAnaquel != null ? idAnaquel.equals(anaquel.idAnaquel) : anaquel.idAnaquel == null;
    }
    
    @Override
    public int hashCode() {
        return idAnaquel != null ? idAnaquel.hashCode() : 0;
    }
}
