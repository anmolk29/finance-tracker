package com.financetracker.service;

import com.financetracker.dto.BudgetDTO;
import com.financetracker.model.Category;

import java.util.List;

/**
 * BudgetService — Interface defining all business operations for budget management.
 *
 * Core Features:
 * 1. Set a monthly spending limit per category
 * 2. Update an existing budget limit
 * 3. View all budgets with current spend vs. limit
 * 4. Delete a budget
 * 5. Get budget status for a specific category (used for alerts)
 */
public interface BudgetService {

    /**
     * Create a new budget for a category.
     * Throws an exception if a budget already exists for that category.
     * @param dto the budget data (category + monthly limit)
     * @return the created budget with current spend info
     */
    BudgetDTO createBudget(BudgetDTO dto);

    /**
     * Get all budgets with their current month's spending status.
     * @return list of all budgets enriched with spend data
     */
    List<BudgetDTO> getAllBudgets();

    /**
     * Get budget details for a specific category.
     * @param category the spending category
     * @return budget with current month's spending stats
     */
    BudgetDTO getBudgetByCategory(Category category);

    /**
     * Update the monthly limit for an existing budget.
     * @param id  the budget ID
     * @param dto the updated budget data
     * @return the updated budget
     */
    BudgetDTO updateBudget(Long id, BudgetDTO dto);

    /**
     * Delete a budget (removes the spending limit for a category).
     * @param id the budget ID to delete
     */
    void deleteBudget(Long id);
}
