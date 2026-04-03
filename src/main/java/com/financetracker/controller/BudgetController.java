package com.financetracker.controller;

import com.financetracker.dto.BudgetDTO;
import com.financetracker.model.Category;
import com.financetracker.service.BudgetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * BudgetController — REST API layer for budget management.
 *
 * BASE URL: /api/budgets
 *
 * ENDPOINTS:
 *   POST   /api/budgets                    → Set a new monthly budget for a category
 *   GET    /api/budgets                    → List all budgets with current spend status
 *   GET    /api/budgets/category/{category}→ Get budget for a specific category
 *   PUT    /api/budgets/{id}               → Update a budget's monthly limit
 *   DELETE /api/budgets/{id}               → Remove a budget
 *
 * WHAT MAKES THIS INTERESTING FOR A RESUME:
 * The GET endpoints return ENRICHED data — not just raw DB records.
 * The response includes computed fields: currentSpend, remainingAmount, exceeded.
 * This shows you understand that APIs should serve the client's needs,
 * not just dump raw database rows.
 */
@RestController
@RequestMapping("/api/budgets")
@CrossOrigin(origins = "*")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    // ──────────────────────────────────────────────────────────────────
    // CREATE
    // POST /api/budgets
    // ──────────────────────────────────────────────────────────────────

    /**
     * Set a monthly budget for a spending category.
     *
     * Example Request:
     * POST /api/budgets
     * { "category": "FOOD", "monthlyLimit": 5000.00 }
     *
     * Example Response (201 Created):
     * {
     *   "id": 1,
     *   "category": "FOOD",
     *   "monthlyLimit": 5000.00,
     *   "currentSpend": 2100.00,
     *   "remainingAmount": 2900.00,
     *   "exceeded": false
     * }
     */
    @PostMapping
    public ResponseEntity<BudgetDTO> createBudget(@Valid @RequestBody BudgetDTO dto) {
        BudgetDTO created = budgetService.createBudget(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // ──────────────────────────────────────────────────────────────────
    // READ ALL
    // GET /api/budgets
    // ──────────────────────────────────────────────────────────────────

    /**
     * List all configured budgets with real-time spending status for the current month.
     * This gives the user a full dashboard view:
     *   - Which categories have limits set
     *   - How much has been spent vs. the limit
     *   - Whether any limit has been exceeded (alert!)
     */
    @GetMapping
    public ResponseEntity<List<BudgetDTO>> getAllBudgets() {
        List<BudgetDTO> budgets = budgetService.getAllBudgets();
        return ResponseEntity.ok(budgets);
    }

    // ──────────────────────────────────────────────────────────────────
    // READ BY CATEGORY
    // GET /api/budgets/category/{category}
    // ──────────────────────────────────────────────────────────────────

    /**
     * Get the budget and spending status for a specific category.
     * Useful when a user wants to check just one category.
     *
     * Example: GET /api/budgets/category/FOOD
     *
     * @PathVariable Category category →
     *   Spring automatically converts the string "FOOD" from the URL
     *   into the Category enum value. If the string doesn't match any
     *   enum constant, it throws an exception (handled by GlobalExceptionHandler).
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<BudgetDTO> getBudgetByCategory(@PathVariable Category category) {
        BudgetDTO budget = budgetService.getBudgetByCategory(category);
        return ResponseEntity.ok(budget);
    }

    // ──────────────────────────────────────────────────────────────────
    // UPDATE
    // PUT /api/budgets/{id}
    // ──────────────────────────────────────────────────────────────────

    /**
     * Update an existing budget's monthly spending limit.
     * Only the limit can be changed — the category stays the same.
     *
     * Example: PUT /api/budgets/1
     * { "category": "FOOD", "monthlyLimit": 6000.00 }
     */
    @PutMapping("/{id}")
    public ResponseEntity<BudgetDTO> updateBudget(
            @PathVariable Long id,
            @Valid @RequestBody BudgetDTO dto) {
        BudgetDTO updated = budgetService.updateBudget(id, dto);
        return ResponseEntity.ok(updated);
    }

    // ──────────────────────────────────────────────────────────────────
    // DELETE
    // DELETE /api/budgets/{id}
    // ──────────────────────────────────────────────────────────────────

    /**
     * Remove a budget (unset the spending limit for a category).
     * Returns 204 No Content on success.
     *
     * Example: DELETE /api/budgets/1
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBudget(@PathVariable Long id) {
        budgetService.deleteBudget(id);
        return ResponseEntity.noContent().build();
    }
}
