package com.financetracker.service;

import com.financetracker.dto.MonthlySummaryDTO;
import com.financetracker.dto.TransactionDTO;
import com.financetracker.model.Category;
import com.financetracker.model.TransactionType;

import java.time.LocalDate;
import java.util.List;

/**
 * TransactionService — The service layer interface defining all business operations
 * related to transactions.
 *
 * WHY DEFINE AN INTERFACE INSTEAD OF A CONCRETE CLASS?
 * This is the "Program to an interface, not an implementation" principle (from SOLID).
 *
 * Benefits:
 * 1. LOOSE COUPLING: The controller only depends on this interface, not the implementation.
 *    If we switch from H2 to MySQL later, the controller code doesn't change at all.
 * 2. TESTABILITY: In unit tests, we can inject a mock implementation of this interface
 *    instead of the real one (no database needed for tests).
 * 3. CLARITY: This interface acts as a clean "menu" of what the service can do,
 *    without exposing implementation details.
 *
 * The actual logic lives in TransactionServiceImpl.java.
 */
public interface TransactionService {

    /**
     * Create a new transaction (income or expense).
     * Validates input and saves to the database.
     * @param dto the transaction data from the API request
     * @return the created transaction with its generated ID
     */
    TransactionDTO createTransaction(TransactionDTO dto);

    /**
     * Retrieve all transactions, ordered by date (newest first).
     * @return list of all transactions
     */
    List<TransactionDTO> getAllTransactions();

    /**
     * Find a transaction by its unique ID.
     * Throws ResourceNotFoundException if not found.
     * @param id the transaction ID
     * @return the matching transaction
     */
    TransactionDTO getTransactionById(Long id);

    /**
     * Update an existing transaction's details.
     * Throws ResourceNotFoundException if the ID doesn't exist.
     * @param id  the ID of the transaction to update
     * @param dto the new data
     * @return the updated transaction
     */
    TransactionDTO updateTransaction(Long id, TransactionDTO dto);

    /**
     * Delete a transaction permanently.
     * Throws ResourceNotFoundException if the ID doesn't exist.
     * @param id the transaction ID to delete
     */
    void deleteTransaction(Long id);

    /**
     * Filter transactions by type (INCOME or EXPENSE).
     * @param type INCOME or EXPENSE
     * @return matching transactions
     */
    List<TransactionDTO> getTransactionsByType(TransactionType type);

    /**
     * Filter transactions by category (e.g., FOOD, SALARY).
     * @param category the category to filter by
     * @return matching transactions
     */
    List<TransactionDTO> getTransactionsByCategory(Category category);

    /**
     * Filter transactions within a date range.
     * @param startDate start of the range (inclusive)
     * @param endDate   end of the range (inclusive)
     * @return transactions in the date range
     */
    List<TransactionDTO> getTransactionsByDateRange(LocalDate startDate, LocalDate endDate);

    /**
     * Generate a monthly summary report showing income, expenses, savings,
     * savings rate, and spending breakdown by category.
     * @param year  e.g., 2024
     * @param month e.g., 11 (November)
     * @return a complete financial summary for the given month
     */
    MonthlySummaryDTO getMonthlySummary(int year, int month);
}
