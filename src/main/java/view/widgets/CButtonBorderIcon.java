package view.widgets;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class CButtonBorderIcon extends JButton {

    public enum IconPosition { LEFT, RIGHT }
    public enum BorderType { LINE, DASHED }
    public enum FillType { FILLED, NO_FILL }

    private IconPosition iconPosition = IconPosition.LEFT; // por defecto
    private BorderType borderType = BorderType.LINE;       // por defecto
    private FillType fillType = FillType.FILLED;           // por defecto
    private Icon buttonIcon;

    private Color borderColor = Color.decode("#1E5573");
    private Color fillColor = Color.decode("#1E5573");

    private Color normalColor = Color.decode("#1E5573");
    private Color hoverColor = Color.decode("#28729A");
    private Color pressedColor = Color.decode("#144059");

    private Color currentFillColor = normalColor;

    // Constructor for builder
    private CButtonBorderIcon(String text) {
        super(text);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setForeground(Color.WHITE);
        setFont(new Font("SansSerif", Font.BOLD, 16));
        setPreferredSize(new Dimension(350, 55));

        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Listener color effects
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                currentFillColor = hoverColor;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                currentFillColor = normalColor;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                currentFillColor = pressedColor;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (contains(e.getPoint())) {
                    currentFillColor = hoverColor;
                } else {
                    currentFillColor = normalColor;
                }
                repaint();
            }
        });
    }

    // Set Colors Method
    public void setBaseColors(Color baseBorder, Color baseFill) {
        this.borderColor = baseBorder;
        this.fillColor = baseFill;

        this.normalColor = baseFill;
        this.hoverColor = baseFill.brighter();
        this.pressedColor = baseFill.darker();

        this.currentFillColor = normalColor;
        repaint();
    }

    // Builder
    public static class Builder {
        private final String text;
        private Icon icon;
        private IconPosition iconPosition = IconPosition.LEFT;
        private BorderType borderType = BorderType.LINE;
        private FillType fillType = FillType.FILLED;
        private Color borderColor;
        private Color fillColor;

        public Builder(String text) {
            this.text = text;
        }

        public Builder withIcon(Icon icon) {
            this.icon = icon;
            return this;
        }

        public Builder withIconPosition(IconPosition pos) {
            this.iconPosition = pos;
            return this;
        }

        public Builder withBorder(BorderType border) {
            this.borderType = border;
            return this;
        }

        public Builder withFill(FillType fill) {
            this.fillType = fill;
            return this;
        }

        public Builder withColors(Color border, Color fill) {
            this.borderColor = border;
            this.fillColor = fill;
            return this;
        }

        public CButtonBorderIcon build() {
            CButtonBorderIcon btn = new CButtonBorderIcon(text);
            btn.buttonIcon = this.icon;
            btn.iconPosition = this.iconPosition;
            btn.borderType = this.borderType;
            btn.fillType = this.fillType;

            if (borderColor != null && fillColor != null) {
                btn.setBaseColors(borderColor, fillColor);
            }

            return btn;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        // Background color
        if (fillType == FillType.FILLED) {
            g2.setColor(currentFillColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
        }

        // border
        g2.setColor(borderColor);
        if (borderType == BorderType.LINE) {
            g2.setStroke(new BasicStroke(2));
        } else {
            float[] dashPattern = {10, 5};
            g2.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT,
                    BasicStroke.JOIN_MITER, 10, dashPattern, 0));
        }
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);

        g2.dispose();

        // Text
        super.paintComponent(g);

        // Icon
        if (buttonIcon != null) {
            int iconY = (getHeight() - buttonIcon.getIconHeight()) / 2;
            int iconX = (iconPosition == IconPosition.LEFT)
                    ? 10
                    : getWidth() - buttonIcon.getIconWidth() - 10;

            buttonIcon.paintIcon(this, g, iconX, iconY);
        }
    }
}
