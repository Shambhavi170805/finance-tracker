package com.financetracker;

import java.io.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

public class FileTransactionDAO implements TransactionRepository {
    private final File file;

    public FileTransactionDAO() {
        this.file = new File("data/transactions.csv");
        this.file.getParentFile().mkdirs();
        try {
            if (!file.exists()) file.createNewFile();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void createTableIfNotExists() {
        // nothing to do for file storage
    }

    @Override
    public synchronized void addTransaction(Transaction t) throws IOException {
        try (FileWriter fw = new FileWriter(file, true); BufferedWriter bw = new BufferedWriter(fw)) {
            // CSV: id,date,category,amount,description
            // id is auto-incremented based on existing lines
            int nextId = 1;
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    nextId++;
                }
            }
            String desc = t.getDescription() == null ? "" : t.getDescription().replaceAll("\n", " ").replaceAll(",", " ");
            String row = String.format("%d,%s,%s,%.2f,%s\n", nextId, t.getDate(), t.getCategory(), t.getAmount(), desc);
            bw.write(row);
        }
    }

    @Override
    public List<Transaction> getAllTransactions() throws IOException {
        List<Transaction> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",", 5);
                if (parts.length < 5) continue;
                int id = Integer.parseInt(parts[0]);
                LocalDate date = LocalDate.parse(parts[1]);
                String category = parts[2];
                double amount = Double.parseDouble(parts[3]);
                String desc = parts[4];
                list.add(new Transaction(id, date, category, amount, desc));
            }
        }
        return list;
    }

    @Override
    public Map<String, Double> getCategorySummaryForMonth(int year, int month) throws IOException {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        Map<String, Double> map = new LinkedHashMap<>();
        for (Transaction t : getAllTransactions()) {
            if (!t.getDate().isBefore(start) && !t.getDate().isAfter(end)) {
                map.put(t.getCategory(), map.getOrDefault(t.getCategory(), 0.0) + t.getAmount());
            }
        }
        return map;
    }

    @Override
    public TransactionDAO.MonthlyReport getMonthlyReport(int year, int month) throws IOException {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        double income = 0.0;
        double expenses = 0.0;
        for (Transaction t : getAllTransactions()) {
            if (!t.getDate().isBefore(start) && !t.getDate().isAfter(end)) {
                double amt = t.getAmount();
                if (amt >= 0) income += amt; else expenses += amt;
            }
        }
        return new TransactionDAO.MonthlyReport(income, Math.abs(expenses));
    }
}
