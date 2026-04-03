package com.financetracker.service.impl;

import com.financetracker.dto.BudgetDTO;
import com.financetracker.exception.ResourceNotFoundException;
import com.financetracker.model.Budget;
import com.financetracker.model.Category;
import com.financetracker.repository.BudgetRepository;
import com.financetracker.repository.TransactionRepository;
import com.financetracker.service.BudgetService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

/**
 * BudgetServiceImpl — Implements budget CRUD and spending status calculations.
 *
 * KEY RESPONSIBILITY:
 * After fetching a Budget from the database, this service "enriches" it
 * with real-time spending data by querying the TransactionRepository.
 * This gives the caller a complete picture: limit + current spend + remaining.
 *
 * MULTIPLE REPOSITORY INJECTION:
 * This service depends on BOTH BudgetRepository AND TransactionRepository.
 * This is normal and shows why constructor injection is clean —
 * all dependencies are visible and explicit.
 */
@Service
public class BudgetServiceImpl implements BudgetService {

    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository; // needed to check current spend

    public BudgetServiceImpl(BudgetRepository budgetRepository,
                             TransactionRepository transactionRepository) {
        this.budgetRepository = budgetRepository;
        this.transactionRepository = transactionRepository;
    }

    // ──────────────────────────────────────────────────────────────────
    // CREATE
    // ──────────────────────────────────────────────────────────────────

    /**
     * Creates a new budget.
     * VALIDATION: Ensures no duplicate budget exists for the same category.
     * If FOOD already has a budget, throws IllegalStateException.
     */
    @Override
    @Transactional
    public BudgetDTO createBudget(BudgetDTO dto) {
        // Guard: prevent duplicate budgets for the same category
        if (budgetRepository.existsByCategory(dto.getCategory())) {
            throw new IllegalStateException(
                "A budget already exists for category: " + dto.getCategory() +
                ". Use the update endpoint to modify it."
            );
        }

        Budget budget = new Budget(dto.getCategory(), dto.getMonthlyLimit());
        Budget saved = budgetRepository.save(budget);

        // Return enriched DTO with current spending data
        return enrichWithSpendingData(BudgetDTO.from(saved));
    }

    // ──────────────────────────────────────────────────────────────────
    // READ
    // ──────────────────────────────────────────────────────────────────

    /**
     * Returns all budgets enriched with current month's spending data.
     *
     * STREAM PIPELINE BREAKDOWN:
     * 1. budgetRepository.findAll() → List<Budget> from DB
     * 2. .stream()                  → Open pipeline
     * 3. .map(BudgetDTO::from)      → Each Budget → BudgetDTO (basic)
     * 4. .map(this::enrichWithSpendingData) → Add currentSpend, remaining, exceeded
     * 5. .collect(...)              → Collect back to List<BudgetDTO>
     */
    @Override
    public List<BudgetDTO> getAllBudgets() {
        return budgetRepository.findAll()
            .stream()
            .map(BudgetDTO::from)
            .map(this::enrichWithSpendingData)
            .collect(Collectors.toList());
    }

    /**
     * Get budget for a specific category.
     * Enriches with current month's spending stats.
     */
    @Override
    public BudgetDTO getBudgetByCategory(Category category) {
        Budget budget = budgetRepository.findByCategory(category)
            .orElseThrow(() -> new ResourceNotFoundException(
                "No budget found for category: " + category));
        return enrichWithSpendingData(BudgetDTO.from(budget));
    }

    // ──────────────────────────────────────────────────────────────────
    // UPDATE
    // ──────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public BudgetDTO updateBudget(Long id, BudgetDTO dto) {
        Budget existing = budgetRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Budget not found with ID: " + id));

        // Only the monthly limit can be updated — category stays the same
        existing.setMonthlyLimit(dto.getMonthlyLimit());
        Budget updated = budgetRepository.save(existing);

        return enrichWithSpendingData(BudgetDTO.from(updated));
    }

    // ──────────────────────────────────────────────────────────────────
    // DELETE
    // ──────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void deleteBudget(Long id) {
        if (!budgetRepository.existsById(id)) {
            throw new ResourceNotFoundException("Budget not found with ID: " + id);
        }
        budgetRepository.deleteById(id);
    }

    // ──────────────────────────────────────────────────────────────────
    // PRIVATE HELPER: Enrich DTO with current spending data
    // ──────────────────────────────────────────────────────────────────

    /**
     * Adds real-time spending stats to a BudgetDTO.
     *
     * Called "enrich" because it adds computed information to an existing object.
     * This is a private helper method — only used within this class.
     *
     * It queries the transaction table to find out how much has been spent
     * in this budget's category during the CURRENT month.
     *
     * @param dto a BudgetDTO with basic fields already populated
     * @return the same DTO with currentSpend, remainingAmount, and exceeded filled in
     */
    private BudgetDTO enrichWithSpendingData(BudgetDTO dto) {
        // Get first and last day of the current month
        YearMonth currentMonth = YearMonth.now();
        LocalDate startDate = currentMonth.atDay(1);
        LocalDate endDate = currentMonth.atEndOfMonth();

        // Query: sum of expenses for this category in the current month
        BigDecimal currentSpend = transactionRepository.sumExpensesByCategoryAndDateRange(
            dto.getCategory(), startDate, endDate
        );

        // Calculate remaining budget (may be negative if over budget)
        BigDecimal remaining = dto.getMonthlyLimit().subtract(currentSpend);

        // Flag if over budget
        boolean exceeded = currentSpend.compareTo(dto.getMonthlyLimit()) > 0;

        // Set computed fields on the DTO
        dto.setCurrentSpend(currentSpend);
        dto.setRemainingAmount(remaining);
        dto.setExceeded(exceeded);

        return dto;
    }
}
