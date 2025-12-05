package vn.iuhcm.airport.gui.components;

import vn.iuhcm.airport.dao.PassengerDAO;
import vn.iuhcm.airport.model.Passenger;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Panel quản lý hành khách
 */
public class PassengerManagementPanel extends JPanel {
    private JTable passengerTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> filterCombo;
    private JComboBox<Integer> pageSizeCombo;
    private JButton prevButton;
    private JButton nextButton;
    private JLabel pageInfoLabel;
    private int currentPage = 1;
    private int pageSize = 50;
    private int totalRows = 0;
    private int totalPages = 1;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private PassengerDAO passengerDAO;

    public PassengerManagementPanel() {
        this.passengerDAO = new PassengerDAO();
        initializeComponents();
        layoutComponents();
        initCrudActions();
        loadPassengers(true);
    }

    private void initializeComponents() {
        tableModel = new DefaultTableModel(new Object[]{
            "Passenger ID", "Passport ID", "First Name", "Middle Name", 
            "Last Name", "Nation", "Email"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        passengerTable = new JTable(tableModel);
        passengerTable.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        passengerTable.setRowHeight(25);
        passengerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        passengerTable.getTableHeader().setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));

        searchField = new JTextField(20);
        filterCombo = new JComboBox<>(new String[]{"All", "ID", "Passport", "Name", "Nation"});
        pageSizeCombo = new JComboBox<>(new Integer[]{25, 50, 100, 200});
        pageSizeCombo.setSelectedItem(pageSize);
        pageSizeCombo.addActionListener(e -> {
            pageSize = (Integer) pageSizeCombo.getSelectedItem();
            loadPassengers(true);
        });

        prevButton = new JButton("<");
        nextButton = new JButton(">");
        pageInfoLabel = new JLabel("Page 1/1");
        prevButton.addActionListener(e -> goToPage(currentPage - 1));
        nextButton.addActionListener(e -> goToPage(currentPage + 1));

        addButton = new JButton("Add");
        editButton = new JButton("Edit");
        deleteButton = new JButton("Delete");
    }

