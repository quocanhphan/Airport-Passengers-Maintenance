package vn.iuhcm.airport.model;

import java.util.List;

/**
 * Model class cho Passenger
 */
public class Passenger {
    private String passengerID;
    private String passportID;
    private String firstName;
    private String middleName;
    private String lastName;
    private String nation;
    private String email;
    private List<String> phoneNumbers;
    private List<String> travelHistory;

    public Passenger() {
    }

    public Passenger(String passengerID, String passportID, String firstName, 
                    String middleName, String lastName, String nation, String email) {
        this.passengerID = passengerID;
        this.passportID = passportID;
        this.firstName = firstName;
        this.middleName = middleName;
        this.lastName = lastName;
        this.nation = nation;
        this.email = email;
    }

    // Getters and Setters
    public String getPassengerID() {
        return passengerID;
    }

    public void setPassengerID(String passengerID) {
        this.passengerID = passengerID;
    }

    public String getPassportID() {
        return passportID;
    }

    public void setPassportID(String passportID) {
        this.passportID = passportID;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getMiddleName() {
        return middleName;
    }

    public void setMiddleName(String middleName) {
        this.middleName = middleName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getNation() {
        return nation;
    }

    public void setNation(String nation) {
        this.nation = nation;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<String> getPhoneNumbers() {
        return phoneNumbers;
    }

    public void setPhoneNumbers(List<String> phoneNumbers) {
        this.phoneNumbers = phoneNumbers;
    }

    public List<String> getTravelHistory() {
        return travelHistory;
    }

    public void setTravelHistory(List<String> travelHistory) {
        this.travelHistory = travelHistory;
    }

    public String getFullName() {
        if (middleName != null && !middleName.isEmpty()) {
            return firstName + " " + middleName + " " + lastName;
        }
        return firstName + " " + lastName;
    }

    @Override
    public String toString() {
        return getFullName() + " (" + passengerID + ")";
    }
}

