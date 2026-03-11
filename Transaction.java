package com.financetracker;

import java.time.LocalDate;

public class Transaction {
    private int id;
    private LocalDate date;
    private String category;
    private double amount;
    private String description;

    public Transaction(int id, LocalDate date, String category, double amount, String description) {
        this.id = id;
        this.date = date;
        this.category = category;
        this.amount = amount;
        this.description = description;
    }

    public Transaction(LocalDate date, String category, double amount, String description) {
        this(0, date, category, amount, description);
    }

    public int getId() { return id; }
    public LocalDate getDate() { return date; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public String getDescription() { return description; }

    @Override
    public String toString() {
        return String.format("%s\t%-12s\t%.2f\t%s", date, category, amount, description == null ? "" : description);
    }
}
