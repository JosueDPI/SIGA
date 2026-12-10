package siga.ui;

import siga.dao.CalificacionDAO;
import siga.dao.EstudianteDAO;
import siga.model.Estudiante;
import siga.util.EstilosUI;
import siga.util.Validador;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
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
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Formulario Interno 1 (Entidad Maestra / Catálogo): Gestión de Estudiantes.
 * Implementa operaciones CRUD completas sobre data/estudiantes.csv con
 * validaciones de entrada e integridad referencial al eliminar.
 */
public class PanelEstudiantes extends JPanel {

    private final EstudianteDAO estudianteDAO = new EstudianteDAO();
    private final CalificacionDAO calificacionDAO = new CalificacionDAO();
    private final Runnable onDatosActualizados;

    private JTextField txtId;
    private JTextField txtCedula;
    private JTextField txtNombres;
    private JTextField txtCorreo;
    private JTextField txtEdad;
    private JComboBox<String> cmbCarrera;
    private JComboBox<Integer> cmbSemestre;
    private JComboBox<String> cmbBeca;
    private JTextField txtBuscar;

    private JButton btnGuardar;
    private JButton btnActualizar;
    private JButton btnEliminar;
    private JButton btnLimpiar;

    private JTable tablaEstudiantes;
    private DefaultTableModel modeloTabla;
    private JLabel lblTotal;

    private List<Estudiante> listaCache = new ArrayList<>();
    private int idSeleccionado = -1;

    public PanelEstudiantes(Runnable onDatosActualizados) {
        this.onDatosActualizados = onDatosActualizados;
        setLayout(new BorderLayout(14, 14));
        setBackground(EstilosUI.FONDO_APP);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        inicializarComponentes();
        cargarTabla();
    }

