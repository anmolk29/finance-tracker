package com.financetracker.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Transaction — The core domain model (entity) of the application.
 *
 * This class represents a single financial transaction — either money received
 * (INCOME) or money spent (EXPENSE).
 *
 * ANNOTATIONS EXPLAINED:
 * @Entity      → Tells JPA (Hibernate) this class maps to a database table
 * @Table       → Specifies the exact table name in the database
 * @Id          → Marks the primary key field
 * @GeneratedValue → Database auto-generates the ID (1, 2, 3, ...)
 * @Column      → Maps field to a specific column, with constraints
 * @Enumerated  → Stores enum as a STRING in DB (not a number index)
 *
 * DATABASE TABLE: "transaction"
 * Columns: id, title, amount, type, category, note, transaction_date
 */
@Entity
@Table(name = "transaction")
public class Transaction {

    // ──────────────────────────────────────────────────────────────────
    // FIELDS (mapped to database columns)
    // ──────────────────────────────────────────────────────────────────

    /** Auto-generated unique ID for each transaction */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Short description of the transaction.
     * @NotBlank ensures it's not null or whitespace-only.
     * @Size limits the length to avoid storing huge strings.
     */
    @NotBlank(message = "Title cannot be empty")
    @Size(max = 100, message = "Title must be 100 characters or less")
    @Column(nullable = false, length = 100)
    private String title;

    /**
     * The monetary amount.
     * BigDecimal is used (not double/float) because it handles money precisely
     * without floating-point rounding errors (e.g., 0.1 + 0.2 = 0.30000000...4 in double)
     * @Positive ensures the amount is always > 0.
     */
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be a positive number")
    @Digits(integer = 10, fraction = 2, message = "Amount can have max 10 digits and 2 decimal places")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    /**
     * Whether this is INCOME or EXPENSE.
     * EnumType.STRING stores "INCOME"/"EXPENSE" in the DB (not 0/1).
     * This makes the database human-readable.
     */
    @NotNull(message = "Transaction type is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionType type;

    /**
     * Which category this transaction belongs to (e.g., FOOD, SALARY).
     */
    @NotNull(message = "Category is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Category category;

    /**
     * Optional longer description / note for the transaction.
     * Can be null (no note required).
     */
    @Size(max = 255, message = "Note must be 255 characters or less")
    @Column(length = 255)
    private String note;

    /**
     * The date the transaction occurred.
     * Uses LocalDate (date-only, no time component).
     * Defaults to today if not provided.
     */
    @NotNull(message = "Transaction date is required")
    @Column(nullable = false)
    private LocalDate transactionDate;

    /**
     * Timestamp of when this record was created in the system.
     * Automatically set in the @PrePersist lifecycle hook below.
     * @Column(updatable = false) — this field never changes after initial insert.
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // ──────────────────────────────────────────────────────────────────
    // JPA LIFECYCLE HOOKS
    // ──────────────────────────────────────────────────────────────────

    /**
     * @PrePersist — Runs automatically just before INSERT into database.
     * Ensures createdAt is always set, even if the caller forgets.
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // ──────────────────────────────────────────────────────────────────
    // CONSTRUCTORS
    // ──────────────────────────────────────────────────────────────────

    /** JPA requires a no-argument constructor */
    public Transaction() {}

    /** Convenience constructor for creating a full transaction */
    public Transaction(String title, BigDecimal amount, TransactionType type,
                       Category category, String note, LocalDate transactionDate) {
        this.title = title;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.note = note;
        this.transactionDate = transactionDate;
    }

    // ──────────────────────────────────────────────────────────────────
    // GETTERS & SETTERS
    // (Standard Java pattern for encapsulation — access fields via methods)
    // ──────────────────────────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public LocalDate getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDate transactionDate) { this.transactionDate = transactionDate; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override
    public String toString() {
        return "Transaction{id=" + id + ", title='" + title + "', amount=" + amount
               + ", type=" + type + ", category=" + category + ", date=" + transactionDate + "}";
    }
}
