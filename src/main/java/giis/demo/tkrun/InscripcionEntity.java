package giis.demo.tkrun;

/**
 * Entidad que representa la inscripcion de un atleta en una carrera.
 */
public class InscripcionEntity {
    private int id; // ID de la inscripcion (auto-generado)
    private int idCarrera; // ID de la carrera
    private int idAtleta; // ID del atleta
    private String fechaInscripcion; // Fecha de inscripcion (formato YYYY-MM-DD)
    private String estado; // Estado de la inscripcion (por ejemplo, "Inscrito", "Pagado", etc.)
    private double cuota; // Cuota pagada en el momento de la inscripcion
    private int dorsal; // Numero de dorsal asignado al atleta en la carrera

    public InscripcionEntity() {}

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdCarrera() {
        return idCarrera;
    }

    public void setIdCarrera(int idCarrera) {
        this.idCarrera = idCarrera;
    }

    public int getIdAtleta() {
        return idAtleta;
    }

    public void setIdAtleta(int idAtleta) {
        this.idAtleta = idAtleta;
    }

    public String getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(String fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
    
    public double getCuota() {
        return cuota;
    }

    public void setCuota(double cuota) {
        this.cuota = cuota;
    }

    public int getDorsal() {
        return dorsal;
    }

    public void setDorsal(int dorsal) {
        this.dorsal = dorsal;
    }
}
