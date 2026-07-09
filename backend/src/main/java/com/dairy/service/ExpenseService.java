package com.dairy.service;

import com.dairy.dto.ExpenseDTO;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ExpenseService {
    List<ExpenseDTO> getAllExpenses();
    ExpenseDTO getExpenseById(Long id);
    List<ExpenseDTO> getExpensesByDateRange(LocalDate startDate, LocalDate endDate);
    ExpenseDTO createExpense(ExpenseDTO expenseDTO);
    ExpenseDTO updateExpense(Long id, ExpenseDTO expenseDTO);
    void deleteExpense(Long id);
    
    // Returns category-wise totals for a given month and year
    Map<String, Object> getMonthlyExpenseReport(int year, int month);
}
