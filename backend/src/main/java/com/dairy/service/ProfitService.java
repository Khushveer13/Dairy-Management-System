package com.dairy.service;

import com.dairy.dto.ProfitDTO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ProfitService {
    List<ProfitDTO> getAllProfits();
    ProfitDTO getProfitByMonth(LocalDate month);
    ProfitDTO recordMonthlyProfit(ProfitDTO profitDTO);
    
    // Core analytics calculations
    Map<String, Object> calculateProfitAnalytics(int year, int month, BigDecimal milkSalesPricePerLiter);
}
