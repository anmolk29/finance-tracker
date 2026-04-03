package com.financetracker.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * ResourceNotFoundException — A custom exception thrown when a requested
 * entity (Transaction, Budget, etc.) doesn't exist in the database.
 *
 * WHY CREATE CUSTOM EXCEPTIONS?
 * Java has generic exceptions like RuntimeException, but they don't tell you
 * WHAT went wrong. A ResourceNotFoundException clearly communicates:
 * "You asked for something that doesn't exist."
 *
 * @ResponseStatus(HttpStatus.NOT_FOUND) — When this exception is thrown,
 * Spring automatically sends back HTTP status 404 (Not Found).
 *
 * HIERARCHY:
 * ResourceNotFoundException → RuntimeException → Exception → Throwable
 *
 * We extend RuntimeException (not checked Exception) because:
 * - We don't want callers forced to wrap every service call in try-catch
 * - Spring @Transactional automatically rolls back on RuntimeExceptions
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Constructor that accepts a descriptive message.
     * Example: "Transaction not found with ID: 42"
     *
     * The 'super(message)' call passes the message to RuntimeException,
     * which stores it and makes it available via getMessage().
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
