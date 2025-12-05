package vn.iuhcm.airport.util;

import vn.iuhcm.airport.config.DatabaseConnection;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Utility class để test kết nối database
 */
public class DatabaseConnectionTest {
    
    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("Database Connection Test");
        System.out.println("==========================================\n");
        
        DatabaseConnection dbConnection = DatabaseConnection.getInstance();
        
        // Test 1: Kiểm tra kết nối cơ bản
        System.out.println("Test 1: Kiểm tra kết nối cơ bản...");
        boolean connectionTest = dbConnection.testConnection();
        if (connectionTest) {
            System.out.println("✅ Kết nối database thành công!\n");
        } else {
            System.out.println("❌ Kết nối database thất bại!\n");
            return;
        }
        
        // Test 2: Lấy thông tin database
        try (Connection conn = dbConnection.getConnection()) {
            System.out.println("Test 2: Lấy thông tin database...");
            DatabaseMetaData metaData = conn.getMetaData();
            
            System.out.println("Database Product: " + metaData.getDatabaseProductName());
            System.out.println("Database Version: " + metaData.getDatabaseProductVersion());
            System.out.println("Driver Name: " + metaData.getDriverName());
            System.out.println("Driver Version: " + metaData.getDriverVersion());
            System.out.println("URL: " + metaData.getURL());
            System.out.println("Username: " + metaData.getUserName());
            System.out.println();
            
            // Test 3: Kiểm tra database AirportDB có tồn tại không
            System.out.println("Test 3: Kiểm tra database AirportDB...");
            try (Statement stmt = conn.createStatement()) {
                ResultSet rs = stmt.executeQuery("SELECT DB_NAME() AS CurrentDatabase");
                if (rs.next()) {
                    String dbName = rs.getString("CurrentDatabase");
                    System.out.println("Current Database: " + dbName);
                    if ("AirportDB".equals(dbName)) {
                        System.out.println("✅ Đang kết nối đúng database AirportDB!\n");
                    } else {
                        System.out.println("⚠️ Đang kết nối database: " + dbName + " (không phải AirportDB)\n");
                    }
                }
            }
            
            // Test 4: Đếm số lượng tables
            System.out.println("Test 4: Kiểm tra số lượng tables...");
            try (Statement stmt = conn.createStatement()) {
                String sql = "SELECT COUNT(*) AS TableCount " +
                            "FROM INFORMATION_SCHEMA.TABLES " +
                            "WHERE TABLE_CATALOG = 'AirportDB' " +
                            "AND TABLE_SCHEMA = 'dbo' " +
                            "AND TABLE_TYPE = 'BASE TABLE'";
                ResultSet rs = stmt.executeQuery(sql);
                if (rs.next()) {
                    int tableCount = rs.getInt("TableCount");
                    System.out.println("Số lượng tables: " + tableCount);
                    if (tableCount >= 16) {
                        System.out.println("✅ Database có đủ 16 tables (hoặc nhiều hơn)!\n");
                    } else {
                        System.out.println("⚠️ Database chỉ có " + tableCount + " tables (mong đợi 16)\n");
                    }
                }
            }
            
            // Test 5: Liệt kê tên các tables
            System.out.println("Test 5: Liệt kê tên các tables...");
            try (Statement stmt = conn.createStatement()) {
                String sql = "SELECT TABLE_NAME " +
                            "FROM INFORMATION_SCHEMA.TABLES " +
                            "WHERE TABLE_CATALOG = 'AirportDB' " +
                            "AND TABLE_SCHEMA = 'dbo' " +
                            "AND TABLE_TYPE = 'BASE TABLE' " +
                            "ORDER BY TABLE_NAME";
                ResultSet rs = stmt.executeQuery(sql);
                int count = 0;
                System.out.print("Tables: ");
                while (rs.next()) {
                    if (count > 0) System.out.print(", ");
                    System.out.print(rs.getString("TABLE_NAME"));
                    count++;
                    if (count % 4 == 0) System.out.print("\n        ");
                }
                System.out.println("\n");
            }
            
            // Test 6: Đếm tổng số rows trong tất cả tables
            System.out.println("Test 6: Đếm tổng số rows trong database...");
            try (Statement stmt = conn.createStatement()) {
                String sql = "SELECT SUM(p.rows) AS TotalRows " +
                            "FROM sys.tables t " +
                            "INNER JOIN ( " +
                            "    SELECT object_id, SUM(rows) AS rows " +
                            "    FROM sys.partitions " +
                            "    WHERE index_id IN (0, 1) " +
                            "    GROUP BY object_id " +
                            ") p ON t.object_id = p.object_id " +
                            "WHERE t.type = 'U'";
                ResultSet rs = stmt.executeQuery(sql);
                if (rs.next()) {
                    long totalRows = rs.getLong("TotalRows");
                    System.out.println("Tổng số rows trong database: " + totalRows);
                    if (totalRows > 0) {
                        System.out.println("✅ Database có dữ liệu!\n");
                    } else {
                        System.out.println("⚠️ Database chưa có dữ liệu\n");
                    }
                }
            }
            
            // Test 7: Test query đơn giản
            System.out.println("Test 7: Test query SELECT đơn giản...");
            try (Statement stmt = conn.createStatement()) {
                String sql = "SELECT TOP 1 PassengerID, FirstName, LastName FROM Passenger";
                ResultSet rs = stmt.executeQuery(sql);
                if (rs.next()) {
                    System.out.println("✅ Query thành công!");
                    System.out.println("Sample data:");
                    System.out.println("  PassengerID: " + rs.getString("PassengerID"));
                    System.out.println("  Name: " + rs.getString("FirstName") + " " + rs.getString("LastName"));
                    System.out.println();
                } else {
                    System.out.println("⚠️ Table Passenger không có dữ liệu\n");
                }
            }
            
            System.out.println("==========================================");
            System.out.println("✅ TẤT CẢ CÁC TEST ĐÃ HOÀN THÀNH!");
            System.out.println("Database connection đã sẵn sàng để sử dụng.");
            System.out.println("==========================================");
            
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi thực hiện test:");
            System.err.println("Error Code: " + e.getErrorCode());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        } finally {
            dbConnection.closeConnection();
        }
    }
}

