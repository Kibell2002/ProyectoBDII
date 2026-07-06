package view.widgets;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.*;
import java.util.Calendar;

public class CDateSelector extends JPanel {

    private final JComboBox<Integer> dayCombo;
    private final JComboBox<String> monthCombo;
    private final JComboBox<Integer> yearCombo;
    private Color backgroundColor = Color.WHITE;

    private static final String[] MONTHS = {
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    };

    public CDateSelector() {
        this(Color.WHITE);
    }

    public CDateSelector(Color backgroundColor) {
        this.backgroundColor = backgroundColor;
        
        setOpaque(false);
        setLayout(new GridLayout(1, 3, 10, 0));
        setPreferredSize(new Dimension(380, 60));

        dayCombo = new JComboBox<>();
        for (int i = 1; i <= 31; i++) dayCombo.addItem(i);

        monthCombo = new JComboBox<>(MONTHS);

        yearCombo = new JComboBox<>();
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        for (int i = currentYear; i >= 1940; i--) yearCombo.addItem(i);

        // Add the three selection columns inline
        add(new CDateUnitSelector<>(dayCombo, backgroundColor));
        add(new CDateUnitSelector<>(monthCombo, backgroundColor));
        add(new CDateUnitSelector<>(yearCombo, backgroundColor));

        // Default selections
        dayCombo.setSelectedItem(1);
        monthCombo.setSelectedIndex(0);
        yearCombo.setSelectedItem(2000);
    }

    public void setSelectorBackgroundColor(Color color) {
        this.backgroundColor = color;
        for (Component comp : getComponents()) {
            if (comp instanceof CDateUnitSelector) {
                ((CDateUnitSelector<?>) comp).setBoxBackgroundColor(color);
            }
        }
        repaint();
    }

    public String getDateString() {
        Integer day = (Integer) dayCombo.getSelectedItem();
        int monthIdx = monthCombo.getSelectedIndex() + 1;
        Integer year = (Integer) yearCombo.getSelectedItem();
        
        if (day == null || year == null) {
            return "2000-01-01";
        }
        return String.format("%04d-%02d-%02d", year, monthIdx, day);
    }

    public void setDateString(String dateStr) {
        if (dateStr == null || !dateStr.contains("-")) return;
        try {
            String[] parts = dateStr.split("-");
            int year = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]);
            int day = Integer.parseInt(parts[2]);

            dayCombo.setSelectedItem(day);
            if (month >= 1 && month <= 12) {
                monthCombo.setSelectedIndex(month - 1);
            }
            yearCombo.setSelectedItem(year);
        } catch (Exception e) {
            System.err.println("Error setting date selection: " + e.getMessage());
        }
    }

    /**
     * Inner helper class that styles individual combo boxes to look exactly like round inputs
     */
    private static class CDateUnitSelector<T> extends JPanel {
        private final JComboBox<T> comboBox;
        private Color backgroundColor;

        public CDateUnitSelector(JComboBox<T> combo, Color bg) {
            this.comboBox = combo;
            this.backgroundColor = bg;
            setOpaque(false);
            setLayout(new BorderLayout());

            comboBox.setOpaque(false);
            comboBox.setBackground(new Color(0, 0, 0, 0));
            comboBox.setBorder(new EmptyBorder(0, 10, 0, 10));
            comboBox.setFont(new Font("SansSerif", Font.PLAIN, 15));
            comboBox.setForeground(Color.decode("#333333"));
            comboBox.setFocusable(false);

            comboBox.setRenderer(new DefaultListCellRenderer() {
                private boolean isRenderingSelected = false;

                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                    isRenderingSelected = (index == -1);
                    Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    c.setForeground(Color.decode("#333333"));
                    
                    if (index == -1) {
                        setOpaque(false);
                    } else {
                        setOpaque(true);
                        setBackground(isSelected ? Color.decode("#EEF6FB") : backgroundColor);
                    }
                    
                    setBorder(new EmptyBorder(8, 12, 8, 12));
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
                            
                            int size = 4;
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
                    button.setPreferredSize(new Dimension(18, 60));
                    return button;
                }

                @Override
                public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                    // Do nothing to let the parent's rounded background show through cleanly.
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

            add(comboBox, BorderLayout.CENTER);
        }

        public void setBoxBackgroundColor(Color color) {
            this.backgroundColor = color;
            repaint();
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
}
