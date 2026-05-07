package view.panels;

import javax.swing.*;
import java.awt.*;

public class PanelResultados extends JPanel {
    private JTextArea texto;

    public PanelResultados() {
        setLayout(new BorderLayout());
        
        texto = new JTextArea();
        texto.setEditable(false);
        texto.setLineWrap(true);
        texto.setWrapStyleWord(true);
        
        // FUENTE EMOJI para que se vean 🌸 🔥 ❄️ etc.
        texto.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        
        add(new JScrollPane(texto), BorderLayout.CENTER);
    }

    public void mostrarResultados(String resultado) {
        texto.setText(resultado);
        texto.setCaretPosition(0);
    }
}