package view.widgets;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class CSectionButton extends JPanel {

    private boolean hover;
    private boolean pressed;

    private final JLabel iconLabel;
    private final JLabel textLabel;

    private final List<ActionListener> actionListeners = new ArrayList<>();

    public CSectionButton(Icon icon, String text) {

        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(15, 15, 15, 15));

        iconLabel = new JLabel(icon);
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);

        textLabel = new JLabel(text);
        textLabel.setHorizontalAlignment(SwingConstants.CENTER);
        textLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        textLabel.setForeground(Color.decode("#34495E"));

        JPanel linePanel = new JPanel();
        linePanel.setBackground(Color.decode("#D6BE8A"));
        linePanel.setPreferredSize(new Dimension(40, 3));
        linePanel.setMaximumSize(new Dimension(40, 3));

        JPanel bottomPanel = new JPanel();
        bottomPanel.setOpaque(false);
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));

        textLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        linePanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        bottomPanel.add(textLabel);
        bottomPanel.add(Box.createVerticalStrut(10));
        bottomPanel.add(linePanel);

        add(iconLabel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        MouseAdapter mouseAdapter = new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                pressed = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                pressed = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressed = false;
                repaint();

                if (contains(e.getPoint())) {
                    fireActionEvent();
                }
            }
        };

        addMouseListener(mouseAdapter);
        iconLabel.addMouseListener(mouseAdapter);
        textLabel.addMouseListener(mouseAdapter);
        bottomPanel.addMouseListener(mouseAdapter);
    }

    // add listeners method
    public void addActionListener(ActionListener listener) {
        actionListeners.add(listener);
    }

    private void fireActionEvent() {
        ActionEvent event = new ActionEvent(
                this,
                ActionEvent.ACTION_PERFORMED,
                "SectionButton"
        );
        for (ActionListener listener : actionListeners) {
            listener.actionPerformed(event);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (hover && !pressed) {
            g2.setColor(new Color(0, 0, 0, 15));
            g2.fillRoundRect(3, 5, getWidth() - 6, getHeight() - 3, 20, 20);
        }

        Color backgroundColor;
        if (pressed) {
            backgroundColor = Color.decode("#E8EEF8");
        } else if (hover) {
            backgroundColor = Color.decode("#F4F8FC");
        } else {
            backgroundColor = Color.WHITE;
        }

        int offset = pressed ? 2 : 0;

        g2.setColor(backgroundColor);
        g2.fillRoundRect(0, offset, getWidth(), getHeight() - offset, 20, 20);

        g2.setColor(Color.decode("#E7E7E7"));
        g2.drawRoundRect(0, offset, getWidth() - 1, getHeight() - offset - 1, 20, 20);

        g2.dispose();
        super.paintComponent(g);
    }
}
