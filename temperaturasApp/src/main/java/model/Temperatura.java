package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public record Temperatura(String ciudad, LocalDate fecha, double temperatura) {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static Temperatura fromCsv(String linea) {
        String[] partes = linea.split(";");
        
        // Validación: debe tener exactamente 3 campos
        if (partes.length != 3) {
            System.out.println("[SKIP] Línea inválida (tiene " + partes.length + " campos, esperados 3): " + linea);
            return null; // Será filtrado después
        }
        
        String ciudad = partes[0].trim();
        String fechaStr = partes[1].trim();
        String tempStr = partes[2].trim();
        
        try {
            LocalDate fecha = LocalDate.parse(fechaStr, FMT);
            double temperatura = Double.parseDouble(tempStr);
            return new Temperatura(ciudad, fecha, temperatura);
        } catch (Exception e) {
            System.out.println("[SKIP] Error parseando: " + linea + " -> " + e.getMessage());
            return null;
        }
    }
}