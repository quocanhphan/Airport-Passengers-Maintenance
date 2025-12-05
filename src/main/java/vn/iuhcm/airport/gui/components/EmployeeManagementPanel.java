package vn.iuhcm.airport.gui.components;

import vn.iuhcm.airport.dao.EmployeeDAO;
import vn.iuhcm.airport.model.Employee;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Panel quản lý nhân viên
 */
public class EmployeeManagementPanel extends JPanel {
    private JTable employeeTable;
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
    private EmployeeDAO employeeDAO;

    public EmployeeManagementPanel() {
        this.employeeDAO = new EmployeeDAO();
        initializeComponents();
        layoutComponents();
        loadEmployees(true);
    }

    private void initializeComponents() {
        tableModel = new DefaultTableModel(new Object[]{
            "Employee ID", "Full Name", "Type", "Details"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        employeeTable = new JTable(tableModel);
        employeeTable.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        employeeTable.setRowHeight(25);
        employeeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        employeeTable.getTableHeader().setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));

        searchField = new JTextField(20);
        filterCombo = new JComboBox<>(new String[]{"All", "ID", "Name", "Type"});
        pageSizeCombo = new JComboBox<>(new Integer[]{25, 50, 100, 200});
        pageSizeCombo.setSelectedItem(pageSize);
        pageSizeCombo.addActionListener(e -> {
            pageSize = (Integer) pageSizeCombo.getSelectedItem();
            loadEmployees(true);
        });

        prevButton = new JButton("<");
        nextButton = new JButton(">");
        pageInfoLabel = new JLabel("Page 1/1");
        prevButton.addActionListener(e -> goToPage(currentPage - 1));
        nextButton.addActionListener(e -> goToPage(currentPage + 1));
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
        searchButton.addActionListener(e -> searchEmployees());
        topPanel.add(searchButton);
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadEmployees(true));
        topPanel.add(refreshButton);

        topPanel.add(new JLabel("Page size:"));
        topPanel.add(pageSizeCombo);

        add(topPanel, BorderLayout.NORTH);

        // Center: Table
        JScrollPane scrollPane = new JScrollPane(employeeTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Employees"));
        add(scrollPane, BorderLayout.CENTER);

        // Pagination bar
        JPanel pagingPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pagingPanel.add(prevButton);
        pagingPanel.add(pageInfoLabel);
        pagingPanel.add(nextButton);

        // Bottom: Details panel + paging
        JPanel bottomContainer = new JPanel(new BorderLayout());
        bottomContainer.add(pagingPanel, BorderLayout.NORTH);
        JPanel detailsPanel = createDetailsPanel();
        bottomContainer.add(detailsPanel, BorderLayout.CENTER);
        add(bottomContainer, BorderLayout.SOUTH);
    }

    private JPanel createDetailsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Employee Details"));
        panel.setPreferredSize(new Dimension(0, 150));

        JTextArea detailsArea = new JTextArea();
        detailsArea.setEditable(false);
        detailsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        detailsArea.setBackground(new Color(245, 245, 245));

        employeeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = employeeTable.getSelectedRow();
                if (selectedRow >= 0) {
                    try {
                        String employeeID = (String) tableModel.getValueAt(selectedRow, 0);
                        Employee employee = employeeDAO.getEmployeeById(employeeID);
                        if (employee != null) {
                            StringBuilder details = new StringBuilder();
                            details.append("Employee ID: ").append(employee.getEmployeeID()).append("\n");
                            details.append("Full Name: ").append(employee.getFullName()).append("\n");
                            details.append("Type: ").append(employee.getEmployeeType()).append("\n");
                            
                            if (employee.getPhoneNumbers() != null && !employee.getPhoneNumbers().isEmpty()) {
                                details.append("Phone Numbers: ").append(String.join(", ", employee.getPhoneNumbers())).append("\n");
                            }
                            
                            if (employee.getPilotInfo() != null) {
                                details.append("Pilot License: ").append(employee.getPilotInfo().getPilotLicenseNo()).append("\n");
                                details.append("Flight Hours: ").append(employee.getPilotInfo().getFlightHours()).append("\n");
                                details.append("Rank: ").append(employee.getPilotInfo().getRank()).append("\n");
                            }
                            
                            if (employee.getCabinCrewInfo() != null) {
                                details.append("Certification Area: ").append(employee.getCabinCrewInfo().getCertificationArea()).append("\n");
                                details.append("Crew Rank: ").append(employee.getCabinCrewInfo().getCrewRank()).append("\n");
                            }
                            
                            if (employee.getGroundStaffInfo() != null) {
                                details.append("Department: ").append(employee.getGroundStaffInfo().getDepartment()).append("\n");
                                details.append("Position: ").append(employee.getGroundStaffInfo().getPosition()).append("\n");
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

    private void loadEmployees(boolean resetPage) {
        if (resetPage) currentPage = 1;
        try {
            String filterType = (String) filterCombo.getSelectedItem();
            String keyword = searchField.getText().trim();
            totalRows = employeeDAO.countEmployees(filterType, keyword);
            totalPages = Math.max(1, (int) Math.ceil(totalRows / (double) pageSize));
            if (currentPage > totalPages) currentPage = totalPages;

            List<Employee> employees = employeeDAO.getEmployees(currentPage, pageSize, filterType, keyword);
            updateTable(employees);
            updatePagingUI();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading employees: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchEmployees() {
        String keyword = searchField.getText().trim();
        try {
            currentPage = 1;
            String filterType = (String) filterCombo.getSelectedItem();
            List<Employee> employees = employeeDAO.getEmployees(currentPage, pageSize, filterType, keyword);
            totalRows = employeeDAO.countEmployees(filterType, keyword);
            totalPages = Math.max(1, (int) Math.ceil(totalRows / (double) pageSize));
            updateTable(employees);
            updatePagingUI();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error searching employees: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTable(List<Employee> employees) {
        tableModel.setRowCount(0);
        for (Employee employee : employees) {
            String details = "";
            if (employee.getPilotInfo() != null) {
                details = "License: " + employee.getPilotInfo().getPilotLicenseNo() + 
                         ", Hours: " + employee.getPilotInfo().getFlightHours();
            } else if (employee.getCabinCrewInfo() != null) {
                details = "Area: " + employee.getCabinCrewInfo().getCertificationArea() + 
                         ", Rank: " + employee.getCabinCrewInfo().getCrewRank();
            } else if (employee.getGroundStaffInfo() != null) {
                details = "Dept: " + employee.getGroundStaffInfo().getDepartment() + 
                         ", Position: " + employee.getGroundStaffInfo().getPosition();
            }
            
            tableModel.addRow(new Object[]{
                employee.getEmployeeID(),
                employee.getFullName(),
                employee.getEmployeeType(),
                details
            });
        }
    }

    private void goToPage(int page) {
        if (page < 1 || page > totalPages) return;
        currentPage = page;
        loadEmployees(false);
    }

    private void updatePagingUI() {
        pageInfoLabel.setText(String.format("Page %d/%d - Rows: %d", currentPage, totalPages, totalRows));
        prevButton.setEnabled(currentPage > 1);
        nextButton.setEnabled(currentPage < totalPages);
    }
}

