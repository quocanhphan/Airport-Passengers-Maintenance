package vn.iuhcm.airport.gui;

import vn.iuhcm.airport.config.DatabaseConnection;
import vn.iuhcm.airport.gui.components.*;
import vn.iuhcm.airport.model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Main GUI Frame cho Airport Passenger Maintenance System
 */
public class AirportMainFrame extends JFrame {
    private JTabbedPane tabbedPane;
    private JLabel statusLabel;
    private final User currentUser;

    public AirportMainFrame() {
        this(new User("guest", null, "Viewer"));
    }

    public AirportMainFrame(User user) {
        this.currentUser = user == null ? new User("guest", null, "Viewer") : user;
        initializeFrame();
        createComponents();
        layoutComponents();
        testDatabaseConnection();
    }

    private void initializeFrame() {
        setTitle("Airport Passenger Maintenance System");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        
        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Handle window closing
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int option = JOptionPane.showConfirmDialog(
                    AirportMainFrame.this,
                    "Are you sure you want to exit?",
                    "Exit Application",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
                );
                if (option == JOptionPane.YES_OPTION) {
                    DatabaseConnection.getInstance().closeConnection();
                    System.exit(0);
                }
            }
        });
    }

    private void createComponents() {
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        
        // Add tabs
        tabbedPane.addTab("Passengers", createIcon("👤"), new PassengerManagementPanel(), "Manage Passengers");
        tabbedPane.addTab("Flights", createIcon("✈️"), new FlightManagementPanel(), "Manage Flights");
        tabbedPane.addTab("Luggage", createIcon("🧳"), new LuggageManagementPanel(), "Manage Luggage");
        tabbedPane.addTab("Employees", createIcon("👔"), new EmployeeManagementPanel(), "Manage Employees");
        tabbedPane.addTab("SQL Query", createIcon("💻"), new SQLQueryPanel(), "Execute SQL Queries");
    }

    private Icon createIcon(String emoji) {
        // Simple text icon using emoji
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
                g2.drawString(emoji, x, y + 16);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 20;
            }

            @Override
            public int getIconHeight() {
                return 20;
            }
        };
    }

    private void layoutComponents() {
        setLayout(new BorderLayout());
        add(tabbedPane, BorderLayout.CENTER);
        
        // Status bar
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setBorder(BorderFactory.createLoweredBevelBorder());
        statusLabel = new JLabel(buildStatusText("Ready"));
        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        statusBar.add(statusLabel);
        add(statusBar, BorderLayout.SOUTH);
    }

    private void testDatabaseConnection() {
        SwingUtilities.invokeLater(() -> {
            DatabaseConnection dbConnection = DatabaseConnection.getInstance();
            if (dbConnection.testConnection()) {
                statusLabel.setText(buildStatusText("Database connection successful"));
            } else {
                JOptionPane.showMessageDialog(this,
                    "Failed to connect to database. Please check your connection settings.",
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private String buildStatusText(String message) {
        return String.format("User: %s (%s) - %s", currentUser.getUsername(), currentUser.getRole(), message);
    }
}

