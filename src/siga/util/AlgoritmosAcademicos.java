package siga.util;

import siga.model.Calificacion;
import siga.model.Estudiante;

import java.util.List;
import java.util.Map;

/**
 * Algoritmos de Programación Estructurada utilizados en el Formulario Interno 3:
 * - Estructuras de control (switch, if-else, for anidados)
 * - Ordenamiento explícito (Burbuja y Selección) sobre arreglos unidimensionales
 * - Búsqueda Binaria Recursiva y Conteo Recursivo (caso base y paso recursivo)
 * - Matriz bidimensional (double[][]) con recorridos anidados
 */
public final class AlgoritmosAcademicos {

    public static final int ORDEN_PROMEDIO_DESC = 0;
    public static final int ORDEN_PROMEDIO_ASC = 1;
    public static final int ORDEN_NOMBRE_AZ = 2;
    public static final int ORDEN_ASISTENCIA_DESC = 3;

    public static final String[] ASIGNATURAS_OFICIALES = {
            "Programación Estructurada",
            "Programación Orientada a Objetos",
            "Matemáticas Discretas",
            "Estructura de Datos",
            "Sistemas Operativos",
            "Ingeniería de Software"
    };

    private AlgoritmosAcademicos() {
    }

    /**
     * Ordena un arreglo de calificaciones mediante el algoritmo Burbuja (Bubble Sort),
     * seleccionando el criterio con una estructura switch.
     */
    public static void ordenarCalificacionesBurbuja(Calificacion[] arreglo,
                                                    Map<Integer, Estudiante> mapaEstudiantes,
                                                    int criterio) {
        if (arreglo == null || arreglo.length < 2) {
            return;
        }
        int n = arreglo.length;
        for (int i = 0; i < n - 1; i++) {
            boolean huboIntercambio = false;
            for (int j = 0; j < n - 1 - i; j++) {
                if (debeIntercambiar(arreglo[j], arreglo[j + 1], mapaEstudiantes, criterio)) {
                    Calificacion temporal = arreglo[j];
                    arreglo[j] = arreglo[j + 1];
                    arreglo[j + 1] = temporal;
                    huboIntercambio = true;
                }
            }
            if (!huboIntercambio) {
                break;
            }
        }
    }

    private static boolean debeIntercambiar(Calificacion actual, Calificacion siguiente,
                                            Map<Integer, Estudiante> mapaEstudiantes,
                                            int criterio) {
        switch (criterio) {
            case ORDEN_PROMEDIO_DESC:
                return actual.getPromedio() < siguiente.getPromedio();
            case ORDEN_PROMEDIO_ASC:
                return actual.getPromedio() > siguiente.getPromedio();
            case ORDEN_NOMBRE_AZ:
                String nomActual = obtenerNombre(actual.getEstudianteId(), mapaEstudiantes);
                String nomSig = obtenerNombre(siguiente.getEstudianteId(), mapaEstudiantes);
                return nomActual.compareToIgnoreCase(nomSig) > 0;
            case ORDEN_ASISTENCIA_DESC:
                return actual.getAsistencia() < siguiente.getAsistencia();
            default:
                return actual.getId() > siguiente.getId();
        }
    }

    private static String obtenerNombre(int estudianteId, Map<Integer, Estudiante> mapa) {
        Estudiante est = mapa.get(estudianteId);
        return est != null ? est.getNombres() : "";
    }

    /**
     * Ordena un arreglo de estudiantes por su ID de menor a mayor usando
     * el algoritmo de Ordenamiento por Selección (requisito previo para búsqueda binaria).
     */
    public static void ordenarEstudiantesPorIdSeleccion(Estudiante[] arreglo) {
        if (arreglo == null || arreglo.length < 2) {
            return;
        }
        int n = arreglo.length;
        for (int i = 0; i < n - 1; i++) {
            int indiceMin = i;
            for (int j = i + 1; j < n; j++) {
                if (arreglo[j].getId() < arreglo[indiceMin].getId()) {
                    indiceMin = j;
                }
            }
            if (indiceMin != i) {
                Estudiante temporal = arreglo[i];
                arreglo[i] = arreglo[indiceMin];
                arreglo[indiceMin] = temporal;
            }
        }
    }

