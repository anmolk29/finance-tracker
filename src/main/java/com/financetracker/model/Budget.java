package com.financetracker.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Budget — Represents a monthly spending limit set for a specific category.
 *
 * For example: "I want to spend at most ₹5000/month on FOOD."
 *
 * Each Budget is unique per Category — you can't have two budgets for FOOD.
 * The unique constraint is enforced both at the database level (@Column unique=true)
 * and the application level (service layer validation).
 *
 * DATABASE TABLE: "budget"
 * Columns: id, category, monthly_limit, created_at
 */
@Entity
@Table(name = "budget")
public class Budget {

    /** Auto-generated unique ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The spending category this budget applies to.
     * unique = true → Only one budget allowed per category in the DB.
     */
    @NotNull(message = "Category is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30, unique = true)
    private Category category;

    /**
     * The monthly spending limit for this category.
     * Must be a positive value (can't set a budget of -100 or 0).
     */
    @NotNull(message = "Monthly limit is required")
    @Positive(message = "Monthly limit must be positive")
    @Digits(integer = 10, fraction = 2, message = "Amount can have max 10 digits and 2 decimal places")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal monthlyLimit;

    /** Timestamp of when this budget was first created */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Timestamp of the last update */
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    // ──────────────────────────────────────────────────────────────────
    // JPA LIFECYCLE HOOKS
    // ──────────────────────────────────────────────────────────────────

    /** Runs before the first INSERT — sets both timestamps */
    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    /** Runs before every UPDATE — updates the updatedAt timestamp */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // ──────────────────────────────────────────────────────────────────
    // CONSTRUCTORS
    // ──────────────────────────────────────────────────────────────────

    public Budget() {}

    public Budget(Category category, BigDecimal monthlyLimit) {
        this.category = category;
        this.monthlyLimit = monthlyLimit;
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

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    @Override
    public String toString() {
        return "Budget{id=" + id + ", category=" + category
               + ", monthlyLimit=" + monthlyLimit + "}";
    }
}
