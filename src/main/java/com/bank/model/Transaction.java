package com.bank.model;

public class Transaction {
    private final int id;
    private final String type;
    private final double amount;
    private final double balanceAfter;
    private final String counterpartyUsername;
    private final String createdAt;

    public Transaction(int id, String type, double amount, double balanceAfter,
                       String counterpartyUsername, String createdAt) {
        this.id = id;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.counterpartyUsername = counterpartyUsername;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public double getBalanceAfter() { return balanceAfter; }
    public String getCounterpartyUsername() { return counterpartyUsername; }
    public String getCreatedAt() { return createdAt; }
}
