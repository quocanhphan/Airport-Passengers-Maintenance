package vn.iuhcm.airport.gui.components;

import vn.iuhcm.airport.util.SQLQueryExecutor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Panel để thực thi SQL queries
 */
public class SQLQueryPanel extends JPanel {
    private JTextArea queryTextArea;
    private JTable resultTable;
    private DefaultTableModel tableModel;
    private JLabel statusLabel;
    private SQLQueryExecutor queryExecutor;
    private JComboBox<String> presetCombo;
    private Map<String, String> presetQueries;

    public SQLQueryPanel() {
        this.queryExecutor = new SQLQueryExecutor();
        initializeComponents();
        layoutComponents();
    }

    private void initializeComponents() {
        presetQueries = new LinkedHashMap<>();
        presetQueries.put("Select a preset...", "");
        presetQueries.put("Count rows per table", "SELECT t.name AS [Table Name], p.rows AS [Number of Rows]\nFROM sys.tables t\nINNER JOIN (\n    SELECT object_id, SUM(rows) AS rows\n    FROM sys.partitions\n    WHERE index_id IN (0,1)\n    GROUP BY object_id\n) p ON t.object_id = p.object_id\nWHERE t.type = 'U'\nORDER BY t.name;");
        presetQueries.put("Upcoming flights (next 7 days)", "SELECT * FROM Flight\nWHERE DepartureTime BETWEEN SYSDATETIME() AND DATEADD(day,7,SYSDATETIME())\nORDER BY DepartureTime;");
        presetQueries.put("Luggage count by status", "SELECT Status, COUNT(*) AS Cnt FROM Luggage\nGROUP BY Status\nORDER BY Cnt DESC;");
        presetQueries.put("Top 10 passengers by tickets", "SELECT p.PassengerID, p.FirstName, p.LastName, COUNT(t.TicketID) AS TicketCount\nFROM Passenger p\nJOIN Ticket t ON p.PassengerID = t.PassengerID\nGROUP BY p.PassengerID, p.FirstName, p.LastName\nORDER BY TicketCount DESC\nOFFSET 0 ROWS FETCH NEXT 10 ROWS ONLY;");

        presetCombo = new JComboBox<>(presetQueries.keySet().toArray(new String[0]));
        presetCombo.addActionListener(e -> {
            String selected = (String) presetCombo.getSelectedItem();
            if (selected != null && presetQueries.containsKey(selected)) {
                String sql = presetQueries.get(selected);
                if (sql != null && !sql.isEmpty()) {
                    queryTextArea.setText(sql);
                }
            }
        });

        // Query input area
        queryTextArea = new JTextArea(10, 50);
        queryTextArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        queryTextArea.setBorder(BorderFactory.createTitledBorder("SQL Query"));

        // Result table
        tableModel = new DefaultTableModel();
        resultTable = new JTable(tableModel);
        resultTable.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        resultTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        resultTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Status label
        statusLabel = new JLabel("Ready");
        statusLabel.setBorder(BorderFactory.createLoweredBevelBorder());
    }

    private void layoutComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top panel: Query input and buttons
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        
        JPanel presetPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        presetPanel.add(new JLabel("Presets:"));
        presetPanel.add(presetCombo);

        JScrollPane queryScrollPane = new JScrollPane(queryTextArea);
        queryScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        topPanel.add(presetPanel, BorderLayout.NORTH);
        topPanel.add(queryScrollPane, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        JButton executeButton = new JButton("Execute Query");
        executeButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        executeButton.setBackground(new Color(0, 102, 204));
        executeButton.setForeground(Color.WHITE);
        executeButton.setFocusPainted(false);
        executeButton.setOpaque(true);
        executeButton.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        executeButton.addActionListener(new ExecuteQueryListener());
        
        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> {
            queryTextArea.setText("");
            tableModel.setRowCount(0);
            tableModel.setColumnCount(0);
            statusLabel.setText("Cleared");
        });

        buttonPanel.add(executeButton);
        buttonPanel.add(clearButton);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // Center: Result table
        JScrollPane tableScrollPane = new JScrollPane(resultTable);
        tableScrollPane.setBorder(BorderFactory.createTitledBorder("Query Results"));
        add(tableScrollPane, BorderLayout.CENTER);

        // Bottom: Status bar
        add(statusLabel, BorderLayout.SOUTH);
    }

    private class ExecuteQueryListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String sql = queryTextArea.getText().trim();
            
            if (sql.isEmpty()) {
                JOptionPane.showMessageDialog(SQLQueryPanel.this,
                    "Please enter a SQL query",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                long start = System.nanoTime();
                if (queryExecutor.isSelectQuery(sql)) {
                    // Execute SELECT query
                    SQLQueryExecutor.QueryResult result = queryExecutor.executeQuery(sql);
                    
                    // Update table model
                    tableModel.setColumnCount(0);
                    tableModel.setRowCount(0);
                    
                    // Set columns
                    for (String column : result.getColumns()) {
                        tableModel.addColumn(column);
                    }
                    
                    // Set rows
                    for (List<Object> row : result.getRows()) {
                        tableModel.addRow(row.toArray());
                    }
                    
                    double ms = (System.nanoTime() - start) / 1_000_000.0;
                    statusLabel.setText(String.format("OK - Rows: %d | Time: %.2f ms", result.getRowCount(), ms));
                } else {
                    // Execute UPDATE, INSERT, DELETE
                    int rowsAffected = queryExecutor.executeUpdate(sql);
                    tableModel.setRowCount(0);
                    tableModel.setColumnCount(0);
                    double ms = (System.nanoTime() - start) / 1_000_000.0;
                    statusLabel.setText(String.format("OK - Rows affected: %d | Time: %.2f ms", rowsAffected, ms));
                    
                    JOptionPane.showMessageDialog(SQLQueryPanel.this,
                        "Query executed successfully.\nRows affected: " + rowsAffected,
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (SQLException ex) {
                statusLabel.setText("Error: " + ex.getMessage());
                JOptionPane.showMessageDialog(SQLQueryPanel.this,
                    "SQL Error: " + ex.getMessage(),
                    "SQL Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

