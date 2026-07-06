package view.widgets;

import javax.swing.*;
import java.awt.*;

public class CAlertDialog {
    private final JDialog dialog;

    public CAlertDialog(JFrame parent, String message) {
        dialog = new JDialog(parent, "Alerta", true);
        dialog.setUndecorated(true);
        dialog.setSize(300, 150);
        dialog.setLocationRelativeTo(parent);

        JLabel label = new JLabel(message, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 15));
        label.setForeground(new Color(25, 118, 210)); // Azul intermedio
        dialog.add(label);

        Timer timer = new Timer(2000, e -> dialog.dispose());
        timer.setRepeats(false);
        timer.start();
    }

    public void showAlert() {
        dialog.setVisible(true);
    }
}
