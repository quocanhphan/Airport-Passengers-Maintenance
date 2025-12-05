package vn.iuhcm.airport.gui.components;

import vn.iuhcm.airport.dao.LuggageDAO;
import vn.iuhcm.airport.model.Luggage;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Panel quản lý hành lý
 */
public class LuggageManagementPanel extends JPanel {
    private JTable luggageTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private LuggageDAO luggageDAO;

    public LuggageManagementPanel() {
        this.luggageDAO = new LuggageDAO();
        initializeComponents();
        layoutComponents();
        loadLuggage();
    }

    private void initializeComponents() {
        tableModel = new DefaultTableModel(new Object[]{
            "Luggage ID", "Weight (kg)", "Status", "Ticket ID"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        luggageTable = new JTable(tableModel);
        luggageTable.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        luggageTable.setRowHeight(25);
        luggageTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        luggageTable.getTableHeader().setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));

        searchField = new JTextField(20);
    }

    private void layoutComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top panel: Search and refresh
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Search:"));
        topPanel.add(searchField);
        
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> searchLuggage());
        topPanel.add(searchButton);
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadLuggage());
        topPanel.add(refreshButton);

        add(topPanel, BorderLayout.NORTH);

        // Center: Table
        JScrollPane scrollPane = new JScrollPane(luggageTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Luggage"));
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadLuggage() {
        try {
            List<Luggage> luggageList = luggageDAO.getAllLuggage();
            updateTable(luggageList);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading luggage: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchLuggage() {
        String keyword = searchField.getText().trim();
        try {
            List<Luggage> luggageList;
            if (keyword.isEmpty()) {
                luggageList = luggageDAO.getAllLuggage();
            } else {
                luggageList = luggageDAO.searchLuggage(keyword);
            }
            updateTable(luggageList);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error searching luggage: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTable(List<Luggage> luggageList) {
        tableModel.setRowCount(0);
        for (Luggage luggage : luggageList) {
            tableModel.addRow(new Object[]{
                luggage.getLuggageID(),
                luggage.getWeight() != null ? luggage.getWeight().toString() : "0.00",
                luggage.getStatus(),
                luggage.getTicketID()
            });
        }
    }
}

