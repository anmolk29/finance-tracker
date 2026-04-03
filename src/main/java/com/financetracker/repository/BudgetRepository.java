package com.financetracker.repository;

import com.financetracker.model.Budget;
import com.financetracker.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * BudgetRepository — Data access layer for Budget entities.
 *
 * Extends JpaRepository → gets all standard CRUD methods for free.
 *
 * We add one custom method: findByCategory.
 * Since each category has at most one budget, this returns Optional<Budget>
 * (either a budget exists for that category, or it doesn't).
 *
 * OPTIONAL<T> IN JAVA:
 * Optional is a container that may or may not hold a value.
 * It forces you to explicitly handle the "not found" case,
 * avoiding NullPointerExceptions. Example:
 *
 *   Optional<Budget> result = repo.findByCategory(FOOD);
 *   if (result.isPresent()) { ... use result.get() ... }
 *   else { ... category not found ... }
 *   // or more elegantly:
 *   Budget b = result.orElseThrow(() -> new NotFoundException("No budget for FOOD"));
 */
@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {

    /**
     * Find the budget for a specific category.
     * Returns Optional.empty() if no budget has been set for that category.
     * SQL: SELECT * FROM budget WHERE category = ? LIMIT 1
     */
    Optional<Budget> findByCategory(Category category);

    /**
     * Check if a budget already exists for a given category.
     * Used before creating a new budget to prevent duplicates.
     * SQL: SELECT COUNT(*) > 0 FROM budget WHERE category = ?
     */
    boolean existsByCategory(Category category);
}
