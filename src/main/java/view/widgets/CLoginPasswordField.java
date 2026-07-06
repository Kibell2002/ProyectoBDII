package view.widgets;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class CLoginPasswordField extends JPanel {

    private final JPasswordField passwordField;
    private final JButton visibilityButton;
    private final String placeholder;

    private final Icon showIcon;
    private final Icon hideIcon;

    private boolean passwordVisible;

    public CLoginPasswordField(Icon leftIcon, String placeholder) {

        this.placeholder = placeholder;

        setOpaque(false);
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(380, 60));

        showIcon = loadIcon("assets/icons/show.png", 20);
        hideIcon = loadIcon("assets/icons/hide.png", 20);

        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setOpaque(false);

        JLabel iconLabel = new JLabel(leftIcon);
        iconLabel.setBorder(new EmptyBorder(0, 15, 0, 15));

        JPanel leftPanel = new JPanel();
        leftPanel.setOpaque(false);
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.X_AXIS));

        leftPanel.add(iconLabel);
        leftPanel.add(createSeparator());

        passwordField = new JPasswordField();
        passwordField.setOpaque(false);
        passwordField.setBorder(new EmptyBorder(0, 15, 0, 15));
        passwordField.setFont(new Font("SansSerif", Font.PLAIN, 15));
        passwordField.setForeground(Color.decode("#9A9A9A"));
        passwordField.setText(placeholder);
        passwordField.setEchoChar((char) 0);

        addPlaceholderBehavior();

        visibilityButton = new JButton(showIcon);
        visibilityButton.setFocusPainted(false);
        visibilityButton.setBorderPainted(false);
        visibilityButton.setContentAreaFilled(false);
        visibilityButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        visibilityButton.setBorder(new EmptyBorder(0, 10, 0, 15));

        visibilityButton.addActionListener(e -> toggleVisibility());

        contentPanel.add(leftPanel, BorderLayout.WEST);
        contentPanel.add(passwordField, BorderLayout.CENTER);
        contentPanel.add(visibilityButton, BorderLayout.EAST);

        add(contentPanel, BorderLayout.CENTER);
    }

    private void toggleVisibility() {

        String value = String.valueOf(passwordField.getPassword());

        if (value.equals(placeholder)) {
            return;
        }

        passwordVisible = !passwordVisible;

        if (passwordVisible) {
            passwordField.setEchoChar((char) 0);
            visibilityButton.setIcon(hideIcon);
        }
        else {
            passwordField.setEchoChar('•');
            visibilityButton.setIcon(showIcon);
        }
    }

    private void addPlaceholderBehavior() {

        passwordField.addFocusListener(new FocusAdapter() {

            @Override
            public void focusGained(FocusEvent e) {

                String value = String.valueOf(passwordField.getPassword());

                if (value.equals(placeholder)) {

                    passwordField.setText("");
                    passwordField.setForeground(Color.decode("#333333"));

                    if (!passwordVisible) {
                        passwordField.setEchoChar('•');
                    }
                }
            }

            @Override
            public void focusLost(FocusEvent e) {

                if (passwordField.getPassword().length == 0) {

                    passwordField.setText(placeholder);
                    passwordField.setForeground(Color.decode("#9A9A9A"));
                    passwordField.setEchoChar((char) 0);

                    passwordVisible = false;
                    visibilityButton.setIcon(showIcon);
                }
            }
        });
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

    private Icon loadIcon(String path, int size) {

        Image image = new ImageIcon(path)
                .getImage()
                .getScaledInstance(size, size, Image.SCALE_SMOOTH);

        return new ImageIcon(image);
    }

    public String getPasswordText() {

        String value = String.valueOf(passwordField.getPassword());

        return value.equals(placeholder)
                ? ""
                : value;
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
                18,
                18
        );

        g2.setColor(Color.decode("#D8D8D8"));

        g2.drawRoundRect(
                0,
                0,
                getWidth() - 1,
                getHeight() - 1,
                18,
                18
        );

        g2.dispose();

        super.paintComponent(g);
    }
}