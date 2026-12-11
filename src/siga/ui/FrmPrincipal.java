package siga.ui;

import siga.dao.ArchivoCsvHelper;
import siga.util.EstilosUI;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Menú Principal y Arquitectura de Navegación de SIGA.
 * Integra una barra lateral (sidebar) con indicador visual de sección activa,
 * encabezado superior con el módulo actual y pie de identificación del grupo.
 */
public class FrmPrincipal extends JFrame {

    private static final String VISTA_ESTUDIANTES = "ESTUDIANTES";
    private static final String VISTA_CALIFICACIONES = "CALIFICACIONES";
    private static final String VISTA_DASHBOARD = "DASHBOARD";

    private CardLayout cardLayout;
    private JPanel panelContenido;

    private PanelEstudiantes panelEstudiantes;
    private PanelCalificaciones panelCalificaciones;
    private PanelDashboard panelDashboard;

    private JLabel lblTituloModulo;
    private JLabel lblSubtituloModulo;

    private final Map<String, JButton> botonesMenu = new LinkedHashMap<>();
    private String vistaActiva = VISTA_ESTUDIANTES;

    public FrmPrincipal() {
        setTitle("SIGA - Sistema Integral de Gestión Académica");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 680));
        setSize(1220, 740);
        setLocationRelativeTo(null);

        inicializarInterfaz();
        navegarA(VISTA_ESTUDIANTES);
    }

    private void inicializarInterfaz() {
        setLayout(new BorderLayout());

        // 1. Barra lateral (Sidebar)
        JPanel sidebar = construirSidebar();
        add(sidebar, BorderLayout.WEST);

        // 2. Contenedor derecho (Header + CardLayout de formularios internos)
        JPanel contenedorDerecho = new JPanel(new BorderLayout());
        contenedorDerecho.setBackground(EstilosUI.FONDO_APP);

        JPanel header = construirHeader();
        contenedorDerecho.add(header, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        panelContenido = new JPanel(cardLayout);
        panelContenido.setBackground(EstilosUI.FONDO_APP);

        Runnable alActualizarDatos = () -> {
            if (panelCalificaciones != null) {
                panelCalificaciones.recargarDatos();
            }
            if (panelDashboard != null) {
                panelDashboard.actualizarMetricas();
            }
        };

        panelEstudiantes = new PanelEstudiantes(alActualizarDatos);
        panelCalificaciones = new PanelCalificaciones(() -> {
            if (panelDashboard != null) {
                panelDashboard.actualizarMetricas();
            }
        });
        panelDashboard = new PanelDashboard(
                () -> navegarA(VISTA_ESTUDIANTES),
                () -> navegarA(VISTA_CALIFICACIONES)
        );

        panelContenido.add(panelEstudiantes, VISTA_ESTUDIANTES);
        panelContenido.add(panelCalificaciones, VISTA_CALIFICACIONES);
        panelContenido.add(panelDashboard, VISTA_DASHBOARD);

        contenedorDerecho.add(panelContenido, BorderLayout.CENTER);
        add(contenedorDerecho, BorderLayout.CENTER);
    }

    private JPanel construirSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(265, 0));
        sidebar.setBackground(EstilosUI.SIDEBAR_BG);
        sidebar.setBorder(BorderFactory.createEmptyBorder(18, 14, 16, 14));

        // Marca del sistema
        JPanel panelMarca = new JPanel();
        panelMarca.setLayout(new BoxLayout(panelMarca, BoxLayout.Y_AXIS));
        panelMarca.setOpaque(false);
        panelMarca.setBorder(BorderFactory.createEmptyBorder(4, 6, 18, 6));

        JLabel lblLogo = new JLabel("SIGA");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblLogo.setForeground(Color.WHITE);

        JLabel lblDesc = new JLabel("<html>Sistema Integral de<br>Gestión Académica</html>");
        lblDesc.setFont(EstilosUI.FUENTE_PEQUENA);
        lblDesc.setForeground(EstilosUI.SIDEBAR_SUBTEXTO);

        JLabel lblAsig = new JLabel("Programación Estructurada (C3)");
        lblAsig.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblAsig.setForeground(new Color(96, 165, 250));
        lblAsig.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        panelMarca.add(lblLogo);
        panelMarca.add(Box.createVerticalStrut(2));
        panelMarca.add(lblDesc);
        panelMarca.add(lblAsig);
        sidebar.add(panelMarca, BorderLayout.NORTH);

        // Opciones de navegación
        JPanel panelOpciones = new JPanel();
        panelOpciones.setLayout(new BoxLayout(panelOpciones, BoxLayout.Y_AXIS));
        panelOpciones.setOpaque(false);

        JLabel lblSeccion = new JLabel("MÓDULOS DEL SISTEMA");
        lblSeccion.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblSeccion.setForeground(EstilosUI.SIDEBAR_SUBTEXTO);
        lblSeccion.setBorder(BorderFactory.createEmptyBorder(4, 8, 10, 8));
        lblSeccion.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelOpciones.add(lblSeccion);

        agregarBotonMenu(panelOpciones, VISTA_ESTUDIANTES, "Gestión / Catálogos", "Formulario 1: Estudiantes");
        panelOpciones.add(Box.createVerticalStrut(8));
        agregarBotonMenu(panelOpciones, VISTA_CALIFICACIONES, "Transaccional / Operativo", "Formulario 2: Calificaciones");
        panelOpciones.add(Box.createVerticalStrut(8));
        agregarBotonMenu(panelOpciones, VISTA_DASHBOARD, "Analítico / Reportes", "Formulario 3: Consultas y Matriz");

        sidebar.add(panelOpciones, BorderLayout.CENTER);

        // Pie de sidebar: Botón de archivos CSV + Identificación de integrantes
        JPanel panelPie = new JPanel();
        panelPie.setLayout(new BoxLayout(panelPie, BoxLayout.Y_AXIS));
        panelPie.setOpaque(false);

        JButton btnAbrirData = EstilosUI.crearBotonPersonalizado(
                "Abrir carpeta data/ (CSV)", EstilosUI.SIDEBAR_HOVER, 6
        );
        btnAbrirData.setFont(EstilosUI.FUENTE_PEQUENA);
        btnAbrirData.setForeground(EstilosUI.SIDEBAR_TEXTO);
        btnAbrirData.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btnAbrirData.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnAbrirData.addActionListener(e -> abrirCarpetaData());

        panelPie.add(btnAbrirData);
        panelPie.add(Box.createVerticalStrut(12));

        JPanel cardIntegrantes = new JPanel();
        cardIntegrantes.setLayout(new BoxLayout(cardIntegrantes, BoxLayout.Y_AXIS));
        cardIntegrantes.setBackground(new Color(30, 41, 59));
        cardIntegrantes.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(51, 65, 85), 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        cardIntegrantes.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        cardIntegrantes.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblEquipo = new JLabel("EQUIPO DE DESARROLLO");
        lblEquipo.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblEquipo.setForeground(new Color(96, 165, 250));

        JLabel lblNombres = new JLabel("<html>• Jossue Moya<br>• Jeremy Abad<br>• Carlos Pozo</html>");
        lblNombres.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblNombres.setForeground(EstilosUI.SIDEBAR_TEXTO);
        lblNombres.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));

        cardIntegrantes.add(lblEquipo);
        cardIntegrantes.add(lblNombres);

        panelPie.add(cardIntegrantes);
        sidebar.add(panelPie, BorderLayout.SOUTH);

        return sidebar;
    }

    private void agregarBotonMenu(JPanel contenedor, String claveVista, String titulo, String subtitulo) {
        JButton boton = EstilosUI.crearBotonPersonalizado(
                "<html><div style='color:#ffffff;'><b>" + titulo
                        + "</b></div><div style='font-size:10px;color:#e2e8f0;'>"
                        + subtitulo + "</div></html>",
                EstilosUI.SIDEBAR_BG,
                6
        );
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setFont(EstilosUI.FUENTE_NORMAL);
        boton.setForeground(Color.WHITE);
        boton.setBorderPainted(true);
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        boton.setPreferredSize(new Dimension(235, 56));
        boton.setAlignmentX(Component.LEFT_ALIGNMENT);

        boton.addActionListener(e -> navegarA(claveVista));
        boton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!claveVista.equals(vistaActiva)) {
                    boton.setBackground(EstilosUI.SIDEBAR_HOVER);
                    boton.repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!claveVista.equals(vistaActiva)) {
                    boton.setBackground(EstilosUI.SIDEBAR_BG);
                    boton.repaint();
                }
            }
        });

        botonesMenu.put(claveVista, boton);
        contenedor.add(boton);
    }

    private JPanel construirHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, EstilosUI.BORDE_SUAVE),
                BorderFactory.createEmptyBorder(14, 22, 14, 22)
        ));

        JPanel titulos = new JPanel();
        titulos.setLayout(new BoxLayout(titulos, BoxLayout.Y_AXIS));
        titulos.setOpaque(false);

        lblTituloModulo = new JLabel("Módulo de Gestión / Catálogos");
        lblTituloModulo.setFont(EstilosUI.FUENTE_TITULO);
        lblTituloModulo.setForeground(EstilosUI.TEXTO_OSCURO);

        lblSubtituloModulo = new JLabel("Formulario Interno 1 — CRUD completo de Estudiantes en CSV");
        lblSubtituloModulo.setFont(EstilosUI.FUENTE_NORMAL);
        lblSubtituloModulo.setForeground(EstilosUI.TEXTO_SECUNDARIO);

        titulos.add(lblTituloModulo);
        titulos.add(Box.createVerticalStrut(2));
        titulos.add(lblSubtituloModulo);

        JLabel lblSistemaBadge = new JLabel("SIGA • Almacenamiento en Archivos CSV");
        lblSistemaBadge.setFont(EstilosUI.FUENTE_NEGRITA);
        lblSistemaBadge.setForeground(EstilosUI.PRIMARIO);
        lblSistemaBadge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(191, 219, 254), 1),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        lblSistemaBadge.setOpaque(true);
        lblSistemaBadge.setBackground(new Color(239, 246, 255));

        header.add(titulos, BorderLayout.WEST);
        header.add(lblSistemaBadge, BorderLayout.EAST);
        return header;
    }

    private void navegarA(String claveVista) {
        vistaActiva = claveVista;
        cardLayout.show(panelContenido, claveVista);

        if (VISTA_ESTUDIANTES.equals(claveVista)) {
            lblTituloModulo.setText("Módulo de Gestión / Catálogos — Estudiantes");
            lblSubtituloModulo.setText("Formulario Interno 1: Registro, consulta, edición y eliminación en data/estudiantes.csv");
            panelEstudiantes.cargarTabla();
        } else if (VISTA_CALIFICACIONES.equals(claveVista)) {
            lblTituloModulo.setText("Módulo Transaccional / Operativo — Calificaciones y Asistencia");
            lblSubtituloModulo.setText("Formulario Interno 2: Selección de estudiante registrado y control en data/calificaciones.csv");
            panelCalificaciones.recargarDatos();
        } else if (VISTA_DASHBOARD.equals(claveVista)) {
            lblTituloModulo.setText("Módulo Analítico / Reportes — Consultas y Estadísticas");
            lblSubtituloModulo.setText("Formulario Interno 3: Ordenamiento Burbuja, Búsqueda Binaria Recursiva, Matriz 2D y Exportación CSV");
            panelDashboard.actualizarMetricas();
        }

        // Actualizar indicador visual de botón activo en el sidebar
        for (Map.Entry<String, JButton> entry : botonesMenu.entrySet()) {
            boolean activo = entry.getKey().equals(claveVista);
            JButton btn = entry.getValue();
            btn.setBackground(activo ? EstilosUI.SIDEBAR_ACTIVO : EstilosUI.SIDEBAR_BG);
            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, activo ? 4 : 0, 0, 0, new Color(147, 197, 253)),
                    BorderFactory.createEmptyBorder(8, activo ? 10 : 14, 8, 12)
            ));
            btn.repaint();
        }
    }

    private void abrirCarpetaData() {
        File carpeta = new File(ArchivoCsvHelper.CARPETA_DATA);
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(carpeta);
            } else {
                JOptionPane.showMessageDialog(this, "Ruta de archivos CSV:\n" + carpeta.getAbsolutePath());
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Ruta de archivos CSV:\n" + carpeta.getAbsolutePath());
        }
    }
}
