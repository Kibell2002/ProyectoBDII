package view;

import model.entity.Employee;
import model.repository.EmployeeRepository;
import view.widgets.*;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class EmployeesFrame extends JFrame {

    private final EmployeeRepository employeeRepository = new EmployeeRepository();
    private JPanel gridPanel;
    private CSearchTextField searchField;

    public EmployeesFrame() {

        setTitle("App");
        setSize(1200, 800);
        setUndecorated(true);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setMainPanel();

        setVisible(true);
    }


    public void setMainPanel() {

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.decode("#F8F7F4"));

        JPanel headerPanel = new JPanel();
        configHeaderPanel(headerPanel);

        JPanel centerPanel = new JPanel();
        configCenterPanel(centerPanel);

        JPanel footerPanel = new JPanel();
        configFooterPanel(footerPanel);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    public void configHeaderPanel(JPanel headerPanel) {

        headerPanel.setBackground(Color.decode("#F8F7F4"));
        headerPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        20,
                        20,
                        10,
                        20
                )
        );

        headerPanel.setLayout(new BorderLayout());

        Icon backIcon = new ImageIcon("assets/icons/backArrow.png");

        CButtonBorderIcon backButton =
                new CButtonBorderIcon.Builder("Retroceder")
                        .withIcon(backIcon)
                        .withBorder(CButtonBorderIcon.BorderType.LINE)
                        .withColors(Color.decode("#1E5573"),Color.decode("#F8F7F4"))
                        .build();
        backButton.setForeground(Color.decode("#000000"));
        backButton.addActionListener(e->{
            HomeFrame homeFrame = new HomeFrame();
            this.dispose();
        });

        JLabel titleLabel = new JLabel("Empleados");

        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 34));
        titleLabel.setForeground(Color.decode("#1E5573"));

        searchField = new CSearchTextField();
        searchField.setPreferredSize(
                new Dimension(
                        280,
                        55
                )
        );

        // Real-time search filter
        searchField.getTextField().getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                loadEmployees(searchField.getText());
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                loadEmployees(searchField.getText());
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                loadEmployees(searchField.getText());
            }
        });

        headerPanel.add(backButton, BorderLayout.WEST);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(searchField, BorderLayout.EAST);
    }

    public void configCenterPanel(JPanel centerPanel) {

        centerPanel.setBackground(Color.decode("#F8F7F4"));
        centerPanel.setLayout(new BorderLayout());

        gridPanel = new JPanel();
        gridPanel.setBackground(Color.decode("#F8F7F4"));
        gridPanel.setLayout(
                new GridLayout(
                        0,
                        4,
                        20,
                        20
                )
        );

        gridPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        15,
                        20,
                        15,
                        20
                )
        );

        loadEmployees(null);

        CScrollPane scrollPane =
                new CScrollPane(gridPanel);

        centerPanel.add(scrollPane, BorderLayout.CENTER);
    }

    private void loadEmployees(String query) {
        gridPanel.removeAll();
        List<Employee> employees = (query == null || query.isBlank())
                ? employeeRepository.getAll()
                : employeeRepository.search(query);

        for (Employee employee : employees) {
            gridPanel.add(
                    new CTargetButtonEmployee(
                            employee
                    )
            );
        }
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    public void configFooterPanel(JPanel footerPanel) {

        footerPanel.setBackground(Color.decode("#F8F7F4"));

        footerPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        10,
                        20,
                        20,
                        20
                )
        );

        footerPanel.setLayout(new BorderLayout());

        Icon addIcon =
                new ImageIcon(
                        "assets/icons/add.png"
                );

        CButtonBorderIcon addButton =
                new CButtonBorderIcon.Builder("Agregar nuevo empleado")
                        .withIcon(addIcon)
                        .withBorder(CButtonBorderIcon.BorderType.DASHED)
                        .withColors(Color.decode("#000000"),Color.decode("#AACCE3"))
                        .build();
        addButton.setForeground(Color.decode("#000000"));

        addButton.addActionListener(e->{
            RegisterEmployeeFrame registerEmployeeFrame = new RegisterEmployeeFrame();
            this.dispose();
        });

        addButton.setPreferredSize(
                new Dimension(
                        350,
                        60
                )
        );

        Icon deleteIcon =
                new ImageIcon(
                        "assets/icons/delete.png"
                );

        CIconButton deleteButton =
                new CIconButton(deleteIcon);

        deleteButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "¿Estás seguro de que deseas eliminar los empleados seleccionados?",
                    "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                boolean deletedAny = false;
                for (Component comp : gridPanel.getComponents()) {
                    if (comp instanceof CTargetButtonEmployee) {
                        CTargetButtonEmployee card = (CTargetButtonEmployee) comp;
                        if (card.isSelectedCard()) {
                            Employee emp = card.getEmployee();
                            employeeRepository.delete(emp.getName(), emp.getPosition());
                            deletedAny = true;
                        }
                    }
                }
                if (deletedAny) {
                    loadEmployees(searchField != null ? searchField.getText() : null);
                    JOptionPane.showMessageDialog(this, "Empleados eliminados con éxito.");
                } else {
                    JOptionPane.showMessageDialog(this, "Por favor, selecciona al menos un empleado para eliminar.");
                }
            }
        });

        footerPanel.add(addButton, BorderLayout.WEST);
        footerPanel.add(deleteButton, BorderLayout.EAST);
    }
}