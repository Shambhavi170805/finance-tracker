package com.financetracker;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class TransactionTest {
    @Test
    public void testToStringContainsFields() {
        Transaction t = new Transaction(1, LocalDate.of(2026,3,12), "Food", -250.0, "Dinner");
        String s = t.toString();
        assertTrue(s.contains("2026-03-12"));
        assertTrue(s.contains("Food"));
        assertTrue(s.contains("-250.00"));
        assertTrue(s.contains("Dinner"));
    }
}
