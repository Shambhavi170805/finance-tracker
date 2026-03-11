package com.financetracker;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDate;

public class SeedData {
    public static void seedExampleData() {
        try (Connection c = Database.getConnection()) {
            String sql = "INSERT INTO transactions (date, category, amount, description) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setDate(1, java.sql.Date.valueOf(LocalDate.of(2026,3,12)));
                ps.setString(2, "Food");
                ps.setDouble(3, -200.0);
                ps.setString(4, "Lunch");
                ps.executeUpdate();

                ps.setDate(1, java.sql.Date.valueOf(LocalDate.of(2026,3,12)));
                ps.setString(2, "Travel");
                ps.setDouble(3, -100.0);
                ps.setString(4, "Auto");
                ps.executeUpdate();

                ps.setDate(1, java.sql.Date.valueOf(LocalDate.of(2026,3,13)));
                ps.setString(2, "Shopping");
                ps.setDouble(3, -1500.0);
                ps.setString(4, "Shoes");
                ps.executeUpdate();
            }
            System.out.println("Seeded example transactions.");
        } catch (Exception e) {
            System.err.println("Failed to seed data: " + e.getMessage());
        }
    }
}
