package com.financetracker;

import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

public class TransactionDAO implements TransactionRepository {

    public void createTableIfNotExists() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS transactions (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "date DATE NOT NULL, " +
                "category VARCHAR(100) NOT NULL, " +
                "amount DOUBLE NOT NULL, " +
                "description VARCHAR(255)" +
                ")";
        try (Connection c = Database.getConnection(); Statement s = c.createStatement()) {
            s.execute(sql);
        }
    }

    public void addTransaction(Transaction t) throws SQLException {
        String sql = "INSERT INTO transactions (date, category, amount, description) VALUES (?, ?, ?, ?)";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(t.getDate()));
            ps.setString(2, t.getCategory());
            ps.setDouble(3, t.getAmount());
            ps.setString(4, t.getDescription());
            ps.executeUpdate();
        }
    }

    public List<Transaction> getAllTransactions() throws SQLException {
        String sql = "SELECT id, date, category, amount, description FROM transactions ORDER BY date";
        List<Transaction> list = new ArrayList<>();
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Transaction t = new Transaction(
                        rs.getInt("id"),
                        rs.getDate("date").toLocalDate(),
                        rs.getString("category"),
                        rs.getDouble("amount"),
                        rs.getString("description")
                );
                list.add(t);
            }
        }
        return list;
    }

    public Map<String, Double> getCategorySummaryForMonth(int year, int month) throws SQLException {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        String sql = "SELECT category, SUM(amount) as total FROM transactions WHERE date BETWEEN ? AND ? GROUP BY category";
        Map<String, Double> map = new LinkedHashMap<>();
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(start));
            ps.setDate(2, java.sql.Date.valueOf(end));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("category"), rs.getDouble("total"));
                }
            }
        }
        return map;
    }

    public MonthlyReport getMonthlyReport(int year, int month) throws SQLException {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        String sql = "SELECT amount FROM transactions WHERE date BETWEEN ? AND ?";
        double totalIncome = 0.0;
        double totalExpenses = 0.0; // negative sum
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(start));
            ps.setDate(2, java.sql.Date.valueOf(end));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    double amt = rs.getDouble("amount");
                    if (amt >= 0) totalIncome += amt;
                    else totalExpenses += amt; // negative
                }
            }
        }
        return new MonthlyReport(totalIncome, Math.abs(totalExpenses));
    }

    public static class MonthlyReport {
        private final double totalIncome;
        private final double totalExpenses; // positive value

        public MonthlyReport(double totalIncome, double totalExpenses) {
            this.totalIncome = totalIncome;
            this.totalExpenses = totalExpenses;
        }

        public double getTotalIncome() { return totalIncome; }
        public double getTotalExpenses() { return totalExpenses; }
        public double getRemaining() { return totalIncome - totalExpenses; }
    }
}
