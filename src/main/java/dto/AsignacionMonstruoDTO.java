package dto;

public class AsignacionMonstruoDTO {
    private int idAsignacion;
    private int idPuerta;
    private String numeroPuerta;
    private String nombreNino; 
    private String nombrePuesto;
    private String nombreMonstruo;
    private Boolean compatible;
    private Integer energiaGenerada; 
    private String estado; 
    private java.sql.Timestamp fecha;
    private java.sql.Date fechaAsignacion;

    public int getIdAsignacion() { return idAsignacion; }
    public void setIdAsignacion(int idAsignacion) { this.idAsignacion = idAsignacion; }

    public int getIdPuerta() { return idPuerta; }
    public void setIdPuerta(int idPuerta) { this.idPuerta = idPuerta; }

    public Boolean getCompatible() { return compatible; }
    public void setCompatible(Boolean compatible) { this.compatible = compatible; }

    public java.sql.Timestamp getFecha() { return fecha; }
    public void setFecha(java.sql.Timestamp fecha) { this.fecha = fecha; }

    public java.sql.Date getFechaAsignacion() { return fechaAsignacion; }
    public void setFechaAsignacion(java.sql.Date fechaAsignacion) { this.fechaAsignacion = fechaAsignacion; }

    public String getNumeroPuerta() { return numeroPuerta; }
    public void setNumeroPuerta(String numeroPuerta) { this.numeroPuerta = numeroPuerta; }

    public String getNombreNino() { return nombreNino; }
    public void setNombreNino(String nombreNino) { this.nombreNino = nombreNino; }

    public String getNombrePuesto() { return nombrePuesto; }
    public void setNombrePuesto(String nombrePuesto) { this.nombrePuesto = nombrePuesto; }

    public String getNombreMonstruo() { return nombreMonstruo; }
    public void setNombreMonstruo(String nombreMonstruo) { this.nombreMonstruo = nombreMonstruo; }

    public Integer getEnergiaGenerada() { return energiaGenerada; }
    public void setEnergiaGenerada(Integer energiaGenerada) { this.energiaGenerada = energiaGenerada; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}