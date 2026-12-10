package siga.ui;

import siga.dao.CalificacionDAO;
import siga.dao.EstudianteDAO;
import siga.model.Calificacion;
import siga.model.Estudiante;
import siga.util.EstilosUI;
import siga.util.Validador;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Formulario Interno 2 (Entidad Transaccional / Eventos): Calificaciones y Asistencia.
 * Consume dinámicamente los estudiantes registrados en el Formulario 1 mediante JComboBox (FK),
 * aplica reglas de negocio académicas y actualiza data/calificaciones.csv en tiempo real.
 */
public class PanelCalificaciones extends JPanel {

    private final EstudianteDAO estudianteDAO = new EstudianteDAO();
    private final CalificacionDAO calificacionDAO = new CalificacionDAO();
    private final Runnable onDatosActualizados;

    private JComboBox<Estudiante> cmbEstudiante;
    private JComboBox<String> cmbAsignatura;
    private JTextField txtNotaParcial;
    private JTextField txtNotaFinal;
    private JTextField txtAsistencia;
    private JTextField txtHorasEstudio;
    private JTextField txtFecha;
    private JTextField txtBuscar;

    private JButton btnRegistrar;
    private JButton btnActualizar;
    private JButton btnEliminar;
    private JButton btnLimpiar;

    private JTable tablaCalificaciones;
    private DefaultTableModel modeloTabla;
    private JLabel lblResumen;

    private final Map<Integer, Estudiante> mapaEstudiantes = new HashMap<>();
    private List<Calificacion> cacheCalificaciones = new ArrayList<>();
    private int idSeleccionado = -1;
    private boolean actualizandoControles = false;

    public PanelCalificaciones(Runnable onDatosActualizados) {
        this.onDatosActualizados = onDatosActualizados;
        setLayout(new BorderLayout(14, 14));
        setBackground(EstilosUI.FONDO_APP);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        inicializarComponentes();
        recargarDatos();
    }

