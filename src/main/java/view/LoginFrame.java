package view;

import services.LoginService;
import view.widgets.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.HashMap;
import java.util.Map;

public class LoginFrame extends JFrame {

    private LoginService loginService;

    private CTextFieldIcon userField;
    private CPasswordFieldIcon passField;

    public LoginFrame() {

        setTitle("Login");
        setSize(460, 420);
        setUndecorated(true);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setMainPanel();

        setVisible(true);
    }

    private void setMainPanel() {

        Map<String, String> data = new HashMap<>();
        data.put("2024036334", "75597118");
        data.put("2024020757", "76428711");
        data.put("2024020534", "72365006");

        loginService = new LoginService(data);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.decode("#fcf3e4"));
        mainPanel.add(new CTitleBar(this, WindowButton.CLOSE), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel title = new JLabel("Iniciar Sesión");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setForeground(Color.decode("#1E5573"));

        JLabel separator = new JLabel("────◆────");
        separator.setAlignmentX(Component.CENTER_ALIGNMENT);
        separator.setFont(new Font("SansSerif", Font.PLAIN, 14));
        separator.setForeground(Color.decode("#C8A46A"));

        Icon userIcon = new ImageIcon("assets/icons/user.png");
        Icon lockIcon = new ImageIcon("assets/icons/lock.png");

        userField = new CTextFieldIcon(userIcon, "Usuario");
        userField.setAlignmentX(Component.CENTER_ALIGNMENT);
        userField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        passField = new CPasswordFieldIcon(lockIcon, "Contraseña");
        passField.setAlignmentX(Component.CENTER_ALIGNMENT);
        passField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        CButtonBorderIcon loginButton = new CButtonBorderIcon.Builder("Login").build();
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        getRootPane().setDefaultButton(loginButton);

        loginButton.addActionListener(e -> {
            String user = userField.getText();
            String password = passField.getPasswordText();

            loginButtonAction(user, password);
        });

        JPanel registerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        registerPanel.setOpaque(false);

        JLabel registerLabel = new JLabel("¿Aún no tienes cuenta?");
        registerLabel.setForeground(Color.decode("#555555"));

        CTextClickable registerButton = new CTextClickable("Regístrate");
        registerButton.addActionListener(e -> {
            System.out.println("Accion registerButton");
        });

        registerPanel.add(registerLabel);
        registerPanel.add(registerButton);

        centerPanel.add(title);
        centerPanel.add(Box.createVerticalStrut(8));

        centerPanel.add(separator);
        centerPanel.add(Box.createVerticalStrut(20));

        centerPanel.add(userField);
        centerPanel.add(Box.createVerticalStrut(15));

        centerPanel.add(passField);
        centerPanel.add(Box.createVerticalStrut(18));

        centerPanel.add(loginButton);
        centerPanel.add(Box.createVerticalStrut(15));

        centerPanel.add(registerPanel);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    private void loginButtonAction(String user, String password) {

        if (!loginService.existsUser(user)) {
            JOptionPane.showMessageDialog(this, "Usuario no encontrado");
            return;
        }

        if (!loginService.verifyPass(user, password)) {
            JOptionPane.showMessageDialog(this, "Contraseña incorrecta");
            return;
        }

        HomeFrame homeFrame = new HomeFrame();
        this.dispose();
    }
}