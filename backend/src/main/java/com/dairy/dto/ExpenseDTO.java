package com.dairy.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ExpenseDTO {
    private Long expenseId;
    private String type;
    private BigDecimal amount;
    private LocalDate date;
    private String description;
}
