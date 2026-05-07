package view.panels;

import view.TemperaturaTableModel;

import javax.swing.*;
import java.awt.*;           
import java.util.List;

public class PanelTabla extends JPanel {
    private final JTable tabla;

    public PanelTabla() {
        setLayout(new BorderLayout());          
        setBorder(BorderFactory.createTitledBorder("📋 Datos Filtrados"));

        tabla = new JTable();
        tabla.setFillsViewportHeight(true);

        add(new JScrollPane(tabla), BorderLayout.CENTER);
    }

    public void actualizarDatos(List<?> datos) {   // ← wildcard ?
        tabla.setModel(new TemperaturaTableModel(datos));  
    }
}