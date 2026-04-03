package com.financetracker.service.impl;

import com.financetracker.dto.MonthlySummaryDTO;
import com.financetracker.dto.TransactionDTO;
import com.financetracker.exception.ResourceNotFoundException;
import com.financetracker.model.Category;
import com.financetracker.model.Transaction;
import com.financetracker.model.TransactionType;
import com.financetracker.repository.TransactionRepository;
import com.financetracker.service.TransactionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * TransactionServiceImpl — The concrete implementation of TransactionService.
 * Contains all business logic for transaction operations.
 *
 * @Service marks this as a Spring "service" component — Spring auto-creates
 * one instance of this class and injects it wherever TransactionService is needed.
 *
 * DEPENDENCY INJECTION:
 * Instead of creating: TransactionRepository repo = new TransactionRepository();
 * Spring automatically "injects" the repository through the constructor.
 * This is called Constructor Injection — the preferred pattern.
 *
 * @Transactional — On write operations (create, update, delete), this annotation
 * ensures the operation is wrapped in a database transaction:
 *   - If everything succeeds → COMMIT (changes saved)
 *   - If any exception occurs → ROLLBACK (changes undone)
 * This prevents partial data corruption.
 */
@Service
public class TransactionServiceImpl implements TransactionService {

    // The repository is injected by Spring — we don't create it manually
    private final TransactionRepository transactionRepository;

