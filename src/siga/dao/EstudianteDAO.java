package siga.dao;

import siga.model.Estudiante;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos para la entidad maestra Estudiante (data/estudiantes.csv).
 * Implementa CRUD completo y búsquedas por ID o cédula.
 */
public class EstudianteDAO {

    private static final String ARCHIVO = "estudiantes.csv";
    private static final String ENCABEZADO = "id,cedula,nombres,correo,edad,carrera,semestre,beca";

    public List<Estudiante> listarTodos() throws IOException {
        List<String[]> filas = ArchivoCsvHelper.leerFilas(ARCHIVO, ENCABEZADO);
        List<Estudiante> lista = new ArrayList<>();
        for (String[] col : filas) {
            if (col.length < 8) {
                continue;
            }
            Estudiante est = new Estudiante(
                    Integer.parseInt(col[0]),
                    col[1],
                    col[2],
                    col[3],
                    Integer.parseInt(col[4]),
                    col[5],
                    Integer.parseInt(col[6]),
                    col[7]
            );
            lista.add(est);
        }
        return lista;
    }

    public Estudiante buscarPorId(int id) throws IOException {
        for (Estudiante est : listarTodos()) {
            if (est.getId() == id) {
                return est;
            }
        }
        return null;
    }

    public boolean existeCedula(String cedula, int idExcluir) throws IOException {
        for (Estudiante est : listarTodos()) {
            if (est.getCedula().equals(cedula) && est.getId() != idExcluir) {
                return true;
            }
        }
        return false;
    }

    public Estudiante guardar(Estudiante nuevo) throws IOException {
        List<Estudiante> lista = listarTodos();
        int maxId = 0;
        for (Estudiante est : lista) {
            if (est.getId() > maxId) {
                maxId = est.getId();
            }
        }
        nuevo.setId(maxId + 1);
        lista.add(nuevo);
        persistir(lista);
        return nuevo;
    }

    public boolean actualizar(Estudiante editado) throws IOException {
        List<Estudiante> lista = listarTodos();
        boolean encontrado = false;
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId() == editado.getId()) {
                lista.set(i, editado);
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
        List<Estudiante> lista = listarTodos();
        boolean eliminado = lista.removeIf(e -> e.getId() == id);
        if (eliminado) {
            persistir(lista);
        }
        return eliminado;
    }

    private void persistir(List<Estudiante> lista) throws IOException {
        List<String[]> filas = new ArrayList<>();
        for (Estudiante est : lista) {
            filas.add(new String[]{
                    String.valueOf(est.getId()),
                    est.getCedula(),
                    est.getNombres(),
                    est.getCorreo(),
                    String.valueOf(est.getEdad()),
                    est.getCarrera(),
                    String.valueOf(est.getSemestre()),
                    est.getBeca()
            });
        }
        ArchivoCsvHelper.escribirFilas(ARCHIVO, ENCABEZADO, filas);
    }
}
