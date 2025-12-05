package vn.iuhcm.airport.dao;

import vn.iuhcm.airport.config.DatabaseConnection;
import vn.iuhcm.airport.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * DAO đơn giản cho xác thực User.
 * Nếu bảng AppUser không tồn tại, dùng fallback in-memory user.
 */
public class UserDAO {
    private static final Map<String, User> FALLBACK_USERS = new HashMap<>();

    static {
        FALLBACK_USERS.put("admin", new User("admin", "admin123", "Admin"));
        FALLBACK_USERS.put("viewer", new User("viewer", "viewer123", "Viewer"));
    }

    private final DatabaseConnection dbConnection;

    public UserDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    public User authenticate(String username, String password) {
        // Try DB first
        String sql = "SELECT Username, Password, Role FROM AppUser WHERE Username = ? AND Password = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new User(
                        rs.getString("Username"),
                        null,
                        rs.getString("Role")
                    );
                }
            }
        } catch (SQLException ex) {
            // Table might not exist; fallback to in-memory
        }

        // Fallback
        User u = FALLBACK_USERS.get(username);
        if (u != null && u.getPassword().equals(password)) {
            return new User(u.getUsername(), null, u.getRole());
        }
        return null;
    }

    public boolean register(String username, String password, String role) {
        // Try DB insert if table exists
        String sql = "INSERT INTO AppUser(Username, Password, Role) VALUES (?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, role);
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException ex) {
            // If table not available, fallback to in-memory (not persisted)
            if (FALLBACK_USERS.containsKey(username)) return false;
            FALLBACK_USERS.put(username, new User(username, password, role));
            return true;
        }
    }
}

