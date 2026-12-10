package siga.model;

/**
 * Entidad Maestra (Formulario Interno 1): Estudiante.
 * Representa un estudiante matriculado que se almacena en data/estudiantes.csv.
 */
public class Estudiante {

    private int id;
    private String cedula;
    private String nombres;
    private String correo;
    private int edad;
    private String carrera;
    private int semestre;
    private String beca;

    public Estudiante() {
    }

    public Estudiante(int id, String cedula, String nombres, String correo,
                      int edad, String carrera, int semestre, String beca) {
        this.id = id;
        this.cedula = cedula;
        this.nombres = nombres;
        this.correo = correo;
        this.edad = edad;
        this.carrera = carrera;
        this.semestre = semestre;
        this.beca = beca;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        this.edad = edad;
    }

    public String getCarrera() {
        return carrera;
    }

    public void setCarrera(String carrera) {
        this.carrera = carrera;
    }

    public int getSemestre() {
        return semestre;
    }

    public void setSemestre(int semestre) {
        this.semestre = semestre;
    }

    public String getBeca() {
        return beca;
    }

    public void setBeca(String beca) {
        this.beca = beca;
    }

    /**
     * Texto legible para mostrar dinámicamente en el JComboBox del Formulario 2.
     */
    @Override
    public String toString() {
        return "[" + id + "] " + cedula + " - " + nombres + " (" + carrera + ")";
    }
}
