package com.financetracker.model;

/**
 * Category — An enum listing all possible spending/income categories.
 *
 * Using an enum ensures that only valid categories can be stored in the system.
 * This prevents inconsistencies like "food", "Food", "FOOD" all meaning the same thing.
 *
 * HOW IT'S USED:
 * - Each Transaction is tagged with one Category.
 * - Each Budget is defined per Category (e.g., max ₹5000/month on FOOD).
 * - The summary report groups totals by Category.
 */
public enum Category {

    // ── Income categories ──────────────────────────────────
    SALARY,       // Regular employment income
    FREELANCE,    // Freelance or contract work
    INVESTMENT,   // Dividends, interest, capital gains
    OTHER_INCOME, // Miscellaneous income

    // ── Expense categories ─────────────────────────────────
    FOOD,         // Groceries, restaurants, takeaways
    TRANSPORT,    // Fuel, Uber, public transport
    SHOPPING,     // Clothing, electronics, online shopping
    UTILITIES,    // Electricity, water, internet, gas
    HEALTHCARE,   // Doctor, pharmacy, gym
    EDUCATION,    // Courses, books, tuition
    ENTERTAINMENT,// Movies, games, subscriptions
    RENT,         // Monthly rent / home loan EMI
    OTHER_EXPENSE // Miscellaneous expenses
}
