package view.widgets;

import javax.swing.*;
import java.awt.*;

public class CScrollPane extends JScrollPane {

    public CScrollPane(Component view) {

        super(view);

        setBorder(null);

        setOpaque(false);
        getViewport().setOpaque(false);

        setHorizontalScrollBarPolicy(
                HORIZONTAL_SCROLLBAR_NEVER
        );

        getVerticalScrollBar()
                .setUnitIncrement(18);

        getVerticalScrollBar()
                .setPreferredSize(
                        new Dimension(
                                18,
                                0
                        )
                );

        getVerticalScrollBar()
                .setUI(
                        new CScrollBarUI()
                );
    }
}