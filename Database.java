package com.financetracker;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {
    // Read connection from environment variables if provided, otherwise defaults
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/financetracker?useSSL=false&serverTimezone=UTC";
    private static final String DB_URL = System.getenv().getOrDefault("DB_URL", DEFAULT_URL);
    private static final String DB_USER = System.getenv().getOrDefault("DB_USER", "root");
    private static final String DB_PASS = System.getenv().getOrDefault("DB_PASS", "");

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found. Add the driver to the classpath.");
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }
}
