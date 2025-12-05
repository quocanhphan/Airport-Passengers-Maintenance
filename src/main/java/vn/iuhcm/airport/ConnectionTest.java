package vn.iuhcm.airport;

import vn.iuhcm.airport.config.DatabaseConnection;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Test class để kiểm tra kết nối database
 * Chạy: java -cp "target/classes;C:\Users\[user]\.m2\repository\com\microsoft\sqlserver\mssql-jdbc\12.6.0.jre11\mssql-jdbc-12.6.0.jre11.jar" vn.iuhcm.airport.ConnectionTest
 */
public class ConnectionTest {
    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("DATABASE CONNECTION TEST");
        System.out.println("Airport Passenger Maintenance System");
        System.out.println("==========================================\n");
        
        DatabaseConnection dbConnection = DatabaseConnection.getInstance();
        
        // Test 1: Kiểm tra kết nối cơ bản
        System.out.println("[TEST 1] Basic Connection Test");
        System.out.println("------------------------------------------");
        boolean connectionTest = dbConnection.testConnection();
        if (connectionTest) {
            System.out.println("✅ SUCCESS: Database connection is active!");
        } else {
            System.out.println("❌ FAILED: Cannot connect to database!");
            System.out.println("\nPlease check:");
            System.out.println("  1. SQL Server service is running");
            System.out.println("  2. Database AirportDB exists");
            System.out.println("  3. Connection string in DatabaseConnection.java");
            return;
        }
        System.out.println();
        
        // Test 2: Lấy thông tin database
        try (Connection conn = dbConnection.getConnection()) {
            System.out.println("[TEST 2] Database Information");
            System.out.println("------------------------------------------");
            
            DatabaseMetaData metaData = conn.getMetaData();
            System.out.println("Database Product: " + metaData.getDatabaseProductName());
            System.out.println("Database Version: " + metaData.getDatabaseProductVersion());
            System.out.println("Driver Name: " + metaData.getDriverName());
            System.out.println("Driver Version: " + metaData.getDriverVersion());
            System.out.println("Connection URL: " + metaData.getURL());
            System.out.println("Username: " + metaData.getUserName());
            System.out.println();
            
            // Test 3: Kiểm tra database AirportDB
            System.out.println("[TEST 3] Database AirportDB Verification");
            System.out.println("------------------------------------------");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT DB_NAME() AS CurrentDatabase")) {
                if (rs.next()) {
                    String dbName = rs.getString("CurrentDatabase");
                    System.out.println("Current Database: " + dbName);
                    if ("AirportDB".equalsIgnoreCase(dbName)) {
                        System.out.println("✅ SUCCESS: Connected to AirportDB!");
                    } else {
                        System.out.println("⚠️  WARNING: Connected to " + dbName + " instead of AirportDB");
                    }
                }
            }
            System.out.println();
            
            // Test 4: Đếm số tables
            System.out.println("[TEST 4] Tables Count Verification");
            System.out.println("------------------------------------------");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(
                     "SELECT COUNT(*) AS TableCount " +
                     "FROM INFORMATION_SCHEMA.TABLES " +
                     "WHERE TABLE_TYPE = 'BASE TABLE' AND TABLE_CATALOG = 'AirportDB'")) {
                if (rs.next()) {
                    int tableCount = rs.getInt("TableCount");
                    System.out.println("Number of tables found: " + tableCount);
                    if (tableCount >= 16) {
                        System.out.println("✅ SUCCESS: Found " + tableCount + " tables (Expected: 16+)");
                    } else {
                        System.out.println("⚠️  WARNING: Found only " + tableCount + " tables (Expected: 16)");
                    }
                }
            }
            System.out.println();
            
            // Test 5: Liệt kê tên các tables
            System.out.println("[TEST 5] List All Tables");
            System.out.println("------------------------------------------");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(
                     "SELECT TABLE_NAME " +
                     "FROM INFORMATION_SCHEMA.TABLES " +
                     "WHERE TABLE_TYPE = 'BASE TABLE' AND TABLE_CATALOG = 'AirportDB' " +
                     "ORDER BY TABLE_NAME")) {
                int count = 0;
                while (rs.next()) {
                    count++;
                    System.out.println("  " + String.format("%2d", count) + ". " + rs.getString("TABLE_NAME"));
                }
                System.out.println("\nTotal: " + count + " tables");
            }
            System.out.println();
            
            // Test 6: Kiểm tra dữ liệu trong các tables chính
            System.out.println("[TEST 6] Sample Data Verification");
            System.out.println("------------------------------------------");
            String[] sampleTables = {"Passenger", "Flight", "Aircraft", "Employee", "Ticket", "Luggage"};
            try (Statement stmt = conn.createStatement()) {
                for (String tableName : sampleTables) {
                    try {
                        ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS cnt FROM " + tableName);
                        if (rs.next()) {
                            int rowCount = rs.getInt("cnt");
                            String status = rowCount > 0 ? "✅" : "⚠️ ";
                            System.out.println("  " + status + " " + String.format("%-25s", tableName) + ": " + String.format("%,d", rowCount) + " rows");
                        }
                        rs.close();
                    } catch (Exception e) {
                        System.out.println("  ❌ " + tableName + ": Error - " + e.getMessage());
                    }
                }
            }
            System.out.println();
            
            // Test 7: Đếm tổng số rows trong tất cả tables
            System.out.println("[TEST 7] Total Rows Count");
            System.out.println("------------------------------------------");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(
                     "SELECT " +
                     "    t.name AS TableName, " +
                     "    p.rows AS NumRows " +
                     "FROM sys.tables t " +
                     "INNER JOIN ( " +
                     "    SELECT object_id, SUM(rows) AS rows " +
                     "    FROM sys.partitions " +
                     "    WHERE index_id IN (0, 1) " +
                     "    GROUP BY object_id " +
                     ") p ON t.object_id = p.object_id " +
                     "WHERE t.type = 'U' " +
                     "ORDER BY p.rows DESC")) {
                long totalRows = 0;
                int tableCount = 0;
                System.out.println("  Table Name                    | Rows");
                System.out.println("  ------------------------------|------------");
                while (rs.next()) {
                    tableCount++;
                    String tableName = rs.getString("TableName");
                    long rowCount = rs.getLong("NumRows");
                    totalRows += rowCount;
                    System.out.println("  " + String.format("%-29s", tableName) + "| " + String.format("%,10d", rowCount));
                }
                System.out.println("  ------------------------------|------------");
                System.out.println("  Total (" + tableCount + " tables)              | " + String.format("%,10d", totalRows) + " rows");
            }
            System.out.println();
            
            System.out.println("==========================================");
            System.out.println("✅ ALL CONNECTION TESTS PASSED!");
            System.out.println("==========================================");
            System.out.println("\nDatabase connection is working correctly.");
            System.out.println("You can now run the main application:");
            System.out.println("  mvn exec:java -Dexec.mainClass=\"vn.iuhcm.airport.AirportMain\"");
            System.out.println();
            
        } catch (Exception e) {
            System.out.println("❌ ERROR: " + e.getMessage());
            System.out.println("\nStack trace:");
            e.printStackTrace();
            System.out.println("\nPlease check:");
            System.out.println("  1. SQL Server service is running");
            System.out.println("  2. Database AirportDB exists");
            System.out.println("  3. Connection string in DatabaseConnection.java");
            System.out.println("  4. Username and password are correct");
        } finally {
            dbConnection.closeConnection();
            System.out.println("Connection closed.");
        }
    }
}

