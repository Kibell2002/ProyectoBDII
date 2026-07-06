package view.widgets;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

public class CScrollBarUI extends BasicScrollBarUI {

    @Override
    protected void configureScrollBarColors() {

        thumbColor = Color.decode("#C9D9E5");
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {

        return createZeroButton();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {

        return createZeroButton();
    }

    private JButton createZeroButton() {

        JButton button = new JButton();

        button.setPreferredSize(new Dimension(0, 0));

        return button;
    }

    @Override
    protected void paintTrack(
            Graphics g,
            JComponent c,
            Rectangle trackBounds
    ) {

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setColor(
                Color.decode("#EEF3F7")
        );

        g2.fillRoundRect(
                trackBounds.x + 5,
                trackBounds.y,
                8,
                trackBounds.height,
                10,
                10
        );

        g2.dispose();
    }

    @Override
    protected void paintThumb(
            Graphics g,
            JComponent c,
            Rectangle thumbBounds
    ) {

        if (!scrollbar.isEnabled()) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        Color color;

        if (isDragging) {

            color = Color.decode("#8EAEC4");
        }
        else if (isThumbRollover()) {

            color = Color.decode("#A5C0D3");
        }
        else {

            color = Color.decode("#BCD0DF");
        }

        g2.setColor(color);

        g2.fillRoundRect(
                thumbBounds.x + 2,
                thumbBounds.y,
                14,
                thumbBounds.height,
                12,
                12
        );

        g2.dispose();
    }
}