    /**
     * Constructor Injection.
     * Spring sees this constructor and automatically provides the
     * TransactionRepository bean when creating this service.
     */
    public TransactionServiceImpl(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    // ──────────────────────────────────────────────────────────────────
    // CREATE
    // ──────────────────────────────────────────────────────────────────

    /**
     * Creates a new transaction.
     *
     * STEPS:
     * 1. Convert the DTO (API input) into a Transaction entity (DB model)
     * 2. Default the date to today if not provided
     * 3. Save to database (repository.save() generates SQL INSERT)
     * 4. Convert saved entity back to DTO and return it
     *
     * @Transactional ensures the save either fully succeeds or fully rolls back.
     */
    @Override
    @Transactional
    public TransactionDTO createTransaction(TransactionDTO dto) {
        // Step 1: Map DTO fields to a new Transaction entity
        Transaction transaction = new Transaction();
        transaction.setTitle(dto.getTitle());
        transaction.setAmount(dto.getAmount());
        transaction.setType(dto.getType());
        transaction.setCategory(dto.getCategory());
        transaction.setNote(dto.getNote());

        // Step 2: Default to today if no date provided
        transaction.setTransactionDate(
            dto.getTransactionDate() != null ? dto.getTransactionDate() : LocalDate.now()
        );

        // Step 3: Persist to database — returns the saved entity with generated ID
        Transaction saved = transactionRepository.save(transaction);

        // Step 4: Convert entity back to DTO for the API response
        return TransactionDTO.from(saved);
    }

    // ──────────────────────────────────────────────────────────────────
    // READ
    // ──────────────────────────────────────────────────────────────────

    /**
     * Returns all transactions sorted by date (newest first).
     *
     * STREAMS & LAMBDA EXPLAINED:
     * transactionRepository.findAllByOrderByTransactionDateDesc()
     *   returns: List<Transaction>  (raw entities from DB)
     *
     * .stream()              → opens a "pipeline" to process elements
     * .map(TransactionDTO::from) → transforms each Transaction → TransactionDTO
     *                           TransactionDTO::from is a method reference (shorthand for
     *                           t -> TransactionDTO.from(t))
     * .collect(Collectors.toList()) → collects results back into a List
     */
    @Override
    public List<TransactionDTO> getAllTransactions() {
        return transactionRepository.findAllByOrderByTransactionDateDesc()
            .stream()
            .map(TransactionDTO::from)
            .collect(Collectors.toList());
    }

    /**
     * Finds a transaction by ID, or throws a clear error if not found.
     *
     * findById() returns Optional<Transaction> — might be empty if ID doesn't exist.
     * .orElseThrow() unwraps the Optional or throws the given exception.
     */
    @Override
    public TransactionDTO getTransactionById(Long id) {
        Transaction transaction = transactionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Transaction not found with ID: " + id));
        return TransactionDTO.from(transaction);
    }

    // ──────────────────────────────────────────────────────────────────
    // UPDATE
    // ──────────────────────────────────────────────────────────────────

    /**
     * Updates an existing transaction.
     *
     * PATTERN: "Find → Modify → Save"
     * 1. Load the existing entity from DB (ensures it exists)
     * 2. Update only the fields provided in the DTO
     * 3. Save (JPA detects changes and issues an SQL UPDATE)
     */
    @Override
    @Transactional
    public TransactionDTO updateTransaction(Long id, TransactionDTO dto) {
        // Step 1: Verify the transaction exists
        Transaction existing = transactionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Transaction not found with ID: " + id));

        // Step 2: Update fields
        existing.setTitle(dto.getTitle());
        existing.setAmount(dto.getAmount());
        existing.setType(dto.getType());
        existing.setCategory(dto.getCategory());
        existing.setNote(dto.getNote());
        existing.setTransactionDate(dto.getTransactionDate());

        // Step 3: Save updated entity
        Transaction updated = transactionRepository.save(existing);
        return TransactionDTO.from(updated);
    }

    // ──────────────────────────────────────────────────────────────────
    // DELETE
    // ──────────────────────────────────────────────────────────────────

    /**
     * Deletes a transaction. Throws ResourceNotFoundException if ID not found.
     * We check existence first so we can return a meaningful error,
     * instead of silently doing nothing (which deleteById would do).
     */
    @Override
    @Transactional
    public void deleteTransaction(Long id) {
        if (!transactionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Transaction not found with ID: " + id);
        }
        transactionRepository.deleteById(id);
    }

    // ──────────────────────────────────────────────────────────────────
    // FILTERS
    // ──────────────────────────────────────────────────────────────────

    @Override
    public List<TransactionDTO> getTransactionsByType(TransactionType type) {
        return transactionRepository.findByType(type)
            .stream()
            .map(TransactionDTO::from)
            .collect(Collectors.toList());
    }

    @Override
    public List<TransactionDTO> getTransactionsByCategory(Category category) {
        return transactionRepository.findByCategory(category)
            .stream()
            .map(TransactionDTO::from)
            .collect(Collectors.toList());
    }

    @Override
    public List<TransactionDTO> getTransactionsByDateRange(LocalDate startDate, LocalDate endDate) {
        return transactionRepository.findByTransactionDateBetween(startDate, endDate)
            .stream()
            .map(TransactionDTO::from)
            .collect(Collectors.toList());
    }

    // ──────────────────────────────────────────────────────────────────
    // MONTHLY SUMMARY REPORT
    // ──────────────────────────────────────────────────────────────────

    /**
     * Generates a complete financial summary for a given month.
     *
     * This is the most complex method — it:
     * 1. Computes the start/end dates of the requested month
     * 2. Queries total income for that range
     * 3. Queries total expenses for that range
     * 4. Calculates net savings and savings rate
     * 5. Groups expenses by category using streams
     */
    @Override
    public MonthlySummaryDTO getMonthlySummary(int year, int month) {

        // Step 1: Build the date range for the given year-month
        // YearMonth is a Java class that represents a specific month (e.g., 2024-11)
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);           // e.g., 2024-11-01
        LocalDate endDate = yearMonth.atEndOfMonth();        // e.g., 2024-11-30

        // Step 2: Query aggregate totals from the repository
        BigDecimal totalIncome = transactionRepository.sumAmountByTypeAndDateRange(
            TransactionType.INCOME, startDate, endDate);

        BigDecimal totalExpenses = transactionRepository.sumAmountByTypeAndDateRange(
            TransactionType.EXPENSE, startDate, endDate);

        // Step 3: Calculate net savings = income - expenses
        BigDecimal netSavings = totalIncome.subtract(totalExpenses);

        // Step 4: Calculate savings rate = (netSavings / totalIncome) * 100
        // Guard against division by zero when totalIncome is 0
        BigDecimal savingsRate = BigDecimal.ZERO;
        if (totalIncome.compareTo(BigDecimal.ZERO) > 0) {
            savingsRate = netSavings
                .divide(totalIncome, 4, RoundingMode.HALF_UP)  // 4 decimal places during division
                .multiply(new BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP);             // round to 2 decimal places
        }

        // Step 5: Build expense breakdown by category
        // Repository returns List<Object[]> where each row = [Category, BigDecimal]
        List<Object[]> rawGrouped = transactionRepository.sumExpensesGroupedByCategory(startDate, endDate);

        // Convert the raw Object[] list into a Map<Category, BigDecimal>
        // EnumMap is a high-performance Map implementation optimized for enum keys
        Map<Category, BigDecimal> expenseByCategory = new EnumMap<>(Category.class);
        for (Object[] row : rawGrouped) {
            Category category = (Category) row[0];
            BigDecimal amount  = (BigDecimal) row[1];
            expenseByCategory.put(category, amount);
        }

        return new MonthlySummaryDTO(
            year, month,
            totalIncome, totalExpenses,
            netSavings, savingsRate,
            expenseByCategory
        );
    }
}
