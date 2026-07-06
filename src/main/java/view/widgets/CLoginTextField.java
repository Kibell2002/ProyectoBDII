package view.widgets;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class CLoginTextField extends JPanel {

    private final JTextField textField;

    private final String placeholder;

    public CLoginTextField(Icon leftIcon, String placeholder) {

        this.placeholder = placeholder;

        setOpaque(false);
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(380, 60));

        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setOpaque(false);

        JLabel iconLabel = new JLabel(leftIcon);
        iconLabel.setBorder(new EmptyBorder(0, 15, 0, 15));

        JPanel leftPanel = new JPanel();
        leftPanel.setOpaque(false);
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.X_AXIS));

        leftPanel.add(iconLabel);
        leftPanel.add(createSeparator());

        textField = new JTextField();
        textField.setOpaque(false);
        textField.setBorder(new EmptyBorder(0, 15, 0, 15));
        textField.setFont(new Font("SansSerif", Font.PLAIN, 15));
        textField.setForeground(Color.decode("#9A9A9A"));
        textField.setText(placeholder);

        addPlaceholderBehavior();

        contentPanel.add(leftPanel, BorderLayout.WEST);
        contentPanel.add(textField, BorderLayout.CENTER);

        add(contentPanel, BorderLayout.CENTER);
    }

    private void addPlaceholderBehavior() {

        textField.addFocusListener(new FocusAdapter() {

            @Override
            public void focusGained(FocusEvent e) {

                if (textField.getText().equals(placeholder)) {

                    textField.setText("");
                    textField.setForeground(Color.decode("#333333"));
                }
            }

            @Override
            public void focusLost(FocusEvent e) {

                if (textField.getText().trim().isEmpty()) {

                    textField.setText(placeholder);
                    textField.setForeground(Color.decode("#9A9A9A"));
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

    private boolean isPlaceholderVisible() {
        return textField.getText().equals(placeholder);
    }

    public String getText() {
        return isPlaceholderVisible()
                ? ""
                : textField.getText();
    }

    public void setText(String text) {

        if (text == null || text.isBlank()) {

            textField.setText(placeholder);
            textField.setForeground(Color.decode("#9A9A9A"));
            return;
        }

        textField.setText(text);
        textField.setForeground(Color.decode("#333333"));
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