package controladores;

import model.Temperatura;
import view.panels.PanelGrafica;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class TemperaturaController {

    public static void graficarBarras(PanelGrafica pnlGrafica,
                                      Map<String, Double> datos,
                                      String titulo) {
        pnlGrafica.setDatos(datos, titulo);
    }

    public static void mostrarEstadisticas(JPanel pnlEstadisticas,
                                            List<Temperatura> datos,
                                            LocalDate fecha) {
        var datosFecha = datos.stream()
                .filter(t -> t.fecha().equals(fecha))
                .toList();

        double promedio = datosFecha.stream().mapToDouble(Temperatura::temperatura).average().orElse(0);
        double max = datosFecha.stream().mapToDouble(Temperatura::temperatura).max().orElse(0);
        double min = datosFecha.stream().mapToDouble(Temperatura::temperatura).min().orElse(0);

        pnlEstadisticas.removeAll();
        pnlEstadisticas.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;

        Map<String, String> estadisticas = Map.of(
                "Fecha:", fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                "Ciudades:", String.valueOf(datosFecha.size()),
                "Promedio:", String.format("%.1f C", promedio),
                "Maximo:", String.format("%.1f C", max),
                "Minimo:", String.format("%.1f C", min)
        );

        gbc.gridy = 0;
        estadisticas.forEach((clave, valor) -> {
            gbc.gridx = 0;
            pnlEstadisticas.add(new JLabel(clave), gbc);
            gbc.gridx = 1;
            pnlEstadisticas.add(new JLabel(valor), gbc);
            gbc.gridy++;
        });

        pnlEstadisticas.revalidate();
        pnlEstadisticas.repaint();
    }
}