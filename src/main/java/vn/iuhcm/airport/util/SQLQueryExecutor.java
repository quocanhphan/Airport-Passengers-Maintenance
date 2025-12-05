package vn.iuhcm.airport.util;

import vn.iuhcm.airport.config.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class để thực thi SQL queries
 */
public class SQLQueryExecutor {
    private DatabaseConnection dbConnection;

    public SQLQueryExecutor() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Thực thi SELECT query và trả về kết quả
     */
    public QueryResult executeQuery(String sql) throws SQLException {
        List<String> columns = new ArrayList<>();
        List<List<Object>> rows = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            
            // Get column names
            for (int i = 1; i <= columnCount; i++) {
                columns.add(metaData.getColumnName(i));
            }
            
            // Get data rows
            while (rs.next()) {
                List<Object> row = new ArrayList<>();
                for (int i = 1; i <= columnCount; i++) {
                    row.add(rs.getObject(i));
                }
                rows.add(row);
            }
        }
        
        return new QueryResult(columns, rows);
    }

    /**
     * Thực thi UPDATE, INSERT, DELETE queries
     */
    public int executeUpdate(String sql) throws SQLException {
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            return stmt.executeUpdate(sql);
        }
    }

    /**
     * Kiểm tra xem query có phải SELECT không
     */
    public boolean isSelectQuery(String sql) {
        String trimmed = sql.trim().toUpperCase();
        return trimmed.startsWith("SELECT");
    }

    /**
     * Class để lưu kết quả query
     */
    public static class QueryResult {
        private List<String> columns;
        private List<List<Object>> rows;

        public QueryResult(List<String> columns, List<List<Object>> rows) {
            this.columns = columns;
            this.rows = rows;
        }

        public List<String> getColumns() {
            return columns;
        }

        public List<List<Object>> getRows() {
            return rows;
        }

        public int getRowCount() {
            return rows.size();
        }

        public int getColumnCount() {
            return columns.size();
        }
    }
}

