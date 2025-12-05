package vn.iuhcm.airport.model;

import java.util.List;

/**
 * Model class cho Employee
 */
public class Employee {
    private String employeeID;
    private String fullName;
    private List<String> phoneNumbers;
    private String employeeType; // "Pilot", "CabinCrew", "GroundStaff", or null
    private PilotInfo pilotInfo;
    private CabinCrewInfo cabinCrewInfo;
    private GroundStaffInfo groundStaffInfo;

    public Employee() {
    }

    public Employee(String employeeID, String fullName) {
        this.employeeID = employeeID;
        this.fullName = fullName;
    }

    // Getters and Setters
    public String getEmployeeID() {
        return employeeID;
    }

    public void setEmployeeID(String employeeID) {
        this.employeeID = employeeID;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public List<String> getPhoneNumbers() {
        return phoneNumbers;
    }

    public void setPhoneNumbers(List<String> phoneNumbers) {
        this.phoneNumbers = phoneNumbers;
    }

    public String getEmployeeType() {
        return employeeType;
    }

    public void setEmployeeType(String employeeType) {
        this.employeeType = employeeType;
    }

    public PilotInfo getPilotInfo() {
        return pilotInfo;
    }

    public void setPilotInfo(PilotInfo pilotInfo) {
        this.pilotInfo = pilotInfo;
    }

    public CabinCrewInfo getCabinCrewInfo() {
        return cabinCrewInfo;
    }

    public void setCabinCrewInfo(CabinCrewInfo cabinCrewInfo) {
        this.cabinCrewInfo = cabinCrewInfo;
    }

    public GroundStaffInfo getGroundStaffInfo() {
        return groundStaffInfo;
    }

    public void setGroundStaffInfo(GroundStaffInfo groundStaffInfo) {
        this.groundStaffInfo = groundStaffInfo;
    }

    // Inner classes for employee type-specific information
    public static class PilotInfo {
        private String pilotLicenseNo;
        private int flightHours;
        private String rank;

        public PilotInfo(String pilotLicenseNo, int flightHours, String rank) {
            this.pilotLicenseNo = pilotLicenseNo;
            this.flightHours = flightHours;
            this.rank = rank;
        }

        public String getPilotLicenseNo() { return pilotLicenseNo; }
        public int getFlightHours() { return flightHours; }
        public String getRank() { return rank; }
    }

    public static class CabinCrewInfo {
        private String certificationArea;
        private String crewRank;

        public CabinCrewInfo(String certificationArea, String crewRank) {
            this.certificationArea = certificationArea;
            this.crewRank = crewRank;
        }

        public String getCertificationArea() { return certificationArea; }
        public String getCrewRank() { return crewRank; }
    }

    public static class GroundStaffInfo {
        private String department;
        private String position;

        public GroundStaffInfo(String department, String position) {
            this.department = department;
            this.position = position;
        }

        public String getDepartment() { return department; }
        public String getPosition() { return position; }
    }

    @Override
    public String toString() {
        return fullName + " (" + employeeID + ")";
    }
}

