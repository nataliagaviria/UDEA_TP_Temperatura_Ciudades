package view;

import model.Temperatura;

import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TemperaturaTableModel extends AbstractTableModel {
    private final List<?> datos;           // ← CAMBIA a List<?>
    private final String[] columnas = {"Ciudad", "Fecha", "Temperatura (°C)"};

    private static final DateTimeFormatter FORMATTER = 
        DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public TemperaturaTableModel(List<?> datos) {   // ← CAMBIA a List<?>
        this.datos = List.copyOf(datos);
    }

    @Override
    public int getRowCount() { return datos.size(); }

    @Override
    public int getColumnCount() { return columnas.length; }

    @Override
    public Object getValueAt(int row, int col) {
        Temperatura t = (Temperatura) datos.get(row);   // ← CAST aquí
        return switch (col) {
            case 0 -> t.ciudad();
            case 1 -> t.fecha().format(FORMATTER);
            case 2 -> String.format("%.1f", t.temperatura());
            default -> null;
        };
    }

    @Override
    public String getColumnName(int col) { return columnas[col]; }
}