    private void inicializarComponentes() {
        // Panel de formulario superior (tarjeta)
        JPanel cardFormulario = EstilosUI.crearTarjeta();
        cardFormulario.setLayout(new BorderLayout(10, 12));

        JLabel lblTituloForm = new JLabel("Registro y Edición de Estudiante (Entidad Maestra)");
        lblTituloForm.setFont(EstilosUI.FUENTE_SUBTITULO);
        lblTituloForm.setForeground(EstilosUI.TEXTO_OSCURO);

        JLabel lblArchivo = new JLabel("Archivo conectado: data/estudiantes.csv");
        lblArchivo.setFont(EstilosUI.FUENTE_PEQUENA);
        lblArchivo.setForeground(EstilosUI.TEXTO_SECUNDARIO);

        JPanel headerForm = new JPanel(new BorderLayout());
        headerForm.setOpaque(false);
        headerForm.add(lblTituloForm, BorderLayout.WEST);
        headerForm.add(lblArchivo, BorderLayout.EAST);
        cardFormulario.add(headerForm, BorderLayout.NORTH);

        JPanel gridCampos = new JPanel(new GridLayout(2, 4, 14, 10));
        gridCampos.setOpaque(false);

        txtId = new JTextField("(Auto)");
        txtId.setEditable(false);
        txtId.setBackground(new java.awt.Color(248, 250, 252));
        EstilosUI.estilizarCampoTexto(txtId);

        txtCedula = new JTextField();
        EstilosUI.estilizarCampoTexto(txtCedula);

        txtNombres = new JTextField();
        EstilosUI.estilizarCampoTexto(txtNombres);

        txtCorreo = new JTextField();
        EstilosUI.estilizarCampoTexto(txtCorreo);

        txtEdad = new JTextField();
        EstilosUI.estilizarCampoTexto(txtEdad);

        cmbCarrera = new JComboBox<>(new String[]{
                "Software", "Sistemas", "Ciencia de Datos", "Tecnologías de la Información", "Redes"
        });
        EstilosUI.estilizarCombo(cmbCarrera);

        cmbSemestre = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10});
        EstilosUI.estilizarCombo(cmbSemestre);

        cmbBeca = new JComboBox<>(new String[]{"Ninguna", "Parcial", "Completa"});
        EstilosUI.estilizarCombo(cmbBeca);

        gridCampos.add(EstilosUI.crearGrupoCampo("ID:", txtId));
        gridCampos.add(EstilosUI.crearGrupoCampo("Cédula (10 dígitos) *:", txtCedula));
        gridCampos.add(EstilosUI.crearGrupoCampo("Nombres y Apellidos *:", txtNombres));
        gridCampos.add(EstilosUI.crearGrupoCampo("Correo Electrónico *:", txtCorreo));
        gridCampos.add(EstilosUI.crearGrupoCampo("Edad (15-99) *:", txtEdad));
        gridCampos.add(EstilosUI.crearGrupoCampo("Carrera *:", cmbCarrera));
        gridCampos.add(EstilosUI.crearGrupoCampo("Semestre *:", cmbSemestre));
        gridCampos.add(EstilosUI.crearGrupoCampo("Tipo de Beca:", cmbBeca));

        cardFormulario.add(gridCampos, BorderLayout.CENTER);

        // Barra de botones CRUD
        JPanel barraBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        barraBotones.setOpaque(false);

        btnGuardar = EstilosUI.crearBoton("Guardar Nuevo", EstilosUI.PRIMARIO);
        btnActualizar = EstilosUI.crearBoton("Actualizar Seleccionado", EstilosUI.EXITO);
        btnEliminar = EstilosUI.crearBoton("Eliminar", EstilosUI.PELIGRO);
        btnLimpiar = EstilosUI.crearBoton("Limpiar / Nuevo", EstilosUI.NEUTRO);

        btnActualizar.setEnabled(false);
        btnEliminar.setEnabled(false);

        btnGuardar.addActionListener(e -> guardarEstudiante());
        btnActualizar.addActionListener(e -> actualizarEstudiante());
        btnEliminar.addActionListener(e -> eliminarEstudiante());
        btnLimpiar.addActionListener(e -> limpiarFormulario());

        barraBotones.add(btnGuardar);
        barraBotones.add(btnActualizar);
        barraBotones.add(btnEliminar);
        barraBotones.add(btnLimpiar);
        cardFormulario.add(barraBotones, BorderLayout.SOUTH);

        add(cardFormulario, BorderLayout.NORTH);

        // Panel inferior: tabla + buscador
        JPanel cardTabla = EstilosUI.crearTarjeta();
        cardTabla.setLayout(new BorderLayout(10, 10));

        JPanel barraBusqueda = new JPanel(new BorderLayout(10, 0));
        barraBusqueda.setOpaque(false);

        JPanel izqBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        izqBusqueda.setOpaque(false);
        JLabel lblBuscar = EstilosUI.crearEtiquetaCampo("Buscar estudiante:");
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
        izqBusqueda.add(lblBuscar);
        izqBusqueda.add(txtBuscar);

        lblTotal = new JLabel("Total: 0 estudiantes");
        lblTotal.setFont(EstilosUI.FUENTE_NEGRITA);
        lblTotal.setForeground(EstilosUI.TEXTO_SECUNDARIO);

        barraBusqueda.add(izqBusqueda, BorderLayout.WEST);
        barraBusqueda.add(lblTotal, BorderLayout.EAST);
        cardTabla.add(barraBusqueda, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(
                new String[]{"ID", "Cédula", "Nombres", "Correo", "Edad", "Carrera", "Sem.", "Beca"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaEstudiantes = new JTable(modeloTabla);
        tablaEstudiantes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        EstilosUI.estilizarTabla(tablaEstudiantes);
        tablaEstudiantes.getColumnModel().getColumn(0).setMaxWidth(55);
        tablaEstudiantes.getColumnModel().getColumn(4).setMaxWidth(60);
        tablaEstudiantes.getColumnModel().getColumn(6).setMaxWidth(60);

        tablaEstudiantes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarSeleccionEnFormulario();
            }
        });

        JScrollPane scroll = new JScrollPane(tablaEstudiantes);
        scroll.setBorder(BorderFactory.createLineBorder(EstilosUI.BORDE_SUAVE, 1));
        cardTabla.add(scroll, BorderLayout.CENTER);

        add(cardTabla, BorderLayout.CENTER);
    }

    public final void cargarTabla() {
        try {
            listaCache = estudianteDAO.listarTodos();
            filtrarTabla();
        } catch (IOException ex) {
            mostrarError("No se pudo leer el archivo data/estudiantes.csv:\n" + ex.getMessage());
        }
    }

    private void filtrarTabla() {
        String filtro = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        modeloTabla.setRowCount(0);
        int visibles = 0;
        for (Estudiante est : listaCache) {
            boolean coincide = filtro.isEmpty()
                    || est.getCedula().toLowerCase().contains(filtro)
                    || est.getNombres().toLowerCase().contains(filtro)
                    || est.getCarrera().toLowerCase().contains(filtro)
                    || est.getCorreo().toLowerCase().contains(filtro);
            if (coincide) {
                modeloTabla.addRow(new Object[]{
                        est.getId(),
                        est.getCedula(),
                        est.getNombres(),
                        est.getCorreo(),
                        est.getEdad(),
                        est.getCarrera(),
                        est.getSemestre(),
                        est.getBeca()
                });
                visibles++;
            }
        }
        lblTotal.setText("Mostrando " + visibles + " de " + listaCache.size() + " estudiantes");
    }

    private void cargarSeleccionEnFormulario() {
        int fila = tablaEstudiantes.getSelectedRow();
        if (fila < 0) {
            return;
        }
        int id = Integer.parseInt(modeloTabla.getValueAt(fila, 0).toString());
        for (Estudiante est : listaCache) {
            if (est.getId() == id) {
                idSeleccionado = est.getId();
                txtId.setText(String.valueOf(est.getId()));
                txtCedula.setText(est.getCedula());
                txtNombres.setText(est.getNombres());
                txtCorreo.setText(est.getCorreo());
                txtEdad.setText(String.valueOf(est.getEdad()));
                cmbCarrera.setSelectedItem(est.getCarrera());
                cmbSemestre.setSelectedItem(est.getSemestre());
                cmbBeca.setSelectedItem(est.getBeca());

                btnGuardar.setEnabled(false);
                btnActualizar.setEnabled(true);
                btnEliminar.setEnabled(true);
                break;
            }
        }
    }

    private Estudiante construirYValidar(int idActual) {
        String cedula = txtCedula.getText().trim();
        String nombres = txtNombres.getText().trim();
        String correo = txtCorreo.getText().trim();
        String edadTexto = txtEdad.getText().trim();

        if (Validador.esTextoVacio(cedula) || Validador.esTextoVacio(nombres)
                || Validador.esTextoVacio(correo) || Validador.esTextoVacio(edadTexto)) {
            mostrarError("Todos los campos marcados con (*) son obligatorios.");
            return null;
        }
        if (!Validador.esCedulaValida(cedula)) {
            mostrarError("La cédula debe contener exactamente 10 dígitos numéricos.");
            txtCedula.requestFocus();
            return null;
        }
        if (nombres.length() < 4) {
            mostrarError("Ingrese nombres y apellidos completos (mínimo 4 caracteres).");
            txtNombres.requestFocus();
            return null;
        }
        if (!Validador.esCorreoValido(correo)) {
            mostrarError("El correo electrónico no tiene un formato válido (ej. usuario@dominio.com).");
            txtCorreo.requestFocus();
            return null;
        }

        int edad;
        try {
            edad = Integer.parseInt(edadTexto);
        } catch (NumberFormatException ex) {
            mostrarError("La edad debe ser un número entero válido.");
            txtEdad.requestFocus();
            return null;
        }
        if (!Validador.estaEnRangoEntero(edad, 15, 99)) {
            mostrarError("La edad debe estar entre 15 y 99 años.");
            txtEdad.requestFocus();
            return null;
        }

        try {
            if (estudianteDAO.existeCedula(cedula, idActual)) {
                mostrarError("Ya existe otro estudiante registrado con la cédula " + cedula + ".");
                txtCedula.requestFocus();
                return null;
            }
        } catch (IOException ex) {
            mostrarError("Error al validar cédula en CSV: " + ex.getMessage());
            return null;
        }

        return new Estudiante(
                idActual,
                cedula,
                nombres,
                correo,
                edad,
                String.valueOf(cmbCarrera.getSelectedItem()),
                (Integer) cmbSemestre.getSelectedItem(),
                String.valueOf(cmbBeca.getSelectedItem())
        );
    }

    private void guardarEstudiante() {
        Estudiante nuevo = construirYValidar(-1);
        if (nuevo == null) {
            return;
        }
        try {
            Estudiante guardado = estudianteDAO.guardar(nuevo);
            cargarTabla();
            limpiarFormulario();
            notificarCambio();
            JOptionPane.showMessageDialog(
                    this,
                    "Estudiante guardado correctamente con ID #" + guardado.getId()
                            + "\nYa está disponible en el Formulario 2 (Calificaciones).",
                    "Registro Exitoso",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException ex) {
            mostrarError("Error al guardar en data/estudiantes.csv:\n" + ex.getMessage());
        }
    }

    private void actualizarEstudiante() {
        if (idSeleccionado <= 0) {
            mostrarError("Seleccione primero un estudiante de la tabla.");
            return;
        }
        Estudiante editado = construirYValidar(idSeleccionado);
        if (editado == null) {
            return;
        }
        try {
            if (estudianteDAO.actualizar(editado)) {
                cargarTabla();
                limpiarFormulario();
                notificarCambio();
                JOptionPane.showMessageDialog(
                        this,
                        "Datos del estudiante #" + editado.getId() + " actualizados correctamente.",
                        "Actualización Exitosa",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                mostrarError("No se encontró el registro a actualizar.");
            }
        } catch (IOException ex) {
            mostrarError("Error al actualizar el archivo CSV:\n" + ex.getMessage());
        }
    }

    private void eliminarEstudiante() {
        if (idSeleccionado <= 0) {
            mostrarError("Seleccione primero un estudiante de la tabla.");
            return;
        }
        try {
            int asociadas = calificacionDAO.contarPorEstudiante(idSeleccionado);
            if (asociadas > 0) {
                mostrarError("Integridad Referencial:\nNo se puede eliminar al estudiante #" + idSeleccionado
                        + " porque tiene " + asociadas + " calificación(es) registrada(s) en data/calificaciones.csv.\n"
                        + "Elimine primero sus registros transaccionales en el Formulario 2.");
                return;
            }
        } catch (IOException ex) {
            mostrarError("No se pudo verificar integridad referencial:\n" + ex.getMessage());
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de eliminar al estudiante #" + idSeleccionado + " (" + txtNombres.getText().trim() + ")?",
                "Confirmar Eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (estudianteDAO.eliminar(idSeleccionado)) {
                cargarTabla();
                limpiarFormulario();
                notificarCambio();
                JOptionPane.showMessageDialog(
                        this,
                        "Estudiante eliminado correctamente del archivo CSV.",
                        "Eliminación Exitosa",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        } catch (IOException ex) {
            mostrarError("Error al eliminar en data/estudiantes.csv:\n" + ex.getMessage());
        }
    }

    private void limpiarFormulario() {
        idSeleccionado = -1;
        txtId.setText("(Auto)");
        txtCedula.setText("");
        txtNombres.setText("");
        txtCorreo.setText("");
        txtEdad.setText("");
        cmbCarrera.setSelectedIndex(0);
        cmbSemestre.setSelectedIndex(0);
        cmbBeca.setSelectedIndex(0);
        tablaEstudiantes.clearSelection();

        btnGuardar.setEnabled(true);
        btnActualizar.setEnabled(false);
        btnEliminar.setEnabled(false);
        txtCedula.requestFocus();
    }

    private void notificarCambio() {
        if (onDatosActualizados != null) {
            onDatosActualizados.run();
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Validación de Datos", JOptionPane.ERROR_MESSAGE);
    }
}
