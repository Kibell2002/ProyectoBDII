package view;

import view.widgets.*;
import model.repository.EmployeeRepository;
import model.repository.AreaRepository;

import javax.swing.*;
import java.awt.*;

public class RegisterEmployeeFrame extends JFrame {

    private CTextField nameField;
    private CTextField dniField;
    private CTextField phoneField;
    private CTextField emailField;
    private CTextField occupationField;
    private CComboBox<AreaRepository.Area> areaField;
    private CDateSelector birthdateSelector;
    private CSelectionGroup genderGroup;

    private CardLayout centerCardLayout;
    private JPanel centerCardPanel;
    private CardLayout footerCardLayout;
    private JPanel footerCardPanel;

    private final EmployeeRepository employeeRepository = new EmployeeRepository();

    public RegisterEmployeeFrame() {

        setTitle("App");
        setSize(1000, 860);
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

        centerCardLayout = new CardLayout();
        centerCardPanel = new JPanel(centerCardLayout);
        centerCardPanel.setOpaque(false);

        JPanel editCenterPanel = new JPanel(new BorderLayout());
        editCenterPanel.setOpaque(false);
        configCenterPanel(editCenterPanel);

        JPanel previewCenterPanel = new JPanel(new BorderLayout());
        previewCenterPanel.setOpaque(false);

        centerCardPanel.add(editCenterPanel, "EDIT");
        centerCardPanel.add(previewCenterPanel, "PREVIEW");

        footerCardLayout = new CardLayout();
        footerCardPanel = new JPanel(footerCardLayout);
        footerCardPanel.setOpaque(false);

        JPanel editFooter = new JPanel();
        configFooterPanel(editFooter);

        JPanel previewFooter = new JPanel();
        configPreviewFooterPanel(previewFooter);

        footerCardPanel.add(editFooter, "EDIT_BUTTONS");
        footerCardPanel.add(previewFooter, "PREVIEW_BUTTONS");

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(centerCardPanel, BorderLayout.CENTER);
        mainPanel.add(footerCardPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    public void configHeaderPanel(JPanel headerPanel) {

        headerPanel.setOpaque(false);
        headerPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        20,
                        40,
                        10,
                        40
                )
        );

        JPanel titleSectionPanel = new JPanel();
        titleSectionPanel.setOpaque(false);
        titleSectionPanel.setLayout(
                new BoxLayout(
                        titleSectionPanel,
                        BoxLayout.Y_AXIS
                )
        );

        JLabel titleLabel = new JLabel("Registro de Empleado");
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 34));
        titleLabel.setForeground(Color.decode("#1E5573"));

        JPanel separatorPanel = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g;

                g2.setColor(Color.decode("#D5B47D"));

                int y = getHeight() / 2;

                g2.drawLine(0, y, getWidth() / 2 - 20, y);

                g2.fillOval(
                        getWidth() / 2 - 5,
                        y - 5,
                        10,
                        10
                );

                g2.drawLine(
                        getWidth() / 2 + 20,
                        y,
                        getWidth(),
                        y
                );
            }
        };

        separatorPanel.setOpaque(false);
        separatorPanel.setPreferredSize(
                new Dimension(
                        750,
                        20
                )
        );

        titleSectionPanel.add(titleLabel);
        titleSectionPanel.add(Box.createVerticalStrut(10));
        titleSectionPanel.add(separatorPanel);

        headerPanel.add(titleSectionPanel);
    }

    public void configCenterPanel(JPanel centerPanel) {

        centerPanel.setOpaque(false);
        centerPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JPanel employeeDataSectionPanel = new JPanel();
        employeeDataSectionPanel.setOpaque(false);
        employeeDataSectionPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        10,
                        60,
                        10,
                        60
                )
        );

        employeeDataSectionPanel.setLayout(
                new GridLayout(
                        7,
                        1,
                        0,
                        10
                )
        );

        nameField = new CTextField("Ingrese nombre y apellidos");
        employeeDataSectionPanel.add(
                new CDataField(
                        new ImageIcon("assets/icons/user.png"),
                        "Nombre y apellidos:",
                        nameField
                )
        );

        dniField = new CTextField("Ingrese DNI");
        employeeDataSectionPanel.add(
                new CDataField(
                        new ImageIcon("assets/icons/dni.png"),
                        "DNI:",
                        dniField
                )
        );

        phoneField = new CTextField("Ingrese teléfono");
        employeeDataSectionPanel.add(
                new CDataField(
                        new ImageIcon("assets/icons/phone.png"),
                        "Teléfono:",
                        phoneField
                )
        );

        emailField = new CTextField("Ingrese correo electrónico");
        employeeDataSectionPanel.add(
                new CDataField(
                        new ImageIcon("assets/icons/mail.png"),
                        "Correo electrónico:",
                        emailField
                )
        );

        occupationField = new CTextField("Ingrese ocupación");
        employeeDataSectionPanel.add(
                new CDataField(
                        new ImageIcon("assets/icons/work.png"),
                        "Ocupación:",
                        occupationField
                )
        );

        AreaRepository areaRepository = new AreaRepository();
        java.util.List<AreaRepository.Area> areas = areaRepository.getAll();
        areaField = new CComboBox<>("Seleccionar Área...", areas);

        employeeDataSectionPanel.add(
                new CDataField(
                        new ImageIcon("assets/icons/area_icon_custom.png"), // non-existent icon path as requested
                        "Área de Trabajo:",
                        areaField
                )
        );

        birthdateSelector = new CDateSelector();
        employeeDataSectionPanel.add(
                new CDataField(
                        new ImageIcon("assets/icons/calendar.png"),
                        "Fecha de nacimiento:",
                        birthdateSelector
                )
        );

        JPanel genderSectionPanel = new JPanel(
                new BorderLayout()
        );

        genderSectionPanel.setOpaque(false);
        genderSectionPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        0,
                        60,
                        0,
                        60
                )
        );

        JPanel genderTitlePanel = new JPanel(
                new BorderLayout()
        );

        genderTitlePanel.setOpaque(false);
        genderTitlePanel.setBorder(
                BorderFactory.createMatteBorder(
                        1,
                        0,
                        0,
                        0,
                        Color.decode("#E5D4AF")
                )
        );

        JLabel genderLabel = new JLabel("Género:");
        genderLabel.setBorder(
                BorderFactory.createEmptyBorder(
                        8,
                        0,
                        8,
                        0
                )
        );

        genderLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        24
                )
        );

        genderLabel.setForeground(
                Color.decode("#1E5573")
        );

        genderTitlePanel.add(
                genderLabel,
                BorderLayout.WEST
        );

        genderGroup =
                new CSelectionGroup(
                        CSelectionGroup.SelectionMode.SINGLE,
                        CSelectionGroup.Orientation.HORIZONTAL
                );

        genderGroup.addOption(
                new CSelectionOption(
                        new ImageIcon("assets/icons/male.png"),
                        "Masculino"
                )
        );

        genderGroup.addOption(
                new CSelectionOption(
                        new ImageIcon("assets/icons/female.png"),
                        "Femenino"
                )
        );

        genderGroup.addOption(
                new CSelectionOption(
                        new ImageIcon("assets/icons/other.png"),
                        "Prefiero no decirlo"
                )
        );

        genderSectionPanel.add(
                genderTitlePanel,
                BorderLayout.NORTH
        );

        genderSectionPanel.add(
                genderGroup,
                BorderLayout.CENTER
        );

        gbc.gridy = 0;
        gbc.weighty = 0.75;
        centerPanel.add(employeeDataSectionPanel, gbc);

        gbc.gridy = 1;
        gbc.weighty = 0.25;
        centerPanel.add(genderSectionPanel, gbc);
    }

    public void configFooterPanel(JPanel footerPanel) {

        footerPanel.setOpaque(false);
        footerPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        15,
                        60,
                        20,
                        60
                )
        );

        footerPanel.setLayout(
                new BorderLayout()
        );

        CButtonBorderIcon backButton =
                new CButtonBorderIcon.Builder(
                        "Retroceder"
                )
                        .withIcon(
                                new ImageIcon(
                                        "assets/icons/back.png"
                                )
                        )
                        .withBorder(
                                CButtonBorderIcon.BorderType.DASHED
                        )
                        .withColors(Color.decode("#000000"),Color.decode("#AACCE3"))
                        .build();

        CButtonBorderIcon nextButton =
                new CButtonBorderIcon.Builder(
                        "Siguiente"
                )
                        .withIcon(
                                new ImageIcon(
                                        "assets/icons/next.png"
                                )
                        )
                        .withIconPosition(
                                CButtonBorderIcon.IconPosition.RIGHT
                        )
                        .build();

        backButton.addActionListener(e -> {
            EmployeesFrame employeesFrame = new EmployeesFrame();
            this.dispose();
        });

        nextButton.addActionListener(e -> {
            String name = nameField.getText();
            String dni = dniField.getText();
            String phone = phoneField.getText();
            String email = emailField.getText();
            String occupation = occupationField.getText();
            String birthdate = birthdateSelector.getDateString();
            String gender = genderGroup.getSelectedOptionText();
            AreaRepository.Area area = areaField.getSelectedItem();

            if (name == null || name.isBlank()) {
                JOptionPane.showMessageDialog(this, "Por favor, ingrese el nombre y apellidos.");
                return;
            }
            if (dni == null || dni.isBlank()) {
                JOptionPane.showMessageDialog(this, "Por favor, ingrese el DNI.");
                return;
            }
            if (occupation == null || occupation.isBlank()) {
                JOptionPane.showMessageDialog(this, "Por favor, ingrese la ocupación.");
                return;
            }
            if (area == null) {
                JOptionPane.showMessageDialog(this, "Por favor, seleccione un área.");
                return;
            }
            if (birthdate == null || birthdate.isBlank()) {
                JOptionPane.showMessageDialog(this, "Por favor, seleccione su fecha de nacimiento.");
                return;
            }

            // Build and display the preview screen
            buildPreviewPanel(name, dni, phone, email, occupation, area, birthdate, gender);

            // Swap cards to preview view
            centerCardLayout.show(centerCardPanel, "PREVIEW");
            footerCardLayout.show(footerCardPanel, "PREVIEW_BUTTONS");
        });

        footerPanel.add(
                backButton,
                BorderLayout.WEST
        );

        footerPanel.add(
                nextButton,
                BorderLayout.EAST
        );
    }

    public void configPreviewFooterPanel(JPanel footerPanel) {

        footerPanel.setOpaque(false);
        footerPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        15,
                        60,
                        20,
                        60
                )
        );

        footerPanel.setLayout(
                new BorderLayout()
        );

        CButtonBorderIcon modifyButton =
                new CButtonBorderIcon.Builder(
                        "Modificar"
                )
                        .withIcon(
                                new ImageIcon(
                                        "assets/icons/back.png"
                                )
                        )
                        .withBorder(
                                CButtonBorderIcon.BorderType.DASHED
                        )
                        .withColors(Color.decode("#000000"),Color.decode("#AACCE3"))
                        .build();

        CButtonBorderIcon confirmButton =
                new CButtonBorderIcon.Builder(
                        "Confirmar"
                )
                        .withIcon(
                                new ImageIcon(
                                        "assets/icons/next.png"
                                )
                        )
                        .withIconPosition(
                                CButtonBorderIcon.IconPosition.RIGHT
                        )
                        .build();

        modifyButton.addActionListener(e -> {
            centerCardLayout.show(centerCardPanel, "EDIT");
            footerCardLayout.show(footerCardPanel, "EDIT_BUTTONS");
        });

        confirmButton.addActionListener(e -> {
            String name = nameField.getText();
            String dni = dniField.getText();
            String phone = phoneField.getText();
            String email = emailField.getText();
            String occupation = occupationField.getText();
            String birthdate = birthdateSelector.getDateString();
            String gender = genderGroup.getSelectedOptionText();
            AreaRepository.Area area = areaField.getSelectedItem();

            int areaId = area != null ? area.getId() : 1;

            boolean saved = employeeRepository.saveWithTransaction(name, dni, phone, email, occupation, birthdate, gender, areaId);
            if (saved) {
                JOptionPane.showMessageDialog(this, "Empleado registrado con éxito.\n¡Cuenta de usuario creada automáticamente!");
                EmployeesFrame employeesFrame = new EmployeesFrame();
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Error al registrar el empleado. Verifique si el DNI ya existe y la fecha es correcta.");
            }
        });

        footerPanel.add(
                modifyButton,
                BorderLayout.WEST
        );

        footerPanel.add(
                confirmButton,
                BorderLayout.EAST
        );
    }

    private void buildPreviewPanel(String name, String dni, String phone, String email, String occupation, AreaRepository.Area area, String birthdate, String gender) {
        JPanel previewCenterPanel = (JPanel) centerCardPanel.getComponent(1);
        previewCenterPanel.removeAll();
        previewCenterPanel.setLayout(new BorderLayout());

        JPanel previewCard = new JPanel();
        previewCard.setOpaque(false);
        previewCard.setLayout(new BoxLayout(previewCard, BoxLayout.Y_AXIS));
        previewCard.setBorder(BorderFactory.createEmptyBorder(20, 60, 20, 60));

        JLabel titleLabel = new JLabel("Confirmar Datos del Empleado");
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        titleLabel.setForeground(Color.decode("#1E5573"));

        JLabel subtitleLabel = new JLabel("Por favor, verifique que la información sea correcta antes de registrar.");
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));
        subtitleLabel.setForeground(Color.decode("#555555"));

        // Clean, borderless grid showing label and text value underneath
        JPanel dataGrid = new JPanel(new GridLayout(4, 2, 30, 25));
        dataGrid.setOpaque(false);
        dataGrid.setBorder(BorderFactory.createEmptyBorder(30, 0, 20, 0));

        Icon genderIcon = new ImageIcon("assets/icons/other.png");
        if ("Masculino".equalsIgnoreCase(gender)) {
            genderIcon = new ImageIcon("assets/icons/male.png");
        } else if ("Femenino".equalsIgnoreCase(gender)) {
            genderIcon = new ImageIcon("assets/icons/female.png");
        }

        dataGrid.add(new CPreviewField(new ImageIcon("assets/icons/user.png"), "Nombre y Apellidos", name));
        dataGrid.add(new CPreviewField(new ImageIcon("assets/icons/dni.png"), "Número de DNI", dni));
        dataGrid.add(new CPreviewField(new ImageIcon("assets/icons/phone.png"), "Teléfono", phone));
        dataGrid.add(new CPreviewField(new ImageIcon("assets/icons/mail.png"), "Correo Electrónico", email));
        dataGrid.add(new CPreviewField(new ImageIcon("assets/icons/work.png"), "Cargo / Ocupación", occupation));
        dataGrid.add(new CPreviewField(new ImageIcon("assets/icons/area_icon_custom.png"), "Área Organizacional", area != null ? area.getName() : "Sin asignar"));
        dataGrid.add(new CPreviewField(new ImageIcon("assets/icons/calendar.png"), "Fecha de Nacimiento", birthdate));
        dataGrid.add(new CPreviewField(genderIcon, "Género Seleccionado", gender));

        previewCard.add(titleLabel);
        previewCard.add(Box.createVerticalStrut(5));
        previewCard.add(subtitleLabel);
        previewCard.add(Box.createVerticalStrut(15));
        previewCard.add(dataGrid);

        previewCenterPanel.add(previewCard, BorderLayout.CENTER);
        previewCenterPanel.revalidate();
        previewCenterPanel.repaint();
    }

    /**
     * Helper subclass for clean presentation of confirmation data (text directly under label with offsets)
     */
    private static class CPreviewField extends JPanel {
        public CPreviewField(Icon icon, String labelText, String valueText) {
            setOpaque(false);
            setLayout(new BorderLayout(5, 2));

            JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            header.setOpaque(false);
            
            JLabel iconLabel = new JLabel(icon);
            JLabel label = new JLabel(labelText);
            label.setFont(new Font("SansSerif", Font.BOLD, 15));
            label.setForeground(Color.decode("#1E5573"));

            header.add(iconLabel);
            header.add(label);

            JLabel value = new JLabel(valueText == null || valueText.isBlank() ? "No especificado" : valueText);
            value.setFont(new Font("SansSerif", Font.PLAIN, 18));
            value.setForeground(Color.decode("#333333"));
            // Left margin of 44px aligns the value text under the label text, skipping the icon spacing
            value.setBorder(BorderFactory.createEmptyBorder(0, 44, 0, 0));

            add(header, BorderLayout.NORTH);
            add(value, BorderLayout.CENTER);
        }
    }
}