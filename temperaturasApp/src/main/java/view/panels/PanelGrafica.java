package view.panels;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class PanelGrafica extends JPanel {
    private Map<String, Double> datos;
    private String titulo = "";

    public PanelGrafica() {
        setBackground(new Color(255, 250, 252));
        setPreferredSize(new Dimension(500, 300));
    }

    public void setDatos(Map<String, Double> datos, String titulo) {
        this.datos = datos;
        this.titulo = titulo;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (datos == null || datos.isEmpty()) {
            g2.setColor(new Color(100, 100, 100));
            g2.drawString("Sin datos para graficar", 50, 50);
            return;
        }

        // Fondo
        g2.setColor(getBackground());
        g2.fillRect(0, 0, getWidth(), getHeight());

        // Titulo
        g2.setColor(new Color(219, 112, 147));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
        g2.drawString(titulo, 30, 30);

        // Margenes
        int margenIzq = 120, margenInf = 60, margenSup = 50;
        int anchoDisp = getWidth() - margenIzq - 40;
        int altoDisp = getHeight() - margenInf - margenSup;
        double maxTemp = datos.values().stream().mapToDouble(Double::doubleValue).max().orElse(40);
        int numBarras = datos.size();
        int anchoBarra = Math.min(60, anchoDisp / numBarras - 10);
        int espacio = (anchoDisp - numBarras * anchoBarra) / (numBarras + 1);

        // Ejes
        g2.setColor(new Color(200, 200, 200));
        g2.drawLine(margenIzq, margenSup, margenIzq, getHeight() - margenInf);
        g2.drawLine(margenIzq, getHeight() - margenInf, getWidth() - 20, getHeight() - margenInf);

        // Barras
        int i = 0;
        Color[] colores = {
            new Color(255, 182, 193), new Color(221, 160, 221),
            new Color(152, 251, 152), new Color(255, 218, 185),
            new Color(176, 224, 230), new Color(255, 160, 122)
        };

        for (Map.Entry<String, Double> entry : datos.entrySet()) {
            String ciudad = entry.getKey();
            double temp = entry.getValue();
            int altoBarra = (int) ((temp / maxTemp) * altoDisp);
            int x = margenIzq + espacio + i * (anchoBarra + espacio);
            int y = getHeight() - margenInf - altoBarra;

            // Barra
            g2.setColor(colores[i % colores.length]);
            g2.fillRoundRect(x, y, anchoBarra, altoBarra, 8, 8);
            g2.setColor(new Color(219, 112, 147));
            g2.drawRoundRect(x, y, anchoBarra, altoBarra, 8, 8);

            // Valor encima
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.drawString(String.format("%.1f", temp), x + 5, y - 5);

            // Nombre ciudad abajo
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            String nombre = ciudad.length() > 8 ? ciudad.substring(0, 7) + "..." : ciudad;
            g2.drawString(nombre, x, getHeight() - margenInf + 15);

            i++;
        }

        // Eje Y
        g2.setColor(new Color(100, 100, 100));
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        for (int t = 0; t <= maxTemp; t += 5) {
            int y = getHeight() - margenInf - (int) ((t / maxTemp) * altoDisp);
            g2.drawString(t + " C", margenIzq - 30, y + 4);
            g2.drawLine(margenIzq - 5, y, margenIzq, y);
        }
    }
}