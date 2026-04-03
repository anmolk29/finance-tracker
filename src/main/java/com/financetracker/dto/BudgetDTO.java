package com.financetracker.dto;

import com.financetracker.model.Budget;
import com.financetracker.model.Category;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * BudgetDTO — Data Transfer Object for Budget create/update/response operations.
 *
 * In responses, we also include:
 *   - currentSpend:    how much has been spent in this category this month
 *   - remainingAmount: how much budget is left
 *   - isExceeded:      whether the limit has been crossed
 *
 * These extra fields are computed by the service layer, not stored in the DB.
 * They're included here to give the API client a complete picture without
 * needing to make multiple calls.
 */
public class BudgetDTO {

    private Long id;

    @NotNull(message = "Category is required")
    private Category category;

    @NotNull(message = "Monthly limit is required")
    @Positive(message = "Monthly limit must be positive")
    @Digits(integer = 10, fraction = 2, message = "Max 10 digits, 2 decimal places")
    private BigDecimal monthlyLimit;

    // ── Fields populated only in GET responses (computed by service) ──

    /** Total amount spent in this category in the current month */
    private BigDecimal currentSpend;

    /**
     * Remaining budget = monthlyLimit - currentSpend.
     * Can be negative if the budget is exceeded.
     */
    private BigDecimal remainingAmount;

    /** True if currentSpend > monthlyLimit */
    private boolean exceeded;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ──────────────────────────────────────────────────────────────────
    // CONSTRUCTORS
    // ──────────────────────────────────────────────────────────────────

    public BudgetDTO() {}

    /**
     * Static factory: converts a Budget entity into a BudgetDTO.
     * Computed fields (currentSpend, remainingAmount, exceeded) are filled
     * separately by the service after this basic conversion.
     */
    public static BudgetDTO from(Budget b) {
        BudgetDTO dto = new BudgetDTO();
        dto.setId(b.getId());
        dto.setCategory(b.getCategory());
        dto.setMonthlyLimit(b.getMonthlyLimit());
        dto.setCreatedAt(b.getCreatedAt());
        dto.setUpdatedAt(b.getUpdatedAt());
        return dto;
    }

    // ──────────────────────────────────────────────────────────────────
    // GETTERS & SETTERS
    // ──────────────────────────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public BigDecimal getMonthlyLimit() { return monthlyLimit; }
    public void setMonthlyLimit(BigDecimal monthlyLimit) { this.monthlyLimit = monthlyLimit; }

    public BigDecimal getCurrentSpend() { return currentSpend; }
    public void setCurrentSpend(BigDecimal currentSpend) { this.currentSpend = currentSpend; }

    public BigDecimal getRemainingAmount() { return remainingAmount; }
    public void setRemainingAmount(BigDecimal remainingAmount) { this.remainingAmount = remainingAmount; }

    public boolean isExceeded() { return exceeded; }
    public void setExceeded(boolean exceeded) { this.exceeded = exceeded; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
