package com.dairy.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ProfitDTO {
    private Long profitId;
    private LocalDate month;
    private BigDecimal income;
    private BigDecimal expenses;
    private BigDecimal netProfit;
}
