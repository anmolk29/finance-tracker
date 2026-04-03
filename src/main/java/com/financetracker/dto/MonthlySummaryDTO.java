package com.financetracker.dto;

import com.financetracker.model.Category;
import java.math.BigDecimal;
import java.util.Map;

/**
 * MonthlySummaryDTO — A read-only object returned by the "summary" endpoint.
 *
 * This is a REPORT object — it doesn't map to any database table.
 * It's assembled by the service layer by querying and aggregating transaction data.
 *
 * WHAT IT SHOWS:
 *   - Total income for the month
 *   - Total expenses for the month
 *   - Net savings (income - expenses)
 *   - A breakdown of expenses by category
 *   - Month and year of the summary
 *
 * EXAMPLE RESPONSE:
 * {
 *   "year": 2024,
 *   "month": 11,
 *   "totalIncome": 100000.00,
 *   "totalExpenses": 6450.00,
 *   "netSavings": 93550.00,
 *   "savingsRate": 93.55,
 *   "expenseByCategory": {
 *     "FOOD": 2100.00,
 *     "TRANSPORT": 1000.00,
 *     "UTILITIES": 850.00,
 *     ...
 *   }
 * }
 */
public class MonthlySummaryDTO {

    private int year;
    private int month;
    private BigDecimal totalIncome;
    private BigDecimal totalExpenses;
    private BigDecimal netSavings;

    /**
     * Savings rate as a percentage.
     * Formula: (netSavings / totalIncome) * 100
     * If income is 0, this is 0 to avoid division by zero.
     */
    private BigDecimal savingsRate;

    /**
     * A Map where:
     *   Key   = Category (e.g., FOOD, TRANSPORT)
     *   Value = Total spent in that category this month
     *
     * Map is a Java collection that stores key-value pairs — perfect for grouping data.
     */
    private Map<Category, BigDecimal> expenseByCategory;

    // ──────────────────────────────────────────────────────────────────
    // CONSTRUCTORS
    // ──────────────────────────────────────────────────────────────────

    public MonthlySummaryDTO() {}

    public MonthlySummaryDTO(int year, int month, BigDecimal totalIncome,
                              BigDecimal totalExpenses, BigDecimal netSavings,
                              BigDecimal savingsRate,
                              Map<Category, BigDecimal> expenseByCategory) {
        this.year = year;
        this.month = month;
        this.totalIncome = totalIncome;
        this.totalExpenses = totalExpenses;
        this.netSavings = netSavings;
        this.savingsRate = savingsRate;
        this.expenseByCategory = expenseByCategory;
    }

    // ──────────────────────────────────────────────────────────────────
    // GETTERS & SETTERS
    // ──────────────────────────────────────────────────────────────────

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }

    public BigDecimal getTotalIncome() { return totalIncome; }
    public void setTotalIncome(BigDecimal totalIncome) { this.totalIncome = totalIncome; }

    public BigDecimal getTotalExpenses() { return totalExpenses; }
    public void setTotalExpenses(BigDecimal totalExpenses) { this.totalExpenses = totalExpenses; }

    public BigDecimal getNetSavings() { return netSavings; }
    public void setNetSavings(BigDecimal netSavings) { this.netSavings = netSavings; }

    public BigDecimal getSavingsRate() { return savingsRate; }
    public void setSavingsRate(BigDecimal savingsRate) { this.savingsRate = savingsRate; }

    public Map<Category, BigDecimal> getExpenseByCategory() { return expenseByCategory; }
    public void setExpenseByCategory(Map<Category, BigDecimal> expenseByCategory) {
        this.expenseByCategory = expenseByCategory;
    }
}
