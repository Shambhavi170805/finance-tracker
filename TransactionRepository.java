package com.financetracker;

import java.sql.SQLException;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

public interface TransactionRepository {
    void createTableIfNotExists() throws Exception;
    void addTransaction(Transaction t) throws Exception;
    List<Transaction> getAllTransactions() throws Exception;
    Map<String, Double> getCategorySummaryForMonth(int year, int month) throws Exception;
    TransactionDAO.MonthlyReport getMonthlyReport(int year, int month) throws Exception;
}
