package vn.iuhcm.airport.gui;

import vn.iuhcm.airport.dao.UserDAO;
import vn.iuhcm.airport.model.User;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JLabel statusLabel;
    private final UserDAO userDAO;

    public LoginFrame() {
        this.userDAO = new UserDAO();
        setTitle("Login - Airport Passenger Maintenance");
        setSize(400, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel userLabel = new JLabel("Username:");
        JLabel passLabel = new JLabel("Password:");
        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(userLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(passLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        statusLabel = new JLabel(" ");
        statusLabel.setForeground(Color.DARK_GRAY);

        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        add(statusLabel, BorderLayout.NORTH);

        loginButton.addActionListener(e -> doLogin());
        registerButton.addActionListener(e -> doRegister());
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter username and password");
            statusLabel.setForeground(Color.RED);
            return;
        }

        User user = userDAO.authenticate(username, password);
        if (user != null) {
            statusLabel.setText("Login success. Role: " + user.getRole());
            statusLabel.setForeground(new Color(0, 128, 0));
            SwingUtilities.invokeLater(() -> {
                AirportMainFrame frame = new AirportMainFrame(user);
                frame.setVisible(true);
                dispose();
            });
        } else {
            statusLabel.setText("Invalid credentials");
            statusLabel.setForeground(Color.RED);
        }
    }

    private void doRegister() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter username and password");
            statusLabel.setForeground(Color.RED);
            return;
        }
        boolean ok = userDAO.register(username, password, "Viewer");
        if (ok) {
            statusLabel.setText("Register success. You can login now.");
            statusLabel.setForeground(new Color(0, 128, 0));
        } else {
            statusLabel.setText("Register failed (user exists?)");
            statusLabel.setForeground(Color.RED);
        }
    }
}

