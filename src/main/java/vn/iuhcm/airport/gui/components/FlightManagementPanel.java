package vn.iuhcm.airport.gui.components;

import vn.iuhcm.airport.dao.FlightDAO;
import vn.iuhcm.airport.model.Flight;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Panel quản lý chuyến bay
 */
public class FlightManagementPanel extends JPanel {
    private JTable flightTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private FlightDAO flightDAO;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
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

    public FlightManagementPanel() {
        this.flightDAO = new FlightDAO();
        initializeComponents();
        layoutComponents();
        initCrudActions();
        loadFlights(true);
    }

    private void initializeComponents() {
        tableModel = new DefaultTableModel(new Object[]{
            "Flight ID", "Flight Number", "Origin", "Destination", 
            "Departure Time", "Arrival Time", "Status", "Aircraft ID"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        flightTable = new JTable(tableModel);
        flightTable.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        flightTable.setRowHeight(25);
        flightTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        flightTable.getTableHeader().setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));

        searchField = new JTextField(20);
        filterCombo = new JComboBox<>(new String[]{"All", "ID", "Number", "Route", "Status"});
        pageSizeCombo = new JComboBox<>(new Integer[]{25, 50, 100, 200});
        pageSizeCombo.setSelectedItem(pageSize);
        pageSizeCombo.addActionListener(e -> {
            pageSize = (Integer) pageSizeCombo.getSelectedItem();
            loadFlights(true);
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
        searchButton.addActionListener(e -> searchFlights());
        topPanel.add(searchButton);
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadFlights(true));
        topPanel.add(refreshButton);

        topPanel.add(new JLabel("Page size:"));
        topPanel.add(pageSizeCombo);

        add(topPanel, BorderLayout.NORTH);

        // Center: Table
        JScrollPane scrollPane = new JScrollPane(flightTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Flights"));
        add(scrollPane, BorderLayout.CENTER);

        // Pagination bar
        JPanel pagingPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pagingPanel.add(prevButton);
        pagingPanel.add(pageInfoLabel);
        pagingPanel.add(nextButton);

        // CRUD buttons
        JPanel crudPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        crudPanel.add(addButton);
        crudPanel.add(editButton);
        crudPanel.add(deleteButton);

        JPanel bottomContainer = new JPanel(new BorderLayout());
        JPanel bottomTop = new JPanel(new BorderLayout());
        bottomTop.add(crudPanel, BorderLayout.WEST);
        bottomTop.add(pagingPanel, BorderLayout.EAST);
        bottomContainer.add(bottomTop, BorderLayout.NORTH);
        add(bottomContainer, BorderLayout.SOUTH);
    }

    private void initCrudActions() {
        addButton.addActionListener(e -> openFlightDialog(false));
        editButton.addActionListener(e -> openFlightDialog(true));
        deleteButton.addActionListener(e -> deleteSelectedFlight());
    }

    private void loadFlights(boolean resetPage) {
        if (resetPage) currentPage = 1;
        try {
            String filterType = (String) filterCombo.getSelectedItem();
            String keyword = searchField.getText().trim();
            totalRows = flightDAO.countFlights(filterType, keyword);
            totalPages = Math.max(1, (int) Math.ceil(totalRows / (double) pageSize));
            if (currentPage > totalPages) currentPage = totalPages;

            List<Flight> flights = flightDAO.getFlights(currentPage, pageSize, filterType, keyword);
            updateTable(flights);
            updatePagingUI();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading flights: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchFlights() {
        String keyword = searchField.getText().trim();
        try {
            currentPage = 1;
            String filterType = (String) filterCombo.getSelectedItem();
            List<Flight> flights = flightDAO.getFlights(currentPage, pageSize, filterType, keyword);
            totalRows = flightDAO.countFlights(filterType, keyword);
            totalPages = Math.max(1, (int) Math.ceil(totalRows / (double) pageSize));
            updateTable(flights);
            updatePagingUI();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error searching flights: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTable(List<Flight> flights) {
        tableModel.setRowCount(0);
        for (Flight flight : flights) {
            tableModel.addRow(new Object[]{
                flight.getFlightID(),
                flight.getFlightNum(),
                flight.getOrigin(),
                flight.getDestination(),
                flight.getDepartureTime() != null ? flight.getDepartureTime().format(DATE_FORMATTER) : "",
                flight.getArrivalTime() != null ? flight.getArrivalTime().format(DATE_FORMATTER) : "",
                flight.getStatus(),
                flight.getAircraftID()
            });
        }
    }

    private void goToPage(int page) {
        if (page < 1 || page > totalPages) return;
        currentPage = page;
        loadFlights(false);
    }

    private void updatePagingUI() {
        pageInfoLabel.setText(String.format("Page %d/%d - Rows: %d", currentPage, totalPages, totalRows));
        prevButton.setEnabled(currentPage > 1);
        nextButton.setEnabled(currentPage < totalPages);
    }

    private void openFlightDialog(boolean isEdit) {
        Flight existing = null;
        if (isEdit) {
            int row = flightTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Please select a flight to edit.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            String id = (String) tableModel.getValueAt(row, 0);
            try {
                existing = flightDAO.getFlightById(id);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error loading flight: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        JTextField idField = new JTextField(isEdit && existing != null ? existing.getFlightID() : "");
        JTextField numField = new JTextField(isEdit && existing != null ? existing.getFlightNum() : "");
        JTextField originField = new JTextField(isEdit && existing != null ? existing.getOrigin() : "");
        JTextField destField = new JTextField(isEdit && existing != null ? existing.getDestination() : "");
        JTextField depField = new JTextField(isEdit && existing != null && existing.getDepartureTime()!=null ? existing.getDepartureTime().format(DATE_FORMATTER) : "");
        JTextField arrField = new JTextField(isEdit && existing != null && existing.getArrivalTime()!=null ? existing.getArrivalTime().format(DATE_FORMATTER) : "");
        JTextField statusField = new JTextField(isEdit && existing != null ? existing.getStatus() : "On Time");
        JTextField aircraftField = new JTextField(isEdit && existing != null ? existing.getAircraftID() : "");

        idField.setEditable(!isEdit);

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Flight ID:"));
        form.add(idField);
        form.add(new JLabel("Flight Number:"));
        form.add(numField);
        form.add(new JLabel("Origin:"));
        form.add(originField);
        form.add(new JLabel("Destination:"));
        form.add(destField);
        form.add(new JLabel("Departure (yyyy-MM-dd HH:mm):"));
        form.add(depField);
        form.add(new JLabel("Arrival (yyyy-MM-dd HH:mm):"));
        form.add(arrField);
        form.add(new JLabel("Status:"));
        form.add(statusField);
        form.add(new JLabel("Aircraft ID:"));
        form.add(aircraftField);

        int option = JOptionPane.showConfirmDialog(this, form, isEdit ? "Edit Flight" : "Add Flight",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option == JOptionPane.OK_OPTION) {
            try {
                Flight f = new Flight();
                f.setFlightID(idField.getText().trim());
                f.setFlightNum(numField.getText().trim());
                f.setOrigin(originField.getText().trim());
                f.setDestination(destField.getText().trim());
                f.setDepartureTime(depField.getText().trim().isEmpty() ? null : 
                        java.time.LocalDateTime.parse(depField.getText().trim(), DATE_FORMATTER));
                f.setArrivalTime(arrField.getText().trim().isEmpty() ? null :
                        java.time.LocalDateTime.parse(arrField.getText().trim(), DATE_FORMATTER));
                f.setStatus(statusField.getText().trim());
                f.setAircraftID(aircraftField.getText().trim());

                boolean ok = isEdit ? flightDAO.updateFlight(f) : flightDAO.createFlight(f);
                if (ok) {
                    loadFlights(true);
                    JOptionPane.showMessageDialog(this, "Saved successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "No changes applied.", "Info", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error saving flight: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelectedFlight() {
        int row = flightTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a flight to delete.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete flight " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            boolean ok = flightDAO.deleteFlight(id);
            if (ok) {
                loadFlights(true);
                JOptionPane.showMessageDialog(this, "Deleted.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Delete failed.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error deleting: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

