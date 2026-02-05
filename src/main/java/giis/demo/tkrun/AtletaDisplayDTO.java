package giis.demo.tkrun;

/**
 * DTO para la visualizacion de atletas.
 */
public class AtletaDisplayDTO {
    private int id;
    private String dni;
    private String nombreCompleto; // Nombre y apellidos

    public AtletaDisplayDTO(int id, String dni, String nombre, String apellido1, String apellido2) {
        this.id = id;
        this.dni = dni;
        this.nombreCompleto = nombre + " " + apellido1 + (apellido2 != null && !apellido2.isEmpty() ? " " + apellido2 : "");
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    @Override
    public String toString() {
        return dni + " - " + nombreCompleto;
    }
}
