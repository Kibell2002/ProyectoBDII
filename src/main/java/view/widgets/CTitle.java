package view.widgets;

import javax.swing.*;
import java.awt.*;

public class CTitle extends JLabel {

    public CTitle(String text) {

        super(text, CENTER);

        setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        34));

        setForeground(
                new Color(
                        20,
                        84,
                        122));
    }
}