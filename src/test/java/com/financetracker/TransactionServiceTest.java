package com.financetracker;

import com.financetracker.dto.TransactionDTO;
import com.financetracker.exception.ResourceNotFoundException;
import com.financetracker.model.Category;
import com.financetracker.model.Transaction;
import com.financetracker.model.TransactionType;
import com.financetracker.repository.TransactionRepository;
import com.financetracker.service.impl.TransactionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * TransactionServiceTest — Unit tests for the TransactionService business logic.
 *
 * UNIT TESTING EXPLAINED:
 * A unit test verifies ONE unit of code in isolation.
 * We test the service WITHOUT a real database — we replace the repository
 * with a "Mock" (a fake object that returns pre-programmed responses).
 *
 * WHY MOCK THE REPOSITORY?
 * - Tests run in milliseconds (no DB connection needed)
 * - Tests are deterministic (no side effects from other tests)
 * - We can test edge cases (e.g., "what if the DB returns empty?")
 *
 * TOOLS USED:
 * @ExtendWith(MockitoExtension.class) → Enables Mockito for this test class
 * @Mock         → Creates a fake (mock) TransactionRepository
 * @InjectMocks  → Creates a real TransactionServiceImpl with mocks injected
 * when(...)     → Programs the mock to return a specific value
 * verify(...)   → Checks a method was called on the mock
 * assertThat()  → AssertJ fluent assertions (readable test assertions)
 */
@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    private Transaction sampleTransaction;
    private TransactionDTO sampleDTO;

    /**
     * @BeforeEach → Runs before every test method.
     * Sets up reusable test data so each test starts with the same baseline.
     */
    @BeforeEach
    void setUp() {
        sampleTransaction = new Transaction(
            "Monthly Salary",
            new BigDecimal("85000.00"),
            TransactionType.INCOME,
            Category.SALARY,
            "Base salary",
            LocalDate.now()
        );
        sampleTransaction.setId(1L);

        sampleDTO = new TransactionDTO();
        sampleDTO.setTitle("Monthly Salary");
        sampleDTO.setAmount(new BigDecimal("85000.00"));
        sampleDTO.setType(TransactionType.INCOME);
        sampleDTO.setCategory(Category.SALARY);
        sampleDTO.setNote("Base salary");
        sampleDTO.setTransactionDate(LocalDate.now());
    }

    // ──────────────────────────────────────────────────────────────────
    // TEST: Create Transaction
    // ──────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Should create a transaction and return DTO with generated ID")
    void createTransaction_shouldReturnSavedDTO() {
        // ARRANGE: Program the mock to return our sample transaction when save() is called
        when(transactionRepository.save(any(Transaction.class))).thenReturn(sampleTransaction);

        // ACT: Call the service method
        TransactionDTO result = transactionService.createTransaction(sampleDTO);

        // ASSERT: Verify the result has expected values
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Monthly Salary");
        assertThat(result.getAmount()).isEqualByComparingTo("85000.00");
        assertThat(result.getType()).isEqualTo(TransactionType.INCOME);

        // VERIFY: Confirm save() was called exactly once
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    // ──────────────────────────────────────────────────────────────────
    // TEST: Get All Transactions
    // ──────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Should return all transactions as DTOs")
    void getAllTransactions_shouldReturnListOfDTOs() {
        // ARRANGE
        when(transactionRepository.findAllByOrderByTransactionDateDesc())
            .thenReturn(List.of(sampleTransaction));

        // ACT
        List<TransactionDTO> results = transactionService.getAllTransactions();

        // ASSERT
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getTitle()).isEqualTo("Monthly Salary");
    }

    // ──────────────────────────────────────────────────────────────────
    // TEST: Get By ID — Happy Path
    // ──────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Should return correct transaction DTO for valid ID")
    void getTransactionById_withValidId_shouldReturnDTO() {
        // ARRANGE: Mock findById to return our sample
        when(transactionRepository.findById(1L)).thenReturn(Optional.of(sampleTransaction));

        // ACT
        TransactionDTO result = transactionService.getTransactionById(1L);

        // ASSERT
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getCategory()).isEqualTo(Category.SALARY);
    }

    // ──────────────────────────────────────────────────────────────────
    // TEST: Get By ID — Not Found
    // ──────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Should throw ResourceNotFoundException for unknown ID")
    void getTransactionById_withInvalidId_shouldThrowException() {
        // ARRANGE: Mock findById to return empty (simulates "not in DB")
        when(transactionRepository.findById(999L)).thenReturn(Optional.empty());

        // ACT & ASSERT: Verify the exception is thrown with the right message
        assertThatThrownBy(() -> transactionService.getTransactionById(999L))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("999");
    }

    // ──────────────────────────────────────────────────────────────────
    // TEST: Delete — Not Found
    // ──────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting non-existent transaction")
    void deleteTransaction_withInvalidId_shouldThrowException() {
        // ARRANGE
        when(transactionRepository.existsById(999L)).thenReturn(false);

        // ACT & ASSERT
        assertThatThrownBy(() -> transactionService.deleteTransaction(999L))
            .isInstanceOf(ResourceNotFoundException.class);

        // VERIFY: deleteById was NEVER called since the entity didn't exist
        verify(transactionRepository, never()).deleteById(anyLong());
    }

    // ──────────────────────────────────────────────────────────────────
    // TEST: Filter by Type
    // ──────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Should return only INCOME transactions when filtered by type")
    void getTransactionsByType_shouldReturnFilteredResults() {
        // ARRANGE
        when(transactionRepository.findByType(TransactionType.INCOME))
            .thenReturn(List.of(sampleTransaction));

        // ACT
        List<TransactionDTO> results = transactionService.getTransactionsByType(TransactionType.INCOME);

        // ASSERT
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getType()).isEqualTo(TransactionType.INCOME);
    }
}
