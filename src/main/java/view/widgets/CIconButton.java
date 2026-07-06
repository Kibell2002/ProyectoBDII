package view.widgets;

import javax.swing.*;
import java.awt.*;

public class CIconButton extends JButton {

    private final Icon icon;

    public CIconButton(Icon icon) {

        this.icon = icon;

        setPreferredSize(new Dimension(70, 70));

        setBorderPainted(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g) {

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setColor(Color.decode("#FFF6E4"));

        g2.fillOval(
                0,
                0,
                getWidth(),
                getHeight()
        );

        int x = (getWidth() - icon.getIconWidth()) / 2;
        int y = (getHeight() - icon.getIconHeight()) / 2;

        icon.paintIcon(this, g2, x, y);

        g2.dispose();
    }
}