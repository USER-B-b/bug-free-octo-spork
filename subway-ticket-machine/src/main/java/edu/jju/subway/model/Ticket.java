package edu.jju.subway.model;

import java.util.List;

public class Ticket {
    private final String startStation;
    private final String endStation;
    private final List<String> route;
    private final double fare;
    private final String paymentMethod;
    private final double amountPaid;
    private final double change;

    public Ticket(String startStation, String endStation, List<String> route, double fare,
                  String paymentMethod, double amountPaid, double change) {
        this.startStation = startStation;
        this.endStation = endStation;
        this.route = List.copyOf(route);
        this.fare = fare;
        this.paymentMethod = paymentMethod;
        this.amountPaid = amountPaid;
        this.change = change;
    }

    public String getStartStation() {
        return startStation;
    }

    public String getEndStation() {
        return endStation;
    }

    public List<String> getRoute() {
        return route;
    }

    public double getFare() {
        return fare;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public double getChange() {
        return change;
    }
}
