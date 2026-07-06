package view.widgets;

import javax.swing.*;
import java.awt.*;

public class CDataField extends JPanel {

    public CDataField(
            Icon icon,
            String labelText,
            JComponent input
    ) {

        setOpaque(false);
        setLayout(new BorderLayout(20, 0));

        JPanel labelPanel = new JPanel(new FlowLayout(
                FlowLayout.LEFT,
                10,
                0
        ));

        labelPanel.setOpaque(false);
        labelPanel.setPreferredSize(
                new Dimension(280, 50)
        );

        JLabel iconLabel = new JLabel(icon);

        JLabel textLabel = new JLabel(labelText);

        textLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        24
                )
        );

        textLabel.setForeground(
                Color.decode("#1E5573")
        );

        labelPanel.add(iconLabel);
        labelPanel.add(textLabel);

        add(labelPanel, BorderLayout.WEST);
        add(input, BorderLayout.CENTER);
    }
}