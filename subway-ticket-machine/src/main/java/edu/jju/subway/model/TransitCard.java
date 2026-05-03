package edu.jju.subway.model;

public class TransitCard {
    private final String cardNumber;
    private final double initialBalance;
    private double balance;

    public TransitCard(String cardNumber, double initialBalance) {
        this.cardNumber = cardNumber;
        this.initialBalance = initialBalance;
        this.balance = initialBalance;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public double getBalance() {
        return balance;
    }

    public boolean deduct(double amount) {
        if (amount <= 0 || balance < amount) {
            return false;
        }
        balance -= amount;
        return true;
    }

    public void resetBalance() {
        balance = initialBalance;
    }
}