    private void inicializarComponentes() {
        // Tarjeta superior: Formulario transaccional
        JPanel cardFormulario = EstilosUI.crearTarjeta();
        cardFormulario.setLayout(new BorderLayout(10, 12));

        JLabel lblTitulo = new JLabel("Registro de Calificaciones y Asistencia (Entidad Transaccional)");
        lblTitulo.setFont(EstilosUI.FUENTE_SUBTITULO);
        lblTitulo.setForeground(EstilosUI.TEXTO_OSCURO);

        JLabel lblArchivo = new JLabel("Archivo conectado: data/calificaciones.csv (FK -> estudiantes.csv)");
        lblArchivo.setFont(EstilosUI.FUENTE_PEQUENA);
        lblArchivo.setForeground(EstilosUI.TEXTO_SECUNDARIO);

        JPanel headerForm = new JPanel(new BorderLayout());
        headerForm.setOpaque(false);
        headerForm.add(lblTitulo, BorderLayout.WEST);
        headerForm.add(lblArchivo, BorderLayout.EAST);
        cardFormulario.add(headerForm, BorderLayout.NORTH);

        cmbEstudiante = new JComboBox<>();
        EstilosUI.estilizarCombo(cmbEstudiante);
        cmbEstudiante.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value == null) {
                    setText("-- Seleccione un estudiante --");
                    if (!isSelected) {
                        setForeground(EstilosUI.TEXTO_SECUNDARIO);
                    }
                }
                return this;
            }
        });
        cmbEstudiante.addActionListener(e -> {
            if (!actualizandoControles) {
                alSeleccionarEstudianteDesdeCombo();
            }
        });

        cmbAsignatura = new JComboBox<>(new String[]{
                "Programación Estructurada",
                "Base de Datos",
                "Matemáticas Discretas",
                "Estructura de Datos",
                "Minería de Datos",
                "Ingeniería de Software"
        });
        EstilosUI.estilizarCombo(cmbAsignatura);
        cmbAsignatura.addActionListener(e -> {
            if (!actualizandoControles) {
                alCambiarAsignaturaDesdeCombo();
            }
        });

        txtNotaParcial = new JTextField();
        EstilosUI.estilizarCampoTexto(txtNotaParcial);

        txtNotaFinal = new JTextField();
        EstilosUI.estilizarCampoTexto(txtNotaFinal);

        txtAsistencia = new JTextField();
        EstilosUI.estilizarCampoTexto(txtAsistencia);

        txtHorasEstudio = new JTextField();
        EstilosUI.estilizarCampoTexto(txtHorasEstudio);

        txtFecha = new JTextField(LocalDate.now().toString());
        EstilosUI.estilizarCampoTexto(txtFecha);

        JPanel contenedorCampos = new JPanel();
        contenedorCampos.setLayout(new BoxLayout(contenedorCampos, BoxLayout.Y_AXIS));
        contenedorCampos.setOpaque(false);

        // Fila 1: Estudiante (FK) y Asignatura con espacio amplio
        JPanel filaCombos = new JPanel(new GridBagLayout());
        filaCombos.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 12);

        gbc.gridx = 0;
        gbc.weightx = 0.62;
        filaCombos.add(EstilosUI.crearGrupoCampo("Estudiante (FK) *:", cmbEstudiante), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.38;
        gbc.insets = new Insets(0, 0, 0, 0);
        filaCombos.add(EstilosUI.crearGrupoCampo("Asignatura *:", cmbAsignatura), gbc);

        // Fila 2: 5 campos numéricos y fecha con ancho uniforme
        JPanel filaNumeros = new JPanel(new GridLayout(1, 5, 12, 0));
        filaNumeros.setOpaque(false);
        filaNumeros.add(EstilosUI.crearGrupoCampo("Nota Parcial (0-10) *:", txtNotaParcial));
        filaNumeros.add(EstilosUI.crearGrupoCampo("Nota Final (0-10) *:", txtNotaFinal));
        filaNumeros.add(EstilosUI.crearGrupoCampo("Asistencia % (0-100) *:", txtAsistencia));
        filaNumeros.add(EstilosUI.crearGrupoCampo("Horas Estudio/Sem (0-80) *:", txtHorasEstudio));
        filaNumeros.add(EstilosUI.crearGrupoCampo("Fecha (AAAA-MM-DD) *:", txtFecha));

        // Fila 3: Regla de negocio visible completa sin recortes
        JLabel lblRegla = new JLabel(
                "Regla de negocio: Aprobado (Promedio >= 7.0 y Asistencia >= 70%)  •  "
                        + "En Riesgo (5.50 - 6.99 y Asistencia >= 70%)  •  Reprobado (< 5.50 o Asistencia < 70%)"
        );
        lblRegla.setFont(EstilosUI.FUENTE_PEQUENA);
        lblRegla.setForeground(EstilosUI.TEXTO_SECUNDARIO);

        JPanel filaRegla = new JPanel(new BorderLayout());
        filaRegla.setOpaque(false);
        filaRegla.add(lblRegla, BorderLayout.WEST);

        contenedorCampos.add(filaCombos);
        contenedorCampos.add(Box.createVerticalStrut(10));
        contenedorCampos.add(filaNumeros);
        contenedorCampos.add(Box.createVerticalStrut(8));
        contenedorCampos.add(filaRegla);

        cardFormulario.add(contenedorCampos, BorderLayout.CENTER);

        // Botones de acción
        JPanel barraBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        barraBotones.setOpaque(false);

        btnRegistrar = EstilosUI.crearBoton("Registrar Transacción", EstilosUI.PRIMARIO);
        btnActualizar = EstilosUI.crearBoton("Actualizar Seleccionada", EstilosUI.EXITO);
        btnEliminar = EstilosUI.crearBoton("Eliminar Seleccionada", EstilosUI.PELIGRO);
        btnLimpiar = EstilosUI.crearBoton("Limpiar / Nuevo", EstilosUI.NEUTRO);

        btnActualizar.setEnabled(false);
        btnEliminar.setEnabled(false);

        btnRegistrar.addActionListener(e -> registrarCalificacion());
        btnActualizar.addActionListener(e -> actualizarCalificacion());
        btnEliminar.addActionListener(e -> eliminarSeleccionada());
        btnLimpiar.addActionListener(e -> limpiarCampos());

        barraBotones.add(btnRegistrar);
        barraBotones.add(btnActualizar);
        barraBotones.add(btnEliminar);
        barraBotones.add(btnLimpiar);
        cardFormulario.add(barraBotones, BorderLayout.SOUTH);

        add(cardFormulario, BorderLayout.NORTH);

        // Tarjeta inferior: Grilla de transacciones en tiempo real
        JPanel cardTabla = EstilosUI.crearTarjeta();
        cardTabla.setLayout(new BorderLayout(10, 10));

        JPanel barraBusqueda = new JPanel(new BorderLayout(10, 0));
        barraBusqueda.setOpaque(false);

        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        izq.setOpaque(false);
        JLabel lblBuscar = EstilosUI.crearEtiquetaCampo("Filtrar historial:");
        txtBuscar = new JTextField(24);
        EstilosUI.estilizarCampoTexto(txtBuscar);
        txtBuscar.setPreferredSize(new Dimension(260, 30));
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filtrarTabla(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filtrarTabla(); }
            @Override
            public void changedUpdate(DocumentEvent e) { filtrarTabla(); }
        });
        izq.add(lblBuscar);
        izq.add(txtBuscar);

        lblResumen = new JLabel("Registros: 0");
        lblResumen.setFont(EstilosUI.FUENTE_NEGRITA);
        lblResumen.setForeground(EstilosUI.TEXTO_SECUNDARIO);

        barraBusqueda.add(izq, BorderLayout.WEST);
        barraBusqueda.add(lblResumen, BorderLayout.EAST);
        cardTabla.add(barraBusqueda, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(
                new String[]{
                        "ID", "ID Est.", "Estudiante (FK)", "Asignatura",
                        "Parcial", "Final", "Promedio", "Asist. %", "Horas Est.", "Fecha", "Estado"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaCalificaciones = new JTable(modeloTabla);
        tablaCalificaciones.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        EstilosUI.estilizarTabla(tablaCalificaciones);

        tablaCalificaciones.getColumnModel().getColumn(0).setMaxWidth(45);
        tablaCalificaciones.getColumnModel().getColumn(1).setMaxWidth(55);
        tablaCalificaciones.getColumnModel().getColumn(4).setMaxWidth(65);
        tablaCalificaciones.getColumnModel().getColumn(5).setMaxWidth(65);
        tablaCalificaciones.getColumnModel().getColumn(6).setMaxWidth(75);
        tablaCalificaciones.getColumnModel().getColumn(7).setMaxWidth(70);
        tablaCalificaciones.getColumnModel().getColumn(8).setMaxWidth(75);
        tablaCalificaciones.getColumnModel().getColumn(9).setMaxWidth(95);
        tablaCalificaciones.getColumnModel().getColumn(10).setCellRenderer(EstilosUI.crearRenderizadorEstado());

        tablaCalificaciones.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !actualizandoControles) {
                cargarSeleccionEnFormulario();
            }
        });

        JScrollPane scroll = new JScrollPane(tablaCalificaciones);
        scroll.setBorder(BorderFactory.createLineBorder(EstilosUI.BORDE_SUAVE, 1));
        cardTabla.add(scroll, BorderLayout.CENTER);

        add(cardTabla, BorderLayout.CENTER);
    }

    /**
     * Recarga el ComboBox de estudiantes (FK) y la grilla transaccional desde los CSV.
     * Se invoca automáticamente al entrar a la vista o al cambiar estudiantes en el Form 1.
     */
    public final void recargarDatos() {
        Integer idPreseleccionado = null;
        Object sel = cmbEstudiante.getSelectedItem();
        if (sel instanceof Estudiante) {
            idPreseleccionado = ((Estudiante) sel).getId();
        }

        actualizandoControles = true;
        try {
            List<Estudiante> estudiantes = estudianteDAO.listarTodos();
            mapaEstudiantes.clear();
            DefaultComboBoxModel<Estudiante> modeloCombo = new DefaultComboBoxModel<>();
            modeloCombo.addElement(null); // Opción inicial sin estudiante seleccionado
            for (Estudiante est : estudiantes) {
                mapaEstudiantes.put(est.getId(), est);
                modeloCombo.addElement(est);
            }
            cmbEstudiante.setModel(modeloCombo);
            cmbEstudiante.setSelectedIndex(0);

            if (idPreseleccionado != null) {
                for (int i = 1; i < modeloCombo.getSize(); i++) {
                    Estudiante item = modeloCombo.getElementAt(i);
                    if (item != null && item.getId() == idPreseleccionado) {
                        cmbEstudiante.setSelectedIndex(i);
                        break;
                    }
                }
            }

            cacheCalificaciones = calificacionDAO.listarTodas();
            filtrarTabla();
        } catch (IOException ex) {
            mostrarError("Error al cargar datos desde archivos CSV:\n" + ex.getMessage());
        } finally {
            actualizandoControles = false;
        }
    }

    private void filtrarTabla() {
        String filtro = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        modeloTabla.setRowCount(0);
        int visibles = 0;

        for (Calificacion c : cacheCalificaciones) {
            Estudiante est = mapaEstudiantes.get(c.getEstudianteId());
            String nombreEst = est != null
                    ? est.getCedula() + " - " + est.getNombres()
                    : "Estudiante #" + c.getEstudianteId() + " (No encontrado)";

            boolean coincide = filtro.isEmpty()
                    || nombreEst.toLowerCase().contains(filtro)
                    || c.getAsignatura().toLowerCase().contains(filtro)
                    || c.getEstado().toLowerCase().contains(filtro);

            if (coincide) {
                modeloTabla.addRow(new Object[]{
                        c.getId(),
                        c.getEstudianteId(),
                        nombreEst,
                        c.getAsignatura(),
                        String.format(Locale.US, "%.2f", c.getNotaParcial()),
                        String.format(Locale.US, "%.2f", c.getNotaFinal()),
                        String.format(Locale.US, "%.2f", c.getPromedio()),
                        c.getAsistencia() + "%",
                        c.getHorasEstudio() + " h",
                        c.getFecha(),
                        c.getEstado()
                });
                visibles++;
            }
        }
        lblResumen.setText("Mostrando " + visibles + " de " + cacheCalificaciones.size() + " transacciones");
    }

    private void alSeleccionarEstudianteDesdeCombo() {
        Object seleccion = cmbEstudiante.getSelectedItem();
        if (!(seleccion instanceof Estudiante)) {
            limpiarCamposDeEntrada();
            return;
        }
        Estudiante est = (Estudiante) seleccion;
        String asignaturaActual = String.valueOf(cmbAsignatura.getSelectedItem());

        Calificacion coincidenciaExacta = null;
        Calificacion ultimoRegistro = null;
        for (Calificacion c : cacheCalificaciones) {
            if (c.getEstudianteId() == est.getId()) {
                ultimoRegistro = c;
                if (c.getAsignatura().equals(asignaturaActual)) {
                    coincidenciaExacta = c;
                }
            }
        }

        Calificacion encontrada = coincidenciaExacta != null ? coincidenciaExacta : ultimoRegistro;
        if (encontrada != null) {
            aplicarRegistroAFormulario(encontrada, true);
        } else {
            limpiarCamposDeEntrada();
        }
    }

    private void alCambiarAsignaturaDesdeCombo() {
        Object seleccion = cmbEstudiante.getSelectedItem();
        if (!(seleccion instanceof Estudiante)) {
            return;
        }
        Estudiante est = (Estudiante) seleccion;
        String asignatura = String.valueOf(cmbAsignatura.getSelectedItem());

        Calificacion encontrada = null;
        for (Calificacion c : cacheCalificaciones) {
            if (c.getEstudianteId() == est.getId() && c.getAsignatura().equals(asignatura)) {
                encontrada = c;
            }
        }
        if (encontrada != null) {
            aplicarRegistroAFormulario(encontrada, true);
        } else {
            limpiarCamposDeEntrada();
        }
    }

    private void cargarSeleccionEnFormulario() {
        int fila = tablaCalificaciones.getSelectedRow();
        if (fila < 0) {
            return;
        }
        int id = Integer.parseInt(modeloTabla.getValueAt(fila, 0).toString());
        for (Calificacion c : cacheCalificaciones) {
            if (c.getId() == id) {
                aplicarRegistroAFormulario(c, false);
                break;
            }
        }
    }

    private void aplicarRegistroAFormulario(Calificacion c, boolean seleccionarFilaTabla) {
        actualizandoControles = true;
        try {
            idSeleccionado = c.getId();
            for (int i = 0; i < cmbEstudiante.getItemCount(); i++) {
                Estudiante item = cmbEstudiante.getItemAt(i);
                if (item != null && item.getId() == c.getEstudianteId()) {
                    cmbEstudiante.setSelectedIndex(i);
                    break;
                }
            }
            cmbAsignatura.setSelectedItem(c.getAsignatura());
            txtNotaParcial.setText(String.format(Locale.US, "%.2f", c.getNotaParcial()));
            txtNotaFinal.setText(String.format(Locale.US, "%.2f", c.getNotaFinal()));
            txtAsistencia.setText(String.valueOf(c.getAsistencia()));
            txtHorasEstudio.setText(String.valueOf(c.getHorasEstudio()));
            txtFecha.setText(c.getFecha());

            if (seleccionarFilaTabla) {
                tablaCalificaciones.clearSelection();
                for (int r = 0; r < modeloTabla.getRowCount(); r++) {
                    int filaId = Integer.parseInt(modeloTabla.getValueAt(r, 0).toString());
                    if (filaId == c.getId()) {
                        tablaCalificaciones.setRowSelectionInterval(r, r);
                        break;
                    }
                }
            }

            btnRegistrar.setEnabled(false);
            btnActualizar.setEnabled(true);
            btnEliminar.setEnabled(true);
        } finally {
            actualizandoControles = false;
        }
    }

    private Calificacion construirYValidar(int idActual) {
        Object seleccion = cmbEstudiante.getSelectedItem();
        if (!(seleccion instanceof Estudiante)) {
            mostrarError("Debe seleccionar un estudiante registrado en el Formulario 1.\n"
                    + "Si la lista está vacía, cree primero un estudiante en Gestión de Estudiantes.");
            return null;
        }
        Estudiante estudiante = (Estudiante) seleccion;

        double notaParcial;
        double notaFinal;
        int asistencia;
        int horasEstudio;

        try {
            notaParcial = Validador.parsearDecimal(txtNotaParcial.getText());
        } catch (NumberFormatException ex) {
            mostrarError("La Nota Parcial debe ser un número válido (ej. 8.5).");
            txtNotaParcial.requestFocus();
            return null;
        }
        if (!Validador.estaEnRangoDecimal(notaParcial, 0.0, 10.0)) {
            mostrarError("La Nota Parcial debe estar en el rango de 0.00 a 10.00.");
            txtNotaParcial.requestFocus();
            return null;
        }

        try {
            notaFinal = Validador.parsearDecimal(txtNotaFinal.getText());
        } catch (NumberFormatException ex) {
            mostrarError("La Nota Final debe ser un número válido (ej. 9.0).");
            txtNotaFinal.requestFocus();
            return null;
        }
        if (!Validador.estaEnRangoDecimal(notaFinal, 0.0, 10.0)) {
            mostrarError("La Nota Final debe estar en el rango de 0.00 a 10.00.");
            txtNotaFinal.requestFocus();
            return null;
        }

        try {
            asistencia = Integer.parseInt(txtAsistencia.getText().trim());
        } catch (NumberFormatException ex) {
            mostrarError("El porcentaje de asistencia debe ser un número entero válido (0 a 100).");
            txtAsistencia.requestFocus();
            return null;
        }
        if (!Validador.estaEnRangoEntero(asistencia, 0, 100)) {
            mostrarError("La asistencia debe estar entre 0% y 100%.");
            txtAsistencia.requestFocus();
            return null;
        }

        try {
            horasEstudio = Integer.parseInt(txtHorasEstudio.getText().trim());
        } catch (NumberFormatException ex) {
            mostrarError("Las horas de estudio deben ser un número entero válido (0 a 80).");
            txtHorasEstudio.requestFocus();
            return null;
        }
        if (!Validador.estaEnRangoEntero(horasEstudio, 0, 80)) {
            mostrarError("Las horas de estudio semanales deben estar entre 0 y 80.");
            txtHorasEstudio.requestFocus();
            return null;
        }

        String fecha = txtFecha.getText().trim();
        try {
            LocalDate.parse(fecha);
        } catch (DateTimeParseException ex) {
            mostrarError("La fecha debe tener el formato AAAA-MM-DD (ej. 2026-12-09).");
            txtFecha.requestFocus();
            return null;
        }

        try {
            // Verificación adicional de integridad referencial en disco
            if (estudianteDAO.buscarPorId(estudiante.getId()) == null) {
                mostrarError("El estudiante seleccionado ya no existe en data/estudiantes.csv.");
                recargarDatos();
                return null;
            }
        } catch (IOException ex) {
            mostrarError("Error al validar el estudiante en data/estudiantes.csv:\n" + ex.getMessage());
            return null;
        }

        return new Calificacion(
                idActual,
                estudiante.getId(),
                String.valueOf(cmbAsignatura.getSelectedItem()),
                notaParcial,
                notaFinal,
                asistencia,
                horasEstudio,
                fecha
        );
    }

    private void registrarCalificacion() {
        Calificacion nueva = construirYValidar(0);
        if (nueva == null) {
            return;
        }
        try {
            Calificacion guardada = calificacionDAO.guardar(nueva);
            Estudiante estudiante = (Estudiante) cmbEstudiante.getSelectedItem();
            recargarDatos();
            limpiarCampos();
            if (onDatosActualizados != null) {
                onDatosActualizados.run();
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Transacción #" + guardada.getId() + " registrada para "
                            + (estudiante != null ? estudiante.getNombres() : "Estudiante")
                            + "\nPromedio: " + String.format(Locale.US, "%.2f", guardada.getPromedio())
                            + " | Estado calculado: " + guardada.getEstado(),
                    "Calificación Guardada en CSV",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException ex) {
            mostrarError("No se pudo guardar en data/calificaciones.csv:\n" + ex.getMessage());
        }
    }

    private void actualizarCalificacion() {
        if (idSeleccionado <= 0) {
            mostrarError("Seleccione primero una fila de la tabla para editar.");
            return;
        }
        Calificacion editada = construirYValidar(idSeleccionado);
        if (editada == null) {
            return;
        }
        try {
            if (calificacionDAO.actualizar(editada)) {
                recargarDatos();
                limpiarCampos();
                if (onDatosActualizados != null) {
                    onDatosActualizados.run();
                }
                JOptionPane.showMessageDialog(
                        this,
                        "Transacción #" + editada.getId() + " actualizada correctamente."
                                + "\nNuevo promedio: " + String.format(Locale.US, "%.2f", editada.getPromedio())
                                + " | Estado: " + editada.getEstado(),
                        "Actualización Exitosa",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                mostrarError("No se encontró la transacción a actualizar.");
            }
        } catch (IOException ex) {
            mostrarError("Error al actualizar data/calificaciones.csv:\n" + ex.getMessage());
        }
    }

    private void eliminarSeleccionada() {
        int fila = tablaCalificaciones.getSelectedRow();
        if (fila < 0) {
            return;
        }
        int id = Integer.parseInt(modeloTabla.getValueAt(fila, 0).toString());
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "¿Desea eliminar la transacción #" + id + "?",
                "Confirmar Eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (calificacionDAO.eliminar(id)) {
                recargarDatos();
                limpiarCampos();
                if (onDatosActualizados != null) {
                    onDatosActualizados.run();
                }
                JOptionPane.showMessageDialog(
                        this,
                        "Transacción #" + id + " eliminada correctamente.",
                        "Eliminación Exitosa",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        } catch (IOException ex) {
            mostrarError("Error al eliminar en data/calificaciones.csv:\n" + ex.getMessage());
        }
    }

    private void limpiarCamposDeEntrada() {
        actualizandoControles = true;
        try {
            idSeleccionado = -1;
            txtNotaParcial.setText("");
            txtNotaFinal.setText("");
            txtAsistencia.setText("");
            txtHorasEstudio.setText("");
            txtFecha.setText(LocalDate.now().toString());
            tablaCalificaciones.clearSelection();
            btnRegistrar.setEnabled(true);
            btnActualizar.setEnabled(false);
            btnEliminar.setEnabled(false);
        } finally {
            actualizandoControles = false;
        }
    }

    private void limpiarCampos() {
        actualizandoControles = true;
        try {
            if (cmbEstudiante.getItemCount() > 0) {
                cmbEstudiante.setSelectedIndex(0);
            }
            if (cmbAsignatura.getItemCount() > 0) {
                cmbAsignatura.setSelectedIndex(0);
            }
        } finally {
            actualizandoControles = false;
        }
        limpiarCamposDeEntrada();
        cmbEstudiante.requestFocus();
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Validación de Reglas de Negocio", JOptionPane.ERROR_MESSAGE);
    }
}
