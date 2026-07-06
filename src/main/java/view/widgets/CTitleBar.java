package view.widgets;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class CTitleBar extends JPanel {

    private static final String APP_TITLE = "";
    private static final String APP_ICON = "assets/icons/app.png";
    private static final String CLOSE_ICON = "assets/icons/close.png";
    private static final String MAXIMIZE_ICON = "assets/icons/maximize.png";
    private static final String MINIMIZE_ICON = "assets/icons/minimize.png";

    private final JFrame frame;

    private Point clickPoint;

    public CTitleBar(JFrame frame, WindowButton... buttons) {
        this.frame = frame;

        Set<WindowButton> enabledButtons =
                new HashSet<>(Arrays.asList(buttons));

        setLayout(new BorderLayout());
        setBackground(Color.decode("#ebe1d1"));
        setPreferredSize(new Dimension(0, 42));

        createDragSupport();

        add(createLeftPanel(), BorderLayout.WEST);
        add(createRightPanel(enabledButtons), BorderLayout.EAST);
    }

    private JPanel createLeftPanel() {
        JPanel panel = new JPanel();

        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(0, 12, 0, 0));

        panel.setLayout(
                new BoxLayout(
                        panel,
                        BoxLayout.X_AXIS
                )
        );

        JLabel iconLabel =
                new JLabel(loadIcon(APP_ICON, 18));

        JLabel titleLabel =
                new JLabel(APP_TITLE);

        titleLabel.setForeground(Color.WHITE);

        titleLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        13
                )
        );

        panel.add(iconLabel);
        panel.add(Box.createHorizontalStrut(8));
        panel.add(titleLabel);

        return panel;
    }

    private JPanel createRightPanel(Set<WindowButton> buttons) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));

        panel.setOpaque(false);

        if (buttons.contains(WindowButton.MINIMIZE)) {
            panel.add(createMinimizeButton());
        }

        if (buttons.contains(WindowButton.MAXIMIZE)) {
            panel.add(createMaximizeButton());
        }

        if (buttons.contains(WindowButton.CLOSE)) {
            panel.add(createCloseButton());
        }

        return panel;
    }

    private JButton createMinimizeButton() {
        JButton button =
                createButton(
                        loadIcon(MINIMIZE_ICON, 14)
                );

        button.addActionListener(
                e -> frame.setState(Frame.ICONIFIED)
        );

        return button;
    }

    private JButton createMaximizeButton() {
        JButton button =
                createButton(
                        loadIcon(MAXIMIZE_ICON, 14)
                );

        button.addActionListener(e -> {

            if (frame.getExtendedState() == JFrame.MAXIMIZED_BOTH) {
                frame.setExtendedState(JFrame.NORMAL);
            } else {
                frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
            }
        });

        return button;
    }

    private JButton createCloseButton() {
        JButton button =
                createButton(
                        loadIcon(CLOSE_ICON, 14)
                );

        button.addActionListener(
                e -> frame.dispose()
        );

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                button.setOpaque(true);
                button.setBackground(Color.decode("#C42B1C"));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setOpaque(false);
            }
        });

        return button;
    }

    private JButton createButton(Icon icon) {
        JButton button = new JButton(icon);

        button.setFocusable(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);

        button.setPreferredSize(
                new Dimension(42, 42)
        );

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {

                if (button.getBackground().equals(Color.decode("#C42B1C"))) {
                    return;
                }

                button.setOpaque(true);
                button.setBackground(Color.decode("#2B6A8D"));
            }

            @Override
            public void mouseExited(MouseEvent e) {

                if (!button.getBackground().equals(Color.decode("#C42B1C"))) {
                    button.setOpaque(false);
                }
            }
        });

        return button;
    }

    private void createDragSupport() {
        addMouseListener(new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {
                clickPoint = e.getPoint();
            }
        });

        addMouseMotionListener(new MouseAdapter() {

            @Override
            public void mouseDragged(MouseEvent e) {

                int x =
                        frame.getX()
                                + e.getX()
                                - clickPoint.x;

                int y =
                        frame.getY()
                                + e.getY()
                                - clickPoint.y;

                frame.setLocation(x, y);
            }
        });
    }

    private ImageIcon loadIcon(String path, int size) {
        Image image =
                new ImageIcon(path)
                        .getImage()
                        .getScaledInstance(
                                size,
                                size,
                                Image.SCALE_SMOOTH
                        );

        return new ImageIcon(image);
    }
}