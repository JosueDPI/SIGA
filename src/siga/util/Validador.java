package siga.util;

import java.util.regex.Pattern;

/**
 * Funciones de validación reutilizables para ambos formularios internos.
 */
public final class Validador {

    private static final Pattern PATRON_CEDULA = Pattern.compile("^\\d{10}$");
    private static final Pattern PATRON_CORREO = Pattern.compile("^[\\w._%+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");

    private Validador() {
    }

    public static boolean esTextoVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    public static boolean esCedulaValida(String cedula) {
        return cedula != null && PATRON_CEDULA.matcher(cedula.trim()).matches();
    }

    public static boolean esCorreoValido(String correo) {
        return correo != null && PATRON_CORREO.matcher(correo.trim()).matches();
    }

    public static boolean estaEnRangoEntero(int valor, int min, int max) {
        return valor >= min && valor <= max;
    }

    public static boolean estaEnRangoDecimal(double valor, double min, double max) {
        return valor >= min && valor <= max;
    }

    /**
     * Convierte comas decimales ingresadas por el usuario (ej. "8,5") a punto ("8.5")
     * antes de convertir a número.
     */
    public static double parsearDecimal(String texto) throws NumberFormatException {
        if (esTextoVacio(texto)) {
            throw new NumberFormatException("Campo numérico vacío");
        }
        return Double.parseDouble(texto.trim().replace(',', '.'));
    }
}
