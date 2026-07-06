package view.widgets;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.*;

public class CComboBox<T> extends JPanel {

    private final JComboBox<Object> comboBox;
    private final String placeholder;
    private Color backgroundColor = Color.WHITE;

    public CComboBox(String placeholder, java.util.List<T> items) {
        this.placeholder = placeholder;
        
        setOpaque(false);
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(380, 60));

        comboBox = new JComboBox<>();
        comboBox.addItem(placeholder);
        for (T item : items) {
            comboBox.addItem(item);
        }

        styleComboBox();
        add(comboBox, BorderLayout.CENTER);
    }

    private void styleComboBox() {
        comboBox.setOpaque(false);
        comboBox.setBackground(new Color(0, 0, 0, 0));
        comboBox.setBorder(new EmptyBorder(0, 15, 0, 15));
        comboBox.setFont(new Font("SansSerif", Font.PLAIN, 15));
        comboBox.setFocusable(false);

        comboBox.setRenderer(new DefaultListCellRenderer() {
            private boolean isRenderingSelected = false;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                isRenderingSelected = (index == -1);
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value != null && value.equals(placeholder)) {
                    c.setForeground(Color.decode("#9A9A9A"));
                } else {
                    c.setForeground(Color.decode("#333333"));
                }
                
                // If index is -1, it's rendering the selected item inside the combo box box.
                // We set it to non-opaque to let the parent panel's round rect background show through.
                if (index == -1) {
                    setOpaque(false);
                } else {
                    setOpaque(true);
                    setBackground(isSelected ? Color.decode("#EEF6FB") : backgroundColor);
                }
                
                setBorder(new EmptyBorder(8, 15, 8, 15));
                return c;
            }

            @Override
            public boolean isOpaque() {
                if (isRenderingSelected) {
                    return false;
                }
                return super.isOpaque();
            }
        });

        comboBox.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton button = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(Color.decode("#1E5573"));
                        
                        int size = 5;
                        int cx = getWidth() / 2;
                        int cy = getHeight() / 2 + 1;
                        int[] xPoints = {cx - size, cx + size, cx};
                        int[] yPoints = {cy - size / 2, cy - size / 2, cy + size / 2};
                        g2.fillPolygon(xPoints, yPoints, 3);
                        g2.dispose();
                    }
                };
                button.setBorderPainted(false);
                button.setContentAreaFilled(false);
                button.setFocusPainted(false);
                button.setOpaque(false);
                button.setPreferredSize(new Dimension(30, 60));
                return button;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                // Do nothing to make the combo box rendering completely transparent
                // so it fits inside the parent panel's round rect without overflow.
            }

            @Override
            protected ComboPopup createPopup() {
                return new BasicComboPopup(comboBox) {
                    {
                        if (scroller != null) {
                            scroller.getVerticalScrollBar().setUI(new CScrollBarUI());
                            scroller.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
                            scroller.setBackground(backgroundColor);
                            scroller.getViewport().setBackground(backgroundColor);
                        }
                        setBorder(BorderFactory.createLineBorder(Color.decode("#D8D8D8"), 1));
                        setBackground(backgroundColor);
                    }
                };
            }
        });
    }

    public JComboBox<Object> getComboBox() {
        return comboBox;
    }

    @SuppressWarnings("unchecked")
    public T getSelectedItem() {
        int index = comboBox.getSelectedIndex();
        if (index <= 0) {
            return null;
        }
        return (T) comboBox.getItemAt(index);
    }

    public void setSelectedItem(T item) {
        comboBox.setSelectedItem(item);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(backgroundColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);

        g2.setColor(Color.decode("#D8D8D8"));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);

        g2.dispose();
        super.paintComponent(g);
    }
}
