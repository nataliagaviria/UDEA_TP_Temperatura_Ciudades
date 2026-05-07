package view;

import controladores.TemperaturaController;
import model.Temperatura;
import service.LectorCSV;
import service.ProcesadorTemperaturas;
import view.panels.PanelFiltros;
import view.panels.PanelGrafica;
import view.panels.PanelResultados;
import view.panels.PanelTabla;

import java.util.Comparator;
import java.util.stream.Collectors;

import java.util.Set; 
import java.util.stream.Collectors;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class VentanaPrincipal extends JFrame {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String[] RUTAS = {
        "temperaturasApp/temperaturasApp/temperaturas.csv",
        "temperaturasApp/temperaturas.csv", "temperaturas.csv", "src/temperaturas.csv"
    };

    // ATRIBUTOS
    private List<Temperatura> datos;
    private final ProcesadorTemperaturas proc = new ProcesadorTemperaturas();
    private PanelTabla tabla;
    private PanelResultados resultados;
    private PanelGrafica panelGrafica;
    private JPanel panelAnalisis;
    private JTabbedPane pestanas;
    private PanelFiltros panelFiltros;

  

    public VentanaPrincipal() {
        setTitle("Temperaturas ");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 900);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(255, 250, 252));

        Font emojiFont = new Font("Segoe UI Emoji", Font.PLAIN, 14);
        UIManager.put("Label.font", emojiFont);
        UIManager.put("Button.font", emojiFont);
        UIManager.put("ComboBox.font", emojiFont);
        UIManager.put("TextArea.font", new Font("Segoe UI Emoji", Font.PLAIN, 12));
        UIManager.put("TabbedPane.font", emojiFont);
        UIManager.put("TitledBorder.font", new Font("Segoe UI Emoji", Font.BOLD, 12));

        // Componentes principales
        tabla = new PanelTabla();
        resultados = new PanelResultados();
        panelGrafica = new PanelGrafica();

        pestanas = new JTabbedPane(JTabbedPane.TOP);
        pestanas.addTab("📝 Resultados", resultados);
        pestanas.addTab("📊 Gráfica", panelGrafica);

        panelFiltros = new PanelFiltros();
        panelFiltros.addEjecutarListener(e -> ejecutar());
        // ELIMINA si existe: panelFiltros.addFechaSelectionListener(...);

        // Panel de análisis: filtros arriba, pestañas abajo
        panelAnalisis = new JPanel(new BorderLayout(5, 5));
        panelAnalisis.setOpaque(false);
        panelAnalisis.add(panelFiltros, BorderLayout.NORTH);
        panelAnalisis.add(pestanas, BorderLayout.CENTER);
        panelAnalisis.setPreferredSize(new Dimension(0, 400));  // ← ALTURA FIJA
        panelAnalisis.setVisible(false);

        // BARRA SUPERIOR DE BOTONES 
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        top.setOpaque(false);

        JButton btnCargar = crearBoton("📁 Cargar CSV", new Color(255, 218, 185));
        JButton btnAnalizar = crearBoton("🔍 Analizar", new Color(255, 209, 220));
        JButton btnInicio = crearBoton("🏠 Inicio", new Color(230, 230, 250));

        btnCargar.addActionListener(e -> cargarCSV());
        btnAnalizar.addActionListener(e -> mostrarAnalisis());
        btnInicio.addActionListener(e -> ocultarTodo());

        top.add(btnCargar);
        top.add(btnAnalizar);
        top.add(btnInicio);

        // Panel central: botones + tabla
        JPanel panelCentral = new JPanel(new BorderLayout(5, 5));
        panelCentral.setOpaque(false);
        panelCentral.add(top, BorderLayout.NORTH);
        panelCentral.add(tabla, BorderLayout.CENTER);

        // Layout principal
        JPanel contenido = new JPanel(new BorderLayout(10, 10));
        contenido.setBackground(new Color(255, 250, 252));
        contenido.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        contenido.add(crearBanner(), BorderLayout.NORTH);
        contenido.add(panelCentral, BorderLayout.CENTER);
        contenido.add(panelAnalisis, BorderLayout.SOUTH);

        add(contenido);
        cargarAuto();
    }

    private JButton crearBoton(String texto, Color fondo) {
        JButton b = new JButton(texto);
        b.setBackground(fondo);
        b.setForeground(new Color(219, 112, 147));
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JPanel crearBanner() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(230, 230, 250));
        p.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        
        // Título con emoji (dentro de la ventana, donde SÍ funciona la fuente)
        JLabel titulo = new JLabel("🌡🌞 Temperaturas de ciudades de Colombia 🏙🌆 ", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI Emoji", Font.BOLD, 24));
        titulo.setForeground(new Color(219, 112, 147));
        
        p.add(titulo, BorderLayout.CENTER);
        return p;
    }

    private void mostrarAnalisis() {
        panelAnalisis.setVisible(true);
        revalidate();
        repaint();
    }

    private void ocultarTodo() {
        panelAnalisis.setVisible(false);
        revalidate();
        repaint();
    }

    private void ejecutar() {
        try {
            if (panelFiltros.getModo() == 0) {
                procesarRango();
            } else {
                procesarFecha();
            }
            revalidate();
            repaint();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
        }
    }

    private void cargarAuto() {
        for (String ruta : RUTAS) {
            File f = new File(ruta);
            if (f.exists()) {
                cargar(f);
                return;
            }
        }
        resultados.mostrarResultados("🌸 Bienvenida\n\n⚠️ Use ' Cargar CSV'");
    }

    private void cargarCSV() {
        for (String ruta : RUTAS) {
            File f = new File(ruta);
            if (f.exists()) {
                cargar(f);
                return;
            }
        }
        JFileChooser ch = new JFileChooser();
        ch.setCurrentDirectory(new File("."));
        ch.setFileFilter(new FileNameExtensionFilter("CSV", "csv"));
        if (ch.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            cargar(ch.getSelectedFile());
        }
    }

    private void cargar(File f) {
        try {
            datos = LectorCSV.leerTemperaturas(f.toPath());
            tabla.actualizarDatos(datos);
            resultados.mostrarResultados(
                "✅ " + datos.size() + " registros | 🏙️ " +
                datos.stream().map(Temperatura::ciudad).distinct().count() + " ciudades"
            );

            // GRÁFICA AUTOMÁTICA
            Map<String, Double> promTodos = datos.stream()
                .collect(Collectors.groupingBy(
                    Temperatura::ciudad,
                    Collectors.averagingDouble(Temperatura::temperatura)
                ));
            TemperaturaController.graficarBarras(panelGrafica, promTodos, "Todas las ciudades cargadas");

            // NUEVO: Pasar fechas únicas al combo de PanelFiltros
            Set<String> fechasUnicas = datos.stream()
                .map(t -> t.fecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .collect(Collectors.toSet());
            panelFiltros.setFechasDisponibles(fechasUnicas);

        } catch (Exception e) {
            resultados.mostrarResultados("❌ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

     private void procesarRango() {
        if (!validarDatos()) return;

        LocalDate d = panelFiltros.getFechaDesde();
        LocalDate h = panelFiltros.getFechaHasta();

        if (d == null || h == null) {
            JOptionPane.showMessageDialog(this, "⚠️ Escriba fechas válidas (dd/MM/yyyy)");
            return;
        }
        if (d.isAfter(h)) {
            JOptionPane.showMessageDialog(this, "❌ 'Desde' debe ser anterior a 'Hasta'");
            return;
        }


        var fil = proc.datosFiltrados(datos, d, h);
        
        if (fil.isEmpty()) {
            resultados.mostrarResultados("⚠️ No hay datos para el rango seleccionado:\n" + d.format(FMT) + " → " + h.format(FMT));
            TemperaturaController.graficarBarras(panelGrafica, Map.of(), "Sin datos");
            pestanas.setSelectedIndex(0);
            return;
        }
        
        var prom = proc.promediosPorCiudad(datos, d, h);

        tabla.actualizarDatos(fil);

        StringBuilder sb = new StringBuilder();
        sb.append("📊 RANGO: ").append(d.format(FMT)).append(" → ").append(h.format(FMT)).append("\n\n");
        prom.entrySet().stream()
            .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
            .forEach(e -> sb.append(String.format("%-15s %6.1f°C%n", e.getKey(), e.getValue())));
        resultados.mostrarResultados(sb.append("\n📋 ").append(fil.size()).append(" registros").toString());

        TemperaturaController.graficarBarras(panelGrafica, prom, d.format(FMT) + " -> " + h.format(FMT));
        pestanas.setSelectedIndex(1);
    }

    private void procesarFecha() {
        if (!validarDatos()) return;

        LocalDate f = panelFiltros.getFechaEspecifica();
        if (f == null) {
            JOptionPane.showMessageDialog(this, "⚠️ Fecha inválida");
            return;
        }

        var datosFecha = datos.stream().filter(t -> t.fecha().equals(f)).toList();
        if (datosFecha.isEmpty()) {
            resultados.mostrarResultados("⚠️ No hay datos para la fecha: " + f.format(FMT));
            TemperaturaController.graficarBarras(panelGrafica, java.util.Map.of(), "Sin datos: " + f.format(FMT));
            pestanas.setSelectedIndex(0);
            return;
        }

        var max = proc.ciudadMasCalurosa(datos, f);
        var min = proc.ciudadMenosCalurosa(datos, f);

        var max = proc.ciudadMasCalurosa(datos, f);
        var min = proc.ciudadMenosCalurosa(datos, f);

        StringBuilder sb = new StringBuilder();
        sb.append("📅 FECHA: ").append(f.format(FMT)).append("\n\n");

        max.ifPresent(t -> sb.append("🔥 Más calurosa:  ")
            .append(t.ciudad()).append(" (").append(t.temperatura()).append("°C)\n"));
        min.ifPresent(t -> sb.append("❄️ Menos calurosa: ")
            .append(t.ciudad()).append(" (").append(t.temperatura()).append("°C)\n"));

        sb.append("\n📋 Ciudades:\n");
        datos.stream().filter(t -> t.fecha().equals(f))
            .sorted((a, b) -> Double.compare(b.temperatura(), a.temperatura()))
            .forEach(t -> sb.append(String.format("  %-15s %6.1f°C%n", t.ciudad(), t.temperatura())));

        resultados.mostrarResultados(sb.toString());

        // GENERAR GRÁFICA de la fecha específica
        Map<String, Double> tempsFecha = datos.stream()
            .filter(t -> t.fecha().equals(f))
            .collect(Collectors.toMap(
                Temperatura::ciudad,
                Temperatura::temperatura,
                (a, b) -> a  // en caso de duplicados
            ));
        TemperaturaController.graficarBarras(panelGrafica, tempsFecha, "Fecha: " + f.format(FMT));
        pestanas.setSelectedIndex(1);
    }

    private boolean validarDatos() {
        if (datos == null || datos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Cargue un archivo CSV primero");
            return false;
        }
        return true;
    }

}
