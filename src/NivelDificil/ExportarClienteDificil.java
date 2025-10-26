package NivelDificil;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;


public class ExportarClienteDificil {

    public static void main(String[] args) throws IOException {
        // Crear clientes
        Cliente c1 = new Cliente(1, "Juan García", "juan@email.com", "666111222");
        Cliente c2 = new Cliente(2, "María López", "maria@email.com", "666222333");
        Cliente c3 = new Cliente(3, "Ana Pérez", "ana@email.com", "666333444");
        Cliente c4 = new Cliente(4, "Carlos Ruiz", "carlos@email.com", "666444555");
        Cliente c5 = new Cliente(5, "Lucía Gómez", "lucia@email.com", "666555666");

        // Crear habitaciones
        Habitacion h101 = new Habitacion(101, "Doble", 90.00, false);
        Habitacion h205 = new Habitacion(205, "Suite", 200.00, false);
        Habitacion h102 = new Habitacion(102, "Individual", 50.00, true);
        Habitacion h103 = new Habitacion(103, "Doble", 90.00, true);
        Habitacion h201 = new Habitacion(201, "Suite", 400.00, true);

        // Crear reservas (ejemplos)
        List<Reserva> reservas = Arrays.asList(
                new Reserva(1, c1, h101, LocalDate.of(2025,10,20), LocalDate.of(2025,10,23), 3, 3 * h101.getPrecioPorNoche(), "Confirmada"),
                new Reserva(2, c2, h205, LocalDate.of(2025,10,21), LocalDate.of(2025,10,25), 4, 4 * h205.getPrecioPorNoche(), "Confirmada"),
                new Reserva(3, c3, h102, LocalDate.of(2025,10,18), LocalDate.of(2025,10,23), 5, 5 * h102.getPrecioPorNoche(), "Confirmada"),
                new Reserva(4, c4, h103, LocalDate.of(2025,10,10), LocalDate.of(2025,10,13), 3, 3 * h103.getPrecioPorNoche(), "Completada"),
                new Reserva(5, c5, h101, LocalDate.of(2025,11,01), LocalDate.of(2025,11,05), 4, 4 * h101.getPrecioPorNoche(), "Confirmada"),
                new Reserva(6, c1, h201, LocalDate.of(2025,12,01), LocalDate.of(2025,12,05), 4, 4 * h201.getPrecioPorNoche(), "Confirmada"),
                new Reserva(7, c2, h102, LocalDate.of(2025,9,10), LocalDate.of(2025,9,13), 3, 3 * h102.getPrecioPorNoche(), "Cancelada"),
                new Reserva(8, c3, h103, LocalDate.of(2025,8,01), LocalDate.of(2025,8,06), 5, 5 * h103.getPrecioPorNoche(), "Completada"),
                new Reserva(9, c4, h101, LocalDate.of(2025,7,10), LocalDate.of(2025,7,14), 4, 4 * h101.getPrecioPorNoche(), "Confirmada"),
                new Reserva(10, c5, h102, LocalDate.of(2025,6,20), LocalDate.of(2025,6,23), 3, 3 * h102.getPrecioPorNoche(), "Confirmada")
        );

        // Ejecutar exportaciones
        exportarCSV(reservas);
        exportarXML(reservas);
        exportarJSON(reservas);
    }

    public static void exportarCSV(List<Reserva> reservas) throws IOException {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DecimalFormat dec = new DecimalFormat("0.00");

        try (BufferedWriter bw = new BufferedWriter(new FileWriter("hotel.csv"))) {
            bw.write("ID;ClienteNombre;ClienteEmail;HabitacionNum;TipoHabitacion;FechaEntrada;FechaSalida;Noches;PrecioTotal;Estado\n");

            for (Reserva r : reservas) {
                bw.write(
                        r.getId() + ";" +
                                r.getCliente().getNombre() + ";" +
                                r.getCliente().getEmail() + ";" +
                                r.getHabitacion().getNumero() + ";" +
                                r.getHabitacion().getTipo() + ";" +
                                r.getFechaEntrada().format(fmt) + ";" +
                                r.getFechaSalida().format(fmt) + ";" +
                                r.getNoches() + ";" +
                                dec.format(r.getPrecioTotal()) + ";" +
                                r.getEstado() + "\n"
                );
            }

            System.out.println("Archivo CSV creado correctamente: hotel.csv");
        } catch (IOException e) {
            System.out.println("Error al crear hotel.csv: " + e.getMessage());
        }
    }

