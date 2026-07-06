package view;

import view.widgets.*;

import javax.swing.*;
import java.awt.*;

public class HomeFrame extends JFrame {

    public HomeFrame() {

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
        mainPanel.add(new CTitleBar(this, WindowButton.CLOSE, WindowButton.MAXIMIZE, WindowButton.MINIMIZE), BorderLayout.NORTH);

        JPanel leftPanel = new JPanel();
        configLeftPanel(leftPanel);

        JPanel notificationPanel = new JPanel();
        configNotificationPanel(notificationPanel);

        mainPanel.add(leftPanel, BorderLayout.CENTER);
        mainPanel.add(notificationPanel, BorderLayout.EAST);
        add(mainPanel);
    }

    public void configLeftPanel(JPanel leftPanel) {

        leftPanel.setBackground(Color.decode("#F7F7F7"));
        leftPanel.setLayout(new BorderLayout());

        JPanel welcomePanel = new JPanel(new BorderLayout());
        welcomePanel.setBackground(Color.decode("#EAF0F8"));
        welcomePanel.setPreferredSize(new Dimension(0, 180));

        JLabel logoLabel = new JLabel(
                new ImageIcon("assets/icons/logo.png")
        );

        JLabel titleLabel = new JLabel(
                "<html>¡Bienvenido al<br>Sistema Psicológico!</html>"
        );

        titleLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        42
                )
        );

        titleLabel.setForeground(
                Color.decode("#2F4F75")
        );

        welcomePanel.add(logoLabel, BorderLayout.WEST);
        welcomePanel.add(titleLabel, BorderLayout.CENTER);

        JPanel sectionsPanel = new JPanel(
                new GridLayout(
                        2,
                        3,
                        15,
                        15
                )
        );

        sectionsPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        15,
                        15,
                        15,
                        15
                )
        );

        sectionsPanel.setOpaque(false);

        CSectionButton alertButton = new CSectionButton(new ImageIcon("assets/icons/alert.png"), "Alertas");

        CSectionButton areaButton = new CSectionButton(new ImageIcon("assets/icons/area.png"), "Areas");

        CSectionButton employeesSection = new CSectionButton(new ImageIcon("assets/icons/employees.png"), "Empleados");
        employeesSection.addActionListener(e -> {
            EmployeesFrame employeesFrame = new EmployeesFrame();
            this.dispose();
        });

        CSectionButton surveyButton =  new CSectionButton(new ImageIcon("assets/icons/survey.png"), "Encuestas");
        surveyButton.addActionListener(e -> {
            JTextField surveyNameField = new JTextField();
            JTextField formsLinkField = new JTextField("https://forms.gle/dummy");
            JTextField areaIdField = new JTextField(""); // Empty for global
            JTextField senderIdField = new JTextField("1"); // Default user employee_id

            Object[] message = {
                "Nombre de la Encuesta:", surveyNameField,
                "Enlace de Forms:", formsLinkField,
                "ID del Área Destino (Vacío para Global):", areaIdField,
                "ID del Remitente (Empleado):", senderIdField
            };

            int option = JOptionPane.showConfirmDialog(this, message, "Registrar Encuesta (Procedimiento Almacenado)", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                String name = surveyNameField.getText();
                String link = formsLinkField.getText();
                String areaStr = areaIdField.getText();
                String senderStr = senderIdField.getText();

                if (name == null || name.isBlank() || link == null || link.isBlank()) {
                    JOptionPane.showMessageDialog(this, "Nombre y Enlace son campos obligatorios.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Integer areaId = null;
                if (areaStr != null && !areaStr.isBlank()) {
                    try {
                        areaId = Integer.parseInt(areaStr.trim());
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this, "ID del Área debe ser un número entero.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }

                int senderId = 1;
                try {
                    senderId = Integer.parseInt(senderStr.trim());
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "ID del Remitente debe ser un número entero.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                model.repository.ReportRepository repo = new model.repository.ReportRepository();
                boolean success = repo.runRegisterAndNotifySurvey(areaId, name, link, senderId);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Procedimiento Almacenado ejecutado con éxito.\nLa encuesta ha sido registrada y notificada a los participantes en una transacción.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Error al ejecutar el procedimiento en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        CSectionButton historyButton = new CSectionButton(new ImageIcon("assets/icons/history.png"), "Historial");

        CSectionButton resultsButton = new CSectionButton(new ImageIcon("assets/icons/results.png"), "Resultados");
        resultsButton.addActionListener(e -> {
            model.repository.ReportRepository repo = new model.repository.ReportRepository();
            java.util.List<model.repository.ReportRepository.ParticipationReport> reports = repo.getConsolidatedParticipation();
            
            if (reports.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No hay reportes de participación consolidados en la base de datos.", "Reporte Consolidado (Vista)", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            String[] columnNames = {"Área", "Encuesta", "Fecha Envío", "Total Empleados", "Total Respondidos", "Porcentaje Asistencia", "Estado"};
            Object[][] data = new Object[reports.size()][7];
            for (int i = 0; i < reports.size(); i++) {
                model.repository.ReportRepository.ParticipationReport r = reports.get(i);
                data[i][0] = r.getAreaName() != null ? r.getAreaName() : "Global";
                data[i][1] = r.getSurveyName();
                data[i][2] = r.getSendDate();
                data[i][3] = r.getTotalEmployees();
                data[i][4] = r.getTotalResponded();
                data[i][5] = r.getAttendancePercentage();
                data[i][6] = r.getParticipationStatus();
            }

            JTable table = new JTable(data, columnNames);
            table.setFont(new Font("SansSerif", Font.PLAIN, 14));
            table.setRowHeight(24);
            JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.setPreferredSize(new Dimension(800, 300));
            
            JOptionPane.showMessageDialog(this, scrollPane, "Consolidado de Participación (Consultado desde Vista de la BD)", JOptionPane.PLAIN_MESSAGE);
        });


        sectionsPanel.add(alertButton);
        sectionsPanel.add(areaButton);
        sectionsPanel.add(employeesSection);
        sectionsPanel.add(surveyButton);
        sectionsPanel.add(historyButton);
        sectionsPanel.add(resultsButton);

        leftPanel.add(welcomePanel, BorderLayout.NORTH);
        leftPanel.add(sectionsPanel, BorderLayout.CENTER);
    }

    public void configNotificationPanel(JPanel notificationPanel) {

        notificationPanel.setPreferredSize(new Dimension(320, 0));
        notificationPanel.setBackground(Color.decode("#fef9f6"));
        notificationPanel.setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel(new BorderLayout());

        headerPanel.setOpaque(false);
        headerPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        20,
                        25,
                        20,
                        25
                )
        );

        JLabel title = new JLabel("Notificaciones");

        title.setFont(new Font(
                "SansSerif",
                Font.BOLD,
                28
        ));

        title.setForeground(Color.decode("#34495E"));

        headerPanel.add(title);

        JPanel listPanel = new JPanel();

        listPanel.setOpaque(false);
        listPanel.setLayout(
                new BoxLayout(
                        listPanel,
                        BoxLayout.Y_AXIS
                )
        );

        listPanel.add(
                new CNotificationLabel(
                        "Nueva alerta de seguridad detectada",
                        "Hace 10 minutos"
                )
        );

        listPanel.add(
                new CNotificationLabel(
                        "Se registraron dos nuevos empleados",
                        "Hace 1 hora"
                )
        );

        listPanel.add(
                new CNotificationLabel(
                        "Recordatorio: Encuesta mensual pendiente",
                        "Hace 2 horas"
                )
        );

        listPanel.add(Box.createVerticalGlue());

        notificationPanel.add(headerPanel, BorderLayout.NORTH);
        notificationPanel.add(listPanel, BorderLayout.CENTER);
    }
}