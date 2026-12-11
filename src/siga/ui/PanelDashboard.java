package siga.ui;

import siga.dao.ArchivoCsvHelper;
import siga.dao.CalificacionDAO;
import siga.dao.EstudianteDAO;
import siga.model.Calificacion;
import siga.model.Estudiante;
import siga.util.AlgoritmosAcademicos;
import siga.util.EstilosUI;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Formulario Interno 3 (Módulo Analítico / Reportes):
 * Consultas, Ordenamiento Burbuja, Búsqueda Binaria Recursiva, Matriz 2D por Asignatura
 * y Exportación de Reporte CSV.
 */
public class PanelDashboard extends JPanel {

    private final EstudianteDAO estudianteDAO = new EstudianteDAO();
    private final CalificacionDAO calificacionDAO = new CalificacionDAO();

    private JLabel lblTotalEstudiantes;
    private JLabel lblTotalRegistros;
    private JLabel lblPromedioGeneral;
    private JLabel lblAprobadosRecursivo;
    private JLabel lblSubAprobados;

    private JComboBox<String> cmbCriterioOrden;
    private JTextField txtBuscarId;
    private JLabel lblResultadoBusqueda;

    private JTable tablaOrdenada;
    private DefaultTableModel modeloOrdenado;

    private JTable tablaMatriz;
    private DefaultTableModel modeloMatriz;

    private List<Estudiante> cacheEstudiantes = new ArrayList<>();
    private List<Calificacion> cacheCalificaciones = new ArrayList<>();
    private final Map<Integer, Estudiante> mapaEstudiantes = new HashMap<>();
    private double[][] ultimaMatriz = new double[0][0];

    public PanelDashboard(Runnable irEstudiantes, Runnable irCalificaciones) {
        setLayout(new BorderLayout(14, 14));
        setBackground(EstilosUI.FONDO_APP);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        inicializarComponentes(irEstudiantes, irCalificaciones);
        actualizarMetricas();
    }

    private void inicializarComponentes(Runnable irEstudiantes, Runnable irCalificaciones) {
        // 1. Fila superior de tarjetas KPI (4 indicadores en vivo)
        JPanel gridKpis = new JPanel(new GridLayout(1, 4, 14, 14));
        gridKpis.setOpaque(false);

        lblTotalEstudiantes = new JLabel("0");
        lblTotalRegistros = new JLabel("0");
        lblPromedioGeneral = new JLabel("0.00");
        lblAprobadosRecursivo = new JLabel("0");
        lblSubAprobados = new JLabel("En riesgo / Reprobados: 0");

        gridKpis.add(crearTarjetaKpi("Estudiantes Registrados", lblTotalEstudiantes,
                new JLabel("Archivo data/estudiantes.csv"), EstilosUI.PRIMARIO));
        gridKpis.add(crearTarjetaKpi("Calificaciones Guardadas", lblTotalRegistros,
                new JLabel("Archivo data/calificaciones.csv"), new Color(14, 165, 233)));
        gridKpis.add(crearTarjetaKpi("Promedio General", lblPromedioGeneral,
                new JLabel("Escala académica 0.00 - 10.00"), EstilosUI.EXITO));
        gridKpis.add(crearTarjetaKpi("Aprobados (Recursivo)", lblAprobadosRecursivo,
                lblSubAprobados, EstilosUI.ADVERTENCIA));

        add(gridKpis, BorderLayout.NORTH);

        // 2. Panel central con pestañas del Formulario 3
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(EstilosUI.FUENTE_NEGRITA);
        pestanas.setBackground(Color.WHITE);

        pestanas.addTab("1. Ordenamiento Burbuja y Búsqueda Binaria", crearPestanaOrdenamientoYBusqueda());
        pestanas.addTab("2. Matriz 2D por Asignatura y Reporte CSV", crearPestanaMatrizYReporte());

        add(pestanas, BorderLayout.CENTER);

        // 3. Barra inferior de accesos rápidos
        JPanel barraInferior = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        barraInferior.setOpaque(false);

        JButton btnIrForm1 = EstilosUI.crearBoton("Ir a Estudiantes (Form 1)", EstilosUI.PRIMARIO);
        JButton btnIrForm2 = EstilosUI.crearBoton("Ir a Calificaciones (Form 2)", EstilosUI.EXITO);
        JButton btnRefrescar = EstilosUI.crearBoton("Actualizar Reportes", EstilosUI.NEUTRO);

        btnIrForm1.addActionListener(e -> {
            if (irEstudiantes != null) irEstudiantes.run();
        });
        btnIrForm2.addActionListener(e -> {
            if (irCalificaciones != null) irCalificaciones.run();
        });
        btnRefrescar.addActionListener(e -> actualizarMetricas());

        barraInferior.add(btnIrForm1);
        barraInferior.add(btnIrForm2);
        barraInferior.add(btnRefrescar);

        add(barraInferior, BorderLayout.SOUTH);
    }

