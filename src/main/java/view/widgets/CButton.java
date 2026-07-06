package view.widgets;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class CButton extends JButton {

    private Color normalColor = Color.decode("#1E5573");
    private Color hoverColor = Color.decode("#28729A");
    private Color pressedColor = Color.decode("#144059");

    private Color currentColor = normalColor;
    private Color targetColor = normalColor;

    private Timer animationTimer;

    public CButton(String text) {
        super(text);

        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setForeground(Color.WHITE);

        setFont(new Font("SansSerif", Font.BOLD, 16));
        setPreferredSize(new Dimension(350, 55));

        // Animación suave entre colores
        animationTimer = new Timer(15, e -> {
            currentColor = blend(currentColor, targetColor, 0.1f);
            repaint();
            if (currentColor.equals(targetColor)) {
                animationTimer.stop();
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setTargetColor(hoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setTargetColor(normalColor);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                setTargetColor(pressedColor);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (contains(e.getPoint())) {
                    setTargetColor(hoverColor);
                } else {
                    setTargetColor(normalColor);
                }
            }
        });
    }

    private void setTargetColor(Color newColor) {
        targetColor = newColor;
        if (!animationTimer.isRunning()) {
            animationTimer.start();
        }
    }

    private Color blend(Color c1, Color c2, float ratio) {
        int r = (int) (c1.getRed() + ratio * (c2.getRed() - c1.getRed()));
        int g = (int) (c1.getGreen() + ratio * (c2.getGreen() - c1.getGreen()));
        int b = (int) (c1.getBlue() + ratio * (c2.getBlue() - c1.getBlue()));
        return new Color(r, g, b);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(currentColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);

        g2.dispose();
        super.paintComponent(g);
    }
}

