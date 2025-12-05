package vn.iuhcm.airport.dao;

import vn.iuhcm.airport.config.DatabaseConnection;
import vn.iuhcm.airport.model.Luggage;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO class cho Luggage operations
 */
public class LuggageDAO {
    private DatabaseConnection dbConnection;

    public LuggageDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    public List<Luggage> getAllLuggage() throws SQLException {
        List<Luggage> luggageList = new ArrayList<>();
        String sql = "SELECT * FROM Luggage ORDER BY LuggageID";
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                luggageList.add(mapResultSetToLuggage(rs));
            }
        }
        return luggageList;
    }

    public List<Luggage> getLuggageByTicket(String ticketID) throws SQLException {
        List<Luggage> luggageList = new ArrayList<>();
        String sql = "SELECT * FROM Luggage WHERE TicketID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, ticketID);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    luggageList.add(mapResultSetToLuggage(rs));
                }
            }
        }
        return luggageList;
    }

    public List<Luggage> searchLuggage(String keyword) throws SQLException {
        List<Luggage> luggageList = new ArrayList<>();
        String sql = "SELECT * FROM Luggage WHERE " +
                    "LuggageID LIKE ? OR TicketID LIKE ? OR Status LIKE ? " +
                    "ORDER BY LuggageID";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    luggageList.add(mapResultSetToLuggage(rs));
                }
            }
        }
        return luggageList;
    }

    private Luggage mapResultSetToLuggage(ResultSet rs) throws SQLException {
        Luggage luggage = new Luggage();
        luggage.setLuggageID(rs.getString("LuggageID"));
        
        BigDecimal weight = rs.getBigDecimal("Weight");
        luggage.setWeight(weight);
        
        luggage.setStatus(rs.getString("Status"));
        luggage.setTicketID(rs.getString("TicketID"));
        
        return luggage;
    }
}

