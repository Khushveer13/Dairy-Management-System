package com.dairy.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "profits")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Profit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "profit_id")
    private Long profitId;

    @Column(nullable = false, unique = true)
    private LocalDate month;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal income;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal expenses;

    @Column(name = "net_profit", precision = 12, scale = 2, insertable = false, updatable = false)
    private BigDecimal netProfit;
}
