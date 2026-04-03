package com.financetracker.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * GlobalExceptionHandler — A centralized place to handle ALL exceptions
 * thrown anywhere in the application and convert them to clean JSON responses.
 *
 * WITHOUT THIS CLASS:
 * If an exception is thrown, Spring returns a raw, ugly HTML error page
 * or a confusing stack trace — not useful for an API client.
 *
 * WITH THIS CLASS:
 * Every error returns a consistent, readable JSON structure like:
 * {
 *   "timestamp": "2024-11-15T10:30:00",
 *   "status": 404,
 *   "error": "Not Found",
 *   "message": "Transaction not found with ID: 999"
 * }
 *
 * KEY ANNOTATIONS:
 * @RestControllerAdvice → Marks this as a global interceptor for all controllers.
 *                         "Advice" = AOP (Aspect-Oriented Programming) concept.
 *                         It intercepts exceptions AFTER they leave the service layer.
 *
 * @ExceptionHandler(XxxException.class) → Binds a method to handle a specific exception type.
 *                                          When that exception is thrown anywhere, this method runs.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ──────────────────────────────────────────────────────────────────
    // HANDLER: Resource Not Found (404)
    // ──────────────────────────────────────────────────────────────────

    /**
     * Handles ResourceNotFoundException — thrown when an entity doesn't exist.
     * Returns HTTP 404 with a clear error message.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleResourceNotFound(
            ResourceNotFoundException ex) {

        Map<String, Object> body = buildErrorBody(
            HttpStatus.NOT_FOUND.value(),
            "Not Found",
            ex.getMessage()
        );
        return new ResponseEntity<>(body, HttpStatus.NOT_FOUND);
    }

    // ──────────────────────────────────────────────────────────────────
    // HANDLER: Validation Errors (400)
    // ──────────────────────────────────────────────────────────────────

    /**
     * Handles @Valid validation failures.
     * Thrown when the request body fails @NotNull, @NotBlank, @Positive, etc.
     *
     * Returns HTTP 400 with a map of which field failed and why:
     * {
     *   "timestamp": "...",
     *   "status": 400,
     *   "error": "Validation Failed",
     *   "message": "Input validation failed",
     *   "fieldErrors": {
     *     "amount": "Amount must be positive",
     *     "title": "Title cannot be empty"
     *   }
     * }
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(
            MethodArgumentNotValidException ex) {

        // Collect all field errors into a map: { fieldName -> errorMessage }
        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        Map<String, Object> body = buildErrorBody(
            HttpStatus.BAD_REQUEST.value(),
            "Validation Failed",
            "Input validation failed"
        );
        body.put("fieldErrors", fieldErrors); // add field-level detail

        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    // ──────────────────────────────────────────────────────────────────
    // HANDLER: Business Logic Violations (409 Conflict)
    // ──────────────────────────────────────────────────────────────────

    /**
     * Handles IllegalStateException — thrown for business rule violations.
     * Example: "A budget already exists for category FOOD."
     * Returns HTTP 409 Conflict.
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalState(
            IllegalStateException ex) {

        Map<String, Object> body = buildErrorBody(
            HttpStatus.CONFLICT.value(),
            "Conflict",
            ex.getMessage()
        );
        return new ResponseEntity<>(body, HttpStatus.CONFLICT);
    }

    // ──────────────────────────────────────────────────────────────────
    // HANDLER: Invalid Arguments (400)
    // ──────────────────────────────────────────────────────────────────

    /**
     * Handles IllegalArgumentException — thrown for invalid input.
     * Example: invalid enum value in the URL query param.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(
            IllegalArgumentException ex) {

        Map<String, Object> body = buildErrorBody(
            HttpStatus.BAD_REQUEST.value(),
            "Bad Request",
            ex.getMessage()
        );
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    // ──────────────────────────────────────────────────────────────────
    // HANDLER: Catch-All for Unexpected Errors (500)
    // ──────────────────────────────────────────────────────────────────

    /**
     * Handles any Exception not caught above.
     * Returns HTTP 500 Internal Server Error.
     * Logs the generic message — never expose raw stack traces to clients.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        Map<String, Object> body = buildErrorBody(
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "Internal Server Error",
            "An unexpected error occurred. Please try again later."
        );
        // In production, log ex.getMessage() to your logging system here
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // ──────────────────────────────────────────────────────────────────
    // PRIVATE HELPER
    // ──────────────────────────────────────────────────────────────────

    /**
     * Builds a consistent error response body as a Map (serialized to JSON).
     * LinkedHashMap preserves insertion order (so keys appear in a predictable order in JSON).
     */
    private Map<String, Object> buildErrorBody(int status, String error, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status);
        body.put("error", error);
        body.put("message", message);
        return body;
    }
}
