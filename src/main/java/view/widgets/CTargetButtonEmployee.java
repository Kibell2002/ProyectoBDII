package view.widgets;

import model.entity.Employee;

import javax.swing.*;
import java.awt.*;

public class CTargetButtonEmployee extends JButton {

    private final Employee employee;

    private boolean hover;
    private boolean selected;

    public CTargetButtonEmployee(Employee employee) {

        this.employee = employee;

        setPreferredSize(new Dimension(220, 260));

        setBorderPainted(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setOpaque(false);

        setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        addActionListener(e -> {

            selected = !selected;

            repaint();
        });

        addMouseListener(new java.awt.event.MouseAdapter() {

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {

                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {

                hover = false;
                repaint();
            }
        });
    }

    public boolean isSelectedCard() {

        return selected;
    }

    public Employee getEmployee() {

        return employee;
    }

    @Override
    protected void paintComponent(Graphics g) {

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        Color background;

        if (selected) {

            background = Color.decode("#EEF6FB");
        }
        else if (hover) {

            background = Color.decode("#FAFAFA");
        }
        else {

            background = Color.WHITE;
        }

        g2.setColor(background);

        g2.fillRoundRect(
                0,
                0,
                getWidth(),
                getHeight(),
                18,
                18
        );

        g2.setColor(Color.decode("#E6E6E6"));

        g2.drawRoundRect(
                0,
                0,
                getWidth() - 1,
                getHeight() - 1,
                18,
                18
        );

        paintCheckBox(g2);

        paintPhoto(g2);

        paintName(g2);

        paintPosition(g2);

        g2.dispose();
    }

    private void paintCheckBox(Graphics2D g2) {

        int size = 28;

        int x = getWidth() - size - 12;
        int y = 12;

        g2.setColor(Color.WHITE);

        g2.fillRoundRect(
                x,
                y,
                size,
                size,
                6,
                6
        );

        g2.setColor(Color.BLACK);

        g2.drawRoundRect(
                x,
                y,
                size,
                size,
                6,
                6
        );

        if (selected) {

            g2.setColor(
                    Color.decode("#1E5573")
            );

            g2.fillRoundRect(
                    x,
                    y,
                    size,
                    size,
                    6,
                    6
            );

            g2.setColor(Color.WHITE);

            g2.setFont(
                    new Font(
                            "SansSerif",
                            Font.BOLD,
                            18
                    )
            );

            g2.drawString(
                    "✓",
                    x + 7,
                    y + 20
            );
        }
    }

    private void paintPhoto(Graphics2D g2) {

        Image image = new ImageIcon(
                employee.getImagePath()
        ).getImage();

        int size = 110;

        int x = (getWidth() - size) / 2;
        int y = 20;

        g2.drawImage(
                image,
                x,
                y,
                size,
                size,
                null
        );
    }

    private void paintName(Graphics2D g2) {

        g2.setColor(
                Color.decode("#24496A")
        );

        g2.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        22
                )
        );

        FontMetrics fm = g2.getFontMetrics();

        int textWidth =
                fm.stringWidth(
                        employee.getName()
                );

        g2.drawString(
                employee.getName(),
                (getWidth() - textWidth) / 2,
                165
        );

        g2.setColor(
                Color.decode("#D5B47D")
        );

        g2.drawLine(
                45,
                180,
                getWidth() - 45,
                180
        );
    }

    private void paintPosition(Graphics2D g2) {

        g2.setColor(
                Color.decode("#C29A61")
        );

        g2.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        18
                )
        );

        FontMetrics fm = g2.getFontMetrics();

        int textWidth =
                fm.stringWidth(
                        employee.getPosition()
                );

        g2.drawString(
                employee.getPosition(),
                (getWidth() - textWidth) / 2,
                215
        );
    }
}