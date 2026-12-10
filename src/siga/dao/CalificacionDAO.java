package siga.dao;

import siga.model.Calificacion;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Acceso a datos para la entidad transaccional Calificación (data/calificaciones.csv).
 * Mantiene integridad referencial con Estudiante mediante estudiante_id.
 */
public class CalificacionDAO {

    private static final String ARCHIVO = "calificaciones.csv";
    private static final String ENCABEZADO =
            "id,estudiante_id,asignatura,nota_parcial,nota_final,promedio,asistencia,horas_estudio,fecha,estado";

    public List<Calificacion> listarTodas() throws IOException {
        List<String[]> filas = ArchivoCsvHelper.leerFilas(ARCHIVO, ENCABEZADO);
        List<Calificacion> lista = new ArrayList<>();
        for (String[] col : filas) {
            if (col.length < 10) {
                continue;
            }
            Calificacion cal = new Calificacion();
            cal.setId(Integer.parseInt(col[0]));
            cal.setEstudianteId(Integer.parseInt(col[1]));
            cal.setAsignatura(col[2]);
            cal.setNotaParcial(Double.parseDouble(col[3]));
            cal.setNotaFinal(Double.parseDouble(col[4]));
            cal.setPromedio(Double.parseDouble(col[5]));
            cal.setAsistencia(Integer.parseInt(col[6]));
            cal.setHorasEstudio(Integer.parseInt(col[7]));
            cal.setFecha(col[8]);
            cal.setEstado(col[9]);
            lista.add(cal);
        }
        return lista;
    }

    public int contarPorEstudiante(int estudianteId) throws IOException {
        int total = 0;
        for (Calificacion cal : listarTodas()) {
            if (cal.getEstudianteId() == estudianteId) {
                total++;
            }
        }
        return total;
    }

    public Calificacion guardar(Calificacion nueva) throws IOException {
        nueva.recalcularReglasDeNegocio();
        List<Calificacion> lista = listarTodas();
        int maxId = 0;
        for (Calificacion cal : lista) {
            if (cal.getId() > maxId) {
                maxId = cal.getId();
            }
        }
        nueva.setId(maxId + 1);
        lista.add(nueva);
        persistir(lista);
        return nueva;
    }

    public boolean actualizar(Calificacion editada) throws IOException {
        editada.recalcularReglasDeNegocio();
        List<Calificacion> lista = listarTodas();
        boolean encontrado = false;
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId() == editada.getId()) {
                lista.set(i, editada);
                encontrado = true;
                break;
            }
        }
        if (encontrado) {
            persistir(lista);
        }
        return encontrado;
    }

    public boolean eliminar(int id) throws IOException {
        List<Calificacion> lista = listarTodas();
        boolean eliminado = lista.removeIf(c -> c.getId() == id);
        if (eliminado) {
            persistir(lista);
        }
        return eliminado;
    }

    private void persistir(List<Calificacion> lista) throws IOException {
        List<String[]> filas = new ArrayList<>();
        for (Calificacion c : lista) {
            filas.add(new String[]{
                    String.valueOf(c.getId()),
                    String.valueOf(c.getEstudianteId()),
                    c.getAsignatura(),
                    String.format(Locale.US, "%.2f", c.getNotaParcial()),
                    String.format(Locale.US, "%.2f", c.getNotaFinal()),
                    String.format(Locale.US, "%.2f", c.getPromedio()),
                    String.valueOf(c.getAsistencia()),
                    String.valueOf(c.getHorasEstudio()),
                    c.getFecha(),
                    c.getEstado()
            });
        }
        ArchivoCsvHelper.escribirFilas(ARCHIVO, ENCABEZADO, filas);
    }
}
