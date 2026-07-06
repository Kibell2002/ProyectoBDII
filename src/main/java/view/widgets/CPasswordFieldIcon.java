package view.widgets;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class CPasswordFieldIcon extends CPasswordField {

    public CPasswordFieldIcon(Icon icon, String placeholder) {

        super(placeholder);

        remove(passwordField);

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setBorder(new EmptyBorder(0, 15, 0, 15));

        JPanel leftPanel = new JPanel();
        leftPanel.setOpaque(false);
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.X_AXIS));

        leftPanel.add(iconLabel);
        leftPanel.add(createSeparator());

        passwordField.setBorder(new EmptyBorder(0, 15, 0, 15));

        add(leftPanel, BorderLayout.WEST);
        add(passwordField, BorderLayout.CENTER);
    }

    private JPanel createSeparator() {

        JPanel separator = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g;

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(Color.decode("#E5E5E5"));

                int centerX = getWidth() / 2;

                g2.drawLine(
                        centerX,
                        15,
                        centerX,
                        getHeight() - 15
                );
            }
        };

        separator.setOpaque(false);
        separator.setPreferredSize(new Dimension(8, 30));

        return separator;
    }
}