    /**
     * Búsqueda Binaria Recursiva sobre un arreglo de estudiantes ordenado por ID.
     * Evidencia explícitamente el caso base y el paso recursivo.
     *
     * @return índice encontrado en el arreglo, o -1 si no existe.
     */
    public static int busquedaBinariaRecursivaPorId(Estudiante[] ordenados, int idBuscado, int inicio, int fin) {
        // CASO BASE 1: rango vacío (no se encontró el elemento)
        if (ordenados == null || inicio > fin) {
            return -1;
        }

        int medio = inicio + (fin - inicio) / 2;
        int idMedio = ordenados[medio].getId();

        // CASO BASE 2: el elemento del centro coincide con el ID buscado
        if (idMedio == idBuscado) {
            return medio;
        }

        // PASO RECURSIVO: reducir la búsqueda a la mitad izquierda o derecha
        if (idBuscado < idMedio) {
            return busquedaBinariaRecursivaPorId(ordenados, idBuscado, inicio, medio - 1);
        } else {
            return busquedaBinariaRecursivaPorId(ordenados, idBuscado, medio + 1, fin);
        }
    }

    /**
     * Cuenta recursivamente cuántas calificaciones tienen estado "Aprobado".
     * Evidencia explícitamente el caso base y el paso recursivo.
     */
    public static int contarAprobadosRecursivo(Calificacion[] arreglo, int indice) {
        // CASO BASE: se llegó al final del arreglo
        if (arreglo == null || indice >= arreglo.length) {
            return 0;
        }

        // PASO RECURSIVO: sumar 1 si el registro actual está aprobado y continuar con el siguiente
        int sumaActual = "Aprobado".equalsIgnoreCase(arreglo[indice].getEstado()) ? 1 : 0;
        return sumaActual + contarAprobadosRecursivo(arreglo, indice + 1);
    }

    /**
     * Construye una matriz bidimensional double[filas][7] con el resumen estadístico
     * por asignatura utilizando bucles for anidados.
     *
     * Columnas de la matriz:
     *   [0] Total registros
     *   [1] Promedio Nota Parcial
     *   [2] Promedio Nota Final
     *   [3] Promedio General
     *   [4] Cantidad Aprobados
     *   [5] Cantidad En Riesgo
     *   [6] Cantidad Reprobados
     */
    public static double[][] construirMatrizResumenPorAsignatura(String[] asignaturas,
                                                                 List<Calificacion> calificaciones) {
        int filas = asignaturas.length;
        int columnas = 7;
        double[][] matriz = new double[filas][columnas];

        // Inicialización explícita de la matriz con bucles for anidados
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                matriz[i][j] = 0.0;
            }
        }

        // Acumulación de datos por fila (asignatura) usando bucles anidados
        for (int i = 0; i < filas; i++) {
            String asignatura = asignaturas[i];
            for (int k = 0; k < calificaciones.size(); k++) {
                Calificacion c = calificaciones.get(k);
                if (asignatura.equalsIgnoreCase(c.getAsignatura())) {
                    matriz[i][0] += 1;
                    matriz[i][1] += c.getNotaParcial();
                    matriz[i][2] += c.getNotaFinal();
                    matriz[i][3] += c.getPromedio();

                    if ("Aprobado".equalsIgnoreCase(c.getEstado())) {
                        matriz[i][4] += 1;
                    } else if ("En Riesgo".equalsIgnoreCase(c.getEstado())) {
                        matriz[i][5] += 1;
                    } else {
                        matriz[i][6] += 1;
                    }
                }
            }

            // Convertir sumas acumuladas en promedios si la asignatura tiene registros
            if (matriz[i][0] > 0) {
                matriz[i][1] = matriz[i][1] / matriz[i][0];
                matriz[i][2] = matriz[i][2] / matriz[i][0];
                matriz[i][3] = matriz[i][3] / matriz[i][0];
            }
        }

        return matriz;
    }
}