    private JPanel crearPestanaOrdenamientoYBusqueda() {
        JPanel panel = EstilosUI.crearTarjeta();
        panel.setLayout(new BorderLayout(10, 10));

        // Controles superiores: Ordenamiento Burbuja (switch) + Búsqueda Binaria Recursiva
        JPanel panelControles = new JPanel(new BorderLayout(10, 8));
        panelControles.setOpaque(false);

        JPanel filaControles = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filaControles.setOpaque(false);

        JLabel lblOrden = EstilosUI.crearEtiquetaCampo("Ordenar (Burbuja + switch):");
        cmbCriterioOrden = new JComboBox<>(new String[]{
                "Promedio: Mayor a Menor",
                "Promedio: Menor a Mayor",
                "Estudiante: A - Z",
                "Asistencia: Mayor a Menor"
        });
        EstilosUI.estilizarCombo(cmbCriterioOrden);
        cmbCriterioOrden.setPreferredSize(new Dimension(210, 32));
        cmbCriterioOrden.addActionListener(e -> aplicarOrdenamientoBurbuja());

        JLabel lblBuscar = EstilosUI.crearEtiquetaCampo("Buscar ID Estudiante:");
        txtBuscarId = new JTextField();
        EstilosUI.estilizarCampoTexto(txtBuscarId);
        txtBuscarId.setMinimumSize(new Dimension(75, 32));
        txtBuscarId.setPreferredSize(new Dimension(85, 32));

        JButton btnBuscarBinaria = EstilosUI.crearBoton("Búsqueda Binaria Recursiva", EstilosUI.PRIMARIO);
        JButton btnLimpiarBusqueda = EstilosUI.crearBoton("Limpiar", EstilosUI.NEUTRO);

        btnBuscarBinaria.addActionListener(e -> ejecutarBusquedaBinariaRecursiva());
        btnLimpiarBusqueda.addActionListener(e -> limpiarBusqueda());

        filaControles.add(lblOrden);
        filaControles.add(cmbCriterioOrden);
        filaControles.add(lblBuscar);
        filaControles.add(txtBuscarId);
        filaControles.add(btnBuscarBinaria);
        filaControles.add(btnLimpiarBusqueda);

        lblResultadoBusqueda = new JLabel(
                "Seleccione un criterio para ordenar con Burbuja o ingrese un ID de estudiante para usar Búsqueda Binaria Recursiva."
        );
        lblResultadoBusqueda.setFont(EstilosUI.FUENTE_NORMAL);
        lblResultadoBusqueda.setForeground(EstilosUI.TEXTO_SECUNDARIO);
        lblResultadoBusqueda.setOpaque(true);
        lblResultadoBusqueda.setBackground(new Color(248, 250, 252));
        lblResultadoBusqueda.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(EstilosUI.BORDE_SUAVE, 1),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));

        panelControles.add(filaControles, BorderLayout.NORTH);
        panelControles.add(lblResultadoBusqueda, BorderLayout.SOUTH);
        panel.add(panelControles, BorderLayout.NORTH);

        // Tabla de resultados ordenados
        modeloOrdenado = new DefaultTableModel(
                new String[]{
                        "Pos.", "ID Est.", "Estudiante", "Carrera", "Asignatura",
                        "Parcial", "Final", "Promedio", "Asist. %", "Estado"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaOrdenada = new JTable(modeloOrdenado);
        tablaOrdenada.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        EstilosUI.estilizarTabla(tablaOrdenada);

        tablaOrdenada.getColumnModel().getColumn(0).setMaxWidth(50);
        tablaOrdenada.getColumnModel().getColumn(1).setMaxWidth(58);
        tablaOrdenada.getColumnModel().getColumn(5).setMaxWidth(65);
        tablaOrdenada.getColumnModel().getColumn(6).setMaxWidth(65);
        tablaOrdenada.getColumnModel().getColumn(7).setMaxWidth(75);
        tablaOrdenada.getColumnModel().getColumn(8).setMaxWidth(72);
        tablaOrdenada.getColumnModel().getColumn(9).setCellRenderer(EstilosUI.crearRenderizadorEstado());

        JScrollPane scroll = new JScrollPane(tablaOrdenada);
        scroll.setBorder(BorderFactory.createLineBorder(EstilosUI.BORDE_SUAVE, 1));
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearPestanaMatrizYReporte() {
        JPanel panel = EstilosUI.crearTarjeta();
        panel.setLayout(new BorderLayout(10, 10));

        JPanel barraSuperior = new JPanel(new BorderLayout(10, 0));
        barraSuperior.setOpaque(false);

        JLabel lblInfoMatriz = new JLabel(
                "Matriz bidimensional double[6][7] (Asignaturas x Indicadores) calculada con bucles for anidados."
        );
        lblInfoMatriz.setFont(EstilosUI.FUENTE_NEGRITA);
        lblInfoMatriz.setForeground(EstilosUI.TEXTO_OSCURO);

        JButton btnExportar = EstilosUI.crearBoton("Exportar Reporte CSV", EstilosUI.EXITO);
        btnExportar.addActionListener(e -> exportarReporteCsv());

        barraSuperior.add(lblInfoMatriz, BorderLayout.WEST);
        barraSuperior.add(btnExportar, BorderLayout.EAST);
        panel.add(barraSuperior, BorderLayout.NORTH);

        modeloMatriz = new DefaultTableModel(
                new String[]{
                        "Asignatura (Fila)", "Registros", "Prom. Parcial", "Prom. Final",
                        "Prom. General", "Aprobados", "En Riesgo", "Reprobados"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaMatriz = new JTable(modeloMatriz);
        tablaMatriz.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        EstilosUI.estilizarTabla(tablaMatriz);

        JScrollPane scroll = new JScrollPane(tablaMatriz);
        scroll.setBorder(BorderFactory.createLineBorder(EstilosUI.BORDE_SUAVE, 1));
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearTarjetaKpi(String titulo, JLabel lblValor, JLabel lblSub, Color acento) {
        JPanel card = EstilosUI.crearTarjeta();
        card.setLayout(new BorderLayout(4, 4));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, acento),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(EstilosUI.BORDE_SUAVE, 1),
                        BorderFactory.createEmptyBorder(10, 14, 10, 14)
                )
        ));

        JLabel lblTit = new JLabel(titulo);
        lblTit.setFont(EstilosUI.FUENTE_NEGRITA);
        lblTit.setForeground(EstilosUI.TEXTO_SECUNDARIO);

        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblValor.setForeground(EstilosUI.TEXTO_OSCURO);

        lblSub.setFont(EstilosUI.FUENTE_PEQUENA);
        lblSub.setForeground(EstilosUI.TEXTO_SECUNDARIO);

        card.add(lblTit, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        card.add(lblSub, BorderLayout.SOUTH);
        return card;
    }

    /**
     * Recarga los archivos CSV, actualiza los KPIs (incluido el conteo recursivo),
     * reordena la tabla con Burbuja y recalcula la matriz 2D por asignatura.
     */
    public final void actualizarMetricas() {
        try {
            cacheEstudiantes = estudianteDAO.listarTodos();
            cacheCalificaciones = calificacionDAO.listarTodas();

            mapaEstudiantes.clear();
            for (Estudiante e : cacheEstudiantes) {
                mapaEstudiantes.put(e.getId(), e);
            }

            lblTotalEstudiantes.setText(String.valueOf(cacheEstudiantes.size()));
            lblTotalRegistros.setText(String.valueOf(cacheCalificaciones.size()));

            if (cacheCalificaciones.isEmpty()) {
                lblPromedioGeneral.setText("0.00");
                lblAprobadosRecursivo.setText("0");
                lblSubAprobados.setText("En riesgo / Reprobados: 0");
            } else {
                double suma = 0.0;
                for (Calificacion c : cacheCalificaciones) {
                    suma += c.getPromedio();
                }
                lblPromedioGeneral.setText(String.format(Locale.US, "%.2f", suma / cacheCalificaciones.size()));

                // Uso explícito de Recursividad para contar aprobados
                Calificacion[] arreglo = cacheCalificaciones.toArray(new Calificacion[0]);
                int aprobados = AlgoritmosAcademicos.contarAprobadosRecursivo(arreglo, 0);
                int noAprobados = arreglo.length - aprobados;

                lblAprobadosRecursivo.setText(String.valueOf(aprobados));
                lblSubAprobados.setText("En riesgo / Reprobados: " + noAprobados);
            }

            aplicarOrdenamientoBurbuja();
            actualizarTablaMatriz();
        } catch (IOException ex) {
            lblTotalEstudiantes.setText("-");
            lblTotalRegistros.setText("-");
        }
    }

    private void aplicarOrdenamientoBurbuja() {
        if (modeloOrdenado == null) {
            return;
        }
        Calificacion[] arreglo = cacheCalificaciones.toArray(new Calificacion[0]);
        int criterio = cmbCriterioOrden.getSelectedIndex();

        // Ordenamiento explícito con Burbuja + switch
        AlgoritmosAcademicos.ordenarCalificacionesBurbuja(arreglo, mapaEstudiantes, criterio);

        modeloOrdenado.setRowCount(0);
        for (int i = 0; i < arreglo.length; i++) {
            Calificacion c = arreglo[i];
            Estudiante est = mapaEstudiantes.get(c.getEstudianteId());
            String nombre = est != null ? est.getNombres() : "Estudiante #" + c.getEstudianteId();
            String carrera = est != null ? est.getCarrera() : "-";

            modeloOrdenado.addRow(new Object[]{
                    i + 1,
                    c.getEstudianteId(),
                    nombre,
                    carrera,
                    c.getAsignatura(),
                    String.format(Locale.US, "%.2f", c.getNotaParcial()),
                    String.format(Locale.US, "%.2f", c.getNotaFinal()),
                    String.format(Locale.US, "%.2f", c.getPromedio()),
                    c.getAsistencia() + "%",
                    c.getEstado()
            });
        }
    }

    private void ejecutarBusquedaBinariaRecursiva() {
        String textoId = txtBuscarId.getText().trim();
        if (textoId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese un número de ID de estudiante para buscar.",
                    "Búsqueda Binaria Recursiva", JOptionPane.WARNING_MESSAGE);
            txtBuscarId.requestFocus();
            return;
        }

        int idBuscado;
        try {
            idBuscado = Integer.parseInt(textoId);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El ID debe ser un número entero válido (ej. 1, 2, 3).",
                    "Búsqueda Binaria Recursiva", JOptionPane.ERROR_MESSAGE);
            txtBuscarId.requestFocus();
            return;
        }

        // Paso 1: Ordenar el arreglo de estudiantes por ID con Selección
        Estudiante[] ordenados = cacheEstudiantes.toArray(new Estudiante[0]);
        AlgoritmosAcademicos.ordenarEstudiantesPorIdSeleccion(ordenados);

        // Paso 2: Ejecutar Búsqueda Binaria Recursiva
        int indice = AlgoritmosAcademicos.busquedaBinariaRecursivaPorId(
                ordenados, idBuscado, 0, ordenados.length - 1
        );

        if (indice == -1) {
            lblResultadoBusqueda.setForeground(EstilosUI.PELIGRO);
            lblResultadoBusqueda.setText(
                    "Búsqueda Binaria Recursiva: No existe ningún estudiante con ID #" + idBuscado + " en data/estudiantes.csv."
            );
            tablaOrdenada.clearSelection();
            return;
        }

        Estudiante encontrado = ordenados[indice];
        int notasCount = 0;
        double sumaProm = 0.0;
        for (Calificacion c : cacheCalificaciones) {
            if (c.getEstudianteId() == encontrado.getId()) {
                notasCount++;
                sumaProm += c.getPromedio();
            }
        }
        String resumenNotas = notasCount == 0
                ? "Sin calificaciones registradas aún."
                : notasCount + " calificación(es) | Promedio: " + String.format(Locale.US, "%.2f", sumaProm / notasCount);

        lblResultadoBusqueda.setForeground(EstilosUI.EXITO);
        lblResultadoBusqueda.setText(
                "Encontrado (posición " + indice + " del arreglo ordenado): [" + encontrado.getId() + "] "
                        + encontrado.getCedula() + " - " + encontrado.getNombres()
                        + " (" + encontrado.getCarrera() + ", Sem. " + encontrado.getSemestre() + ") | " + resumenNotas
        );

        // Resaltar la primera fila del estudiante encontrado en la tabla ordenada
        tablaOrdenada.clearSelection();
        for (int r = 0; r < modeloOrdenado.getRowCount(); r++) {
            int filaEstId = Integer.parseInt(modeloOrdenado.getValueAt(r, 1).toString());
            if (filaEstId == encontrado.getId()) {
                tablaOrdenada.setRowSelectionInterval(r, r);
                tablaOrdenada.scrollRectToVisible(tablaOrdenada.getCellRect(r, 0, true));
                break;
            }
        }
    }

    private void limpiarBusqueda() {
        txtBuscarId.setText("");
        tablaOrdenada.clearSelection();
        lblResultadoBusqueda.setForeground(EstilosUI.TEXTO_SECUNDARIO);
        lblResultadoBusqueda.setText(
                "Seleccione un criterio para ordenar con Burbuja o ingrese un ID de estudiante para usar Búsqueda Binaria Recursiva."
        );
    }

    private void actualizarTablaMatriz() {
        if (modeloMatriz == null) {
            return;
        }
        String[] asignaturas = AlgoritmosAcademicos.ASIGNATURAS_OFICIALES;
        ultimaMatriz = AlgoritmosAcademicos.construirMatrizResumenPorAsignatura(asignaturas, cacheCalificaciones);

        modeloMatriz.setRowCount(0);
        // Recorrido con bucles for anidados para volcar la matriz double[][] en la tabla
        for (int i = 0; i < ultimaMatriz.length; i++) {
            Object[] fila = new Object[ultimaMatriz[i].length + 1];
            fila[0] = asignaturas[i];
            for (int j = 0; j < ultimaMatriz[i].length; j++) {
                if (j == 0 || j >= 4) {
                    fila[j + 1] = (int) ultimaMatriz[i][j];
                } else {
                    fila[j + 1] = String.format(Locale.US, "%.2f", ultimaMatriz[i][j]);
                }
            }
            modeloMatriz.addRow(fila);
        }
    }

    private void exportarReporteCsv() {
        String encabezado = "asignatura,total_registros,promedio_parcial,promedio_final,promedio_general,aprobados,en_riesgo,reprobados";
        String[] asignaturas = AlgoritmosAcademicos.ASIGNATURAS_OFICIALES;
        List<String[]> filas = new ArrayList<>();

        for (int i = 0; i < ultimaMatriz.length; i++) {
            filas.add(new String[]{
                    asignaturas[i],
                    String.valueOf((int) ultimaMatriz[i][0]),
                    String.format(Locale.US, "%.2f", ultimaMatriz[i][1]),
                    String.format(Locale.US, "%.2f", ultimaMatriz[i][2]),
                    String.format(Locale.US, "%.2f", ultimaMatriz[i][3]),
                    String.valueOf((int) ultimaMatriz[i][4]),
                    String.valueOf((int) ultimaMatriz[i][5]),
                    String.valueOf((int) ultimaMatriz[i][6])
            });
        }

        try {
            ArchivoCsvHelper.escribirFilas("reporte_academico.csv", encabezado, filas);
            JOptionPane.showMessageDialog(
                    this,
                    "Reporte exportado correctamente en:\ndata/reporte_academico.csv",
                    "Exportación Exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo exportar data/reporte_academico.csv:\n" + ex.getMessage(),
                    "Error de Exportación",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
