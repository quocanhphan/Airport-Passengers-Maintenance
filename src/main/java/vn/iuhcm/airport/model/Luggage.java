package vn.iuhcm.airport.model;

import java.math.BigDecimal;

/**
 * Model class cho Luggage
 */
public class Luggage {
    private String luggageID;
    private BigDecimal weight;
    private String status;
    private String ticketID;

    public Luggage() {
    }

    public Luggage(String luggageID, BigDecimal weight, String status, String ticketID) {
        this.luggageID = luggageID;
        this.weight = weight;
        this.status = status;
        this.ticketID = ticketID;
    }

    // Getters and Setters
    public String getLuggageID() {
        return luggageID;
    }

    public void setLuggageID(String luggageID) {
        this.luggageID = luggageID;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public void setWeight(BigDecimal weight) {
        this.weight = weight;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTicketID() {
        return ticketID;
    }

    public void setTicketID(String ticketID) {
        this.ticketID = ticketID;
    }

    @Override
    public String toString() {
        return luggageID + " - " + weight + " kg - " + status;
    }
}

