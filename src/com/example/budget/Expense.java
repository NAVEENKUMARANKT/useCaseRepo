package com.example.budget;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

public class Expense implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final LocalDate date;
    private final double amount;         // positive amount (spent)
    private final Category category;
    private final String description;

    public Expense(int id, LocalDate date, double amount, Category category, String description) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be > 0");
        this.id = id;
        this.date = Objects.requireNonNull(date, "date");
        this.amount = amount;
        this.category = Objects.requireNonNull(category, "category");
        this.description = description == null ? "" : description;
    }

    public int getId() { return id; }
    public LocalDate getDate() { return date; }
    public double getAmount() { return amount; }
    public Category getCategory() { return category; }
    public String getDescription() { return description; }

    @Override
    public String toString() {
        return String.format("#%d  %s  ₹%,.2f  %-13s  %s",
                id, date, amount, category, description);
    }
}