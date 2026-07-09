package com.dairy.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class MilkRecordDTO {
    private Long recordId;
    private Long cowId;
    private String cowTagNumber; // Helper field for response representation
    private LocalDate date;
    private BigDecimal morningMilk;
    private BigDecimal eveningMilk;
    private BigDecimal totalMilk;
}
