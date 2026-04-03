package com.financetracker.controller;

import com.financetracker.dto.MonthlySummaryDTO;
import com.financetracker.dto.TransactionDTO;
import com.financetracker.model.Category;
import com.financetracker.model.TransactionType;
import com.financetracker.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * TransactionController — The REST API "front door" for all transaction operations.
 *
 * This class ONLY handles HTTP concerns:
 *   - Mapping URLs to methods
 *   - Parsing request bodies / query parameters
 *   - Returning the right HTTP status codes
 *
 * It does NOT contain business logic — that lives in TransactionService.
 * This separation is called the "Single Responsibility Principle".
 *
 * KEY ANNOTATIONS:
 * @RestController    → Combines @Controller + @ResponseBody.
 *                     All methods return JSON automatically (no need to write JSON manually).
 * @RequestMapping    → Base URL prefix for all endpoints in this class.
 * @CrossOrigin       → Allows requests from any frontend origin (useful for testing with Postman/Swagger).
 *
 * HTTP METHODS USED:
 *   GET    → Retrieve data (safe, no side effects)
 *   POST   → Create new resource
 *   PUT    → Replace/update existing resource
 *   DELETE → Remove resource
 *
 * HTTP STATUS CODES:
 *   200 OK          → Successful GET / PUT / DELETE
 *   201 Created     → Successful POST (resource created)
 *   204 No Content  → Successful DELETE (nothing to return)
 *   400 Bad Request → Validation failed
 *   404 Not Found   → Resource doesn't exist
 */
@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*")
public class TransactionController {

    // The controller depends on the service INTERFACE (not the implementation).
    // This is Dependency Inversion — one of the SOLID principles.
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // ──────────────────────────────────────────────────────────────────
    // CREATE
    // POST /api/transactions
    // ──────────────────────────────────────────────────────────────────

    /**
     * Create a new transaction.
     *
     * @RequestBody → Tells Spring to deserialize the JSON request body into a TransactionDTO.
     * @Valid       → Triggers validation annotations on the DTO (@NotBlank, @Positive, etc.)
     *               If validation fails, MethodArgumentNotValidException is thrown,
     *               which GlobalExceptionHandler converts to a 400 response.
     *
     * ResponseEntity<TransactionDTO> → Lets us control BOTH the response body AND status code.
     *
     * Example Request:
     * POST /api/transactions
     * {
     *   "title": "Grocery Shopping",
     *   "amount": 1200.00,
     *   "type": "EXPENSE",
     *   "category": "FOOD",
     *   "note": "Weekly vegetables",
     *   "transactionDate": "2024-11-15"
     * }
     */
    @PostMapping
    public ResponseEntity<TransactionDTO> createTransaction(
            @Valid @RequestBody TransactionDTO dto) {
        TransactionDTO created = transactionService.createTransaction(dto);
        // 201 Created — standard HTTP status for successful resource creation
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // ──────────────────────────────────────────────────────────────────
    // READ ALL
    // GET /api/transactions
    // ──────────────────────────────────────────────────────────────────

    /**
     * Get all transactions (newest first).
     *
     * This also supports optional filtering via query parameters:
     *   ?type=EXPENSE
     *   ?category=FOOD
     *   ?startDate=2024-11-01&endDate=2024-11-30
     *
     * @RequestParam(required = false) → Query params are optional.
     *   If not provided, the parameter is null and we return all transactions.
     *
     * Example Requests:
     *   GET /api/transactions
     *   GET /api/transactions?type=EXPENSE
     *   GET /api/transactions?category=FOOD
     *   GET /api/transactions?startDate=2024-11-01&endDate=2024-11-30
     */
    @GetMapping
    public ResponseEntity<List<TransactionDTO>> getTransactions(
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) Category category,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        // Determine which filter to apply (priority: date range > category > type > none)
        List<TransactionDTO> result;

        if (startDate != null && endDate != null) {
            // Validate date range makes logical sense
            if (startDate.isAfter(endDate)) {
                throw new IllegalArgumentException("startDate must be before or equal to endDate");
            }
            result = transactionService.getTransactionsByDateRange(startDate, endDate);
        } else if (category != null) {
            result = transactionService.getTransactionsByCategory(category);
        } else if (type != null) {
            result = transactionService.getTransactionsByType(type);
        } else {
            result = transactionService.getAllTransactions();
        }

        return ResponseEntity.ok(result);
    }

    // ──────────────────────────────────────────────────────────────────
    // READ ONE
    // GET /api/transactions/{id}
    // ──────────────────────────────────────────────────────────────────

    /**
     * Get a single transaction by its ID.
     * @PathVariable → Extracts {id} from the URL path.
     *
     * Example: GET /api/transactions/5
     */
    @GetMapping("/{id}")
    public ResponseEntity<TransactionDTO> getTransactionById(@PathVariable Long id) {
        TransactionDTO dto = transactionService.getTransactionById(id);
        return ResponseEntity.ok(dto);
    }

    // ──────────────────────────────────────────────────────────────────
    // UPDATE
    // PUT /api/transactions/{id}
    // ──────────────────────────────────────────────────────────────────

    /**
     * Update an existing transaction.
     * Replaces all fields with the new data (full update / PUT semantics).
     *
     * Example: PUT /api/transactions/5
     * { "title": "Updated Grocery Run", "amount": 1500.00, ... }
     */
    @PutMapping("/{id}")
    public ResponseEntity<TransactionDTO> updateTransaction(
            @PathVariable Long id,
            @Valid @RequestBody TransactionDTO dto) {
        TransactionDTO updated = transactionService.updateTransaction(id, dto);
        return ResponseEntity.ok(updated);
    }

    // ──────────────────────────────────────────────────────────────────
    // DELETE
    // DELETE /api/transactions/{id}
    // ──────────────────────────────────────────────────────────────────

    /**
     * Delete a transaction by ID.
     * Returns 204 No Content — success, but nothing to return in the body.
     *
     * Example: DELETE /api/transactions/5
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable Long id) {
        transactionService.deleteTransaction(id);
        return ResponseEntity.noContent().build(); // 204 No Content
    }

    // ──────────────────────────────────────────────────────────────────
    // MONTHLY SUMMARY REPORT
    // GET /api/transactions/summary?year=2024&month=11
    // ──────────────────────────────────────────────────────────────────

    /**
     * Get a monthly financial summary report.
     * Defaults to the current year and month if not specified.
     *
     * Example Requests:
     *   GET /api/transactions/summary
     *   GET /api/transactions/summary?year=2024&month=11
     */
    @GetMapping("/summary")
    public ResponseEntity<MonthlySummaryDTO> getMonthlySummary(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {

        // Default to current year and month if not provided
        int targetYear  = (year  != null) ? year  : LocalDate.now().getYear();
        int targetMonth = (month != null) ? month : LocalDate.now().getMonthValue();

        // Validate month is in valid range
        if (targetMonth < 1 || targetMonth > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12");
        }

        MonthlySummaryDTO summary = transactionService.getMonthlySummary(targetYear, targetMonth);
        return ResponseEntity.ok(summary);
    }
}
