package vn.iuhcm.airport.dao;

import vn.iuhcm.airport.config.DatabaseConnection;
import vn.iuhcm.airport.model.Passenger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO class cho Passenger operations
 */
public class PassengerDAO {
    private DatabaseConnection dbConnection;

    public PassengerDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    public int countPassengers(String filterType, String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM Passenger ");
        List<Object> params = new ArrayList<>();
        appendPassengerWhere(sql, params, filterType, keyword);

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            bindParams(pstmt, params);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public List<Passenger> getPassengers(int page, int pageSize, String filterType, String keyword) throws SQLException {
        List<Passenger> passengers = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT PassengerID, PassportID, FirstName, MiddleName, LastName, Nation, Email " +
            "FROM Passenger ");
        List<Object> params = new ArrayList<>();
        appendPassengerWhere(sql, params, filterType, keyword);
        sql.append(" ORDER BY LastName, FirstName, PassengerID ");
        sql.append(" OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        params.add((page - 1) * pageSize);
        params.add(pageSize);

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            bindParams(pstmt, params);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Passenger passenger = mapResultSetToPassenger(rs);
                    passengers.add(passenger);
                }
            }
        }
        return passengers;
    }

    public Passenger getPassengerById(String passengerID) throws SQLException {
        String sql = "SELECT PassengerID, PassportID, FirstName, MiddleName, LastName, Nation, Email " +
                     "FROM Passenger WHERE PassengerID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, passengerID);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPassenger(rs, true); // Load details for single passenger
                }
            }
        }
        return null;
    }

    // Backward-compatible simple search (used by search button)
    public List<Passenger> searchPassengers(String keyword) throws SQLException {
        return getPassengers(1, 100, "All", keyword);
    }

    public List<String> getPhoneNumbers(String passengerID) throws SQLException {
        List<String> phoneNumbers = new ArrayList<>();
        String sql = "SELECT PhoneNum FROM Passenger_PhonNum WHERE PassengerID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, passengerID);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    phoneNumbers.add(rs.getString("PhoneNum"));
                }
            }
        }
        return phoneNumbers;
    }

    public List<String> getTravelHistory(String passengerID) throws SQLException {
        List<String> history = new ArrayList<>();
        String sql = "SELECT TravelHistory FROM Passenger_TravelHistory WHERE PassengerID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, passengerID);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    history.add(rs.getString("TravelHistory"));
                }
            }
        }
        return history;
    }

    private Passenger mapResultSetToPassenger(ResultSet rs) throws SQLException {
        return mapResultSetToPassenger(rs, false);
    }

    private Passenger mapResultSetToPassenger(ResultSet rs, boolean loadDetails) throws SQLException {
        Passenger passenger = new Passenger();
        passenger.setPassengerID(rs.getString("PassengerID"));
        passenger.setPassportID(rs.getString("PassportID"));
        passenger.setFirstName(rs.getString("FirstName"));
        passenger.setMiddleName(rs.getString("MiddleName"));
        passenger.setLastName(rs.getString("LastName"));
        passenger.setNation(rs.getString("Nation"));
        passenger.setEmail(rs.getString("Email"));
        
        // Only load related data if requested (for details view)
        if (loadDetails) {
            passenger.setPhoneNumbers(getPhoneNumbers(passenger.getPassengerID()));
            passenger.setTravelHistory(getTravelHistory(passenger.getPassengerID()));
        }
        
        return passenger;
    }

    private void appendPassengerWhere(StringBuilder sql, List<Object> params, String filterType, String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return;
        }
        sql.append(" WHERE ");
        String like = "%" + keyword + "%";
        switch (filterType == null ? "All" : filterType) {
            case "ID":
                sql.append(" PassengerID LIKE ? ");
                params.add(like);
                break;
            case "Passport":
                sql.append(" PassportID LIKE ? ");
                params.add(like);
                break;
            case "Nation":
                sql.append(" Nation LIKE ? ");
                params.add(like);
                break;
            case "Name":
                sql.append(" (FirstName LIKE ? OR MiddleName LIKE ? OR LastName LIKE ?) ");
                params.add(like);
                params.add(like);
                params.add(like);
                break;
            default: // All
                sql.append(" (PassengerID LIKE ? OR PassportID LIKE ? OR FirstName LIKE ? OR LastName LIKE ? OR Email LIKE ? OR Nation LIKE ?) ");
                params.add(like);
                params.add(like);
                params.add(like);
                params.add(like);
                params.add(like);
                params.add(like);
                break;
        }
    }

    private void bindParams(PreparedStatement pstmt, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            pstmt.setObject(i + 1, params.get(i));
        }
    }

    // CRUD: create passenger
    public boolean createPassenger(Passenger p) throws SQLException {
        String sql = "INSERT INTO Passenger (PassengerID, PassportID, FirstName, MiddleName, LastName, Nation, Email) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, p.getPassengerID());
            pstmt.setString(2, p.getPassportID());
            pstmt.setString(3, p.getFirstName());
            pstmt.setString(4, p.getMiddleName());
            pstmt.setString(5, p.getLastName());
            pstmt.setString(6, p.getNation());
            pstmt.setString(7, p.getEmail());
            return pstmt.executeUpdate() > 0;
        }
    }

    // CRUD: update passenger
    public boolean updatePassenger(Passenger p) throws SQLException {
        String sql = "UPDATE Passenger SET PassportID=?, FirstName=?, MiddleName=?, LastName=?, Nation=?, Email=? " +
                     "WHERE PassengerID=?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, p.getPassportID());
            pstmt.setString(2, p.getFirstName());
            pstmt.setString(3, p.getMiddleName());
            pstmt.setString(4, p.getLastName());
            pstmt.setString(5, p.getNation());
            pstmt.setString(6, p.getEmail());
            pstmt.setString(7, p.getPassengerID());
            return pstmt.executeUpdate() > 0;
        }
    }

    // CRUD: delete passenger
    public boolean deletePassenger(String passengerID) throws SQLException {
        String sql = "DELETE FROM Passenger WHERE PassengerID=?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, passengerID);
            return pstmt.executeUpdate() > 0;
        }
    }
}

