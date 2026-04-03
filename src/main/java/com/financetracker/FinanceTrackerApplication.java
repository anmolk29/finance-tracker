package com.financetracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * FinanceTrackerApplication — The entry point of the entire Spring Boot application.
 *
 * @SpringBootApplication is a shortcut annotation that enables:
 *   1. @ComponentScan        → Auto-detects all @Service, @Controller, @Repository classes
 *   2. @EnableAutoConfiguration → Auto-configures Spring based on classpath (e.g., sets up H2)
 *   3. @Configuration       → Marks this as a source of bean definitions
 *
 * When you run this class, Spring Boot:
 *   - Starts an embedded Tomcat web server on port 8080
 *   - Creates all the database tables (JPA/Hibernate)
 *   - Loads seed data from data.sql
 *   - Registers all REST API endpoints
 */
@SpringBootApplication
public class FinanceTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(FinanceTrackerApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("  Personal Finance Tracker is running!");
        System.out.println("  API Base URL : http://localhost:8080/api");
        System.out.println("  H2 Console   : http://localhost:8080/h2-console");
        System.out.println("========================================\n");
    }
}
