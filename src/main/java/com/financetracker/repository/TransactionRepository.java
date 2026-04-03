package com.financetracker.repository;

import com.financetracker.model.Category;
import com.financetracker.model.Transaction;
import com.financetracker.model.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * TransactionRepository — The data access layer for transactions.
 *
 * WHY DOES THIS INTERFACE DO SO MUCH WITH SO LITTLE CODE?
 * Spring Data JPA generates the actual SQL and implementation code at runtime.
 * We only define WHAT we want — Spring figures out HOW to do it.
 *
 * JpaRepository<Transaction, Long> gives us these methods for FREE:
 *   - save(transaction)         → INSERT or UPDATE
 *   - findById(id)              → SELECT by primary key
 *   - findAll()                 → SELECT all rows
 *   - deleteById(id)            → DELETE by primary key
 *   - count()                   → SELECT COUNT(*)
 *   - existsById(id)            → SELECT 1 WHERE id = ?
 *
 * METHOD NAMING CONVENTION (Spring Data "Query Derivation"):
 * Spring reads the method name and auto-generates the SQL:
 *   findByType          → SELECT * FROM transaction WHERE type = ?
 *   findByCategory      → SELECT * FROM transaction WHERE category = ?
 *   findByTypeAndCategory → WHERE type = ? AND category = ?
 *
 * @Repository marks this as a Spring-managed data access component.
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // ──────────────────────────────────────────────────────────────────
    // DERIVED QUERY METHODS (Spring generates SQL from method name)
    // ──────────────────────────────────────────────────────────────────

    /**
     * Get all transactions of a specific type (INCOME or EXPENSE).
     * SQL: SELECT * FROM transaction WHERE type = ?
     */
    List<Transaction> findByType(TransactionType type);

    /**
     * Get all transactions in a specific category.
     * SQL: SELECT * FROM transaction WHERE category = ?
     */
    List<Transaction> findByCategory(Category category);

    /**
     * Get transactions within a date range (inclusive on both ends).
     * SQL: SELECT * FROM transaction WHERE transaction_date BETWEEN ? AND ?
     * Used for: "Show me all transactions in November 2024"
     */
    List<Transaction> findByTransactionDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * Filter by both type and date range.
     * SQL: WHERE type = ? AND transaction_date BETWEEN ? AND ?
     */
    List<Transaction> findByTypeAndTransactionDateBetween(
        TransactionType type, LocalDate startDate, LocalDate endDate);

    /**
     * Filter by category and date range.
     */
    List<Transaction> findByCategoryAndTransactionDateBetween(
        Category category, LocalDate startDate, LocalDate endDate);

    /**
     * Get all transactions ordered by date (newest first).
     * SQL: SELECT * FROM transaction ORDER BY transaction_date DESC
     */
    List<Transaction> findAllByOrderByTransactionDateDesc();

    // ──────────────────────────────────────────────────────────────────
    // CUSTOM JPQL QUERIES (for operations derived queries can't handle)
    // ──────────────────────────────────────────────────────────────────

    /**
     * Sum total amount for a given type within a date range.
     * Used for: "What is my total income/expense this month?"
     *
     * @Query uses JPQL (Java Persistence Query Language) — like SQL but operates
     * on Java objects (Transaction) instead of tables.
     *
     * COALESCE returns 0 if there are no matching transactions (prevents null).
     */
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t " +
           "WHERE t.type = :type AND t.transactionDate BETWEEN :start AND :end")
    BigDecimal sumAmountByTypeAndDateRange(
        @Param("type") TransactionType type,
        @Param("start") LocalDate start,
        @Param("end") LocalDate end
    );

    /**
     * Sum expenses for a specific category within a date range.
     * Used for: "How much have I spent on FOOD this month?" (for budget comparison)
     */
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t " +
           "WHERE t.type = 'EXPENSE' AND t.category = :category " +
           "AND t.transactionDate BETWEEN :start AND :end")
    BigDecimal sumExpensesByCategoryAndDateRange(
        @Param("category") Category category,
        @Param("start") LocalDate start,
        @Param("end") LocalDate end
    );

    /**
     * Get spending grouped by category for a given month.
     * Returns a list of Object[] where [0]=category, [1]=total.
     * Used to build the expenseByCategory map in MonthlySummaryDTO.
     */
    @Query("SELECT t.category, SUM(t.amount) FROM Transaction t " +
           "WHERE t.type = 'EXPENSE' AND t.transactionDate BETWEEN :start AND :end " +
           "GROUP BY t.category ORDER BY SUM(t.amount) DESC")
    List<Object[]> sumExpensesGroupedByCategory(
        @Param("start") LocalDate start,
        @Param("end") LocalDate end
    );
}
