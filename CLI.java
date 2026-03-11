package com.financetracker;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class CLI {
    private static final Scanner in = new Scanner(System.in);
    private static TransactionRepository dao = null;

    public static void run() {
        // try DB-backed DAO first; if it fails (no JDBC driver or DB), fall back to file-backed DAO
        try {
            TransactionDAO dbDao = new TransactionDAO();
            dbDao.createTableIfNotExists();
            dao = dbDao;
            System.out.println("Using MySQL-backed storage.");
        } catch (Exception e) {
            System.out.println("MySQL unavailable or misconfigured — falling back to local file storage: " + e.getMessage());
            dao = new FileTransactionDAO();
        }

        while (true) {
            printMenu();
            String choice = in.nextLine().trim();
            switch (choice) {
                case "1": addTransaction(); break;
                case "2": viewTransactions(); break;
                case "3": categorySummary(); break;
                case "4": monthlyReport(); break;
                case "5": System.out.println("Goodbye."); return;
                default: System.out.println("Unknown option. Try again.");
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1. Add Transaction");
        System.out.println("2. View Transactions");
        System.out.println("3. Category Summary (for month)");
        System.out.println("4. Monthly Report");
        System.out.println("5. Exit");
        System.out.print("Select an option: ");
    }

    private static void addTransaction() {
        try {
            System.out.print("Date (YYYY-MM-DD) [default today]: ");
            String dateStr = in.nextLine().trim();
            LocalDate date = dateStr.isEmpty() ? LocalDate.now() : LocalDate.parse(dateStr);

            System.out.print("Category: ");
            String category = in.nextLine().trim();
            if (category.isEmpty()) {
                System.out.println("Category cannot be empty. Transaction not saved.");
                return;
            }

            System.out.print("Amount: ");
            String amtStr = in.nextLine().trim();
            double amount;
            try {
                amount = Double.parseDouble(amtStr);
            } catch (NumberFormatException nfe) {
                System.out.println("Invalid amount. Please enter a numeric value.");
                return;
            }

            System.out.print("Type (I)ncome/(E)xpense [E]: ");
            String type = in.nextLine().trim();
            if (type.isEmpty() || type.equalsIgnoreCase("E")) {
                // store expenses as negative amounts
                if (amount > 0) amount = -amount;
            }

            System.out.print("Description (optional): ");
            String desc = in.nextLine().trim();

            Transaction t = new Transaction(date, category, amount, desc);
            dao.addTransaction(t);
            System.out.println("Saved.");
        } catch (Exception e) {
            System.err.println("Failed to add transaction: " + e.getMessage());
        }
    }

    private static void viewTransactions() {
        try {
            List<Transaction> list = dao.getAllTransactions();
            System.out.println("Date\tCategory\t\tAmount\tDescription");
            for (Transaction t : list) {
                System.out.println(t.toString());
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch transactions: " + e.getMessage());
        }
    }

    private static YearMonth promptYearMonthOrDefault() {
        System.out.print("Enter month (YYYY-MM) or press Enter for current month: ");
        String s = in.nextLine().trim();
        if (s.isEmpty()) return YearMonth.now();
        return YearMonth.parse(s);
    }

    private static void categorySummary() {
        try {
            YearMonth ym = promptYearMonthOrDefault();
            Map<String, Double> map = dao.getCategorySummaryForMonth(ym.getYear(), ym.getMonthValue());
            System.out.println("Category Summary for " + ym);
            if (map.isEmpty()) System.out.println("No transactions.");
            else map.forEach((k,v) -> System.out.printf("%s: %.2f\n", k, v));
        } catch (Exception e) {
            System.err.println("Failed to get category summary: " + e.getMessage());
        }
    }

    private static void monthlyReport() {
        try {
            YearMonth ym = promptYearMonthOrDefault();
            TransactionDAO.MonthlyReport r = dao.getMonthlyReport(ym.getYear(), ym.getMonthValue());
            System.out.println("Monthly Report for " + ym);
            System.out.printf("Total Income: %.2f\n", r.getTotalIncome());
            System.out.printf("Total Expenses: %.2f\n", r.getTotalExpenses());
            System.out.printf("Remaining Balance: %.2f\n", r.getRemaining());
        } catch (Exception e) {
            System.err.println("Failed to get monthly report: " + e.getMessage());
        }
    }
}
