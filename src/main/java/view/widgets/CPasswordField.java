package view.widgets;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class CPasswordField extends JPanel {

    protected final JPasswordField passwordField;
    protected final JButton visibilityButton;
    protected final String placeholder;

    protected boolean passwordVisible;

    private final Icon showIcon;
    private final Icon hideIcon;

    public CPasswordField(String placeholder) {

        this.placeholder = placeholder;

        setOpaque(false);
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(380, 60));

        showIcon = loadIcon("assets/icons/show.png", 20);
        hideIcon = loadIcon("assets/icons/hide.png", 20);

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

        add(passwordField, BorderLayout.CENTER);
        add(visibilityButton, BorderLayout.EAST);
    }

    private void toggleVisibility() {

        if (isPlaceholderVisible()) {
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

    protected boolean isPlaceholderVisible() {

        String value = String.valueOf(passwordField.getPassword());

        return value.equals(placeholder);
    }

    private Icon loadIcon(String path, int size) {

        Image image = new ImageIcon(path)
                .getImage()
                .getScaledInstance(size, size, Image.SCALE_SMOOTH);

        return new ImageIcon(image);
    }

    public String getPasswordText() {

        return isPlaceholderVisible()
                ? ""
                : String.valueOf(passwordField.getPassword());
    }

    public void setPasswordText(String password) {

        if (password == null || password.isBlank()) {

            passwordField.setText(placeholder);
            passwordField.setForeground(Color.decode("#9A9A9A"));
            passwordField.setEchoChar((char) 0);

            passwordVisible = false;
            visibilityButton.setIcon(showIcon);

            return;
        }

        passwordField.setText(password);
        passwordField.setForeground(Color.decode("#333333"));

        if (!passwordVisible) {
            passwordField.setEchoChar('•');
        }
    }

    public JPasswordField getPasswordField() {
        return passwordField;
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