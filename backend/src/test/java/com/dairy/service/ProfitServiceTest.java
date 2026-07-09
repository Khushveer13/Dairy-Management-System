package com.dairy.service;

import com.dairy.dto.ProfitDTO;
import com.dairy.model.Cow;
import com.dairy.model.Expense;
import com.dairy.model.MilkRecord;
import com.dairy.model.Profit;
import com.dairy.repository.CowRepository;
import com.dairy.repository.ExpenseRepository;
import com.dairy.repository.MilkRecordRepository;
import com.dairy.repository.ProfitRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProfitServiceTest {

    @Mock
    private ProfitRepository profitRepository;

    @Mock
    private MilkRecordRepository milkRecordRepository;

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private CowRepository cowRepository;

    @InjectMocks
    private ProfitServiceImpl profitService;

    private Cow cow;
    private MilkRecord milkRecord;
    private Expense expense;
    private Profit profit;
    private ProfitDTO profitDTO;

    @BeforeEach
    void setUp() {
        cow = Cow.builder()
                .id(1L)
                .tagNumber("COW-001")
                .breed("Jersey")
                .status("ACTIVE")
                .build();

        milkRecord = MilkRecord.builder()
                .recordId(1L)
                .cow(cow)
                .date(LocalDate.of(2026, 6, 5))
                .morningMilk(new BigDecimal("10.00"))
                .eveningMilk(new BigDecimal("10.00"))
                .totalMilk(new BigDecimal("20.00"))
                .build();

        expense = Expense.builder()
                .expenseId(1L)
                .type("FEED")
                .amount(new BigDecimal("15.00"))
                .date(LocalDate.of(2026, 6, 10))
                .build();

        profit = Profit.builder()
                .profitId(1L)
                .month(LocalDate.of(2026, 6, 1))
                .income(new BigDecimal("30.00"))
                .expenses(new BigDecimal("15.00"))
                .netProfit(new BigDecimal("15.00"))
                .build();

        profitDTO = new ProfitDTO();
        profitDTO.setMonth(LocalDate.of(2026, 6, 1));
        profitDTO.setIncome(new BigDecimal("30.00"));
        profitDTO.setExpenses(new BigDecimal("15.00"));
    }

    @Test
    void testGetAllProfits() {
        when(profitRepository.findAll()).thenReturn(Arrays.asList(profit));
        List<ProfitDTO> result = profitService.getAllProfits();
        assertEquals(1, result.size());
        assertEquals(new BigDecimal("15.00"), result.get(0).getNetProfit());
    }

    @Test
    void testCalculateProfitAnalytics() {
        when(milkRecordRepository.findByDateBetween(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Arrays.asList(milkRecord));
        when(expenseRepository.findByDateBetween(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Arrays.asList(expense));
        when(cowRepository.findByStatus("ACTIVE")).thenReturn(Arrays.asList(cow));
        when(profitRepository.findByMonth(any(LocalDate.class))).thenReturn(Optional.of(profit));
        when(profitRepository.save(any(Profit.class))).thenReturn(profit);

        Map<String, Object> result = profitService.calculateProfitAnalytics(2026, 6, new BigDecimal("1.50"));

        assertNotNull(result);
        // Income = 20 liters * 1.50 = 30.00
        assertEquals(new BigDecimal("30.00"), result.get("monthlyMilkSalesIncome"));
        // Expense = 15.00
        assertEquals(new BigDecimal("15.00"), result.get("monthlyExpenses"));
        // Net profit = 15.00
        assertEquals(new BigDecimal("15.00"), result.get("monthlyNetProfit"));
    }
}
