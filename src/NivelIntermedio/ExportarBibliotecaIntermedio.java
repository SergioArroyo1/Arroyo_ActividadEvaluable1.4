package NivelIntermedio;


import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;


public class ExportarBibliotecaIntermedio {

    public static void main(String[] args) throws IOException {
        List<Libro> libros = Arrays.asList(
                new Libro("978-84-123", "El Quijote", "Miguel de Cervantes", "Ficción", 1605, 863, true, 150),
                new Libro("978-84-456", "Cien años de soledad", "Gabriel García Márquez", "Ficción", 1967, 471, false, 98)

        );

        exportarCSV(libros);
        exportarXML(libros);
        exportarJSON(libros);
    }

    public static void exportarCSV(List<Libro> libros) throws IOException {
        // Agrupar por categoría manteniendo el orden de aparición
        Map<String, List<Libro>> porCategoria = new LinkedHashMap<>();
        for (Libro l : libros) {
            porCategoria.computeIfAbsent(l.getCategoria(), k -> new ArrayList<>()).add(l);
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter("biblioteca.csv"))) {
            bw.write("# BIBLIOTECA MUNICIPAL - CATÁLOGO DE LIBROS\n");

            for (Map.Entry<String, List<Libro>> entry : porCategoria.entrySet()) {
                String categoria = entry.getKey();
                List<Libro> lista = entry.getValue();

                bw.write("\n# CATEGORÍA: " + categoria + "\n\n");
                bw.write("ISBN;Título;Autor;Año;Páginas;Disponible;Préstamos\n");

                int subtotalLibros = 0;
                int subtotalPrestamos = 0;

                for (Libro libro : lista) {
                    bw.write(
                            libro.getIsbn() + ";" +
                                    libro.getTitulo() + ";" +
                                    libro.getAutor() + ";" +
                                    libro.getAñoPublicacion() + ";" +
                                    libro.getNumPaginas() + ";" +
                                    (libro.isDisponible() ? "true" : "false") + ";" +
                                    libro.getPrestamos() + "\n"
                    );
                    subtotalLibros++;
                    subtotalPrestamos += libro.getPrestamos();
                }

                bw.write("# Subtotal " + categoria + ": " + subtotalLibros + " libros, " + subtotalPrestamos + " préstamos\n");
            }

            System.out.println("Archivo CSV creado correctamente: biblioteca.csv");
        } catch (IOException e) {
            System.out.println("Error al crear el archivo CSV: " + e.getMessage());
        }
    }

    public static void exportarXML(List<Libro> libros) throws IOException {
        // Preparar agrupación y estadísticas
        Map<String, List<Libro>> porCategoria = new LinkedHashMap<>();
        for (Libro l : libros) {
            porCategoria.computeIfAbsent(l.getCategoria(), k -> new ArrayList<>()).add(l);
        }

        int totalLibros = libros.size();
        int librosDisponibles = (int) libros.stream().filter(Libro::isDisponible).count();
        int librosPrestados = totalLibros - librosDisponibles;
        int totalCategorias = porCategoria.size();
        int totalPrestamosHistorico = libros.stream().mapToInt(Libro::getPrestamos).sum();

        DateTimeFormatter df = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String fecha = LocalDate.now().format(df);

        try (BufferedWriter bw = new BufferedWriter(new FileWriter("biblioteca.xml"))) {
            bw.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            bw.write("<biblioteca>\n");

            bw.write("  <informacion>\n");
            bw.write("    <nombre>Biblioteca Municipal</nombre>\n");
            bw.write("    <fecha>" + fecha + "</fecha>\n");
            bw.write("    <totalLibros>" + totalLibros + "</totalLibros>\n");
            bw.write("  </informacion>\n");

            bw.write("  <categorias>\n");
            for (Map.Entry<String, List<Libro>> entry : porCategoria.entrySet()) {
                String categoria = entry.getKey();
                List<Libro> lista = entry.getValue();

                int totalLibrosCat = lista.size();
                int totalPrestamosCat = lista.stream().mapToInt(Libro::getPrestamos).sum();
                double prestamosMedio = totalLibrosCat > 0 ? (double) totalPrestamosCat / totalLibrosCat : 0.0;

                bw.write("    <categoria nombre=\"" + escapeXml(categoria) + "\" totalLibros=\"" + totalLibrosCat + "\">\n");

                for (Libro libro : lista) {
                    bw.write("      <libro isbn=\"" + escapeXml(libro.getIsbn()) + "\" disponible=\"" + (libro.isDisponible() ? "true" : "false") + "\">\n");
                    bw.write("        <titulo>" + escapeXml(libro.getTitulo()) + "</titulo>\n");
                    bw.write("        <autor>" + escapeXml(libro.getAutor()) + "</autor>\n");
                    bw.write("        <año>" + libro.getAñoPublicacion() + "</año>\n");
                    bw.write("        <paginas>" + libro.getNumPaginas() + "</paginas>\n");
                    bw.write("        <prestamos>" + libro.getPrestamos() + "</prestamos>\n");
                    bw.write("      </libro>\n");
                }

                bw.write("      <estadisticas>\n");
                bw.write("        <totalPrestamos>" + totalPrestamosCat + "</totalPrestamos>\n");
                // formatear a 1 o 2 decimales si se desea
                DecimalFormat dfDec = new DecimalFormat("0.00");
                bw.write("        <prestamosMedio>" + dfDec.format(prestamosMedio) + "</prestamosMedio>\n");
                bw.write("      </estadisticas>\n");

                bw.write("    </categoria>\n");
            }
            bw.write("  </categorias>\n");

            bw.write("  <resumenGlobal>\n");
            bw.write("    <totalCategorias>" + totalCategorias + "</totalCategorias>\n");
            bw.write("    <totalLibros>" + totalLibros + "</totalLibros>\n");
            bw.write("    <librosDisponibles>" + librosDisponibles + "</librosDisponibles>\n");
            bw.write("    <librosPrestados>" + librosPrestados + "</librosPrestados>\n");
            bw.write("    <totalPrestamosHistorico>" + totalPrestamosHistorico + "</totalPrestamosHistorico>\n");
            bw.write("  </resumenGlobal>\n");

            bw.write("</biblioteca>\n");

            System.out.println("Archivo XML creado correctamente: biblioteca.xml");
        } catch (IOException e) {
            System.out.println("Error al crear el archivo XML: " + e.getMessage());
        }
    }

    public static void exportarJSON(List<Libro> libros) throws IOException {
        // Agrupar por categoría manteniendo orden
        Map<String, List<Libro>> porCategoria = new LinkedHashMap<>();
        for (Libro l : libros) {
            porCategoria.computeIfAbsent(l.getCategoria(), k -> new ArrayList<>()).add(l);
        }

        int totalLibros = libros.size();
        int totalCategorias = porCategoria.size();
        int librosDisponibles = (int) libros.stream().filter(Libro::isDisponible).count();
        int librosPrestados = totalLibros - librosDisponibles;
        int totalPrestamosHistorico = libros.stream().mapToInt(Libro::getPrestamos).sum();

        DateTimeFormatter df = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String fecha = LocalDate.now().format(df);

        DecimalFormat decimal = new DecimalFormat("0.00");

        try (BufferedWriter bw = new BufferedWriter(new FileWriter("biblioteca.json"))) {
            bw.write("{\n");
            bw.write("  \"biblioteca\": {\n");

            bw.write("    \"informacion\": {\n");
            bw.write("      \"nombre\": \"Biblioteca Municipal\",\n");
            bw.write("      \"fecha\": \"" + fecha + "\",\n");
            bw.write("      \"totalLibros\": " + totalLibros + "\n");
            bw.write("    },\n");

            bw.write("    \"categorias\": {\n");
            int catIndex = 0;
            for (Map.Entry<String, List<Libro>> entry : porCategoria.entrySet()) {
                String categoria = entry.getKey();
                List<Libro> lista = entry.getValue();

                int totalLibrosCat = lista.size();
                int totalPrestamosCat = lista.stream().mapToInt(Libro::getPrestamos).sum();
                double prestamosMedio = totalLibrosCat > 0 ? (double) totalPrestamosCat / totalLibrosCat : 0.0;

                // encontrar libro más prestado
                String libroMasPrestado = lista.stream().max(Comparator.comparingInt(Libro::getPrestamos))
                        .map(Libro::getTitulo).orElse("");

                bw.write("      \"" + escapeJson(categoria) + "\": {\n");
                bw.write("        \"totalLibros\": " + totalLibrosCat + ",\n");
                bw.write("        \"libros\": [\n");

                for (int i = 0; i < lista.size(); i++) {
                    Libro l = lista.get(i);
                    bw.write("          {\n");
                    bw.write("            \"isbn\": \"" + escapeJson(l.getIsbn()) + "\",\n");
                    bw.write("            \"titulo\": \"" + escapeJson(l.getTitulo()) + "\",\n");
                    bw.write("            \"autor\": \"" + escapeJson(l.getAutor()) + "\",\n");
                    bw.write("            \"año\": " + l.getAñoPublicacion() + ",\n");
                    bw.write("            \"paginas\": " + l.getNumPaginas() + ",\n");
                    bw.write("            \"disponible\": " + (l.isDisponible() ? "true" : "false") + ",\n");
                    bw.write("            \"prestamos\": " + l.getPrestamos() + "\n");
                    bw.write("          }" + (i < lista.size() - 1 ? "," : "") + "\n");
                }

                bw.write("        ],\n");
                bw.write("        \"estadisticas\": {\n");
                bw.write("          \"totalPrestamos\": " + totalPrestamosCat + ",\n");
                bw.write("          \"prestamosMedio\": " + decimal.format(prestamosMedio) + ",\n");
                bw.write("          \"libroMasPrestado\": \"" + escapeJson(libroMasPrestado) + "\"\n");
                bw.write("        }\n");
                bw.write("      }" + (++catIndex < porCategoria.size() ? "," : "") + "\n");
            }
            bw.write("    },\n");

            bw.write("    \"resumenGlobal\": {\n");
            bw.write("      \"totalCategorias\": " + totalCategorias + ",\n");
            bw.write("      \"totalLibros\": " + totalLibros + ",\n            ");
            bw.write("\n");
            bw.write("      \"librosDisponibles\": " + librosDisponibles + ",\n");
            bw.write("      \"librosPrestados\": " + librosPrestados + ",\n");
            bw.write("      \"totalPrestamosHistorico\": " + totalPrestamosHistorico + "\n");
            bw.write("    }\n");

            bw.write("  }\n");
            bw.write("}\n");

            System.out.println("Archivo JSON generado correctamente: biblioteca.json");
        } catch (IOException e) {
            System.out.println("Error al crear el archivo JSON: " + e.getMessage());
        }
    }

    // Helpers para evitar caracteres problemáticos en XML y JSON
    private static String escapeXml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}
