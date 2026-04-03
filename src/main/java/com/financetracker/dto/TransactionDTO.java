package com.financetracker.dto;

import com.financetracker.model.Category;
import com.financetracker.model.TransactionType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * TransactionDTO (Data Transfer Object) — The object exchanged between the
 * client (API caller) and the server.
 *
 * WHY NOT USE THE ENTITY DIRECTLY?
 * The Transaction entity is tied to JPA and the database. If we expose it directly:
 *   - We might accidentally expose internal fields (like createdAt, DB-specific stuff)
 *   - We can't control what fields are required for CREATE vs GET
 *   - Validation rules might differ between create and update operations
 *
 * The DTO acts as a "contract" — the exact shape of data the API accepts/returns.
 *
 * HOW IT FLOWS:
 *   Request JSON → TransactionDTO (validated) → Service converts to Transaction → Saved to DB
 *   DB → Transaction entity → Service converts to TransactionDTO → JSON Response
 */
public class TransactionDTO {

    /** Present in responses, not required in create requests */
    private Long id;

    @NotBlank(message = "Title cannot be empty")
    @Size(max = 100, message = "Title must be 100 characters or less")
    private String title;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    @Digits(integer = 10, fraction = 2, message = "Max 10 digits, 2 decimal places")
    private BigDecimal amount;

    @NotNull(message = "Transaction type is required (INCOME or EXPENSE)")
    private TransactionType type;

    @NotNull(message = "Category is required")
    private Category category;

    @Size(max = 255, message = "Note must be 255 characters or less")
    private String note;

    @NotNull(message = "Transaction date is required")
    private LocalDate transactionDate;

    /** Populated only in responses, not in create requests */
    private LocalDateTime createdAt;

    // ──────────────────────────────────────────────────────────────────
    // CONSTRUCTORS
    // ──────────────────────────────────────────────────────────────────

    public TransactionDTO() {}

    /** Used when converting a Transaction entity → DTO for the response */
    public TransactionDTO(Long id, String title, BigDecimal amount, TransactionType type,
                          Category category, String note, LocalDate transactionDate,
                          LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.note = note;
        this.transactionDate = transactionDate;
        this.createdAt = createdAt;
    }

    // ──────────────────────────────────────────────────────────────────
    // STATIC FACTORY METHOD
    // A clean way to build a DTO from an entity.
    // ──────────────────────────────────────────────────────────────────

    /**
     * Converts a Transaction entity (from database) into a TransactionDTO (for API response).
     * Called "from" as a convention for factory/conversion methods.
     *
     * @param t the Transaction entity
     * @return a TransactionDTO ready to serialize as JSON
     */
    public static TransactionDTO from(com.financetracker.model.Transaction t) {
        return new TransactionDTO(
            t.getId(),
            t.getTitle(),
            t.getAmount(),
            t.getType(),
            t.getCategory(),
            t.getNote(),
            t.getTransactionDate(),
            t.getCreatedAt()
        );
    }

    // ──────────────────────────────────────────────────────────────────
    // GETTERS & SETTERS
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
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
