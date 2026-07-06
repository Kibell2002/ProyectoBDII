package view.widgets;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class CNotificationLabel extends JPanel {

    public CNotificationLabel(String text, String time) {

        setOpaque(false);
        setLayout(new BorderLayout(15, 0));

        setPreferredSize(new Dimension(0, 120));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        setMinimumSize(new Dimension(0, 120));

        Icon icon = new ImageIcon(
                new ImageIcon("assets/icons/bell.png")
                        .getImage()
                        .getScaledInstance(
                                42,
                                42,
                                Image.SCALE_SMOOTH
                        )
        );

        JLabel iconLabel = new JLabel(icon);

        JLabel textLabel = new JLabel(
                "<html>" + text + "</html>"
        );

        textLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        18
                )
        );

        textLabel.setForeground(
                Color.decode("#34495E")
        );

        JLabel timeLabel = new JLabel(time);

        timeLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        14
                )
        );

        timeLabel.setForeground(
                Color.decode("#B28A56")
        );

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        textPanel.add(textLabel);
        textPanel.add(Box.createVerticalStrut(10));
        textPanel.add(timeLabel);

        add(iconLabel, BorderLayout.WEST);
        add(textPanel, BorderLayout.CENTER);

        setBorder(new EmptyBorder(20, 20, 20, 20));
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        g.setColor(Color.decode("#ECECEC"));

        g.drawLine(
                0,
                getHeight() - 1,
                getWidth(),
                getHeight() - 1
        );
    }
}