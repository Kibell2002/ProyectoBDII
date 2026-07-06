package view.widgets;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class CTextClickable extends JLabel {

    public CTextClickable(String text) {

        super(
                "<html><u>"
                        + text
                        + "</u></html>"
        );

        setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        setForeground(
                Color.decode("#C8A46A")
        );

        addMouseListener(
                new MouseAdapter() {

                    @Override
                    public void mouseEntered(MouseEvent e) {

                        setForeground(
                                Color.decode("#B08E57")
                        );
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {

                        setForeground(
                                Color.decode("#C8A46A")
                        );
                    }
                }
        );
    }

    public void addActionListener(ActionListener listener) {

        addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                listener.actionPerformed(
                        new ActionEvent(
                                CTextClickable.this,
                                ActionEvent.ACTION_PERFORMED,
                                getText()
                        )
                );
            }
        });
    }
}