package view.widgets;

import javax.swing.*;
import java.awt.*;

public class CSeparatorTitle extends JPanel {

    public CSeparatorTitle() {
        setOpaque(false);
        setLayout(new BorderLayout(15, 0));

        JPanel leftLine = createLine();
        JPanel rightLine = createLine();

        JLabel centerIcon = new JLabel("◆");
        centerIcon.setHorizontalAlignment(SwingConstants.CENTER);
        centerIcon.setForeground(new Color(205, 170, 95));
        centerIcon.setFont(new Font("SansSerif", Font.PLAIN, 12));

        add(leftLine, BorderLayout.WEST);
        add(centerIcon, BorderLayout.CENTER);
        add(rightLine, BorderLayout.EAST);
    }

    private JPanel createLine() {
        JPanel panel = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(205, 170, 95));
                g2.fillRoundRect(
                        0,
                        getHeight() / 2 - 1,
                        getWidth(),
                        2,
                        2,
                        2
                );
            }
        };

        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(120, 10));

        return panel;
    }
}