package siga.util;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Paleta de colores, tipografía y helpers de componentes Swing para mantener
 * una interfaz uniforme, limpia y legible en toda la aplicación.
 */
public final class EstilosUI {

    public static final Color SIDEBAR_BG = new Color(15, 23, 42);
    public static final Color SIDEBAR_HOVER = new Color(30, 41, 59);
    public static final Color SIDEBAR_ACTIVO = new Color(37, 99, 235);
    public static final Color SIDEBAR_TEXTO = new Color(226, 232, 240);
    public static final Color SIDEBAR_SUBTEXTO = new Color(148, 163, 184);

    public static final Color FONDO_APP = new Color(241, 245, 249);
    public static final Color TARJETA_BG = Color.WHITE;
    public static final Color BORDE_SUAVE = new Color(203, 213, 225);
    public static final Color TEXTO_OSCURO = new Color(15, 23, 42);
    public static final Color TEXTO_SECUNDARIO = new Color(71, 85, 105);

    public static final Color PRIMARIO = new Color(37, 99, 235);
    public static final Color EXITO = new Color(22, 163, 74);
    public static final Color ADVERTENCIA = new Color(217, 119, 6);
    public static final Color PELIGRO = new Color(220, 38, 38);
    public static final Color NEUTRO = new Color(100, 116, 139);

    public static final Font FUENTE_TITULO = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FUENTE_SUBTITULO = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FUENTE_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FUENTE_NEGRITA = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FUENTE_PEQUENA = new Font("Segoe UI", Font.PLAIN, 11);

    private EstilosUI() {
    }

    public static JPanel crearTarjeta() {
        JPanel panel = new JPanel();
        panel.setBackground(TARJETA_BG);
        Border linea = BorderFactory.createLineBorder(BORDE_SUAVE, 1);
        Border padding = BorderFactory.createEmptyBorder(14, 16, 14, 16);
        panel.setBorder(BorderFactory.createCompoundBorder(linea, padding));
        return panel;
    }

    public static JLabel crearEtiquetaCampo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(FUENTE_NEGRITA);
        label.setForeground(TEXTO_OSCURO);
        return label;
    }

    public static JPanel crearGrupoCampo(String etiqueta, JComponent campo) {
        JPanel grupo = new JPanel(new BorderLayout(0, 4));
        grupo.setOpaque(false);
        grupo.add(crearEtiquetaCampo(etiqueta), BorderLayout.NORTH);
        grupo.add(campo, BorderLayout.CENTER);
        return grupo;
    }

    public static void estilizarCampoTexto(JTextField campo) {
        campo.setFont(FUENTE_NORMAL);
        campo.setForeground(TEXTO_OSCURO);
        campo.setMinimumSize(new Dimension(90, 32));
        campo.setPreferredSize(new Dimension(150, 32));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE_SUAVE, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
    }

    public static <T> void estilizarCombo(JComboBox<T> combo) {
        combo.setFont(FUENTE_NORMAL);
        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXTO_OSCURO);
        combo.setMinimumSize(new Dimension(120, 32));
        combo.setPreferredSize(new Dimension(160, 32));
    }

    /**
     * Crea un botón con fondo pintado manualmente para evitar que el LookAndFeel
     * de Windows reemplace los colores oscuros o de acento por blanco.
     */
    public static JButton crearBotonPersonalizado(String texto, Color colorFondo, int radio) {
        JButton boton = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fondo = isEnabled() ? getBackground() : new Color(148, 163, 184);
                g2.setColor(fondo);
                if (radio > 0) {
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), radio, radio);
                } else {
                    g2.fillRect(0, 0, getWidth(), getHeight());
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        boton.setBackground(colorFondo);
        boton.setForeground(Color.WHITE);
        boton.setContentAreaFilled(false);
        boton.setOpaque(false);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    public static JButton crearBoton(String texto, Color colorFondo) {
        JButton boton = crearBotonPersonalizado(texto, colorFondo, 8);
        boton.setFont(FUENTE_NEGRITA);
        boton.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        return boton;
    }

    public static void estilizarTabla(JTable tabla) {
        tabla.setFont(FUENTE_NORMAL);
        tabla.setRowHeight(28);
        tabla.setGridColor(new Color(226, 232, 240));
        tabla.setSelectionBackground(new Color(219, 234, 254));
        tabla.setSelectionForeground(TEXTO_OSCURO);
        tabla.setShowVerticalLines(false);
        tabla.setFillsViewportHeight(true);

        JTableHeader header = tabla.getTableHeader();
        header.setFont(FUENTE_NEGRITA);
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(TEXTO_OSCURO);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 32));
        ((JComponent) header.getDefaultRenderer()).setBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDE_SUAVE)
        );
    }

    /**
     * Renderizador que colorea la columna Estado (Aprobado / En Riesgo / Reprobado).
     */
    public static DefaultTableCellRenderer crearRenderizadorEstado() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String estado = value == null ? "" : value.toString();
                setHorizontalAlignment(CENTER);
                setFont(FUENTE_NEGRITA);
                if (!isSelected) {
                    if ("Aprobado".equalsIgnoreCase(estado)) {
                        c.setForeground(EXITO);
                        c.setBackground(new Color(240, 253, 244));
                    } else if ("En Riesgo".equalsIgnoreCase(estado)) {
                        c.setForeground(ADVERTENCIA);
                        c.setBackground(new Color(255, 251, 235));
                    } else if ("Reprobado".equalsIgnoreCase(estado)) {
                        c.setForeground(PELIGRO);
                        c.setBackground(new Color(254, 242, 242));
                    } else {
                        c.setForeground(TEXTO_OSCURO);
                        c.setBackground(Color.WHITE);
                    }
                }
                return c;
            }
        };
    }
}
