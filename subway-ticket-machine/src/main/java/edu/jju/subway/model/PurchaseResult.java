package edu.jju.subway.model;

public class PurchaseResult {
    private final boolean success;
    private final String message;
    private final Ticket ticket;

    public PurchaseResult(boolean success, String message, Ticket ticket) {
        this.success = success;
        this.message = message;
        this.ticket = ticket;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public Ticket getTicket() {
        return ticket;
    }
}
