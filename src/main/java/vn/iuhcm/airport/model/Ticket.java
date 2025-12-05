package vn.iuhcm.airport.model;

import java.time.LocalDateTime;

/**
 * Model class cho Ticket
 */
public class Ticket {
    private String ticketID;
    private String seat;
    private String ticketClass;
    private LocalDateTime purchaseDate;
    private String passengerID;
    private String flightID;

    public Ticket() {
    }

    public Ticket(String ticketID, String seat, String ticketClass,
                  LocalDateTime purchaseDate, String passengerID, String flightID) {
        this.ticketID = ticketID;
        this.seat = seat;
        this.ticketClass = ticketClass;
        this.purchaseDate = purchaseDate;
        this.passengerID = passengerID;
        this.flightID = flightID;
    }

    // Getters and Setters
    public String getTicketID() {
        return ticketID;
    }

    public void setTicketID(String ticketID) {
        this.ticketID = ticketID;
    }

    public String getSeat() {
        return seat;
    }

    public void setSeat(String seat) {
        this.seat = seat;
    }

    public String getTicketClass() {
        return ticketClass;
    }

    public void setTicketClass(String ticketClass) {
        this.ticketClass = ticketClass;
    }

    public LocalDateTime getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDateTime purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public String getPassengerID() {
        return passengerID;
    }

    public void setPassengerID(String passengerID) {
        this.passengerID = passengerID;
    }

    public String getFlightID() {
        return flightID;
    }

    public void setFlightID(String flightID) {
        this.flightID = flightID;
    }

    @Override
    public String toString() {
        return ticketID + " - " + ticketClass + " Class - Seat: " + seat;
    }
}

