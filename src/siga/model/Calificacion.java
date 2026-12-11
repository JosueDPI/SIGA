package siga.model;

/**
 * Entidad Transaccional (Formulario Interno 2): Calificación y Asistencia.
 * Se vincula con Estudiante mediante su identificador estudianteId.
 */
public class Calificacion {

    private int id;
    private int estudianteId; // Identificador del estudiante registrado en estudiantes.csv
    private String asignatura;
    private double notaParcial;
    private double notaFinal;
    private double promedio;
    private int asistencia;
    private String fecha;
    private String estado;

    public Calificacion() {
    }

    public Calificacion(int id, int estudianteId, String asignatura, double notaParcial,
                        double notaFinal, int asistencia, String fecha) {
        this.id = id;
        this.estudianteId = estudianteId;
        this.asignatura = asignatura;
        this.notaParcial = notaParcial;
        this.notaFinal = notaFinal;
        this.asistencia = asistencia;
        this.fecha = fecha;
        recalcularReglasDeNegocio();
    }

    /**
     * Calcula el promedio ponderado simple y asigna el estado académico
     * según las reglas de negocio del sistema.
     */
    public void recalcularReglasDeNegocio() {
        this.promedio = Math.round(((notaParcial + notaFinal) / 2.0) * 100.0) / 100.0;
        if (asistencia < 70 || promedio < 5.5) {
            this.estado = "Reprobado";
        } else if (promedio < 7.0) {
            this.estado = "En Riesgo";
        } else {
            this.estado = "Aprobado";
        }
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getEstudianteId() {
        return estudianteId;
    }

    public void setEstudianteId(int estudianteId) {
        this.estudianteId = estudianteId;
    }

    public String getAsignatura() {
        return asignatura;
    }

    public void setAsignatura(String asignatura) {
        this.asignatura = asignatura;
    }

    public double getNotaParcial() {
        return notaParcial;
    }

    public void setNotaParcial(double notaParcial) {
        this.notaParcial = notaParcial;
    }

    public double getNotaFinal() {
        return notaFinal;
    }

    public void setNotaFinal(double notaFinal) {
        this.notaFinal = notaFinal;
    }

    public double getPromedio() {
        return promedio;
    }

    public void setPromedio(double promedio) {
        this.promedio = promedio;
    }

    public int getAsistencia() {
        return asistencia;
    }

    public void setAsistencia(int asistencia) {
        this.asistencia = asistencia;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
