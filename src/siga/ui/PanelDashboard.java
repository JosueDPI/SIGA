package siga.ui;

import siga.dao.CalificacionDAO;
import siga.dao.EstudianteDAO;
import siga.model.Calificacion;
import siga.model.Estudiante;
import siga.util.EstilosUI;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

/**
 * Módulo Analítico (Dashboard - Vista Preliminar para Fase Final).
 * Lee métricas en tiempo real desde los CSV y muestra la arquitectura de
 * minería de datos preparada para la entrega final.
 */
public class PanelDashboard extends JPanel {

    private final EstudianteDAO estudianteDAO = new EstudianteDAO();
    private final CalificacionDAO calificacionDAO = new CalificacionDAO();

    private JLabel lblTotalEstudiantes;
    private JLabel lblTotalRegistros;
    private JLabel lblPromedioGeneral;
    private JLabel lblEnRiesgo;

    public PanelDashboard(Runnable irEstudiantes, Runnable irCalificaciones) {
        setLayout(new BorderLayout(16, 16));
        setBackground(EstilosUI.FONDO_APP);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        inicializarComponentes(irEstudiantes, irCalificaciones);
        actualizarMetricas();
    }

    private void inicializarComponentes(Runnable irEstudiantes, Runnable irCalificaciones) {
        // Fila superior de tarjetas KPI (4 indicadores)
        JPanel gridKpis = new JPanel(new GridLayout(1, 4, 14, 14));
        gridKpis.setOpaque(false);

        lblTotalEstudiantes = new JLabel("0");
        lblTotalRegistros = new JLabel("0");
        lblPromedioGeneral = new JLabel("0.00");
        lblEnRiesgo = new JLabel("0");

        gridKpis.add(crearTarjetaKpi("Estudiantes Registrados", lblTotalEstudiantes, "Entidad Maestra (Form 1)", EstilosUI.PRIMARIO));
        gridKpis.add(crearTarjetaKpi("Calificaciones Guardadas", lblTotalRegistros, "Transacciones (Form 2)", new Color(14, 165, 233)));
        gridKpis.add(crearTarjetaKpi("Promedio General", lblPromedioGeneral, "Escala sobre 10.00", EstilosUI.EXITO));
        gridKpis.add(crearTarjetaKpi("En Riesgo / Reprobados", lblEnRiesgo, "Candidatos a alerta temprana", EstilosUI.ADVERTENCIA));

        add(gridKpis, BorderLayout.NORTH);

        // Centro: Vista preliminar del módulo analítico de fase final
        JPanel cardAnalitica = EstilosUI.crearTarjeta();
        cardAnalitica.setLayout(new BorderLayout(12, 12));

        JLabel lblTitulo = new JLabel("Módulo Analítico & Minería de Datos (Vista Preliminar — Fase Final)");
        lblTitulo.setFont(EstilosUI.FUENTE_TITULO);
        lblTitulo.setForeground(EstilosUI.TEXTO_OSCURO);
        cardAnalitica.add(lblTitulo, BorderLayout.NORTH);

        JTextArea txtInfo = new JTextArea(
                "Esta sección queda integrada en la arquitectura de navegación y preparada para la Fase Final del proyecto.\n\n"
                + "Flujo de datos actual hacia Minería de Datos:\n"
                + "  1. Formulario Interno 1 (data/estudiantes.csv): Captura variables demográficas y académicas "
                + "(edad, carrera, semestre, beca).\n"
                + "  2. Formulario Interno 2 (data/calificaciones.csv): Registra eventos transaccionales vinculados por "
                + "estudiante_id (nota parcial, nota final, promedio, asistencia %, horas de estudio, estado).\n\n"
                + "Modelos analíticos proyectados para la fase final:\n"
                + "  • Clasificación (Árbol de Decisión / J48): Predecir riesgo de reprobación según asistencia y horas de estudio.\n"
                + "  • Agrupamiento (K-Means Clustering): Segmentar perfiles de rendimiento estudiantil por carrera y beca.\n"
                + "  • Regresión Lineal: Estimar la nota final a partir de la nota parcial y la dedicación semanal."
        );
        txtInfo.setEditable(false);
        txtInfo.setLineWrap(true);
        txtInfo.setWrapStyleWord(true);
        txtInfo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtInfo.setForeground(EstilosUI.TEXTO_SECUNDARIO);
        txtInfo.setBackground(new Color(248, 250, 252));
        txtInfo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(EstilosUI.BORDE_SUAVE, 1),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));
        cardAnalitica.add(txtInfo, BorderLayout.CENTER);

        JPanel panelAccesos = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelAccesos.setOpaque(false);

        JButton btnIrForm1 = EstilosUI.crearBoton("Ir a Gestión de Estudiantes (Form 1)", EstilosUI.PRIMARIO);
        JButton btnIrForm2 = EstilosUI.crearBoton("Ir a Calificaciones y Asistencia (Form 2)", EstilosUI.EXITO);
        btnIrForm1.addActionListener(e -> {
            if (irEstudiantes != null) irEstudiantes.run();
        });
        btnIrForm2.addActionListener(e -> {
            if (irCalificaciones != null) irCalificaciones.run();
        });

        panelAccesos.add(btnIrForm1);
        panelAccesos.add(btnIrForm2);
        cardAnalitica.add(panelAccesos, BorderLayout.SOUTH);

        add(cardAnalitica, BorderLayout.CENTER);
    }

    private JPanel crearTarjetaKpi(String titulo, JLabel lblValor, String subtitulo, Color acento) {
        JPanel card = EstilosUI.crearTarjeta();
        card.setLayout(new BorderLayout(4, 6));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, acento),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(EstilosUI.BORDE_SUAVE, 1),
                        BorderFactory.createEmptyBorder(12, 14, 12, 14)
                )
        ));

        JLabel lblTit = new JLabel(titulo);
        lblTit.setFont(EstilosUI.FUENTE_NEGRITA);
        lblTit.setForeground(EstilosUI.TEXTO_SECUNDARIO);

        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblValor.setForeground(EstilosUI.TEXTO_OSCURO);

        JLabel lblSub = new JLabel(subtitulo);
        lblSub.setFont(EstilosUI.FUENTE_PEQUENA);
        lblSub.setForeground(EstilosUI.TEXTO_SECUNDARIO);

        card.add(lblTit, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        card.add(lblSub, BorderLayout.SOUTH);
        return card;
    }

    public final void actualizarMetricas() {
        try {
            List<Estudiante> estudiantes = estudianteDAO.listarTodos();
            List<Calificacion> calificaciones = calificacionDAO.listarTodas();

            lblTotalEstudiantes.setText(String.valueOf(estudiantes.size()));
            lblTotalRegistros.setText(String.valueOf(calificaciones.size()));

            if (calificaciones.isEmpty()) {
                lblPromedioGeneral.setText("0.00");
                lblEnRiesgo.setText("0");
            } else {
                double suma = 0.0;
                int riesgo = 0;
                for (Calificacion c : calificaciones) {
                    suma += c.getPromedio();
                    if (!"Aprobado".equalsIgnoreCase(c.getEstado())) {
                        riesgo++;
                    }
                }
                lblPromedioGeneral.setText(String.format(Locale.US, "%.2f", suma / calificaciones.size()));
                lblEnRiesgo.setText(String.valueOf(riesgo));
            }
        } catch (IOException ex) {
            lblTotalEstudiantes.setText("-");
            lblTotalRegistros.setText("-");
        }
    }
}
