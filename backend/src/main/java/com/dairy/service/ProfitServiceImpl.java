package com.dairy.service;

import com.dairy.dto.ProfitDTO;
import com.dairy.exception.ResourceNotFoundException;
import com.dairy.model.Cow;
import com.dairy.model.Expense;
import com.dairy.model.MilkRecord;
import com.dairy.model.Profit;
import com.dairy.repository.CowRepository;
import com.dairy.repository.ExpenseRepository;
import com.dairy.repository.MilkRecordRepository;
import com.dairy.repository.ProfitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProfitServiceImpl implements ProfitService {

    private final ProfitRepository profitRepository;
    private final MilkRecordRepository milkRecordRepository;
    private final ExpenseRepository expenseRepository;
    private final CowRepository cowRepository;

    @Autowired
    public ProfitServiceImpl(ProfitRepository profitRepository, 
                             MilkRecordRepository milkRecordRepository,
                             ExpenseRepository expenseRepository,
                             CowRepository cowRepository) {
        this.profitRepository = profitRepository;
        this.milkRecordRepository = milkRecordRepository;
        this.expenseRepository = expenseRepository;
        this.cowRepository = cowRepository;
    }

    @Override
    public List<ProfitDTO> getAllProfits() {
        return profitRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ProfitDTO getProfitByMonth(LocalDate month) {
        LocalDate startOfMonth = month.withDayOfMonth(1);
        Profit profit = profitRepository.findByMonth(startOfMonth)
                .orElseThrow(() -> new ResourceNotFoundException("No profit records found for month starting: " + startOfMonth));
        return convertToDTO(profit);
    }

    @Override
    public ProfitDTO recordMonthlyProfit(ProfitDTO profitDTO) {
        LocalDate startOfMonth = profitDTO.getMonth().withDayOfMonth(1);
        
        Optional<Profit> existingOpt = profitRepository.findByMonth(startOfMonth);
        Profit profit;
        if (existingOpt.isPresent()) {
            profit = existingOpt.get();
            profit.setIncome(profitDTO.getIncome());
            profit.setExpenses(profitDTO.getExpenses());
        } else {
            profit = new Profit();
            profit.setMonth(startOfMonth);
            profit.setIncome(profitDTO.getIncome());
            profit.setExpenses(profitDTO.getExpenses());
        }
        
        Profit saved = profitRepository.save(profit);
        return convertToDTO(saved);
    }

    @Override
    public Map<String, Object> calculateProfitAnalytics(int year, int month, BigDecimal milkSalesPricePerLiter) {
        if (milkSalesPricePerLiter == null || milkSalesPricePerLiter.compareTo(BigDecimal.ZERO) <= 0) {
            milkSalesPricePerLiter = new BigDecimal("1.50"); // Default average sale price per liter
        }

        LocalDate targetMonthStart = LocalDate.of(year, month, 1);
        LocalDate targetMonthEnd = targetMonthStart.withDayOfMonth(targetMonthStart.lengthOfMonth());

        // 1. Fetch data for target month
        List<MilkRecord> monthlyMilkRecords = milkRecordRepository.findByDateBetween(targetMonthStart, targetMonthEnd);
        List<Expense> monthlyExpenses = expenseRepository.findByDateBetween(targetMonthStart, targetMonthEnd);
        List<Cow> activeCows = cowRepository.findByStatus("ACTIVE");

        // Sum milk yield
        BigDecimal totalMilkYieldLiters = monthlyMilkRecords.stream()
                .map(MilkRecord::getTotalMilk)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calculate Monthly Sales Income
        BigDecimal totalMilkSalesIncome = totalMilkYieldLiters.multiply(milkSalesPricePerLiter);

        // Sum Expenses
        BigDecimal totalExpenses = monthlyExpenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calculate Monthly Net Profit
        BigDecimal monthlyNetProfit = totalMilkSalesIncome.subtract(totalExpenses);

        // 2. Fetch data for Yearly Profit
        LocalDate targetYearStart = LocalDate.of(year, 1, 1);
        LocalDate targetYearEnd = LocalDate.of(year, 12, 31);
        List<MilkRecord> yearlyMilkRecords = milkRecordRepository.findByDateBetween(targetYearStart, targetYearEnd);
        List<Expense> yearlyExpenses = expenseRepository.findByDateBetween(targetYearStart, targetYearEnd);

        BigDecimal yearlyMilkYield = yearlyMilkRecords.stream()
                .map(MilkRecord::getTotalMilk)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal yearlyIncome = yearlyMilkYield.multiply(milkSalesPricePerLiter);
        BigDecimal yearlyExpenseTotal = yearlyExpenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal yearlyNetProfit = yearlyIncome.subtract(yearlyExpenseTotal);

        // 3. Calculate Profit Per Cow for target month
        long activeCowsCount = activeCows.isEmpty() ? 1 : activeCows.size();
        BigDecimal expenseSharePerCow = totalExpenses.divide(BigDecimal.valueOf(activeCowsCount), 2, RoundingMode.HALF_UP);

        // Map milk records by cow
        Map<Cow, BigDecimal> cowYieldMap = new HashMap<>();
        for (Cow cow : activeCows) {
            cowYieldMap.put(cow, BigDecimal.ZERO);
        }
        for (MilkRecord record : monthlyMilkRecords) {
            Cow cow = record.getCow();
            if (cowYieldMap.containsKey(cow)) {
                BigDecimal recordTotal = record.getTotalMilk() != null ? record.getTotalMilk() : BigDecimal.ZERO;
                cowYieldMap.put(cow, cowYieldMap.get(cow).add(recordTotal));
            }
        }

        List<Map<String, Object>> profitPerCowList = new ArrayList<>();
        for (Map.Entry<Cow, BigDecimal> entry : cowYieldMap.entrySet()) {
            Cow cow = entry.getKey();
            BigDecimal milkYield = entry.getValue();
            BigDecimal cowRevenue = milkYield.multiply(milkSalesPricePerLiter);
            BigDecimal cowProfit = cowRevenue.subtract(expenseSharePerCow);

            Map<String, Object> cowReport = new HashMap<>();
            cowReport.put("cowId", cow.getId());
            cowReport.put("tagNumber", cow.getTagNumber());
            cowReport.put("breed", cow.getBreed());
            cowReport.put("milkYieldLiters", milkYield);
            cowReport.put("revenueGenerated", cowRevenue);
            cowReport.put("expenseShare", expenseSharePerCow);
            cowReport.put("netProfit", cowProfit);
            profitPerCowList.add(cowReport);
        }

        // Sort by net profit descending
        profitPerCowList.sort((c1, c2) -> ((BigDecimal) c2.get("netProfit")).compareTo((BigDecimal) c1.get("netProfit")));

        // Assemble result map
        Map<String, Object> analytics = new HashMap<>();
        analytics.put("year", year);
        analytics.put("month", month);
        analytics.put("pricePerLiter", milkSalesPricePerLiter);
        analytics.put("totalMilkYieldLiters", totalMilkYieldLiters);
        
        // Monthly outputs
        analytics.put("monthlyMilkSalesIncome", totalMilkSalesIncome);
        analytics.put("monthlyExpenses", totalExpenses);
        analytics.put("monthlyNetProfit", monthlyNetProfit);

        // Yearly outputs
        analytics.put("yearlyMilkSalesIncome", yearlyIncome);
        analytics.put("yearlyExpenses", yearlyExpenseTotal);
        analytics.put("yearlyNetProfit", yearlyNetProfit);

        // Cow breakdown outputs
        analytics.put("profitPerCowBreakdown", profitPerCowList);

        // Also save/sync this month into the profits table for persistent caching
        try {
            ProfitDTO cache = new ProfitDTO();
            cache.setMonth(targetMonthStart);
            cache.setIncome(totalMilkSalesIncome);
            cache.setExpenses(totalExpenses);
            recordMonthlyProfit(cache);
        } catch (Exception ignored) {
            // Ignore failure to write cache so read analytics continues to work
        }

        return analytics;
    }

    private ProfitDTO convertToDTO(Profit profit) {
        ProfitDTO dto = new ProfitDTO();
        dto.setProfitId(profit.getProfitId());
        dto.setMonth(profit.getMonth());
        dto.setIncome(profit.getIncome());
        dto.setExpenses(profit.getExpenses());
        dto.setNetProfit(profit.getNetProfit());
        return dto;
    }
}
