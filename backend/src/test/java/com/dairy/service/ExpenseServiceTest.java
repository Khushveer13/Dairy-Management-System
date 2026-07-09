package com.dairy.service;

import com.dairy.dto.ExpenseDTO;
import com.dairy.exception.ResourceNotFoundException;
import com.dairy.model.Expense;
import com.dairy.repository.ExpenseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ExpenseServiceTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @InjectMocks
    private ExpenseServiceImpl expenseService;

    private Expense expense;
    private ExpenseDTO expenseDTO;

    @BeforeEach
    void setUp() {
        expense = Expense.builder()
                .expenseId(1L)
                .type("FEED")
                .amount(new BigDecimal("150.00"))
                .date(LocalDate.of(2026, 6, 15))
                .description("Hay bale purchase")
                .build();

        expenseDTO = new ExpenseDTO();
        expenseDTO.setType("FEED");
        expenseDTO.setAmount(new BigDecimal("150.00"));
        expenseDTO.setDate(LocalDate.of(2026, 6, 15));
        expenseDTO.setDescription("Hay bale purchase");
    }

    @Test
    void testGetAllExpenses() {
        when(expenseRepository.findAll()).thenReturn(Arrays.asList(expense));
        List<ExpenseDTO> result = expenseService.getAllExpenses();
        assertEquals(1, result.size());
        assertEquals("FEED", result.get(0).getType());
    }

    @Test
    void testGetExpenseByIdSuccess() {
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense));
        ExpenseDTO result = expenseService.getExpenseById(1L);
        assertNotNull(result);
        assertEquals(new BigDecimal("150.00"), result.getAmount());
    }

    @Test
    void testCreateExpenseSuccess() {
        when(expenseRepository.save(any(Expense.class))).thenReturn(expense);
        ExpenseDTO result = expenseService.createExpense(expenseDTO);
        assertNotNull(result);
        assertEquals("FEED", result.getType());
    }

    @Test
    void testCreateExpenseInvalidCategory() {
        expenseDTO.setType("TOYS");
        assertThrows(IllegalArgumentException.class, () -> expenseService.createExpense(expenseDTO));
    }

    @Test
    void testGetMonthlyReport() {
        when(expenseRepository.findByDateBetween(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Arrays.asList(expense));

        Map<String, Object> report = expenseService.getMonthlyExpenseReport(2026, 6);
        assertNotNull(report);
        assertEquals(2026, report.get("year"));
        assertEquals(6, report.get("month"));
        assertEquals(new BigDecimal("150.00"), report.get("totalExpenses"));
    }
}
