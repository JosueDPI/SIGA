package siga.dao;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Utilidad centralizada para leer y escribir archivos CSV en codificación UTF-8.
 * Garantiza que la carpeta data/ y los encabezados existan antes de operar.
 */
public final class ArchivoCsvHelper {

    public static final String CARPETA_DATA = "data";

    private ArchivoCsvHelper() {
    }

    /**
     * Asegura que el archivo CSV exista con su línea de encabezados.
     */
    public static Path asegurarArchivo(String nombreArchivo, String encabezado) throws IOException {
        Path carpeta = Paths.get(CARPETA_DATA);
        if (!Files.exists(carpeta)) {
            Files.createDirectories(carpeta);
        }
        Path archivo = carpeta.resolve(nombreArchivo);
        if (!Files.exists(archivo)) {
            try (BufferedWriter writer = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
                writer.write(encabezado);
                writer.newLine();
            }
        }
        return archivo;
    }

    /**
     * Lee todas las filas de datos (omitiendo la fila de encabezados y líneas vacías).
     */
    public static List<String[]> leerFilas(String nombreArchivo, String encabezado) throws IOException {
        Path archivo = asegurarArchivo(nombreArchivo, encabezado);
        List<String[]> filas = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            boolean esPrimera = true;
            while ((linea = reader.readLine()) != null) {
                if (esPrimera) {
                    esPrimera = false;
                    continue;
                }
                if (linea.trim().isEmpty()) {
                    continue;
                }
                filas.add(parsearLineaCsv(linea));
            }
        }
        return filas;
    }

    /**
     * Reescribe el archivo completo con el encabezado y la lista de filas.
     */
    public static void escribirFilas(String nombreArchivo, String encabezado, List<String[]> filas) throws IOException {
        Path archivo = asegurarArchivo(nombreArchivo, encabezado);
        try (BufferedWriter writer = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            writer.write(encabezado);
            writer.newLine();
            for (String[] fila : filas) {
                writer.write(formatearLineaCsv(fila));
                writer.newLine();
            }
        }
    }

    /**
     * Parsea una línea CSV respetando campos entre comillas.
     */
    public static String[] parsearLineaCsv(String linea) {
        List<String> campos = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        boolean enComillas = false;
        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (c == '"') {
                if (enComillas && i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                    actual.append('"');
                    i++;
                } else {
                    enComillas = !enComillas;
                }
            } else if (c == ',' && !enComillas) {
                campos.add(actual.toString().trim());
                actual.setLength(0);
            } else {
                actual.append(c);
            }
        }
        campos.add(actual.toString().trim());
        return campos.toArray(new String[0]);
    }

    /**
     * Formatea un arreglo de columnas a una línea CSV válida.
     */
    public static String formatearLineaCsv(String[] columnas) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < columnas.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            String valor = columnas[i] == null ? "" : columnas[i];
            if (valor.contains(",") || valor.contains("\"") || valor.contains("\n")) {
                sb.append('"').append(valor.replace("\"", "\"\"")).append('"');
            } else {
                sb.append(valor);
            }
        }
        return sb.toString();
    }
}