    public static void exportarXML(List<Reserva> reservas) throws IOException {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DecimalFormat dec = new DecimalFormat("0.00");

        // Estadísticas
        Map<String, Integer> porTipoCount = new LinkedHashMap<>();
        Map<String, Double> porTipoIngresos = new LinkedHashMap<>();
        Map<String, Integer> porEstado = new LinkedHashMap<>();
        int totalReservas = reservas.size();
        int nochesReservadas = 0;
        double ingresosTotal = 0.0;

        for (Reserva r : reservas) {
            String tipo = r.getHabitacion().getTipo();
            porTipoCount.put(tipo, porTipoCount.getOrDefault(tipo, 0) + 1);
            porTipoIngresos.put(tipo, porTipoIngresos.getOrDefault(tipo, 0.0) + r.getPrecioTotal());

            String estado = r.getEstado();
            porEstado.put(estado, porEstado.getOrDefault(estado, 0) + 1);

            nochesReservadas += r.getNoches();
            ingresosTotal += r.getPrecioTotal();
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter("hotel.xml"))) {
            bw.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            bw.write("<hotel>\n");

            bw.write("  <informacion>\n");
            bw.write("    <nombre>Hotel Paradise</nombre>\n");
            bw.write("    <fecha>" + LocalDate.now().format(fmt) + "</fecha>\n");
            bw.write("  </informacion>\n");

            bw.write("  <reservas totalReservas=\"" + totalReservas + "\">\n");
            for (Reserva r : reservas) {
                bw.write("    <reserva id=\"" + r.getId() + "\" estado=\"" + escapeXml(r.getEstado()) + "\">\n");

                bw.write("      <cliente>\n");
                bw.write("        <id>" + r.getCliente().getId() + "</id>\n");
                bw.write("        <nombre>" + escapeXml(r.getCliente().getNombre()) + "</nombre>\n");
                bw.write("        <email>" + escapeXml(r.getCliente().getEmail()) + "</email>\n");
                bw.write("        <telefono>" + escapeXml(r.getCliente().getTelefono()) + "</telefono>\n");
                bw.write("      </cliente>\n");

                bw.write("      <habitacion numero=\"" + r.getHabitacion().getNumero() + "\" tipo=\"" + escapeXml(r.getHabitacion().getTipo()) + "\">\n");
                bw.write("        <precioPorNoche>" + dec.format(r.getHabitacion().getPrecioPorNoche()) + "</precioPorNoche>\n");
                bw.write("        <disponible>" + (r.getHabitacion().isDisponible() ? "true" : "false") + "</disponible>\n");
                bw.write("      </habitacion>\n");

                bw.write("      <fechas>\n");
                bw.write("        <entrada>" + r.getFechaEntrada().format(fmt) + "</entrada>\n");
                bw.write("        <salida>" + r.getFechaSalida().format(fmt) + "</salida>\n");
                bw.write("        <noches>" + r.getNoches() + "</noches>\n");
                bw.write("      </fechas>\n");

                bw.write("      <precio>\n");
                bw.write("        <total>" + dec.format(r.getPrecioTotal()) + "</total>\n");
                double porNoche = r.getNoches() > 0 ? r.getPrecioTotal() / r.getNoches() : 0.0;
                bw.write("        <porNoche>" + dec.format(porNoche) + "</porNoche>\n");
                bw.write("      </precio>\n");

                bw.write("    </reserva>\n");
            }
            bw.write("  </reservas>\n");

            bw.write("  <estadisticas>\n");
            bw.write("    <porTipoHabitacion>\n");
            for (String tipo : porTipoCount.keySet()) {
                bw.write("      <" + xmlSafeTag(tipo) + ">\n");
                bw.write("        <totalReservas>" + porTipoCount.get(tipo) + "</totalReservas>\n");
                bw.write("        <ingresos>" + dec.format(porTipoIngresos.getOrDefault(tipo, 0.0)) + "</ingresos>\n");
                bw.write("      </" + xmlSafeTag(tipo) + ">\n");
            }
            bw.write("    </porTipoHabitacion>\n");

            bw.write("    <porEstado>\n");
            for (String estado : porEstado.keySet()) {
                bw.write("      <" + xmlSafeTag(estado) + ">" + porEstado.get(estado) + "</" + xmlSafeTag(estado) + ">\n");
            }
            bw.write("    </porEstado>\n");

            bw.write("    <resumen>\n");
            bw.write("      <totalReservas>" + totalReservas + "</totalReservas>\n");
            bw.write("      <ingresosTotal>" + dec.format(ingresosTotal) + "</ingresosTotal>\n");
            bw.write("      <nochesReservadas>" + nochesReservadas + "</nochesReservadas>\n");
            bw.write("    </resumen>\n");

            bw.write("  </estadisticas>\n");

            bw.write("</hotel>\n");

            System.out.println("Archivo XML creado correctamente: hotel.xml");
        } catch (IOException e) {
            System.out.println("Error al crear hotel.xml: " + e.getMessage());
        }
    }

    public static void exportarJSON(List<Reserva> reservas) throws IOException {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DecimalFormat dec = new DecimalFormat("0.00");

        // Construir mapas de clientes y habitaciones (evitar duplicación)
        Map<Integer, Cliente> clientesMap = new LinkedHashMap<>();
        Map<Integer, Habitacion> habitacionesMap = new LinkedHashMap<>();

        for (Reserva r : reservas) {
            clientesMap.putIfAbsent(r.getCliente().getId(), r.getCliente());
            habitacionesMap.putIfAbsent(r.getHabitacion().getNumero(), r.getHabitacion());
        }

        // Estadísticas por tipo y por estado
        Map<String, Integer> porTipoCount = new LinkedHashMap<>();
        Map<String, Double> porTipoIngresos = new LinkedHashMap<>();
        Map<String, Integer> porEstado = new LinkedHashMap<>();
        int totalReservas = reservas.size();
        int nochesReservadas = 0;
        double ingresosTotal = 0.0;

        for (Reserva r : reservas) {
            String tipo = r.getHabitacion().getTipo();
            porTipoCount.put(tipo, porTipoCount.getOrDefault(tipo, 0) + 1);
            porTipoIngresos.put(tipo, porTipoIngresos.getOrDefault(tipo, 0.0) + r.getPrecioTotal());

            String estado = r.getEstado();
            porEstado.put(estado, porEstado.getOrDefault(estado, 0) + 1);

            nochesReservadas += r.getNoches();
            ingresosTotal += r.getPrecioTotal();
        }

        // calcular porcentaje por tipo
        Map<String, Double> porTipoPorcentaje = new LinkedHashMap<>();
        for (String tipo : porTipoCount.keySet()) {
            double porcentaje = totalReservas > 0 ? ((double) porTipoCount.get(tipo) / totalReservas) * 100.0 : 0.0;
            porTipoPorcentaje.put(tipo, porcentaje);
        }

        // ocupacion media: promedio de noches por reserva
        double ocupacionMedia = totalReservas > 0 ? (double) nochesReservadas / totalReservas : 0.0;

        try (BufferedWriter bw = new BufferedWriter(new FileWriter("hotel.json"))) {
            bw.write("{\n");
            bw.write("  \"hotel\": {\n");

            // informacion
            bw.write("    \"informacion\": {\n");
            bw.write("      \"nombre\": \"Hotel Paradise\",\n");
            bw.write("      \"fecha\": \"" + LocalDate.now().format(fmt) + "\"\n");
            bw.write("    },\n");

            // clientes
            bw.write("    \"clientes\": {\n");
            int ci = 0;
            for (Map.Entry<Integer, Cliente> entry : clientesMap.entrySet()) {
                Cliente c = entry.getValue();
                bw.write("      \"" + c.getId() + "\": {\n");
                bw.write("        \"nombre\": \"" + escapeJson(c.getNombre()) + "\",\n");
                bw.write("        \"email\": \"" + escapeJson(c.getEmail()) + "\",\n");
                bw.write("        \"telefono\": \"" + escapeJson(c.getTelefono()) + "\"\n");
                bw.write("      }" + (++ci < clientesMap.size() ? "," : "") + "\n");
            }
            bw.write("    },\n");

            // habitaciones
            bw.write("    \"habitaciones\": {\n");
            int hi = 0;
            for (Map.Entry<Integer, Habitacion> entry : habitacionesMap.entrySet()) {
                Habitacion h = entry.getValue();
                bw.write("      \"" + h.getNumero() + "\": {\n");
                bw.write("        \"tipo\": \"" + escapeJson(h.getTipo()) + "\",\n");
                bw.write("        \"precioPorNoche\": " + dec.format(h.getPrecioPorNoche()) + ",\n");
                bw.write("        \"disponible\": " + (h.isDisponible() ? "true" : "false") + "\n");
                bw.write("      }" + (++hi < habitacionesMap.size() ? "," : "") + "\n");
            }
            bw.write("    },\n");

            // reservas (referenciando ids)
            bw.write("    \"reservas\": [\n");
            for (int i = 0; i < reservas.size(); i++) {
                Reserva r = reservas.get(i);
                bw.write("      {\n");
                bw.write("        \"id\": " + r.getId() + ",\n");
                bw.write("        \"clienteId\": " + r.getCliente().getId() + ",\n");
                bw.write("        \"habitacionNumero\": " + r.getHabitacion().getNumero() + ",\n");
                bw.write("        \"fechaEntrada\": \"" + r.getFechaEntrada().format(fmt) + "\",\n");
                bw.write("        \"fechaSalida\": \"" + r.getFechaSalida().format(fmt) + "\",\n");
                bw.write("        \"noches\": " + r.getNoches() + ",\n");
                bw.write("        \"precioTotal\": " + dec.format(r.getPrecioTotal()) + ",\n");
                bw.write("        \"estado\": \"" + escapeJson(r.getEstado()) + "\"\n");
                bw.write("      }" + (i < reservas.size() - 1 ? "," : "") + "\n");
            }
            bw.write("    ],\n");

            // estadisticas
            bw.write("    \"estadisticas\": {\n");

            // porTipoHabitacion
            bw.write("      \"porTipoHabitacion\": {\n");
            int tindex = 0;
            for (String tipo : porTipoCount.keySet()) {
                bw.write("        \"" + escapeJson(tipo) + "\": {\n");
                bw.write("          \"totalReservas\": " + porTipoCount.get(tipo) + ",\n");
                bw.write("          \"ingresos\": " + dec.format(porTipoIngresos.getOrDefault(tipo, 0.0)) + ",\n");
                bw.write("          \"porcentaje\": " + dec.format(porTipoPorcentaje.getOrDefault(tipo, 0.0)) + "\n");
                bw.write("        }" + (++tindex < porTipoCount.size() ? "," : "") + "\n");
            }
            bw.write("      },\n");

            // porEstado
            bw.write("      \"porEstado\": {\n");
            int sindex = 0;
            for (String estado : porEstado.keySet()) {
                bw.write("        \"" + escapeJson(estado) + "\": " + porEstado.get(estado) + ( ++sindex < porEstado.size() ? "," : "") + "\n");
            }
            bw.write("      },\n");

            // resumen
            bw.write("      \"resumen\": {\n");
            bw.write("        \"totalReservas\": " + totalReservas + ",\n");
            bw.write("        \"ingresosTotal\": " + dec.format(ingresosTotal) + ",\n");
            bw.write("        \"nochesReservadas\": " + nochesReservadas + ",\n");
            bw.write("        \"ocupacionMedia\": " + dec.format(ocupacionMedia) + "\n");
            bw.write("      }\n");

            bw.write("    }\n"); // end estadisticas

            bw.write("  }\n"); // end hotel
            bw.write("}\n");

            System.out.println("Archivo JSON generado correctamente: hotel.json");
        } catch (IOException e) {
            System.out.println("Error al crear hotel.json: " + e.getMessage());
        }
    }

    // Helpers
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

    // Convertir texto a una etiqueta XML segura (sin espacios ni caracteres problemáticos)
    private static String xmlSafeTag(String s) {
        if (s == null || s.isEmpty()) return "item";
        return s.replaceAll("[^A-Za-z0-9_\\-]", "_");
    }
}
