package vn.iuhcm.airport.dao;

import vn.iuhcm.airport.config.DatabaseConnection;
import vn.iuhcm.airport.model.Employee;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO class cho Employee operations
 */
public class EmployeeDAO {
    private DatabaseConnection dbConnection;

    public EmployeeDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    public int countEmployees(String filterType, String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COUNT(*) FROM (");
        sql.append(baseEmployeeQuery());
        sql.append(") t ");
        List<Object> params = new ArrayList<>();
        appendEmployeeWhere(sql, params, filterType, keyword, false);

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            bindParams(pstmt, params);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    public List<Employee> getEmployees(int page, int pageSize, String filterType, String keyword) throws SQLException {
        List<Employee> employees = new ArrayList<>();
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT * FROM (");
        sql.append(baseEmployeeQuery());
        sql.append(") t ");
        List<Object> params = new ArrayList<>();
        appendEmployeeWhere(sql, params, filterType, keyword, true);
        sql.append(" ORDER BY t.FullName ");
        sql.append(" OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        params.add((page - 1) * pageSize);
        params.add(pageSize);

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            bindParams(pstmt, params);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Employee employee = new Employee();
                    employee.setEmployeeID(rs.getString("EmployeeID"));
                    employee.setFullName(rs.getString("FullName"));
                    employee.setEmployeeType(rs.getString("EmployeeType"));
                    employees.add(employee);
                }
            }
        }
        return employees;
    }

    public Employee getEmployeeById(String employeeID) throws SQLException {
        String sql = "SELECT * FROM Employee WHERE EmployeeID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, employeeID);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToEmployee(rs, true); // Load details for single employee
                }
            }
        }
        return null;
    }

    public List<Employee> searchEmployees(String keyword) throws SQLException {
        return getEmployees(1, 100, "All", keyword);
    }

    public List<String> getPhoneNumbers(String employeeID) throws SQLException {
        List<String> phoneNumbers = new ArrayList<>();
        String sql = "SELECT PhoneNum FROM Employee_PhonNum WHERE EmployeeID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, employeeID);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    phoneNumbers.add(rs.getString("PhoneNum"));
                }
            }
        }
        return phoneNumbers;
    }

    private Employee mapResultSetToEmployee(ResultSet rs, boolean loadDetails) throws SQLException {
        Employee employee = new Employee();
        String employeeID = rs.getString("EmployeeID");
        employee.setEmployeeID(employeeID);
        employee.setFullName(rs.getString("FullName"));
        
        // Only load details if requested (for details view)
        if (loadDetails) {
            // Load phone numbers
            employee.setPhoneNumbers(getPhoneNumbers(employeeID));
            
            // Determine employee type and load specific info
            loadEmployeeTypeInfo(employee);
        }
        
        return employee;
    }

    private void loadEmployeeTypeInfo(Employee employee) throws SQLException {
        String employeeID = employee.getEmployeeID();
        
        // Check if pilot
        String pilotSql = "SELECT * FROM Pilot WHERE EmployeeID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(pilotSql)) {
            pstmt.setString(1, employeeID);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    employee.setEmployeeType("Pilot");
                    employee.setPilotInfo(new Employee.PilotInfo(
                        rs.getString("PilotLicenseNo"),
                        rs.getInt("FlightHours"),
                        rs.getString("Rank")
                    ));
                    return;
                }
            }
        }
        
        // Check if cabin crew
        String crewSql = "SELECT * FROM CabinCrew WHERE EmployeeID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(crewSql)) {
            pstmt.setString(1, employeeID);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    employee.setEmployeeType("CabinCrew");
                    employee.setCabinCrewInfo(new Employee.CabinCrewInfo(
                        rs.getString("CertificationArea"),
                        rs.getString("CrewRank")
                    ));
                    return;
                }
            }
        }
        
        // Check if ground staff
        String groundSql = "SELECT * FROM GroundStaff WHERE EmployeeID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(groundSql)) {
            pstmt.setString(1, employeeID);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    employee.setEmployeeType("GroundStaff");
                    employee.setGroundStaffInfo(new Employee.GroundStaffInfo(
                        rs.getString("Department"),
                        rs.getString("Position")
                    ));
                    return;
                }
            }
        }
        
        employee.setEmployeeType("Unknown");
    }

    private String baseEmployeeQuery() {
        return "SELECT e.EmployeeID, e.FullName, " +
               "CASE " +
               "  WHEN p.EmployeeID IS NOT NULL THEN 'Pilot' " +
               "  WHEN c.EmployeeID IS NOT NULL THEN 'CabinCrew' " +
               "  WHEN g.EmployeeID IS NOT NULL THEN 'GroundStaff' " +
               "  ELSE 'Unknown' " +
               "END AS EmployeeType " +
               "FROM Employee e " +
               "LEFT JOIN Pilot p ON e.EmployeeID = p.EmployeeID " +
               "LEFT JOIN CabinCrew c ON e.EmployeeID = c.EmployeeID " +
               "LEFT JOIN GroundStaff g ON e.EmployeeID = g.EmployeeID ";
    }

    private void appendEmployeeWhere(StringBuilder sql, List<Object> params, String filterType, String keyword, boolean includeWhere) {
        if (keyword == null || keyword.isEmpty()) return;
        sql.append(includeWhere ? " WHERE " : " WHERE ");
        String like = "%" + keyword + "%";
        switch (filterType == null ? "All" : filterType) {
            case "ID":
                sql.append(" t.EmployeeID LIKE ? ");
                params.add(like);
                break;
            case "Name":
                sql.append(" t.FullName LIKE ? ");
                params.add(like);
                break;
            case "Type":
                sql.append(" t.EmployeeType LIKE ? ");
                params.add(like);
                break;
            default:
                sql.append(" (t.EmployeeID LIKE ? OR t.FullName LIKE ? OR t.EmployeeType LIKE ?) ");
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