    private void layoutComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top panel: Search and refresh
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Search:"));
        topPanel.add(searchField);
        topPanel.add(new JLabel("Filter:"));
        topPanel.add(filterCombo);
        
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> searchPassengers());
        topPanel.add(searchButton);
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadPassengers(true));
        topPanel.add(refreshButton);

        topPanel.add(new JLabel("Page size:"));
        topPanel.add(pageSizeCombo);

        add(topPanel, BorderLayout.NORTH);

        // Center: Table
        JScrollPane scrollPane = new JScrollPane(passengerTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Passengers"));
        add(scrollPane, BorderLayout.CENTER);

        // Pagination bar
        JPanel pagingPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pagingPanel.add(prevButton);
        pagingPanel.add(pageInfoLabel);
        pagingPanel.add(nextButton);

        JPanel crudPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        crudPanel.add(addButton);
        crudPanel.add(editButton);
        crudPanel.add(deleteButton);

        // Bottom: Details panel + paging
        JPanel bottomContainer = new JPanel(new BorderLayout());
        JPanel bottomTop = new JPanel(new BorderLayout());
        bottomTop.add(crudPanel, BorderLayout.WEST);
        bottomTop.add(pagingPanel, BorderLayout.EAST);
        bottomContainer.add(bottomTop, BorderLayout.NORTH);
        JPanel detailsPanel = createDetailsPanel();
        bottomContainer.add(detailsPanel, BorderLayout.CENTER);
        add(bottomContainer, BorderLayout.SOUTH);
    }

    private JPanel createDetailsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Passenger Details"));
        panel.setPreferredSize(new Dimension(0, 150));

        JTextArea detailsArea = new JTextArea();
        detailsArea.setEditable(false);
        detailsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        detailsArea.setBackground(new Color(245, 245, 245));

        passengerTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = passengerTable.getSelectedRow();
                if (selectedRow >= 0) {
                    try {
                        String passengerID = (String) tableModel.getValueAt(selectedRow, 0);
                        Passenger passenger = passengerDAO.getPassengerById(passengerID);
                        if (passenger != null) {
                            StringBuilder details = new StringBuilder();
                            details.append("Full Name: ").append(passenger.getFullName()).append("\n");
                            details.append("Passport: ").append(passenger.getPassportID()).append("\n");
                            details.append("Nation: ").append(passenger.getNation() != null ? passenger.getNation() : "N/A").append("\n");
                            details.append("Email: ").append(passenger.getEmail() != null ? passenger.getEmail() : "N/A").append("\n");
                            
                            if (passenger.getPhoneNumbers() != null && !passenger.getPhoneNumbers().isEmpty()) {
                                details.append("Phone Numbers: ").append(String.join(", ", passenger.getPhoneNumbers())).append("\n");
                            }
                            
                            if (passenger.getTravelHistory() != null && !passenger.getTravelHistory().isEmpty()) {
                                details.append("Travel History:\n");
                                for (String history : passenger.getTravelHistory()) {
                                    details.append("  - ").append(history).append("\n");
                                }
                            }
                            
                            detailsArea.setText(details.toString());
                        }
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(this, "Error loading details: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        panel.add(new JScrollPane(detailsArea), BorderLayout.CENTER);
        return panel;
    }

    private void initCrudActions() {
        addButton.addActionListener(e -> openPassengerDialog(false));
        editButton.addActionListener(e -> openPassengerDialog(true));
        deleteButton.addActionListener(e -> deleteSelectedPassenger());
    }

    private void loadPassengers(boolean resetPage) {
        if (resetPage) {
            currentPage = 1;
        }
        try {
            String filterType = (String) filterCombo.getSelectedItem();
            String keyword = searchField.getText().trim();
            totalRows = passengerDAO.countPassengers(filterType, keyword);
            totalPages = Math.max(1, (int) Math.ceil(totalRows / (double) pageSize));
            if (currentPage > totalPages) currentPage = totalPages;

            List<Passenger> passengers = passengerDAO.getPassengers(currentPage, pageSize, filterType, keyword);
            updateTable(passengers);
            updatePagingUI();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading passengers: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchPassengers() {
        String keyword = searchField.getText().trim();
        try {
            currentPage = 1;
            List<Passenger> passengers = passengerDAO.getPassengers(currentPage, pageSize,
                    (String) filterCombo.getSelectedItem(), keyword);
            totalRows = passengerDAO.countPassengers((String) filterCombo.getSelectedItem(), keyword);
            totalPages = Math.max(1, (int) Math.ceil(totalRows / (double) pageSize));
            updateTable(passengers);
            updatePagingUI();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error searching passengers: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTable(List<Passenger> passengers) {
        tableModel.setRowCount(0);
        for (Passenger passenger : passengers) {
            tableModel.addRow(new Object[]{
                passenger.getPassengerID(),
                passenger.getPassportID(),
                passenger.getFirstName(),
                passenger.getMiddleName() != null ? passenger.getMiddleName() : "",
                passenger.getLastName(),
                passenger.getNation() != null ? passenger.getNation() : "",
                passenger.getEmail() != null ? passenger.getEmail() : ""
            });
        }
    }

    private void goToPage(int page) {
        if (page < 1 || page > totalPages) return;
        currentPage = page;
        loadPassengers(false);
    }

    private void updatePagingUI() {
        pageInfoLabel.setText(String.format("Page %d/%d - Rows: %d", currentPage, totalPages, totalRows));
        prevButton.setEnabled(currentPage > 1);
        nextButton.setEnabled(currentPage < totalPages);
    }

    private void openPassengerDialog(boolean isEdit) {
        Passenger existing = null;
        if (isEdit) {
            int row = passengerTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Please select a passenger to edit.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            String id = (String) tableModel.getValueAt(row, 0);
            try {
                existing = passengerDAO.getPassengerById(id);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error loading passenger: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        JTextField idField = new JTextField(isEdit && existing != null ? existing.getPassengerID() : "");
        JTextField passportField = new JTextField(isEdit && existing != null ? existing.getPassportID() : "");
        JTextField firstField = new JTextField(isEdit && existing != null ? existing.getFirstName() : "");
        JTextField middleField = new JTextField(isEdit && existing != null ? existing.getMiddleName() : "");
        JTextField lastField = new JTextField(isEdit && existing != null ? existing.getLastName() : "");
        JTextField nationField = new JTextField(isEdit && existing != null ? existing.getNation() : "");
        JTextField emailField = new JTextField(isEdit && existing != null ? existing.getEmail() : "");

        idField.setEditable(!isEdit);

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Passenger ID:"));
        form.add(idField);
        form.add(new JLabel("Passport ID:"));
        form.add(passportField);
        form.add(new JLabel("First Name:"));
        form.add(firstField);
        form.add(new JLabel("Middle Name:"));
        form.add(middleField);
        form.add(new JLabel("Last Name:"));
        form.add(lastField);
        form.add(new JLabel("Nation:"));
        form.add(nationField);
        form.add(new JLabel("Email:"));
        form.add(emailField);

        int option = JOptionPane.showConfirmDialog(this, form, isEdit ? "Edit Passenger" : "Add Passenger",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option == JOptionPane.OK_OPTION) {
            Passenger p = new Passenger();
            p.setPassengerID(idField.getText().trim());
            p.setPassportID(passportField.getText().trim());
            p.setFirstName(firstField.getText().trim());
            p.setMiddleName(middleField.getText().trim());
            p.setLastName(lastField.getText().trim());
            p.setNation(nationField.getText().trim());
            p.setEmail(emailField.getText().trim());

            try {
                boolean ok = isEdit ? passengerDAO.updatePassenger(p) : passengerDAO.createPassenger(p);
                if (ok) {
                    loadPassengers(true);
                    JOptionPane.showMessageDialog(this, "Saved successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "No changes applied.", "Info", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error saving passenger: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelectedPassenger() {
        int row = passengerTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a passenger to delete.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete passenger " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            boolean ok = passengerDAO.deletePassenger(id);
            if (ok) {
                loadPassengers(true);
                JOptionPane.showMessageDialog(this, "Deleted.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Delete failed.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error deleting: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

