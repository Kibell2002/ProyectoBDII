package view.widgets;

import javax.swing.*;
import java.awt.*;

public class CLabel extends JLabel {
    public CLabel(String text) {
        super(text);
        setForeground(Color.WHITE);
        setFont(new Font("Segoe UI", Font.BOLD, 14));
    }
}
