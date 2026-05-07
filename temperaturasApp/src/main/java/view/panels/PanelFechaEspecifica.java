package view.panels;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;


public class PanelFechaEspecifica extends JPanel {
    private final JTextField campoFecha;
    private final JButton btnAnalizar;

    public PanelFechaEspecifica(ActionListener listener) {
        setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        setBorder(BorderFactory.createTitledBorder("📅 Fecha Específica"));

        campoFecha = new JTextField(12);
        campoFecha.setToolTipText("dd/MM/yyyy ej: 01/01/2025");
        btnAnalizar = new JButton("Analizar Día");
        btnAnalizar.addActionListener(listener);

        add(new JLabel("Fecha:"));
        add(campoFecha);
        add(btnAnalizar);
    }

    public String getFechaTexto() { return campoFecha.getText().trim(); }
}
