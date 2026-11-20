package com.bank.model;

public class Account {
    private final int id;
    private final String username;
    private final String fullName;
    private double balance;

    public Account(int id, String username, String fullName, double balance) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.balance = balance;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }
}
