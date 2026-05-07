package view.panels;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class PanelFiltros extends JPanel {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String[] MESES = {
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    };

    private CardLayout cardLayout;
    private JPanel cards;
    private JComboBox comboModo;
    private JButton btnEjecutar;

    private JComboBox<Integer> cDesDia, cHasDia, cDesAnio, cHasAnio;
    private JComboBox<String> cDesMes, cHasMes;
    private JComboBox<String> comboFechas;
    private JTextField txtFecha;
    private boolean cargandoFechas = false;

    public PanelFiltros() {
        setLayout(new BorderLayout(5, 5));
        setOpaque(false);
        setBorder(BorderFactory.createTitledBorder("Controles"));

        comboModo = new JComboBox(new String[]{"Por Rango", "Por Fecha"});
        comboModo.addActionListener(e -> {
            cardLayout.show(cards, comboModo.getSelectedIndex() == 0 ? "RANGO" : "FECHA");
        });

        btnEjecutar = new JButton("▶ EJECUTAR");
        btnEjecutar.setBackground(new Color(152, 251, 152));
        btnEjecutar.setForeground(new Color(219, 112, 147));
        btnEjecutar.setFocusPainted(false);
        btnEjecutar.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JButton btnLimpiar = new JButton("🧹 LIMPIAR");
        btnLimpiar.setBackground(new Color(255, 218, 185));
        btnLimpiar.setForeground(new Color(219, 112, 147));
        btnLimpiar.setFocusPainted(false);
        btnLimpiar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLimpiar.addActionListener(e -> limpiar());

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        header.setOpaque(false);
        header.add(new JLabel("Modo:"));
        header.add(comboModo);
        header.add(btnEjecutar);
        header.add(btnLimpiar);

        JLabel instrucciones = new JLabel("① Seleccione modo → ② Elija fechas → ③ Presione Ejecutar");
        instrucciones.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        instrucciones.setForeground(new Color(150, 100, 100));

        JPanel headerCompleto = new JPanel(new BorderLayout(5, 5));
        headerCompleto.setOpaque(false);
        headerCompleto.add(header, BorderLayout.NORTH);
        headerCompleto.add(instrucciones, BorderLayout.SOUTH);

        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);
        cards.setOpaque(false);

        cards.add(crearPanelRango(), "RANGO");
        cards.add(crearPanelFecha(), "FECHA");

        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setOpaque(false);
        p.add(headerCompleto, BorderLayout.NORTH);
        p.add(cards, BorderLayout.CENTER);

        add(p, BorderLayout.CENTER);
    }

    private JPanel crearPanelRango() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(new Color(240, 255, 244));
        p.setBorder(BorderFactory.createTitledBorder("Rango de Fechas"));

        cDesDia = comboDia(); cHasDia = comboDia();
        cDesMes = new JComboBox<>(MESES); cHasMes = new JComboBox<>(MESES);
        cDesAnio = comboAnio(); cHasAnio = comboAnio();

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;

        g.gridy = 0;
        g.gridx = 0; p.add(new JLabel("Desde:"), g);
        g.gridx = 1; p.add(cDesDia, g);
        g.gridx = 2; p.add(cDesMes, g);
        g.gridx = 3; p.add(cDesAnio, g);

        g.gridy = 1;
        g.gridx = 0; p.add(new JLabel("Hasta:"), g);
        g.gridx = 1; p.add(cHasDia, g);
        g.gridx = 2; p.add(cHasMes, g);
        g.gridx = 3; p.add(cHasAnio, g);

        return p;
    }

    private JPanel crearPanelFecha() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(new Color(255, 209, 220));
        p.setBorder(BorderFactory.createTitledBorder("Fecha Específica"));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;

        comboFechas = new JComboBox<>();
        comboFechas.setPreferredSize(new Dimension(150, 25));
        comboFechas.addActionListener(e -> {
            if (!cargandoFechas && comboFechas.getSelectedItem() != null) {
                txtFecha.setText((String) comboFechas.getSelectedItem());
            }
        });

        txtFecha = new JTextField("01/01/2025", 12);

        g.gridx = 0; g.gridy = 0;
        p.add(new JLabel("Seleccionar:"), g);
        g.gridx = 1;
        p.add(comboFechas, g);

        g.gridx = 0; g.gridy = 1;
        p.add(new JLabel("O escribir:"), g);
        g.gridx = 1;
        p.add(txtFecha, g);

        return p;
    }

    private JComboBox<Integer> comboDia() {
        Integer[] d = new Integer[31];
        for (int i = 0; i < 31; i++) d[i] = i + 1;
        return new JComboBox<>(d);
    }

    private JComboBox<Integer> comboAnio() {
        return new JComboBox<>(new Integer[]{2010, 2011, 2012, 2013, 2014 ,2015 ,2016 ,2017, 2018, 2019, 2020, 2021, 2022, 2023, 2024, 2025});
    }

    public void setFechasDisponibles(Set<String> fechas) {
        if (comboFechas == null) return;
        cargandoFechas = true;
        comboFechas.removeAllItems();
        List<LocalDate> fechasDate = fechas.stream()
            .map(f -> LocalDate.parse(f, FMT))
            .sorted((a, b) -> b.compareTo(a))
            .collect(Collectors.toList());
        for (LocalDate f : fechasDate) {
            comboFechas.addItem(f.format(FMT));
        }
        if (!fechasDate.isEmpty()) {
            comboFechas.setSelectedIndex(0);
            txtFecha.setText(fechasDate.get(0).format(FMT));
        }
        cargandoFechas = false;
    }

    public void setModo(int modo) {
        comboModo.setSelectedIndex(modo);
        cardLayout.show(cards, modo == 0 ? "RANGO" : "FECHA");
    }

    public void addEjecutarListener(java.awt.event.ActionListener l) {
        btnEjecutar.addActionListener(l);
    }

    public int getModo() {
        return comboModo.getSelectedIndex();
    }

    public LocalDate getFechaDesde() {
        return LocalDate.of(
            (Integer) cDesAnio.getSelectedItem(),
            cDesMes.getSelectedIndex() + 1,
            (Integer) cDesDia.getSelectedItem()
        );
    }

    public LocalDate getFechaHasta() {
        return LocalDate.of(
            (Integer) cHasAnio.getSelectedItem(),
            cHasMes.getSelectedIndex() + 1,
            (Integer) cHasDia.getSelectedItem()
        );
    }

    public LocalDate getFechaEspecifica() {
        try {
            return LocalDate.parse(txtFecha.getText().trim(), FMT);
        } catch (Exception e) {
            return null;
        }
    }

    public void limpiar() {
        comboModo.setSelectedIndex(0);
        cardLayout.show(cards, "RANGO");
        cDesDia.setSelectedIndex(0);
        cDesMes.setSelectedIndex(0);
        cDesAnio.setSelectedIndex(0);
        cHasDia.setSelectedIndex(30);
        cHasMes.setSelectedIndex(11);
        cHasAnio.setSelectedIndex(3);
        txtFecha.setText("01/01/2025");
    }
}