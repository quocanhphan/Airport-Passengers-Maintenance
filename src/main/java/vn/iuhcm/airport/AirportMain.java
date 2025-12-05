package vn.iuhcm.airport;

import vn.iuhcm.airport.gui.LoginFrame;

import javax.swing.*;

/**
 * Main class để khởi chạy ứng dụng
 */
public class AirportMain {
    public static void main(String[] args) {
        // Set system properties for better UI
        System.setProperty("swing.aatext", "true");
        System.setProperty("awt.useSystemAAFontSettings", "on");

        SwingUtilities.invokeLater(() -> {
            try {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                    "Error starting application: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}

