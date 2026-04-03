package com.financetracker.model;

/**
 * TransactionType — An enum (enumeration) representing the two possible types
 * of a financial transaction.
 *
 * WHY USE AN ENUM?
 * Instead of storing raw strings like "income" or "INCOME" (which can be
 * misspelled or inconsistent), enums give us a fixed, type-safe set of values.
 * The compiler will catch any typo at build time, not runtime.
 *
 * In the database, this is stored as a VARCHAR (e.g., "INCOME" or "EXPENSE").
 */
public enum TransactionType {

    /** Money coming IN (salary, freelance, investment returns, etc.) */
    INCOME,

    /** Money going OUT (rent, groceries, utilities, etc.) */
    EXPENSE
}
