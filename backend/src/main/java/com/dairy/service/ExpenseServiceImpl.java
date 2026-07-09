package com.dairy.service;

import com.dairy.dto.ExpenseDTO;
import com.dairy.exception.ResourceNotFoundException;
import com.dairy.model.Expense;
import com.dairy.repository.ExpenseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ExpenseServiceImpl implements ExpenseService {

    private static final Set<String> VALID_CATEGORIES = new HashSet<>(Arrays.asList(
            "FEED", "MEDICINE", "TRANSPORT", "LABOR", "ELECTRICITY"
    ));

    private final ExpenseRepository expenseRepository;

    @Autowired
    public ExpenseServiceImpl(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    @Override
    public List<ExpenseDTO> getAllExpenses() {
        return expenseRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ExpenseDTO getExpenseById(Long id) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense record not found with id: " + id));
        return convertToDTO(expense);
    }

    @Override
    public List<ExpenseDTO> getExpensesByDateRange(LocalDate startDate, LocalDate endDate) {
        return expenseRepository.findByDateBetween(startDate, endDate).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ExpenseDTO createExpense(ExpenseDTO expenseDTO) {
        validateCategory(expenseDTO.getType());
        Expense expense = convertToEntity(expenseDTO);
        Expense saved = expenseRepository.save(expense);
        return convertToDTO(saved);
    }

    @Override
    public ExpenseDTO updateExpense(Long id, ExpenseDTO expenseDTO) {
        Expense existing = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense record not found with id: " + id));

        validateCategory(expenseDTO.getType());
        existing.setType(expenseDTO.getType().toUpperCase());
        existing.setAmount(expenseDTO.getAmount());
        existing.setDate(expenseDTO.getDate());
        existing.setDescription(expenseDTO.getDescription());

        Expense updated = expenseRepository.save(existing);
        return convertToDTO(updated);
    }

    @Override
    public void deleteExpense(Long id) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense record not found with id: " + id));
        expenseRepository.delete(expense);
    }

    @Override
    public Map<String, Object> getMonthlyExpenseReport(int year, int month) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        List<Expense> expenses = expenseRepository.findByDateBetween(startDate, endDate);

        Map<String, BigDecimal> categoryTotals = new HashMap<>();
        BigDecimal totalExpenses = BigDecimal.ZERO;

        for (String cat : VALID_CATEGORIES) {
            categoryTotals.put(cat, BigDecimal.ZERO);
        }

        for (Expense exp : expenses) {
            String type = exp.getType().toUpperCase();
            BigDecimal amount = exp.getAmount();
            categoryTotals.put(type, categoryTotals.getOrDefault(type, BigDecimal.ZERO).add(amount));
            totalExpenses = totalExpenses.add(amount);
        }

        Map<String, Object> report = new HashMap<>();
        report.put("year", year);
        report.put("month", month);
        report.put("categoryTotals", categoryTotals);
        report.put("totalExpenses", totalExpenses);
        report.put("recordCount", expenses.size());

        return report;
    }

    private void validateCategory(String category) {
        if (category == null || !VALID_CATEGORIES.contains(category.toUpperCase())) {
            throw new IllegalArgumentException("Invalid expense category: " + category 
                    + ". Allowed categories: " + VALID_CATEGORIES);
        }
    }

    private ExpenseDTO convertToDTO(Expense expense) {
        ExpenseDTO dto = new ExpenseDTO();
        dto.setExpenseId(expense.getExpenseId());
        dto.setType(expense.getType());
        dto.setAmount(expense.getAmount());
        dto.setDate(expense.getDate());
        dto.setDescription(expense.getDescription());
        return dto;
    }

    private Expense convertToEntity(ExpenseDTO dto) {
        Expense expense = new Expense();
        expense.setExpenseId(dto.getExpenseId());
        expense.setType(dto.getType().toUpperCase());
        expense.setAmount(dto.getAmount());
        expense.setDate(dto.getDate());
        expense.setDescription(dto.getDescription());
        return expense;
    }
}
