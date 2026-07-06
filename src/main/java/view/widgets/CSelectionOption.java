package view.widgets;

import javax.swing.*;
import java.awt.*;

public class CSelectionOption extends JButton {

    private boolean selected;

    private final String text;
    private final Icon icon;

    public CSelectionOption(
            Icon icon,
            String text
    ) {

        this.icon = icon;
        this.text = text;

        setBorderPainted(false);
        setContentAreaFilled(false);
        setFocusPainted(false);

        setPreferredSize(
                new Dimension(
                        260,
                        70
                )
        );
    }

    public void setSelectedState(
            boolean selected
    ) {

        this.selected = selected;

        repaint();
    }

    public boolean isSelectedState() {

        return selected;
    }

    public String getOptionText() {

        return text;
    }

    @Override
    protected void paintComponent(Graphics g) {

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setColor(Color.WHITE);

        g2.fillRoundRect(
                0,
                0,
                getWidth(),
                getHeight(),
                15,
                15
        );

        g2.setColor(
                selected
                        ? Color.decode("#1E5573")
                        : Color.decode("#D9D9D9")
        );

        g2.drawRoundRect(
                0,
                0,
                getWidth() - 1,
                getHeight() - 1,
                15,
                15
        );

        icon.paintIcon(
                this,
                g2,
                15,
                15
        );

        g2.setColor(
                Color.decode("#1E5573")
        );

        g2.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        18
                )
        );

        g2.drawString(
                text,
                70,
                42
        );

        int circleX = getWidth() - 45;

        g2.drawOval(
                circleX,
                20,
                25,
                25
        );

        if (selected) {

            g2.fillOval(
                    circleX + 5,
                    25,
                    15,
                    15
            );
        }

        g2.dispose();
    }
}