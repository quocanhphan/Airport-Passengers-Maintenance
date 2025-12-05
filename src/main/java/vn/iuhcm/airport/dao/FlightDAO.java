package vn.iuhcm.airport.dao;

import vn.iuhcm.airport.config.DatabaseConnection;
import vn.iuhcm.airport.model.Flight;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO class cho Flight operations
 */
public class FlightDAO {
    private DatabaseConnection dbConnection;

    public FlightDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    public int countFlights(String filterType, String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM Flight ");
        List<Object> params = new ArrayList<>();
        appendWhere(sql, params, filterType, keyword);
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            bindParams(pstmt, params);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    public List<Flight> getFlights(int page, int pageSize, String filterType, String keyword) throws SQLException {
        List<Flight> flights = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM Flight ");
        List<Object> params = new ArrayList<>();
        appendWhere(sql, params, filterType, keyword);
        sql.append(" ORDER BY DepartureTime DESC ");
        sql.append(" OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        params.add((page - 1) * pageSize);
        params.add(pageSize);

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            bindParams(pstmt, params);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    flights.add(mapResultSetToFlight(rs));
                }
            }
        }
        return flights;
    }

    public Flight getFlightById(String flightID) throws SQLException {
        String sql = "SELECT * FROM Flight WHERE FlightID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, flightID);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToFlight(rs);
                }
            }
        }
        return null;
    }

    public List<Flight> searchFlights(String keyword) throws SQLException {
        return getFlights(1, 100, "All", keyword);
    }

    private Flight mapResultSetToFlight(ResultSet rs) throws SQLException {
        Flight flight = new Flight();
        flight.setFlightID(rs.getString("FlightID"));
        flight.setFlightNum(rs.getString("FlightNum"));
        
        Timestamp depTime = rs.getTimestamp("DepartureTime");
        if (depTime != null) {
            flight.setDepartureTime(depTime.toLocalDateTime());
        }
        
        Timestamp arrTime = rs.getTimestamp("ArrivalTime");
        if (arrTime != null) {
            flight.setArrivalTime(arrTime.toLocalDateTime());
        }
        
        flight.setDestination(rs.getString("Destination"));
        flight.setOrigin(rs.getString("Origin"));
        flight.setStatus(rs.getString("Status"));
        flight.setAircraftID(rs.getString("AircraftID"));
        
        return flight;
    }

    // CRUD: create flight
    public boolean createFlight(Flight f) throws SQLException {
        String sql = "INSERT INTO Flight (FlightID, FlightNum, DepartureTime, ArrivalTime, Destination, Origin, Status, AircraftID) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, f.getFlightID());
            pstmt.setString(2, f.getFlightNum());
            pstmt.setTimestamp(3, Timestamp.valueOf(f.getDepartureTime()));
            pstmt.setTimestamp(4, Timestamp.valueOf(f.getArrivalTime()));
            pstmt.setString(5, f.getDestination());
            pstmt.setString(6, f.getOrigin());
            pstmt.setString(7, f.getStatus());
            pstmt.setString(8, f.getAircraftID());
            return pstmt.executeUpdate() > 0;
        }
    }

    // CRUD: update flight
    public boolean updateFlight(Flight f) throws SQLException {
        String sql = "UPDATE Flight SET FlightNum=?, DepartureTime=?, ArrivalTime=?, Destination=?, Origin=?, Status=?, AircraftID=? " +
                     "WHERE FlightID=?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, f.getFlightNum());
            pstmt.setTimestamp(2, Timestamp.valueOf(f.getDepartureTime()));
            pstmt.setTimestamp(3, Timestamp.valueOf(f.getArrivalTime()));
            pstmt.setString(4, f.getDestination());
            pstmt.setString(5, f.getOrigin());
            pstmt.setString(6, f.getStatus());
            pstmt.setString(7, f.getAircraftID());
            pstmt.setString(8, f.getFlightID());
            return pstmt.executeUpdate() > 0;
        }
    }

    // CRUD: delete flight
    public boolean deleteFlight(String flightID) throws SQLException {
        String sql = "DELETE FROM Flight WHERE FlightID=?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, flightID);
            return pstmt.executeUpdate() > 0;
        }
    }

    private void appendWhere(StringBuilder sql, List<Object> params, String filterType, String keyword) {
        if (keyword == null || keyword.isEmpty()) return;
        sql.append(" WHERE ");
        String like = "%" + keyword + "%";
        switch (filterType == null ? "All" : filterType) {
            case "ID":
                sql.append(" FlightID LIKE ? ");
                params.add(like);
                break;
            case "Number":
                sql.append(" FlightNum LIKE ? ");
                params.add(like);
                break;
            case "Route":
                sql.append(" (Origin LIKE ? OR Destination LIKE ?) ");
                params.add(like);
                params.add(like);
                break;
            case "Status":
                sql.append(" Status LIKE ? ");
                params.add(like);
                break;
            default:
                sql.append(" (FlightID LIKE ? OR FlightNum LIKE ? OR Origin LIKE ? OR Destination LIKE ? OR Status LIKE ?) ");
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
}

